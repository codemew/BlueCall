package com.codemew.bluecall.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PhoneLocked
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.codemew.bluecall.call.CallEnd
import com.codemew.bluecall.call.EndReason
import com.codemew.bluecall.call.FavouriteContact
import com.codemew.bluecall.call.NearbyPeer
import com.codemew.bluecall.call.RecentCall
import com.codemew.bluecall.call.Transport
import com.codemew.bluecall.data.CallLogEntry
import com.codemew.bluecall.service.PresenceState
import com.codemew.bluecall.service.RadioStatus
import com.codemew.bluecall.ui.adaptive.LocalFold
import com.codemew.bluecall.ui.adaptive.PaneLayouts
import com.codemew.bluecall.ui.adaptive.Split
import com.codemew.bluecall.ui.adaptive.TwoPanes
import com.codemew.bluecall.ui.glass.GlassButton
import com.codemew.bluecall.ui.glass.GlassCard
import com.codemew.bluecall.ui.glass.GlassIconButton
import com.codemew.bluecall.ui.glass.GlassSurface
import com.codemew.bluecall.ui.home.FavouritesStrip
import com.codemew.bluecall.ui.home.PhoneCard
import com.codemew.bluecall.ui.home.RecentCallRow
import com.codemew.bluecall.ui.theme.CallGreen
import com.codemew.bluecall.ui.theme.HangUpRed

data class HomeUi(
    val presence: PresenceState,
    val peers: List<NearbyPeer>,
    val lastEnd: CallEnd?,
    val bluetoothOn: Boolean,
    /** Android 12: Wi-Fi calls need location access, so the Wi-Fi notice explains that. */
    val wifiNeedsLocationPermission: Boolean,
    val notificationsAllowed: Boolean,
    val fullScreenAllowed: Boolean,
    val batteryUnrestricted: Boolean,
    val batteryCardDismissed: Boolean,
    val isSamsung: Boolean,
    val favourites: List<FavouriteContact> = emptyList(),
    val favouriteIds: Set<Int> = emptySet(),
    val recents: List<RecentCall> = emptyList(),
    val saveCallHistory: Boolean = true,
    /** Changes when Home should bring Recent calls into view (opened from a missed call). */
    val showRecentsRequest: Int = 0,
)

class HomeActions(
    val onCall: (NearbyPeer, Transport) -> Unit,
    val onOpenSettings: () -> Unit,
    val onExit: () -> Unit,
    val onEnableBluetooth: () -> Unit,
    val onEnableWifi: () -> Unit,
    val onAllowWifi: () -> Unit,
    val onLocationSettings: () -> Unit,
    val onAllowNotifications: () -> Unit,
    val onAllowFullScreen: () -> Unit,
    val onAllowBattery: () -> Unit,
    val onDismissBattery: () -> Unit,
    val onSamsungBattery: () -> Unit,
    val onToggleFavourite: (phoneId: Int, name: String) -> Unit = { _, _ -> },
    val onRemoveRecent: (CallLogEntry) -> Unit = {},
)

private val listSpring = spring<Float>(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)

/** A notice for the "Needs attention" group: a key for the list, and how to draw it. */
private class Notice(val key: String, val content: @Composable (Modifier) -> Unit)

