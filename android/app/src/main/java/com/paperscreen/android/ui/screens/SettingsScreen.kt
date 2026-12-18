package com.paperscreen.android.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.paperscreen.android.R
import com.paperscreen.android.ui.state.MainUiState
import com.paperscreen.shared.model.AppLanguage
import com.paperscreen.shared.model.DisplayTheme

@Composable
fun SettingsScreen(
    state: MainUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (DisplayTheme) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val languages = listOf(
        AppLanguage.EN to context.getString(R.string.language_en),
        AppLanguage.RU to context.getString(R.string.language_ru),
        AppLanguage.UK to context.getString(R.string.language_uk),
    )
    val themes = listOf(
        DisplayTheme.LIGHT to context.getString(R.string.theme_light),
        DisplayTheme.DARK to context.getString(R.string.theme_dark),
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = context.getString(R.string.settings_language_heading),
                style = MaterialTheme.typography.titleMedium,
            )
            Column(modifier = Modifier.padding(top = 4.dp)) {
                languages.forEach { (language, label) ->
                    ListItem(
                        modifier = Modifier.clickable { onSelectLanguage(language) },
                        leadingContent = {
                            RadioButton(
                                selected = state.language == language,
                                onClick = { onSelectLanguage(language) },
                            )
                        },
                        headlineContent = { Text(text = label) },
                    )
                    HorizontalDivider()
                }
            }
        }

        item {
            Text(
                text = context.getString(R.string.settings_theme_heading),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = context.getString(R.string.settings_theme_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp, bottom = 4.dp),
            )
            Column {
                themes.forEach { (theme, label) ->
                    ListItem(
                        modifier = Modifier.clickable { onSelectTheme(theme) },
                        leadingContent = {
                            RadioButton(
                                selected = state.theme == theme,
                                onClick = { onSelectTheme(theme) },
                            )
                        },
                        headlineContent = { Text(text = label) },
                    )
                    HorizontalDivider()
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = context.getString(R.string.settings_board_heading),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = context.getString(R.string.settings_board_note),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
