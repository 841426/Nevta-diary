package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.NevtaEntry
import com.example.data.model.SyncStatus

@Entity(tableName = "nevta_entries")
data class NevtaEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0L,
    val remoteId: String? = null,
    val naam: String,
    val pata: String,
    val rakam: Int,
    val addedBy: String,
    val syncStatus: String = SyncStatus.SYNCED.name,
    val createdAt: Long = System.currentTimeMillis()
)

fun NevtaEntity.toDomain(): NevtaEntry {
    val status = runCatching { SyncStatus.valueOf(syncStatus) }.getOrDefault(SyncStatus.SYNCED)
    return NevtaEntry(
        localId = localId,
        remoteId = remoteId,
        naam = naam,
        pata = pata,
        rakam = rakam,
        addedBy = addedBy,
        syncStatus = status,
        createdAt = createdAt
    )
}

fun NevtaEntry.toEntity(): NevtaEntity = NevtaEntity(
    localId = localId,
    remoteId = remoteId,
    naam = naam,
    pata = pata,
    rakam = rakam,
    addedBy = addedBy,
    syncStatus = syncStatus.name,
    createdAt = createdAt
)