/**
 * Home: a calm status header, anything that needs attention folded into one
 * row, favourites, nearby phones with the suggested connection, and recent calls.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(ui: HomeUi, actions: HomeActions) {
    val now = rememberTickingNow()
    // A "call ended" banner shows for a few seconds after each call.
    val recentEnd = ui.lastEnd?.takeIf { now - it.atMs < 8_000 }
    val notices = notices(ui, actions)
    var attentionOpen by rememberSaveable { mutableStateOf(false) }
    val attention = Attention(attentionOpen) { attentionOpen = !attentionOpen }
    val window = LocalWindowInfo.current.containerSize
    val layout = with(LocalDensity.current) {
        PaneLayouts.home(window.width.toDp().value, window.height.toDp().value, LocalFold.current)
    }
    val single = layout.split == Split.NONE
    val mainList = rememberLazyListState()
    LaunchedEffect(ui.showRecentsRequest) {
        if (ui.showRecentsRequest > 0) mainList.scrollToEnd()
    }
    Scaffold(
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        topBar = {
            TopAppBar(
                title = { Text("BlueCall", fontWeight = FontWeight.SemiBold) },
                actions = {
                    GlassIconButton(
                        onClick = actions.onOpenSettings,
                        icon = Icons.Filled.Settings,
                        contentDescription = "Settings",
                        modifier = Modifier.padding(end = 12.dp),
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                ),
            )
        },
        bottomBar = { if (single) ExitBar(actions.onExit, overList = true) },
    ) { padding ->
        val top = padding.calculateTopPadding() + 4.dp
        val horizontalInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
        when (layout.split) {
            Split.NONE -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    Modifier
                        .fillMaxHeight()
                        .windowInsetsPadding(horizontalInsets)
                        .widthIn(max = layout.maxContentWidth.dp)
                        .fillMaxWidth(),
                    state = mainList,
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = top,
                        bottom = padding.calculateBottomPadding() + 16.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    statusItems(ui, actions, recentEnd, notices, attention)
                    favouriteItems(ui, actions)
                    nearbyItems(ui, actions)
                    recentItems(ui, actions, now)
                }
            }

            // Side by side (wide main screen, or half open like a book): you, your
            // favourites and recent calls on one side with Exit under them, nearby
            // phones on the other.
            Split.SIDE_BY_SIDE -> TwoPanes(
                layout,
                first = { insets ->
                    Column(Modifier.fillMaxSize().windowInsetsPadding(insets.only(WindowInsetsSides.Start))) {
                        LazyColumn(
                            Modifier.weight(1f).fillMaxWidth(),
                            state = mainList,
                            contentPadding = PaddingValues(start = 16.dp, end = 8.dp, top = top, bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            statusItems(ui, actions, recentEnd, notices, attention)
                            favouriteItems(ui, actions)
                            recentItems(ui, actions, now)
                        }
                        ExitBar(actions.onExit)
                    }
                },
                second = { insets ->
                    LazyColumn(
                        Modifier.fillMaxSize().windowInsetsPadding(insets.only(WindowInsetsSides.End)),
                        contentPadding = PaddingValues(
                            start = 8.dp,
                            end = 16.dp,
                            top = top,
                            bottom = padding.calculateBottomPadding() + 16.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) { nearbyItems(ui, actions) }
                },
            )

            // Flex Mode, half open on a table: status above the fold; phones and
            // their call buttons below it, within easy reach.
            Split.TOP_BOTTOM -> TwoPanes(
                layout,
                first = { insets ->
                    LazyColumn(
                        Modifier.fillMaxSize().windowInsetsPadding(insets.only(WindowInsetsSides.Horizontal)),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = top, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        statusItems(ui, actions, recentEnd, notices, attention)
                        favouriteItems(ui, actions)
                    }
                },
                second = { insets ->
                    Column(Modifier.fillMaxSize().windowInsetsPadding(insets.only(WindowInsetsSides.Horizontal))) {
                        LazyColumn(
                            Modifier.weight(1f).fillMaxWidth(),
                            state = mainList,
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            nearbyItems(ui, actions)
                            recentItems(ui, actions, now)
                        }
                        ExitBar(actions.onExit)
                    }
                },
            )
        }
    }
}

private suspend fun LazyListState.scrollToEnd() {
    val last = layoutInfo.totalItemsCount - 1
    if (last >= 0) animateScrollToItem(last)
}

/** The "Needs attention" group: whether it's open, and how to open or close it. */
private class Attention(val open: Boolean, val toggle: () -> Unit)

