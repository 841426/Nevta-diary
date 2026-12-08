package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NevtaDao {

    @Query("SELECT * FROM nevta_entries ORDER BY CASE WHEN syncStatus = 'SYNCED' THEN 0 ELSE 1 END ASC, createdAt ASC, localId ASC")
    fun observeAllEntries(): Flow<List<NevtaEntity>>

    @Query("SELECT * FROM nevta_entries WHERE syncStatus != 'SYNCED' ORDER BY createdAt ASC")
    suspend fun getPendingEntries(): List<NevtaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: NevtaEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<NevtaEntity>)

    @Update
    suspend fun updateEntry(entry: NevtaEntity)

    @Query("DELETE FROM nevta_entries WHERE localId = :localId")
    suspend fun deleteByLocalId(localId: Long)

    @Query("DELETE FROM nevta_entries WHERE remoteId = :remoteId AND syncStatus = 'SYNCED'")
    suspend fun deleteSyncedByRemoteId(remoteId: String)

    @Query("DELETE FROM nevta_entries WHERE syncStatus = 'SYNCED'")
    suspend fun deleteAllSynced()

    @Transaction
    suspend fun replaceSyncedEntries(remoteEntries: List<NevtaEntity>) {
        deleteAllSynced()
        if (remoteEntries.isNotEmpty()) {
            insertAll(remoteEntries)
        }
    }
}
