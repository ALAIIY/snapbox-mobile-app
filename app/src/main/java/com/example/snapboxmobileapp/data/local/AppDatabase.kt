package com.example.snapboxmobileapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        CategoryEntity::class,
        AssetEntity::class,
        HolderEntity::class,
        AssignmentEntity::class,
        RepairLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun assetDao(): AssetDao
    abstract fun assignmentDao(): AssignmentDao
    abstract fun holderDao(): HolderDao
    abstract fun categoryDao(): CategoryDao
}