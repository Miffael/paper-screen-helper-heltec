package com.paperscreen.android.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.paperscreen.android.R
import com.paperscreen.android.ui.state.MainUiState
import com.paperscreen.shared.model.CalendarDaySection
import com.paperscreen.shared.model.DisplayTheme

@Composable
fun PreviewScreen(
    state: MainUiState,
    onRequestPermission: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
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

        if (state.isLoading) {
            item {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = context.getString(R.string.board_preview_heading),
                    style = MaterialTheme.typography.titleMedium,
                )
                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = context.getString(R.string.refresh_action),
                    )
                }
            }
        }

        item {
            BoardPreviewCard(
                currentTime = state.currentTime,
                theme = state.theme,
                sections = state.boardSections,
                emptyMessage = context.getString(R.string.board_preview_empty),
            )
        }

        item {
            Text(
                text = context.getString(R.string.all_events_heading),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        if (state.allSections.isEmpty()) {
            item {
                Text(
                    text = context.getString(R.string.board_preview_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            state.allSections.forEach { section ->
                item(key = "header_${section.dayKey}") {
                    Text(
                        text = section.dayLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                items(
                    items = section.events,
                    key = { "${it.dayKey}_${it.timeRange}_${it.title}_${it.alias}" },
                ) { event ->
                    ListItem(
                        leadingContent = {
                            Icon(imageVector = Icons.Outlined.Event, contentDescription = null)
                        },
                        headlineContent = { Text(text = event.title) },
                        supportingContent = { Text(text = event.timeRange) },
                        trailingContent = {
                            Text(
                                text = event.alias,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                    )
                    HorizontalDivider()
                }
            }
        }

        item {
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = context.getString(R.string.payload_json_heading),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(
                        text = state.boardPayloadJson,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    )
                }
            }
        }
    }
}

@Composable
private fun BoardPreviewCard(
    currentTime: String,
    theme: DisplayTheme,
    sections: List<CalendarDaySection>,
    emptyMessage: String,
) {
    val backgroundColor = if (theme == DisplayTheme.DARK) Color(0xFF141414) else Color(0xFFF7F7F5)
    val inkColor = if (theme == DisplayTheme.DARK) Color(0xFFF5F5F5) else Color(0xFF141414)

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.outlinedCardColors(
            containerColor = backgroundColor,
            contentColor = inkColor,
        ),
        border = BorderStroke(1.dp, inkColor.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = currentTime,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Bluetooth,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Icon(
                        imageVector = Icons.Outlined.Wifi,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            if (sections.isEmpty()) {
                DoubleRuleHeader(label = "", inkColor = inkColor)
                Text(
                    text = emptyMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = inkColor.copy(alpha = 0.8f),
                )
            } else {
                sections.forEachIndexed { index, section ->
                    DoubleRuleHeader(label = section.dayLabel, inkColor = inkColor)
                    section.events.forEach { event ->
                        Text(
                            text = "${event.timeRange} ${event.title}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                thickness = 1.dp,
                                color = inkColor,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = event.alias,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                    if (index == sections.lastIndex) {
                        DoubleRuleHeader(label = null, inkColor = inkColor)
                    }
                }
            }
        }
    }
}

@Composable
private fun DoubleRuleHeader(
    label: String?,
    inkColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DoubleLineSegment(modifier = Modifier.weight(1f), inkColor = inkColor)
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.padding(horizontal = 6.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            DoubleLineSegment(modifier = Modifier.weight(1f), inkColor = inkColor)
        }
    }
}

@Composable
private fun DoubleLineSegment(
    modifier: Modifier,
    inkColor: Color,
) {
    Column(modifier = modifier) {
        HorizontalDivider(thickness = 1.dp, color = inkColor)
        Spacer(modifier = Modifier.height(2.dp))
        HorizontalDivider(thickness = 1.dp, color = inkColor)
    }
}
