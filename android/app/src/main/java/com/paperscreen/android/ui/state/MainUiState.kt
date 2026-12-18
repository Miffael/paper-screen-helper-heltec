package com.paperscreen.android.ui.state

import com.paperscreen.shared.model.AppLanguage
import com.paperscreen.shared.model.CalendarAccountInfo
import com.paperscreen.shared.model.CalendarDaySection
import com.paperscreen.shared.model.DisplayTheme

data class MainUiState(
    val hasCalendarPermission: Boolean = false,
    val language: AppLanguage = AppLanguage.EN,
    val theme: DisplayTheme = DisplayTheme.LIGHT,
    val currentTime: String = "--:--",
    val accounts: List<CalendarAccountInfo> = emptyList(),
    val enabledAccountIds: Set<String> = emptySet(),
    val accountAliases: Map<String, String> = emptyMap(),
    val resolvedAliases: Map<String, String> = emptyMap(),
    val boardSections: List<CalendarDaySection> = emptyList(),
    val allSections: List<CalendarDaySection> = emptyList(),
    val boardPayloadJson: String = "",
    val isLoading: Boolean = false,
)
