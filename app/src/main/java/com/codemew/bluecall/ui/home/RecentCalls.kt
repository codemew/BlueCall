package com.codemew.bluecall.ui.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.CallMissed
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.codemew.bluecall.call.Contacts
import com.codemew.bluecall.call.NearbyPeer
import com.codemew.bluecall.call.RecentCall
import com.codemew.bluecall.call.Transport
import com.codemew.bluecall.data.CallDirection
import com.codemew.bluecall.data.CallLogEntry
import com.codemew.bluecall.data.CallOutcome
import com.codemew.bluecall.ui.Avatar
import com.codemew.bluecall.ui.formatAgo
import com.codemew.bluecall.ui.formatDuration
import com.codemew.bluecall.ui.glass.GlassIconButton
import com.codemew.bluecall.ui.glass.GlassSurface
import com.codemew.bluecall.ui.theme.CallGreen
import com.codemew.bluecall.ui.theme.HangUpRed

/** What a recent call's second line says. */
internal fun describe(entry: CallLogEntry, nowMs: Long): String {
    val what = when (entry.outcome) {
        CallOutcome.COMPLETED -> formatDuration(entry.durationMs)
        CallOutcome.MISSED -> "Missed"
        CallOutcome.DECLINED -> "Declined"
        CallOutcome.NOT_ANSWERED -> "No answer"
        CallOutcome.BUSY -> "Busy"
        CallOutcome.FAILED -> "Couldn't connect"
        CallOutcome.CANCELLED -> "Cancelled"
    }
    return "${formatAgo(nowMs, entry.startedAtMs)} · $what · ${transportName(entry.transport)}"
}

/**
 * One recent call. Tap calls back when that phone is nearby; long-press offers
 * Favourite and Remove. Missed calls are red.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun RecentCallRow(
    recent: RecentCall,
    nowMs: Long,
    onCall: (NearbyPeer, Transport) -> Unit,
    onToggleFavourite: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val entry = recent.entry
    val peer = recent.nearby
    val transport = peer?.let(Contacts::suggestedTransport)
    val missed = entry.outcome == CallOutcome.MISSED
    var menu by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    Box(modifier) {
        GlassSurface(
            Modifier
                .fillMaxWidth()
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Button,
                    onClickLabel = if (transport != null) "Call back" else null,
                    onLongClickLabel = "More options",
                    onLongClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        menu = true
                    },
                    onClick = {
                        if (peer != null && transport != null) {
                            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                            onCall(peer, transport)
                        }
                    },
                ),
        ) {
            Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Avatar(entry.name, 40.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            when {
                                missed -> Icons.AutoMirrored.Filled.CallMissed
                                entry.direction == CallDirection.OUTGOING -> Icons.AutoMirrored.Filled.CallMade
                                else -> Icons.AutoMirrored.Filled.CallReceived
                            },
                            contentDescription = when {
                                missed -> "Missed call"
                                entry.direction == CallDirection.OUTGOING -> "Outgoing call"
                                else -> "Incoming call"
                            },
                            tint = if (missed) HangUpRed else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            entry.name.ifBlank { "Unknown phone" },
                            style = MaterialTheme.typography.titleSmall,
                            color = if (missed) HangUpRed else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (recent.favourite) {
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Filled.Star, contentDescription = "Favourite", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                        }
                    }
                    Text(
                        describe(entry, nowMs),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (peer != null && transport != null) {
                    GlassIconButton(
                        onClick = { onCall(peer, transport) },
                        icon = transportIcon(transport),
                        contentDescription = "Call ${entry.name} back over ${transportName(transport)}",
                        size = 42.dp,
                        tint = CallGreen,
                        haptic = HapticFeedbackType.Confirm,
                    )
                } else {
                    Text("Not nearby", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            DropdownMenuItem(
                text = { Text(if (recent.favourite) "Remove from favourites" else "Add to favourites") },
                onClick = {
                    menu = false
                    onToggleFavourite()
                },
            )
            DropdownMenuItem(
                text = { Text("Remove from recent calls") },
                onClick = {
                    menu = false
                    onRemove()
                },
            )
        }
    }
}
