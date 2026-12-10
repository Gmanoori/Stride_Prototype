package com.runclubv1.stride

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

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

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    StrideTheme {
        Surface(color = Sky) {
            if (state.passport == null || state.editingPassport) {
                OnboardingScreen(state = state, viewModel = viewModel)
            } else {
                Scaffold(
                    containerColor = Sky,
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
fun StrideTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = androidx.compose.material3.lightColorScheme(
            primary = StrideBlue,
            onPrimary = White,
            secondary = StrideMint,
            background = Sky,
            onBackground = Ink,
            surface = White,
            onSurface = Ink,
            error = ErrorRed,
        ),
        content = content,
    )
}
