package com.paperscreen.android.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.paperscreen.android.R
import com.paperscreen.android.ui.state.MainUiState
import com.paperscreen.shared.model.CalendarAccountInfo

@Composable
fun CalendarsScreen(
    state: MainUiState,
    onRequestPermission: () -> Unit,
    onToggleAccount: (String, Boolean) -> Unit,
    onSaveAlias: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var editingAccount by remember { mutableStateOf<CalendarAccountInfo?>(null) }
    var draftAlias by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text(
                text = context.getString(R.string.calendars_heading),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = context.getString(R.string.calendars_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
            )
        }

        if (!state.hasCalendarPermission) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = context.getString(R.string.permission_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = context.getString(R.string.permission_body),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Button(onClick = onRequestPermission) {
                            Text(text = context.getString(R.string.permission_grant))
                        }
                    }
                }
            }
            return@LazyColumn
        }

        if (state.accounts.isEmpty()) {
            item {
                Text(
                    text = context.getString(R.string.calendars_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(state.accounts, key = { it.accountId }) { account ->
                val isEnabled = account.accountId in state.enabledAccountIds
                val effectiveAlias = state.resolvedAliases[account.accountId] ?: "profile 1"
                val countText = context.getString(R.string.calendars_count_fmt, account.calendarCount)
                val aliasText = context.getString(R.string.effective_alias_fmt, effectiveAlias)

                ListItem(
                    leadingContent = {
                        Checkbox(
                            checked = isEnabled,
                            onCheckedChange = { checked ->
                                onToggleAccount(account.accountId, checked)
                            },
                        )
                    },
                    headlineContent = { Text(text = account.accountName) },
                    supportingContent = { Text(text = "$countText · $aliasText") },
                    trailingContent = {
                        IconButton(
                            onClick = {
                                editingAccount = account
                                draftAlias = state.accountAliases[account.accountId].orEmpty()
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = context.getString(R.string.edit_alias_desc),
                            )
                        }
                    },
                )
                HorizontalDivider()
            }
        }
    }

    editingAccount?.let { account ->
        AlertDialog(
            onDismissRequest = { editingAccount = null },
            title = { Text(text = context.getString(R.string.alias_dialog_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = account.accountName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = draftAlias,
                        onValueChange = { draftAlias = it },
                        singleLine = true,
                        label = { Text(text = context.getString(R.string.alias_dialog_hint)) },
                        supportingText = { Text(text = context.getString(R.string.alias_dialog_helper)) },
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveAlias(account.accountId, draftAlias)
                        editingAccount = null
                    },
                ) {
                    Text(text = context.getString(R.string.save_action))
                }
            },
            dismissButton = {
                TextButton(onClick = { editingAccount = null }) {
                    Text(text = context.getString(R.string.cancel_action))
                }
            },
        )
    }
}
