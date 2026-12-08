package com.example.data.model

enum class SyncStatus {
    SYNCED,
    PENDING_ADD,
    DUPLICATE_CONFLICT
}

data class NevtaEntry(
    val localId: Long = 0L,
    val remoteId: String? = null,
    val serialNumber: Int = 0,
    val naam: String,
    val pata: String,
    val rakam: Int,
    val addedBy: String,
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val createdAt: Long = System.currentTimeMillis()
)

data class ExistingEntry(
    val naam: String,
    val pata: String,
    val rakam: Int
)

sealed interface FetchEntriesResult {
    data class Success(val entries: List<NevtaEntry>) : FetchEntriesResult
    data class NetworkError(val message: String) : FetchEntriesResult
    data class ServerError(val message: String) : FetchEntriesResult
}

sealed interface AddEntryResult {
    data object Success : AddEntryResult
    data class Duplicate(val existing: ExistingEntry) : AddEntryResult
    data class NetworkError(val message: String) : AddEntryResult
    data class ServerError(val message: String) : AddEntryResult
}

sealed interface MutationResult {
    data object Success : MutationResult
    data class NetworkError(val message: String) : MutationResult
    data class ServerError(val message: String) : MutationResult
}
