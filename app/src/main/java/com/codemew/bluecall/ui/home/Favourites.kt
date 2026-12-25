package com.codemew.bluecall.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.codemew.bluecall.call.Contacts
import com.codemew.bluecall.call.FavouriteContact
import com.codemew.bluecall.call.NearbyPeer
import com.codemew.bluecall.call.Transport
import com.codemew.bluecall.ui.Avatar
import com.codemew.bluecall.ui.glass.GlassSurface
import com.codemew.bluecall.ui.theme.CallGreen

/**
 * Starred phones as a row of avatars. Nearby ones are bright and call with the
 * suggested connection on a tap; the others are dimmed and say "Not nearby".
 */
@Composable
internal fun FavouritesStrip(favourites: List<FavouriteContact>, onCall: (NearbyPeer, Transport) -> Unit, modifier: Modifier = Modifier) {
    val haptics = LocalHapticFeedback.current
    LazyRow(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(horizontal = 2.dp)) {
        items(favourites, key = { it.phoneId }) { f ->
            val peer = f.nearby
            val transport = peer?.let(Contacts::suggestedTransport)
            Column(
                Modifier
                    .width(76.dp)
                    .graphicsLayer { alpha = if (peer != null) 1f else 0.55f }
                    .semantics {
                        contentDescription = if (transport != null) {
                            "Call ${f.name} over ${transportName(transport)}"
                        } else {
                            "${f.name}, not nearby"
                        }
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        enabled = peer != null && transport != null,
                        role = Role.Button,
                    ) {
                        if (peer != null && transport != null) {
                            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                            onCall(peer, transport)
                        }
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box {
                    Avatar(f.name, 58.dp)
                    if (transport != null) {
                        GlassSurface(Modifier.size(24.dp).align(Alignment.BottomEnd).offset(x = 2.dp, y = 2.dp), shape = CircleShape, tint = CallGreen) {
                            Icon(transportIcon(transport), contentDescription = null, modifier = Modifier.size(14.dp).align(Alignment.Center))
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    f.name,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Text(
                    if (peer != null) "Nearby" else "Not nearby",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (peer != null) CallGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
