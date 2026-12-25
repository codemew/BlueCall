package com.codemew.bluecall.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.codemew.bluecall.call.Contacts
import com.codemew.bluecall.call.NearbyPeer
import com.codemew.bluecall.call.Transport
import com.codemew.bluecall.ui.Avatar
import com.codemew.bluecall.ui.SignalBars
import com.codemew.bluecall.ui.glass.GlassButton
import com.codemew.bluecall.ui.glass.GlassIconButton
import com.codemew.bluecall.ui.glass.GlassSurface
import com.codemew.bluecall.ui.theme.CallGreen

internal fun transportName(transport: Transport) = if (transport == Transport.WIFI) "Wi-Fi" else "Bluetooth"

internal fun transportIcon(transport: Transport) = if (transport == Transport.WIFI) Icons.Filled.Wifi else Icons.Filled.Bluetooth

/**
 * A nearby phone: name, how it can be reached, a star, and its call buttons.
 * The suggested connection is the big labelled button; the other is a small round one.
 */
@Composable
internal fun PhoneCard(
    peer: NearbyPeer,
    favourite: Boolean,
    onCall: (NearbyPeer, Transport) -> Unit,
    onToggleFavourite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val suggested = Contacts.suggestedTransport(peer)
    val others = peer.transports.filter { it != suggested }
    val haptics = LocalHapticFeedback.current
    GlassSurface(modifier.fillMaxWidth()) {
        Column(Modifier.padding(start = 16.dp, end = 10.dp, top = 12.dp, bottom = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(peer.name, 48.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(peer.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        peer.bluetoothBars?.let { bars ->
                            Icon(
                                Icons.Filled.Bluetooth,
                                contentDescription = "Bluetooth signal",
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(2.dp))
                            SignalBars(bars)
                            Spacer(Modifier.width(10.dp))
                        }
                        if (peer.wifi) {
                            Icon(Icons.Filled.Wifi, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(4.dp))
                            Text("Wi-Fi", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                val starColor by animateColorAsState(
                    if (favourite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    label = "star",
                )
                IconButton(onClick = {
                    haptics.performHapticFeedback(if (favourite) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn)
                    onToggleFavourite()
                }) {
                    Icon(
                        if (favourite) Icons.Filled.Star else Icons.Filled.StarBorder,
                        contentDescription = if (favourite) "Remove ${peer.name} from favourites" else "Add ${peer.name} to favourites",
                        tint = starColor,
                    )
                }
            }
            if (suggested != null) {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    GlassButton(
                        onClick = { onCall(peer, suggested) },
                        modifier = Modifier.weight(1f),
                        tint = CallGreen,
                        haptic = HapticFeedbackType.Confirm,
                    ) {
                        Icon(transportIcon(suggested), contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Call over ${transportName(suggested)}", style = MaterialTheme.typography.labelLarge)
                    }
                    others.forEach { other ->
                        GlassIconButton(
                            onClick = { onCall(peer, other) },
                            icon = transportIcon(other),
                            contentDescription = "Call ${peer.name} over ${transportName(other)}",
                            size = 48.dp,
                            haptic = HapticFeedbackType.Confirm,
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                }
            }
        }
    }
}