private fun LazyListScope.statusItems(
    ui: HomeUi,
    actions: HomeActions,
    recentEnd: CallEnd?,
    notices: List<Notice>,
    attention: Attention,
) {
    item(key = "status") { StatusCard(ui, actions, Modifier.animateItem()) }
    recentEnd?.let { end ->
        item(key = "ended") { LastCallBanner(end, Modifier.animateItem()) }
    }
    when (notices.size) {
        0 -> Unit
        1 -> item(key = notices.single().key) { notices.single().content(Modifier.animateItem()) }
        else -> {
            item(key = "attention") { AttentionHeader(notices.size, attention, Modifier.animateItem()) }
            if (attention.open) {
                notices.forEach { notice -> item(key = notice.key) { notice.content(Modifier.animateItem()) } }
            }
        }
    }
}

@Composable
private fun AttentionHeader(count: Int, attention: Attention, modifier: Modifier = Modifier) {
    val open = attention.open
    val rotation by animateFloatAsState(if (open) 180f else 0f, spring(dampingRatio = 0.7f), label = "chevron")
    GlassSurface(
        modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClickLabel = if (open) "Hide" else "Show",
                onClick = attention.toggle,
            ),
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("$count things need your attention", style = MaterialTheme.typography.titleSmall)
                Text(
                    "So calls always reach you",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                modifier = Modifier.graphicsLayer { rotationZ = rotation },
            )
        }
    }
}

private fun LazyListScope.favouriteItems(ui: HomeUi, actions: HomeActions) {
    if (ui.favourites.isEmpty()) return
    item(key = "favourites-header") { SectionTitle("Favourites", Modifier.animateItem().padding(top = 8.dp)) }
    item(key = "favourites") { FavouritesStrip(ui.favourites, actions.onCall, Modifier.animateItem()) }
}

private fun LazyListScope.nearbyItems(ui: HomeUi, actions: HomeActions) {
    if (!ui.presence.online) return
    item(key = "header") {
        SectionTitle(
            if (ui.peers.isEmpty()) "Nearby phones" else "Nearby phones · ${ui.peers.size}",
            Modifier.animateItem().padding(top = 8.dp),
        )
    }
    if (ui.peers.isEmpty()) {
        item(key = "searching") { SearchingRow(ui.presence, Modifier.animateItem()) }
    } else {
        items(ui.peers, key = { it.sessionId }) { peer ->
            PhoneCard(
                peer,
                favourite = peer.sessionId in ui.favouriteIds,
                onCall = actions.onCall,
                onToggleFavourite = { actions.onToggleFavourite(peer.sessionId, peer.name) },
                modifier = Modifier.animateItem(fadeInSpec = listSpring, fadeOutSpec = listSpring),
            )
        }
    }
}

private fun LazyListScope.recentItems(ui: HomeUi, actions: HomeActions, now: Long) {
    if (!ui.saveCallHistory) return
    item(key = "recents-header") { SectionTitle("Recent calls", Modifier.animateItem().padding(top = 8.dp)) }
    if (ui.recents.isEmpty()) {
        item(key = "recents-empty") { EmptyRecents(Modifier.animateItem()) }
    } else {
        items(ui.recents, key = { "recent-${it.entry.phoneId}-${it.entry.startedAtMs}" }) { recent ->
            RecentCallRow(
                recent,
                now,
                onCall = actions.onCall,
                onToggleFavourite = { actions.onToggleFavourite(recent.entry.phoneId, recent.entry.name) },
                onRemove = { actions.onRemoveRecent(recent.entry) },
                modifier = Modifier.animateItem(fadeInSpec = listSpring, fadeOutSpec = listSpring),
            )
        }
    }
}

