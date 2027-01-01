package com.jaafar.capsule2027.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.jaafar.capsule2027.data.local.entity.CapsuleEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CapsuleDao {
    @Query("SELECT * FROM capsule_entries ORDER BY dateKey ASC")
    fun observeAll(): Flow<List<CapsuleEntryEntity>>

    @Query("SELECT * FROM capsule_entries ORDER BY dateKey ASC")
    suspend fun getAll(): List<CapsuleEntryEntity>

    @Query("SELECT * FROM capsule_entries WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getByDate(dateKey: String): CapsuleEntryEntity?

    @Query("SELECT * FROM capsule_entries WHERE dateKey = :dateKey LIMIT 1")
    fun observeByDate(dateKey: String): Flow<CapsuleEntryEntity?>

    @Query("SELECT COALESCE(SUM(fileSizeBytes), 0) FROM capsule_entries")
    fun observeTotalSizeBytes(): Flow<Long>

    @Query("SELECT COUNT(*) FROM capsule_entries")
    fun observeCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: CapsuleEntryEntity)

    @Query("DELETE FROM capsule_entries WHERE dateKey = :dateKey")
    suspend fun deleteByDate(dateKey: String)
}
