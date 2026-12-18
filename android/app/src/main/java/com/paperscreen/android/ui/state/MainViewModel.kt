package com.paperscreen.android.ui.state

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.paperscreen.android.R
import com.paperscreen.android.data.AndroidCalendarReader
import com.paperscreen.android.data.PersistedSettings
import com.paperscreen.android.data.SecureSettingsStore
import com.paperscreen.shared.domain.AliasResolver
import com.paperscreen.shared.domain.CalendarFeedBuilder
import com.paperscreen.shared.model.AppLanguage
import com.paperscreen.shared.model.CalendarAccountInfo
import com.paperscreen.shared.model.CalendarFilterSettings
import com.paperscreen.shared.model.DisplayTheme
import com.paperscreen.shared.model.RawCalendarEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val settingsStore = SecureSettingsStore(application)
    private val calendarReader = AndroidCalendarReader(application)
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    private var persisted: PersistedSettings = settingsStore.load()
    private var cachedAccounts: List<CalendarAccountInfo> = emptyList()
    private var cachedEvents: List<RawCalendarEvent> = emptyList()

    private val _uiState = MutableStateFlow(
        MainUiState(
            language = AppLanguage.fromCode(persisted.languageCode),
            theme = DisplayTheme.fromWireValue(persisted.themeWireValue),
            currentTime = currentClockString(),
            enabledAccountIds = persisted.enabledAccountIds,
            accountAliases = persisted.accountAliases,
        ),
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        startMinuteClockLoop()
    }

    fun onPermissionChanged(granted: Boolean) {
        if (_uiState.value.hasCalendarPermission == granted && cachedAccounts.isNotEmpty()) {
            return
        }
        _uiState.value = _uiState.value.copy(hasCalendarPermission = granted)
        if (granted) {
            refreshCalendars()
        } else {
            cachedAccounts = emptyList()
            cachedEvents = emptyList()
            recomputeFeed()
        }
    }

    fun refreshCalendars() {
        if (!_uiState.value.hasCalendarPermission) return
        val language = AppLanguage.fromCode(persisted.languageCode)
        val allDayLabel = localizedContext(getApplication(), language).getString(R.string.all_day_label)

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val (accounts, events) = withContext(Dispatchers.IO) {
                val loadedAccounts = calendarReader.loadAccounts()
                val loadedEvents = calendarReader.loadUpcomingEvents(
                    language = language,
                    allDayLabel = allDayLabel,
                )
                loadedAccounts to loadedEvents
            }

            cachedAccounts = accounts
            cachedEvents = events

            val discoveredIds = accounts.map { it.accountId }.toSet()
            val mergedEnabled = if (persisted.enabledAccountIds.isEmpty() && persisted.disabledAccountIds.isEmpty()) {
                discoveredIds
            } else {
                (persisted.enabledAccountIds + (discoveredIds - persisted.disabledAccountIds))
            }
            if (mergedEnabled != persisted.enabledAccountIds) {
                persisted = persisted.copy(enabledAccountIds = mergedEnabled)
                withContext(Dispatchers.IO) { settingsStore.save(persisted) }
            }

            recomputeFeed(isLoading = false)
        }
    }

    fun setAccountEnabled(accountId: String, enabled: Boolean) {
        val nextEnabled = if (enabled) {
            persisted.enabledAccountIds + accountId
        } else {
            persisted.enabledAccountIds - accountId
        }
        val nextDisabled = if (enabled) {
            persisted.disabledAccountIds - accountId
        } else {
            persisted.disabledAccountIds + accountId
        }
        persisted = persisted.copy(
            enabledAccountIds = nextEnabled,
            disabledAccountIds = nextDisabled,
        )
        saveAndRecompute()
    }

    fun setAccountAlias(accountId: String, alias: String) {
        val trimmed = alias.trim()
        val nextAliases = persisted.accountAliases.toMutableMap().apply {
            if (trimmed.isEmpty()) remove(accountId) else put(accountId, trimmed)
        }
        persisted = persisted.copy(accountAliases = nextAliases)
        saveAndRecompute()
    }

    fun setLanguage(language: AppLanguage) {
        if (persisted.languageCode == language.code) return
        persisted = persisted.copy(languageCode = language.code)
        viewModelScope.launch(Dispatchers.IO) { settingsStore.save(persisted) }
        _uiState.value = _uiState.value.copy(language = language)
        if (_uiState.value.hasCalendarPermission) {
            refreshCalendars()
        } else {
            recomputeFeed()
        }
    }

    fun setTheme(theme: DisplayTheme) {
        if (persisted.themeWireValue == theme.wireValue) return
        persisted = persisted.copy(themeWireValue = theme.wireValue)
        saveAndRecompute()
    }

    private fun saveAndRecompute() {
        viewModelScope.launch(Dispatchers.IO) {
            settingsStore.save(persisted)
        }
        recomputeFeed()
    }

    private fun recomputeFeed(isLoading: Boolean = false) {
        val language = AppLanguage.fromCode(persisted.languageCode)
        val theme = DisplayTheme.fromWireValue(persisted.themeWireValue)
        val currentTime = currentClockString()
        val orderedIds = cachedAccounts.map { it.accountId }
        val filterSettings = CalendarFilterSettings(
            enabledAccountIds = persisted.enabledAccountIds,
            accountAliases = persisted.accountAliases,
        )

        val resolvedAliases = AliasResolver.resolveAliases(
            orderedAccountIds = orderedIds,
            customAliases = persisted.accountAliases,
        )
        val boardSections = CalendarFeedBuilder.buildSections(
            rawEvents = cachedEvents,
            orderedAccountIds = orderedIds,
            settings = filterSettings,
            limit = CalendarFeedBuilder.DEFAULT_BOARD_EVENT_LIMIT,
        )
        val allSections = CalendarFeedBuilder.buildSections(
            rawEvents = cachedEvents,
            orderedAccountIds = orderedIds,
            settings = filterSettings,
            limit = null,
        )
        val payloadJson = CalendarFeedBuilder.buildCardPayload(
            rawEvents = cachedEvents,
            orderedAccountIds = orderedIds,
            settings = filterSettings,
            theme = theme,
            currentTime = currentTime,
            maxEvents = CalendarFeedBuilder.DEFAULT_BOARD_EVENT_LIMIT,
        ).encodeToJson(prettyPrint = true)

        _uiState.value = _uiState.value.copy(
            language = language,
            theme = theme,
            currentTime = currentTime,
            accounts = cachedAccounts,
            enabledAccountIds = persisted.enabledAccountIds,
            accountAliases = persisted.accountAliases,
            resolvedAliases = resolvedAliases,
            boardSections = boardSections,
            allSections = allSections,
            boardPayloadJson = payloadJson,
            isLoading = isLoading,
        )
    }

    private fun startMinuteClockLoop() {
        viewModelScope.launch {
            while (true) {
                val now = LocalTime.now()
                val formatted = timeFormatter.format(now)
                if (_uiState.value.currentTime != formatted) {
                    recomputeFeed(isLoading = _uiState.value.isLoading)
                }
                val millisUntilNextMinute = ((60 - now.second) * 1000L) - (now.nano / 1_000_000L)
                delay(millisUntilNextMinute.coerceAtLeast(1000L))
            }
        }
    }

    private fun currentClockString(): String = timeFormatter.format(LocalTime.now())

    companion object {
        fun localizedContext(base: Context, language: AppLanguage): Context {
            val locale = Locale.forLanguageTag(language.code)
            val config = Configuration(base.resources.configuration)
            config.setLocale(locale)
            return base.createConfigurationContext(config)
        }
    }
}