@Composable
private fun EmptyRecents(modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        GlassSurface(Modifier.size(44.dp), shape = CircleShape) {
            Icon(
                Icons.Filled.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.Center),
            )
        }
        Spacer(Modifier.width(14.dp))
        Text(
            "Your calls will show up here, with one-tap call back.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private enum class StatusKind { BLUETOOTH_OFF, ONLINE, STARTING, OFFLINE }

@Composable
private fun StatusCard(ui: HomeUi, actions: HomeActions, modifier: Modifier = Modifier) {
    val kind = when {
        ui.presence.online -> StatusKind.ONLINE
        !ui.bluetoothOn -> StatusKind.BLUETOOTH_OFF
        ui.presence.error == null -> StatusKind.STARTING
        else -> StatusKind.OFFLINE
    }
    GlassCard(modifier) {
        AnimatedContent(
            targetState = kind,
            transitionSpec = {
                (fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) + scaleIn(initialScale = 0.96f))
                    .togetherWith(fadeOut(spring(stiffness = Spring.StiffnessMedium)))
            },
            label = "status",
        ) { state ->
            Column {
                when (state) {
                    StatusKind.BLUETOOTH_OFF -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.BluetoothDisabled, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(12.dp))
                            Text("Bluetooth is off", style = MaterialTheme.typography.titleLarge)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "BlueCall talks to nearby phones over Bluetooth, or direct Wi-Fi where both phones have it. " +
                                "No internet or pairing needed.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(14.dp))
                        GlassButton(onClick = actions.onEnableBluetooth, tint = MaterialTheme.colorScheme.primary) {
                            Icon(Icons.Filled.Bluetooth, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Turn on Bluetooth")
                        }
                    }

                    StatusKind.ONLINE -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(26.dp), contentAlignment = Alignment.Center) {
                                PulseRings(CallGreen, Modifier.matchParentSize(), rings = 2, periodMs = 2800)
                                StatusDot(CallGreen)
                            }
                            Spacer(Modifier.width(10.dp))
                            Text("You're online", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Nearby phones see you as “${ui.presence.name}”",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            RadioChip(Icons.Filled.Bluetooth, Icons.Filled.BluetoothDisabled, "Bluetooth", ui.presence.bluetooth)
                            if (ui.presence.wifi != RadioStatus.UNSUPPORTED) {
                                RadioChip(Icons.Filled.Wifi, Icons.Filled.WifiOff, "Wi-Fi", ui.presence.wifi)
                            }
                        }
                        ui.presence.error?.let {
                            Spacer(Modifier.height(6.dp))
                            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                    }

                    StatusKind.STARTING -> Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(12.dp))
                        Text("Getting ready…", style = MaterialTheme.typography.titleMedium)
                    }

                    StatusKind.OFFLINE -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StatusDot(MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(10.dp))
                            Text("Offline", style = MaterialTheme.typography.titleLarge)
                        }
                        ui.presence.error?.let {
                            Spacer(Modifier.height(6.dp))
                            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

/** Everything that stops calls reaching this phone, in order of importance. */
@Composable
private fun notices(ui: HomeUi, actions: HomeActions): List<Notice> {
    val reachable = ui.bluetoothOn || ui.presence.online
    val wifi = wifiNotice(ui, actions)
    return buildList {
        if (reachable && !ui.notificationsAllowed) {
            add(
                Notice("notifications") { m ->
                    NoticeCard(
                        icon = Icons.Filled.NotificationsOff,
                        title = "Notifications are off",
                        body = "Without them you won't hear incoming calls while the phone is locked.",
                        action = "Allow" to actions.onAllowNotifications,
                        modifier = m,
                    )
                },
            )
        }
        if (reachable && !ui.fullScreenAllowed) {
            add(
                Notice("fullscreen") { m ->
                    NoticeCard(
                        icon = Icons.Filled.PhoneLocked,
                        title = "Show calls on the lock screen",
                        body = "Allow full-screen notifications so incoming calls fill the screen when the phone is locked.",
                        action = "Allow" to actions.onAllowFullScreen,
                        modifier = m,
                    )
                },
            )
        }
        if (ui.presence.online && !ui.bluetoothOn) {
            add(
                Notice("bluetooth-off") { m ->
                    NoticeCard(
                        icon = Icons.Filled.BluetoothDisabled,
                        title = "Bluetooth is off",
                        body = "You can still call phones over Wi-Fi. Turn Bluetooth on to reach phones without Wi-Fi Aware too.",
                        action = "Turn on" to actions.onEnableBluetooth,
                        modifier = m,
                    )
                },
            )
        }
        if (reachable && !ui.batteryUnrestricted && !ui.batteryCardDismissed) {
            add(Notice("battery") { m -> BatteryCard(ui.isSamsung, actions, m) })
        }
        if (ui.presence.online && wifi != null) add(Notice("wifi", wifi))
    }
}

@Composable
private fun NoticeCard(
    icon: ImageVector,
    title: String,
    body: String,
    action: Pair<String, () -> Unit>,
    modifier: Modifier = Modifier,
    onDismiss: (() -> Unit)? = null,
) {
    GlassCard(modifier) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(4.dp))
                Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    GlassButton(onClick = action.second, tint = MaterialTheme.colorScheme.primary) { Text(action.first) }
                    if (onDismiss != null) TextButton(onClick = onDismiss) { Text("Not now") }
                }
            }
        }
    }
}

