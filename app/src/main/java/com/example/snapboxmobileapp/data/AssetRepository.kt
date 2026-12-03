package com.example.snapboxmobileapp.data

import androidx.room.withTransaction
import com.example.snapboxmobileapp.data.local.AppDatabase
import com.example.snapboxmobileapp.data.local.AssetCondition
import com.example.snapboxmobileapp.data.local.AssetStatus
import com.example.snapboxmobileapp.data.local.AssignmentEntity

class AssetRepository(private val db: AppDatabase) {
    suspend fun checkOut(assetId: Long, holderId: Long, dueDate: Long?, note: String?) =
        db.withTransaction {
            db.assignmentDao().insert(AssignmentEntity(assetId = assetId, holderId = holderId, dueDate = dueDate, note = note))
            db.assetDao().setStatus(assetId, AssetStatus.CHECKED_OUT)
        }

    suspend fun checkIn(assetId: Long, condition: AssetCondition) =
        db.withTransaction {
            db.assignmentDao().openAssignmentFor(assetId)?.let {
                db.assignmentDao().close(it.id, System.currentTimeMillis(), condition)
            }
            db.assetDao().setStatus(assetId, AssetStatus.AVAILABLE)
        }
}