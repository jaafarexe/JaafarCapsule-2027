package com.jaafar.capsule2027

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.jaafar.capsule2027.core.designsystem.theme.AppearanceMode
import com.jaafar.capsule2027.core.designsystem.theme.JaafarCapsuleTheme
import com.jaafar.capsule2027.core.navigation.CapsuleNavGraph
import com.jaafar.capsule2027.data.preferences.SettingsRepository
import com.jaafar.capsule2027.data.preferences.UserSettings
import com.jaafar.capsule2027.data.vault.VaultLockGuard
import com.jaafar.capsule2027.notifications.NotificationHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var settingsRepository: SettingsRepository
    @Inject lateinit var vaultLockGuard: VaultLockGuard

    private var launchQuickCapture by mutableStateOf(false)
    private var launchOpenRecap by mutableStateOf(false)
    private var isUnlockedState by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        val isQuick = intent?.action == NotificationHelper.ACTION_QUICK_CAPTURE
        if (!isQuick) {
            installSplashScreen()
        }
        super.onCreate(savedInstanceState)

        handleIntent(intent)

        lifecycleScope.launch {
            while (isActive) {
                isUnlockedState = vaultLockGuard.isUnlocked()
                delay(2_000L)
            }
        }

        setContent {
            val settings by settingsRepository.settingsFlow.collectAsStateWithLifecycle(initialValue = UserSettings())
            val systemDark = isSystemInDarkTheme()
            val effectiveDark = when (settings.appearanceMode) {
                AppearanceMode.DARK -> true
                AppearanceMode.LIGHT -> false
                AppearanceMode.SYSTEM -> systemDark
            }

            // Edge-to-edge + adaptive status/nav bar icon polarity
            LaunchedEffect(effectiveDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (effectiveDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (effectiveDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                    }
                )
            }

            // Optional FLAG_SECURE screenshot guard while vault is sealed
            LaunchedEffect(settings.flagSecureWhenSealed, isUnlockedState) {
                if (settings.flagSecureWhenSealed && !isUnlockedState) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            JaafarCapsuleTheme(
                paletteId = settings.selectedTheme,
                appearanceMode = settings.appearanceMode,
                blackSurfaceMode = settings.blackSurfaceMode
            ) {
                CapsuleNavGraph(
                    onboardingCompleted = settings.onboardingCompleted,
                    isUnlocked = isUnlockedState,
                    launchQuickCapture = launchQuickCapture,
                    launchOpenRecap = launchOpenRecap,
                    onQuickCaptureConsumed = { launchQuickCapture = false },
                    onOnboardingFinished = {
                        lifecycleScope.launch {
                            settingsRepository.setOnboardingCompleted(true)
                        }
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        when (intent?.action) {
            NotificationHelper.ACTION_QUICK_CAPTURE -> {
                launchQuickCapture = true
                launchOpenRecap = false
            }
            NotificationHelper.ACTION_OPEN_RECAP -> {
                launchOpenRecap = true
                launchQuickCapture = false
            }
        }
    }
}