@Composable
private fun BatteryCard(isSamsung: Boolean, actions: HomeActions, modifier: Modifier = Modifier) {
    GlassCard(modifier) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(Icons.Filled.BatteryAlert, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Stay reachable while locked", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(4.dp))
                Text(
                    if (isSamsung) {
                        "Samsung can pause apps in the background. Set BlueCall to “Unrestricted”, and add it to " +
                            "Never sleeping apps. This only matters while BlueCall is open; after Exit it uses no battery."
                    } else {
                        "Set BlueCall's battery use to “Unrestricted” so calls still ring while the phone is locked. " +
                            "This only matters while BlueCall is open; after Exit it uses no battery."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    GlassButton(onClick = actions.onAllowBattery, tint = MaterialTheme.colorScheme.primary) { Text("Allow") }
                    if (isSamsung) {
                        TextButton(onClick = actions.onSamsungBattery) { Text("Never sleeping apps") }
                    }
                    TextButton(onClick = actions.onDismissBattery) { Text("Not now") }
                }
            }
        }
    }
}

@Composable
private fun LastCallBanner(end: CallEnd, modifier: Modifier = Modifier) {
    val text = when (end.reason) {
        EndReason.HUNG_UP, EndReason.REMOTE_HUNG_UP -> "Call with ${end.peer.name} ended"
        EndReason.DECLINED -> "You declined ${end.peer.name}"
        EndReason.REMOTE_DECLINED -> "${end.peer.name} declined the call"
        EndReason.BUSY -> "${end.peer.name} is on another call"
        EndReason.NO_ANSWER -> "${end.peer.name} didn't answer"
        EndReason.MISSED -> "Missed call from ${end.peer.name}"
        EndReason.CONNECTION_FAILED -> "Couldn't reach ${end.peer.name}. Move closer and try again"
        EndReason.LINK_LOST -> "Connection to ${end.peer.name} was lost"
        EndReason.CANCELLED -> "Call cancelled"
    }
    GlassSurface(modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), tint = MaterialTheme.colorScheme.tertiary) {
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onTertiary,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
        )
    }
}

