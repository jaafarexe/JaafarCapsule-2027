package com.jaafar.capsule2027.di

import android.content.Context
import androidx.room.Room
import com.jaafar.capsule2027.core.clock.SystemVaultClock
import com.jaafar.capsule2027.core.clock.VaultClock
import com.jaafar.capsule2027.data.local.CapsuleDatabase
import com.jaafar.capsule2027.data.local.dao.CapsuleDao
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideCapsuleDatabase(@ApplicationContext context: Context): CapsuleDatabase {
        return Room.databaseBuilder(
            context,
            CapsuleDatabase::class.java,
            "jaafar_capsule_2027.db"
        ).fallbackToDestructiveMigrationOnDowngrade(false)
            .build()
    }

    @Provides
    fun provideCapsuleDao(database: CapsuleDatabase): CapsuleDao = database.capsuleDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class ClockBindingModule {
    @Binds
    @Singleton
    abstract fun bindVaultClock(impl: SystemVaultClock): VaultClock
}
