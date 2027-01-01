package com.jaafar.capsule2027.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.jaafar.capsule2027.data.local.dao.CapsuleDao
import com.jaafar.capsule2027.data.local.entity.CapsuleEntryEntity

@Database(
    entities = [CapsuleEntryEntity::class],
    version = 1,
    exportSchema = true
)
abstract class CapsuleDatabase : RoomDatabase() {
    abstract fun capsuleDao(): CapsuleDao
}