@Composable
private fun SearchingRow(presence: PresenceState, modifier: Modifier = Modifier) {
    val bluetooth = presence.bluetooth == RadioStatus.ON
    val wifi = presence.wifi == RadioStatus.ON
    Column(modifier.fillMaxWidth().padding(vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(120.dp), contentAlignment = Alignment.Center) {
            PulseRings(MaterialTheme.colorScheme.primary, Modifier.matchParentSize())
            GlassSurface(Modifier.size(56.dp), shape = CircleShape) {
                Icon(
                    if (bluetooth || !wifi) Icons.Filled.Bluetooth else Icons.Filled.Wifi,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("Looking for phones with BlueCall open…", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(4.dp))
        Text(
            when {
                bluetooth && wifi -> "Ask the other person to open BlueCall too. Bluetooth reaches about 10–30 m indoors; direct Wi-Fi usually a little further."
                wifi -> "Ask the other person to open BlueCall too, with Wi-Fi on. Direct Wi-Fi needs no router."
                else -> "Ask the other person to open BlueCall too. Bluetooth reaches about 10–30 m indoors."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/** A small pill that says whether this phone is reachable over one radio. */
@Composable
private fun RadioChip(on: ImageVector, off: ImageVector, label: String, status: RadioStatus) {
    val active = status == RadioStatus.ON
    val text = when (status) {
        RadioStatus.ON -> label
        RadioStatus.OFF -> "$label off"
        RadioStatus.UNAVAILABLE -> "$label paused"
        RadioStatus.DISABLED -> "$label calls off"
        RadioStatus.NEEDS_LOCATION, RadioStatus.NO_PERMISSION -> "$label needs access"
        RadioStatus.UNSUPPORTED -> "No $label"
    }
    val onActive = MaterialTheme.colorScheme.onPrimary
    GlassSurface(
        shape = RoundedCornerShape(50),
        tint = if (active) MaterialTheme.colorScheme.primary else Color.Unspecified,
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (active) on else off,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (active) onActive else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text,
                style = MaterialTheme.typography.labelMedium,
                color = if (active) onActive else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** The one Wi-Fi notice worth showing, if any. Dismissed ones stay hidden until BlueCall is reopened. */
@Composable
private fun wifiNotice(ui: HomeUi, actions: HomeActions): (@Composable (Modifier) -> Unit)? {
    var dismissed by rememberSaveable { mutableStateOf(false) }
    if (dismissed) return null
    val notice: Triple<ImageVector, Pair<String, String>, Pair<String, () -> Unit>> = when (ui.presence.wifi) {
        RadioStatus.NO_PERMISSION -> Triple(
            Icons.Filled.Wifi,
            "Call over Wi-Fi too" to if (ui.wifiNeedsLocationPermission) {
                "Direct Wi-Fi calls need location access on Android 12. BlueCall never uses your location."
            } else {
                "Allow nearby Wi-Fi devices to find and call phones over direct Wi-Fi. No router needed."
            },
            "Allow" to actions.onAllowWifi,
        )

        RadioStatus.NEEDS_LOCATION -> Triple(
            Icons.Filled.LocationOff,
            "Turn on Location for Wi-Fi calls" to "On Android 12, direct Wi-Fi only works with Location on. BlueCall never uses your location.",
            "Open settings" to actions.onLocationSettings,
        )

        RadioStatus.OFF -> Triple(
            Icons.Filled.WifiOff,
            "Turn on Wi-Fi to call over Wi-Fi too" to "It doesn't need to be connected to a network: phones talk directly.",
            "Turn on" to actions.onEnableWifi,
        )

        else -> return null
    }
    return { modifier ->
        NoticeCard(
            icon = notice.first,
            title = notice.second.first,
            body = notice.second.second,
            action = notice.third,
            onDismiss = { dismissed = true },
            modifier = modifier,
        )
    }
}

/**
 * Exit, always at hand. When the list scrolls underneath it ([overList]), a soft
 * fade behind it keeps the list from showing through its text.
 */
@Composable
private fun ExitBar(onExit: () -> Unit, overList: Boolean = false) {
    val bg = MaterialTheme.colorScheme.background
    val fade = if (overList) {
        Modifier.background(Brush.verticalGradient(0f to bg.copy(alpha = 0f), 0.35f to bg.copy(alpha = 0.85f), 1f to bg.copy(alpha = 0.95f)))
    } else {
        Modifier
    }
    Column(
        Modifier
            .fillMaxWidth()
            .then(fade)
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 10.dp)
            .wrapContentWidth()
            .widthIn(max = PaneLayouts.READABLE_WIDTH.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GlassButton(onClick = onExit, modifier = Modifier.fillMaxWidth(), tint = HangUpRed) {
            Icon(Icons.Filled.PowerSettingsNew, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Exit BlueCall", style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "Turns BlueCall fully off. No battery use until you open it again.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
