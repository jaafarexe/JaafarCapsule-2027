package com.jaafar.capsule2027.core.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.jaafar.capsule2027.R
import com.jaafar.capsule2027.core.designsystem.components.AmbientMeshBackground
import com.jaafar.capsule2027.core.designsystem.components.LiquidGlassCard
import com.jaafar.capsule2027.core.designsystem.theme.CapsuleTheme
import com.jaafar.capsule2027.core.designsystem.theme.LocalHazeState
import com.jaafar.capsule2027.ui.calendar.CalendarScreen
import com.jaafar.capsule2027.ui.capture.CaptureScreen
import com.jaafar.capsule2027.ui.home.HomeScreen
import com.jaafar.capsule2027.ui.onboarding.OnboardingScreen
import com.jaafar.capsule2027.ui.recap.RecapScreen
import com.jaafar.capsule2027.ui.settings.SettingsScreen
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

object CapsuleRoutes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val CAPTURE = "capture"
    const val CALENDAR = "calendar"
    const val SETTINGS = "settings"
    const val RECAP = "recap"
    const val SURPRISE = "surprise"
}

private data class NavTab(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector
)

@Composable
fun CapsuleNavGraph(
    onboardingCompleted: Boolean,
    isUnlocked: Boolean,
    launchQuickCapture: Boolean,
    launchOpenRecap: Boolean,
    onQuickCaptureConsumed: () -> Unit,
    onOnboardingFinished: () -> Unit
) {
    val navController = rememberNavController()
    val hazeState = remember { HazeState() }
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val startDestination = when {
        launchQuickCapture -> CapsuleRoutes.CAPTURE
        launchOpenRecap && isUnlocked -> CapsuleRoutes.RECAP
        !onboardingCompleted -> CapsuleRoutes.ONBOARDING
        else -> CapsuleRoutes.HOME
    }

    val tabs = remember(isUnlocked) {
        buildList {
            add(NavTab(CapsuleRoutes.HOME, R.string.nav_home, Icons.Rounded.Home))
            add(NavTab(CapsuleRoutes.CALENDAR, R.string.nav_days, Icons.Rounded.CalendarMonth))
            if (isUnlocked) {
                add(NavTab(CapsuleRoutes.RECAP, R.string.nav_recap, Icons.Rounded.AutoAwesome))
            }
            add(NavTab(CapsuleRoutes.SETTINGS, R.string.nav_settings, Icons.Rounded.Settings))
        }
    }

    val showBottomBar = currentRoute in tabs.map { it.route }

    CompositionLocalProvider(LocalHazeState provides hazeState) {
        Box(modifier = Modifier.fillMaxSize()) {
            AmbientMeshBackground(modifier = Modifier.hazeSource(hazeState)) {
                NavHost(
                    navController = navController,
                    startDestination = startDestination,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable(CapsuleRoutes.ONBOARDING) {
                        OnboardingScreen(
                            onFinished = {
                                onOnboardingFinished()
                                navController.navigate(CapsuleRoutes.HOME) {
                                    popUpTo(CapsuleRoutes.ONBOARDING) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(CapsuleRoutes.HOME) {
                        HomeScreen(
                            onOpenCapture = {
                                navController.navigate(CapsuleRoutes.CAPTURE) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenRecap = { navController.navigate(CapsuleRoutes.RECAP) { launchSingleTop = true } },
                            onOpenSurprise = { navController.navigate(CapsuleRoutes.SURPRISE) { launchSingleTop = true } }
                        )
                    }

                    composable(CapsuleRoutes.CAPTURE) {
                        CaptureScreen(
                            onFinished = {
                                onQuickCaptureConsumed()
                                if (!navController.popBackStack()) {
                                    navController.navigate(CapsuleRoutes.HOME) {
                                        popUpTo(CapsuleRoutes.CAPTURE) { inclusive = true }
                                    }
                                }
                            }
                        )
                    }

                    composable(CapsuleRoutes.CALENDAR) {
                        CalendarScreen()
                    }

                    composable(CapsuleRoutes.SETTINGS) {
                        SettingsScreen()
                    }

                    composable(CapsuleRoutes.RECAP) {
                        RecapScreen(
                            startWithSurprise = false,
                            onRedirectLocked = {
                                navController.navigate(CapsuleRoutes.HOME) {
                                    popUpTo(CapsuleRoutes.RECAP) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(CapsuleRoutes.SURPRISE) {
                        RecapScreen(
                            startWithSurprise = true,
                            onRedirectLocked = {
                                navController.navigate(CapsuleRoutes.HOME) {
                                    popUpTo(CapsuleRoutes.SURPRISE) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }

            if (showBottomBar) {
                FloatingLiquidGlassBottomBar(
                    tabs = tabs,
                    currentRoute = currentRoute,
                    onSelect = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                )
            }
        }
    }
}

@Composable
private fun FloatingLiquidGlassBottomBar(
    tabs: List<NavTab>,
    currentRoute: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CapsuleTheme.colors
    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(999.dp),
        elevated = true
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val selected = currentRoute == tab.route
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (selected) colors.lockedBadgeFill else androidx.compose.ui.graphics.Color.Transparent)
                        .clickable { onSelect(tab.route) }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = stringResource(tab.labelRes),
                        tint = if (selected) colors.primaryAccent else colors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    if (selected) {
                        Text(
                            text = stringResource(tab.labelRes),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textPrimary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
