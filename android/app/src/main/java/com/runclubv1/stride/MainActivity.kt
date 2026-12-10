package com.runclubv1.stride

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.background
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val viewModel: StrideViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StrideNativeApp(viewModel) }
    }
}

@Composable
private fun StrideNativeApp(viewModel: StrideViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var startupVisible by remember { mutableStateOf(true) }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    StrideTheme(state.themeMode) {
        val palette = LocalStridePalette.current
        val window = LocalView.current.context.findActivity()?.window
        SideEffect {
            window?.let {
                it.statusBarColor = palette.background.toArgb()
                it.navigationBarColor = palette.background.toArgb()
                WindowCompat.getInsetsController(it, it.decorView).apply {
                    isAppearanceLightStatusBars = !palette.isDark
                    isAppearanceLightNavigationBars = !palette.isDark
                }
            }
        }
        Box(modifier = Modifier.fillMaxSize()) {
            StrideBackdrop(mode = state.themeMode)
            if (state.passport == null || state.editingPassport) {
                OnboardingScreen(state = state, viewModel = viewModel)
            } else {
                Scaffold(
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        StrideBottomBar(
                            selectedTab = state.selectedTab,
                            onSelect = viewModel::selectTab,
                        )
                    },
                ) { contentPadding ->
                    AnimatedContent(
                        targetState = state.selectedTab,
                        transitionSpec = {
                            (fadeIn(tween(180)) + slideInHorizontally { it / 18 }) togetherWith
                                (fadeOut(tween(120)) + slideOutHorizontally { -it / 18 })
                        },
                        label = "destination-transition",
                    ) { destination ->
                        when (destination) {
                            AppTab.HOME -> HomeScreen(
                                state = state,
                                viewModel = viewModel,
                                modifier = Modifier.padding(contentPadding),
                            )
                            AppTab.BOOKINGS -> BookingsScreen(
                                state = state,
                                viewModel = viewModel,
                                modifier = Modifier.padding(contentPadding),
                            )
                            AppTab.TRACK -> TrackScreen(
                                state = state,
                                viewModel = viewModel,
                                modifier = Modifier.padding(contentPadding),
                            )
                            AppTab.PASSPORT -> PassportScreen(
                                state = state,
                                viewModel = viewModel,
                                modifier = Modifier.padding(contentPadding),
                            )
                        }
                    }
                }
            }
            AnimatedVisibility(
                visible = startupVisible,
                enter = fadeIn(tween(120)),
                exit = fadeOut(tween(280)),
                modifier = Modifier.fillMaxSize(),
            ) {
                StartupAnimation(onFinished = { startupVisible = false })
            }
        }
    }
}

@Composable
private fun StartupAnimation(onFinished: () -> Unit) {
    var started by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (started) 1f else 0.72f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 360f),
        label = "startup-logo-scale",
    )
    val rotation by animateFloatAsState(
        targetValue = if (started) 0f else -14f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 360f),
        label = "startup-logo-rotation",
    )
    val wordmarkAlpha by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 420, delayMillis = 130),
        label = "startup-wordmark-alpha",
    )

    LaunchedEffect(Unit) {
        started = true
        delay(1_000)
        onFinished()
    }

    Box(
        modifier = Modifier.fillMaxSize().background(Sky),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.DirectionsRun,
                contentDescription = null,
                tint = StrideBlue,
                modifier = Modifier
                    .size(64.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        rotationZ = rotation
                    },
            )
            Column {
                Text(
                    text = "STRIDE",
                    color = Ink,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.6.sp,
                    modifier = Modifier.graphicsLayer { alpha = wordmarkAlpha },
                )
                Text(
                    text = "FIND YOUR PACE",
                    color = Muted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                    modifier = Modifier.graphicsLayer { alpha = wordmarkAlpha },
                )
            }
        }
    }
}

@Composable
private fun StrideBottomBar(
    selectedTab: AppTab,
    onSelect: (AppTab) -> Unit,
) {
    NavigationBar(containerColor = White, tonalElevation = 6.dp) {
        val destinations = listOf(
            Triple(AppTab.HOME, "Home", Icons.Default.Explore),
            Triple(AppTab.BOOKINGS, "Bookings", Icons.Default.BookmarkBorder),
            Triple(AppTab.TRACK, "Track", Icons.AutoMirrored.Filled.DirectionsRun),
            Triple(AppTab.PASSPORT, "Passport", Icons.Default.PersonOutline),
        )
        destinations.forEach { (tab, label, icon) ->
            NavigationBarItem(
                selected = selectedTab == tab,
                onClick = { onSelect(tab) },
                icon = { androidx.compose.material3.Icon(icon, contentDescription = label) },
                label = { Text(label) },
                alwaysShowLabel = true,
            )
        }
    }
}

@Composable
fun StrideTheme(mode: StrideThemeMode, content: @Composable () -> Unit) {
    val palette = if (mode == StrideThemeMode.NIGHT) NightStridePalette else DayStridePalette
    val colorScheme = if (palette.isDark) {
        androidx.compose.material3.darkColorScheme(
            primary = palette.primary,
            onPrimary = Color(0xFF071522),
            secondary = palette.mint,
            background = palette.background,
            onBackground = palette.ink,
            surface = palette.surface,
            onSurface = palette.ink,
            surfaceVariant = palette.pale,
            onSurfaceVariant = palette.muted,
            outline = palette.border,
            error = palette.error,
        )
    } else {
        androidx.compose.material3.lightColorScheme(
            primary = palette.primary,
            onPrimary = Color.White,
            secondary = palette.mint,
            background = palette.background,
            onBackground = palette.ink,
            surface = palette.surface,
            onSurface = palette.ink,
            surfaceVariant = palette.pale,
            onSurfaceVariant = palette.muted,
            outline = palette.border,
            error = palette.error,
        )
    }
    androidx.compose.runtime.CompositionLocalProvider(LocalStridePalette provides palette) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
