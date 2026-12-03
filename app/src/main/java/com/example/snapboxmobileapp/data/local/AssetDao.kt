package com.example.snapboxmobileapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AssetDao {
    // View / Check in / Check out / Verify all start with a lookup
    @Query("SELECT * FROM assets WHERE labelCode = :code AND isArchived = 0")
    suspend fun findByLabel(code: String): AssetEntity?

    @Query("SELECT * FROM assets WHERE isArchived = 0 ORDER BY unitNumber")
    fun observeAll(): Flow<List<AssetEntity>>

    @Upsert suspend fun upsert(asset: AssetEntity): Long

    // Encode: link a scanned label to an asset
    @Query("UPDATE assets SET labelCode = :code WHERE id = :assetId")
    suspend fun linkLabel(assetId: Long, code: String)

    // Verify
    @Query("UPDATE assets SET lastVerifiedAt = :time WHERE id = :assetId")
    suspend fun markVerified(assetId: Long, time: Long = System.currentTimeMillis())

    @Query("UPDATE assets SET status = :status WHERE id = :assetId")
    suspend fun setStatus(assetId: Long, status: AssetStatus)
}

@Dao
interface AssignmentDao {
    @Insert suspend fun insert(a: AssignmentEntity): Long

    @Query("SELECT * FROM assignments WHERE assetId = :assetId AND returnedAt IS NULL LIMIT 1")
    suspend fun openAssignmentFor(assetId: Long): AssignmentEntity?

    @Query("""UPDATE assignments SET returnedAt = :time, returnCondition = :condition
              WHERE id = :id""")
    suspend fun close(id: Long, time: Long, condition: AssetCondition)
}