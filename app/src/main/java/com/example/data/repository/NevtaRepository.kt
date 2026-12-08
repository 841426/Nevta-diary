package com.example.data.repository

import com.example.data.local.NevtaDao
import com.example.data.local.NevtaEntity
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.data.model.AddEntryResult
import com.example.data.model.ExistingEntry
import com.example.data.model.FetchEntriesResult
import com.example.data.model.MutationResult
import com.example.data.model.NevtaEntry
import com.example.data.model.SyncStatus
import com.example.data.network.NetworkMonitor
import com.example.data.remote.AppsScriptApiService
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.stringsFor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface SaveOutcome {
    data object SavedOnline : SaveOutcome
    data object SavedOffline : SaveOutcome
    data class DuplicateFound(val existing: ExistingEntry) : SaveOutcome
    data class Error(val message: String) : SaveOutcome
}

data class SyncSummary(
    val syncedCount: Int,
    val conflictCount: Int
)

class NevtaRepository(
    private val dao: NevtaDao,
    private val api: AppsScriptApiService,
    private val networkMonitor: NetworkMonitor
) {
    private val syncMutex = Mutex()

    @Volatile
    private var currentLanguage: AppLanguage = AppLanguage.HINDI

    fun setLanguage(language: AppLanguage) {
        currentLanguage = language
        api.setLanguage(language)
    }

    val allEntries: Flow<List<NevtaEntry>> = dao.observeAllEntries().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun refreshFromServer(): Result<Unit> {
        val strings = stringsFor(currentLanguage)
        if (!api.hasConfiguredUrl()) {
            return Result.failure(IllegalStateException(strings.errUrlNotConfigured))
        }
        if (!networkMonitor.checkCurrentConnectivity()) {
            return Result.failure(IllegalStateException(strings.errNoInternet))
        }
        return when (val result = api.fetchAllEntries()) {
            is FetchEntriesResult.Success -> {
                val baseTime = System.currentTimeMillis()
                // Preserve server ordering (newest first or sheet order) with stable timestamps
                val entities = result.entries.mapIndexed { idx, entry ->
                    entry.copy(createdAt = baseTime + idx).toEntity()
                }
                dao.replaceSyncedEntries(entities)
                Result.success(Unit)
            }
            is FetchEntriesResult.NetworkError -> Result.failure(IllegalStateException(result.message))
            is FetchEntriesResult.ServerError -> Result.failure(IllegalStateException(result.message))
        }
    }

    suspend fun saveEntry(
        naam: String,
        pata: String,
        rakam: Int,
        addedBy: String,
        force: Boolean
    ): SaveOutcome {
        if (!api.hasConfiguredUrl() || !networkMonitor.checkCurrentConnectivity()) {
            dao.insertEntry(
                NevtaEntity(
                    naam = naam.trim(),
                    pata = pata.trim(),
                    rakam = rakam,
                    addedBy = addedBy.trim(),
                    syncStatus = SyncStatus.PENDING_ADD.name,
                    createdAt = System.currentTimeMillis()
                )
            )
            return SaveOutcome.SavedOffline
        }

        return when (val result = api.addEntry(naam, pata, rakam, addedBy, force)) {
            is AddEntryResult.Success -> {
                refreshFromServer()
                SaveOutcome.SavedOnline
            }
            is AddEntryResult.Duplicate -> SaveOutcome.DuplicateFound(result.existing)
            is AddEntryResult.NetworkError -> {
                dao.insertEntry(
                    NevtaEntity(
                        naam = naam.trim(),
                        pata = pata.trim(),
                        rakam = rakam,
                        addedBy = addedBy.trim(),
                        syncStatus = SyncStatus.PENDING_ADD.name,
                        createdAt = System.currentTimeMillis()
                    )
                )
                SaveOutcome.SavedOffline
            }
            is AddEntryResult.ServerError -> SaveOutcome.Error(result.message)
        }
    }

    suspend fun syncPendingEntries(): SyncSummary = syncMutex.withLock {
        if (!api.hasConfiguredUrl() || !networkMonitor.checkCurrentConnectivity()) {
            return@withLock SyncSummary(0, 0)
        }
        val pending = dao.getPendingEntries().filter {
            it.syncStatus == SyncStatus.PENDING_ADD.name
        }
        if (pending.isEmpty()) {
            return@withLock SyncSummary(0, 0)
        }

        var syncedCount = 0
        var conflictCount = 0

        for (item in pending) {
            when (
                val res = api.addEntry(
                    naam = item.naam,
                    pata = item.pata,
                    rakam = item.rakam,
                    addedBy = item.addedBy,
                    force = false
                )
            ) {
                is AddEntryResult.Success -> {
                    dao.deleteByLocalId(item.localId)
                    syncedCount++
                }
                is AddEntryResult.Duplicate -> {
                    dao.updateEntry(item.copy(syncStatus = SyncStatus.DUPLICATE_CONFLICT.name))
                    conflictCount++
                }
                is AddEntryResult.NetworkError -> {
                    break
                }
                is AddEntryResult.ServerError -> {
                    // Keep pending to retry later
                }
            }
        }

        if (syncedCount > 0) {
            refreshFromServer()
        }

        SyncSummary(syncedCount = syncedCount, conflictCount = conflictCount)
    }

    suspend fun forceSyncConflictEntry(entry: NevtaEntry): Result<Unit> {
        val strings = stringsFor(currentLanguage)
        if (!networkMonitor.checkCurrentConnectivity()) {
            return Result.failure(IllegalStateException(strings.errNoInternet))
        }
        return when (
            val res = api.addEntry(
                naam = entry.naam,
                pata = entry.pata,
                rakam = entry.rakam,
                addedBy = entry.addedBy,
                force = true
            )
        ) {
            is AddEntryResult.Success -> {
                dao.deleteByLocalId(entry.localId)
                refreshFromServer()
                Result.success(Unit)
            }
            is AddEntryResult.Duplicate -> Result.failure(IllegalStateException(strings.errDuplicateConflict))
            is AddEntryResult.NetworkError -> Result.failure(IllegalStateException(res.message))
            is AddEntryResult.ServerError -> Result.failure(IllegalStateException(res.message))
        }
    }

    suspend fun updateEntry(
        entry: NevtaEntry,
        newNaam: String,
        newPata: String,
        newRakam: Int
    ): Result<Unit> {
        val strings = stringsFor(currentLanguage)
        if (entry.syncStatus != SyncStatus.SYNCED || entry.remoteId.isNullOrBlank()) {
            dao.updateEntry(
                entry.copy(
                    naam = newNaam.trim(),
                    pata = newPata.trim(),
                    rakam = newRakam
                ).toEntity()
            )
            return Result.success(Unit)
        }

        if (!networkMonitor.checkCurrentConnectivity()) {
            return Result.failure(IllegalStateException(strings.errInternetNeededForUpdate))
        }

        return when (val res = api.updateEntry(entry.remoteId, newNaam, newPata, newRakam)) {
            is MutationResult.Success -> {
                dao.updateEntry(
                    entry.copy(
                        naam = newNaam.trim(),
                        pata = newPata.trim(),
                        rakam = newRakam
                    ).toEntity()
                )
                refreshFromServer()
                Result.success(Unit)
            }
            is MutationResult.NetworkError -> Result.failure(IllegalStateException(res.message))
            is MutationResult.ServerError -> Result.failure(IllegalStateException(res.message))
        }
    }

    suspend fun deleteEntry(entry: NevtaEntry): Result<Unit> {
        val strings = stringsFor(currentLanguage)
        if (entry.syncStatus != SyncStatus.SYNCED || entry.remoteId.isNullOrBlank()) {
            dao.deleteByLocalId(entry.localId)
            return Result.success(Unit)
        }

        if (!networkMonitor.checkCurrentConnectivity()) {
            return Result.failure(IllegalStateException(strings.errInternetNeededForDelete))
        }

        return when (val res = api.deleteEntry(entry.remoteId)) {
            is MutationResult.Success -> {
                dao.deleteByLocalId(entry.localId)
                refreshFromServer()
                Result.success(Unit)
            }
            is MutationResult.NetworkError -> Result.failure(IllegalStateException(res.message))
            is MutationResult.ServerError -> Result.failure(IllegalStateException(res.message))
        }
    }
}
