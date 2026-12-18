package com.paperscreen.android.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Preview
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.paperscreen.android.R
import com.paperscreen.android.ui.screens.CalendarsScreen
import com.paperscreen.android.ui.screens.PreviewScreen
import com.paperscreen.android.ui.screens.SettingsScreen
import com.paperscreen.android.ui.state.MainViewModel
import com.paperscreen.android.ui.theme.PaperScreenTheme

private enum class AppTab {
    PREVIEW,
    CALENDARS,
    SETTINGS,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaperScreenApp(
    viewModel: MainViewModel,
    onRequestPermission: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    val baseContext = LocalContext.current
    val localizedContext = remember(baseContext, state.language) {
        MainViewModel.localizedContext(baseContext, state.language)
    }

    var selectedTab by rememberSaveable { mutableStateOf(AppTab.PREVIEW) }

    CompositionLocalProvider(LocalContext provides localizedContext) {
        PaperScreenTheme(displayTheme = state.theme) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text(text = localizedContext.getString(R.string.app_name)) },
                    )
                },
                bottomBar = {
                    NavigationBar {
                        NavigationBarItem(
                            selected = selectedTab == AppTab.PREVIEW,
                            onClick = { selectedTab = AppTab.PREVIEW },
                            icon = { Icon(Icons.Outlined.Preview, contentDescription = null) },
                            label = { Text(text = localizedContext.getString(R.string.tab_preview)) },
                        )
                        NavigationBarItem(
                            selected = selectedTab == AppTab.CALENDARS,
                            onClick = { selectedTab = AppTab.CALENDARS },
                            icon = { Icon(Icons.Outlined.CalendarMonth, contentDescription = null) },
                            label = { Text(text = localizedContext.getString(R.string.tab_calendars)) },
                        )
                        NavigationBarItem(
                            selected = selectedTab == AppTab.SETTINGS,
                            onClick = { selectedTab = AppTab.SETTINGS },
                            icon = { Icon(Icons.Outlined.Settings, contentDescription = null) },
                            label = { Text(text = localizedContext.getString(R.string.tab_settings)) },
                        )
                    }
                },
            ) { innerPadding ->
                when (selectedTab) {
                    AppTab.PREVIEW -> PreviewScreen(
                        state = state,
                        onRequestPermission = onRequestPermission,
                        onRefresh = viewModel::refreshCalendars,
                        modifier = Modifier.padding(innerPadding),
                    )
                    AppTab.CALENDARS -> CalendarsScreen(
                        state = state,
                        onRequestPermission = onRequestPermission,
                        onToggleAccount = viewModel::setAccountEnabled,
                        onSaveAlias = viewModel::setAccountAlias,
                        modifier = Modifier.padding(innerPadding),
                    )
                    AppTab.SETTINGS -> SettingsScreen(
                        state = state,
                        onSelectLanguage = viewModel::setLanguage,
                        onSelectTheme = viewModel::setTheme,
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }
}
