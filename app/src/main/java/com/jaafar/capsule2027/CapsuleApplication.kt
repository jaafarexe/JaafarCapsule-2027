package com.jaafar.capsule2027

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.jaafar.capsule2027.data.vault.VaultCryptoManager
import com.jaafar.capsule2027.data.vault.VaultStorageManager
import com.jaafar.capsule2027.notifications.NotificationHelper
import com.jaafar.capsule2027.notifications.ReminderScheduler
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class CapsuleApplication : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var notificationHelper: NotificationHelper
    @Inject lateinit var storageManager: VaultStorageManager
    @Inject lateinit var cryptoManager: VaultCryptoManager
    @Inject lateinit var reminderScheduler: ReminderScheduler

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        notificationHelper.ensureChannel()
        storageManager.ensureVaultAndNoMedia()

        // Pre-warm CameraX asynchronously when CAMERA permission is already granted (<500ms launch)
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            runCatching { ProcessCameraProvider.getInstance(this) }
        }

        appScope.launch {
            // Defensively shred any leftover staging or temp decrypted clips from a previous crash
            storageManager.cleanupEphemeralDirs()
            runCatching { cryptoManager.ensureMasterKey() }
            runCatching {
                reminderScheduler.scheduleNextReminder()
                reminderScheduler.ensureWatchdogWorker()
            }
        }
    }
}
