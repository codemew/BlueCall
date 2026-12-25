package com.codemew.bluecall

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color as AndroidColor
import android.net.wifi.aware.WifiAwareManager
import android.os.Build
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.codemew.bluecall.audio.EffectAvailability
import com.codemew.bluecall.audio.NativeAudio
import com.codemew.bluecall.call.CallState
import com.codemew.bluecall.call.Contacts
import com.codemew.bluecall.data.AppSettings
import com.codemew.bluecall.data.CallHistoryRepository
import com.codemew.bluecall.data.PhoneIdentity
import com.codemew.bluecall.data.SettingsRepository
import com.codemew.bluecall.data.ThemeSettings
import com.codemew.bluecall.power.PowerPolicy
import com.codemew.bluecall.service.AppPermissions
import com.codemew.bluecall.service.BlueCall
import com.codemew.bluecall.service.BlueCallService
import com.codemew.bluecall.telecom.SystemCall
import com.codemew.bluecall.ui.HomeActions
import com.codemew.bluecall.ui.HomeScreen
import com.codemew.bluecall.ui.HomeUi
import com.codemew.bluecall.ui.PermissionsScreen
import com.codemew.bluecall.ui.adaptive.LocalFold
import com.codemew.bluecall.ui.adaptive.rememberFold
import com.codemew.bluecall.ui.glass.GlassBackdrop
import com.codemew.bluecall.ui.onboarding.OnboardingActions
import com.codemew.bluecall.ui.onboarding.OnboardingScreen
import com.codemew.bluecall.ui.onboarding.OnboardingUi
import com.codemew.bluecall.ui.settings.SettingsActions
import com.codemew.bluecall.ui.settings.SettingsPage
import com.codemew.bluecall.ui.settings.SettingsScreen
import com.codemew.bluecall.ui.settings.SettingsUi
import com.codemew.bluecall.ui.theme.BlueCallTheme
import com.codemew.bluecall.ui.theme.LocalBlueCallLook
import com.codemew.bluecall.wifi.AwareSupport
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Opening BlueCall puts this phone online (visible to nearby phones running
 * BlueCall). The Exit button takes it fully offline and closes the app.
 *
 * First run shows the welcome tour; after that, Home and Settings.
 */
class MainActivity : ComponentActivity() {

    companion object {
        /** Home and Settings drift slowly; the call screen flows at full speed. */
        private const val HOME_LIQUID_SPEED = 0.25f

        /** Opens Home scrolled to Recent calls (used by the missed-call notification). */
        const val EXTRA_SHOW_RECENTS = "com.codemew.bluecall.extra.SHOW_RECENTS"
    }

    private val settingsRepository by lazy { SettingsRepository(applicationContext) }
    private val history by lazy { CallHistoryRepository(applicationContext) }

    private var bluetoothOn by mutableStateOf(false)

    /** Wi-Fi Aware calling could go online right now (supported, permitted and available). */
    private var wifiReady = false
    private var permissionsOk by mutableStateOf(false)
    private var notificationsOk by mutableStateOf(true)
    private var fullScreenOk by mutableStateOf(true)
    private var batteryOk by mutableStateOf(false)
    private var showRecentsRequest by mutableIntStateOf(0)
    private var receiverRegistered = false

    /** Bluetooth and Wi-Fi Aware state changes. Registered only while this screen is visible. */
    private val bluetoothReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            refreshSystemState()
            maybeGoOnline()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIntent(intent)
        lifecycleScope.launch { BlueCall.exitEvents.collect { finishAndRemoveTask() } }
        setContent {
            val settings by remember { settingsRepository.settings.map<AppSettings, AppSettings?> { it } }
                .collectAsStateWithLifecycle(initialValue = null)
            BlueCallTheme(settings?.theme ?: ThemeSettings()) {
                val dark = LocalBlueCallLook.current.dark
                LaunchedEffect(dark) { applySystemBars(dark) }
                CompositionLocalProvider(LocalFold provides rememberFold()) {
                    val loaded = settings
                    if (loaded == null) {
                        // A moment while settings load, so the first screen and theme are the right ones.
                        Box(Modifier.fillMaxSize())
                    } else {
                        GlassBackdrop(speed = HOME_LIQUID_SPEED) { MainContent(loaded) }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(EXTRA_SHOW_RECENTS, false) == true) {
            intent.removeExtra(EXTRA_SHOW_RECENTS)
            showRecentsRequest++
        }
    }

    override fun onStart() {
        super.onStart()
        BlueCall.activityStarted()
        ContextCompat.registerReceiver(
            this,
            bluetoothReceiver,
            IntentFilter().apply {
                addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
                addAction(WifiAwareManager.ACTION_WIFI_AWARE_STATE_CHANGED)
            },
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        receiverRegistered = true
        refreshSystemState()
        maybeGoOnline()
    }

    override fun onResume() {
        super.onResume()
        refreshSystemState()
        // Permissions or Location may have changed in system settings.
        BlueCall.controller?.refreshRadios()
        maybeGoOnline()
    }

    override fun onStop() {
        if (receiverRegistered) {
            unregisterReceiver(bluetoothReceiver)
            receiverRegistered = false
        }
        BlueCall.activityStopped()
        super.onStop()
    }

    private fun refreshSystemState() {
        permissionsOk = AppPermissions.hasRequired(this)
        notificationsOk = AppPermissions.canPostNotifications(this)
        fullScreenOk = AppPermissions.canUseFullScreenIntent(this)
        batteryOk = PowerPolicy.isIgnoringBatteryOptimizations(this)
        bluetoothOn = getSystemService(BluetoothManager::class.java)?.adapter?.isEnabled == true
        wifiReady = AwareSupport.isSupported(this) && AwareSupport.hasPermission(this) && AwareSupport.isAvailable(this)
    }

    private fun maybeGoOnline() {
        if (permissionsOk && (bluetoothOn || wifiReady) && BlueCall.controller == null) {
            BlueCallService.start(this)
        }
    }

    private fun exitApp() {
        val controller = BlueCall.controller
        if (controller != null) {
            controller.exit() // stops everything, then closes every screen and ends the process
        } else {
            // Already offline: just close, and end the (idle) process too.
            finishAndRemoveTask()
            window.decorView.postDelayed({ Process.killProcess(Process.myPid()) }, 300)
        }
    }

    private fun launch(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            runCatching { startActivity(PowerPolicy.appDetailsIntent(this)) }
        } catch (_: SecurityException) {
            runCatching { startActivity(PowerPolicy.appDetailsIntent(this)) }
        }
    }

    private fun openNotificationSettings() {
        launch(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName))
    }

    private fun openFullScreenSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            launch(Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, "package:$packageName".toUri()))
        }
    }

    private fun save(block: suspend SettingsRepository.() -> Unit) {
        lifecycleScope.launch { settingsRepository.block() }
    }

    /** Status and navigation bar icons that stay readable over the chosen light or dark look. */
    private fun applySystemBars(dark: Boolean) {
        val transparent = AndroidColor.TRANSPARENT
        val style = if (dark) SystemBarStyle.dark(transparent) else SystemBarStyle.light(transparent, transparent)
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }

    private enum class Screen { ONBOARDING, PERMISSIONS, HOME, SETTINGS }

    @Composable
    private fun MainContent(settings: AppSettings) {
        val callState by BlueCall.callState.collectAsStateWithLifecycle()
        var showSettings by rememberSaveable { mutableStateOf(false) }
        var settingsPage by rememberSaveable { mutableStateOf<SettingsPage?>(null) }
        var askedPermissions by rememberSaveable { mutableStateOf(false) }

        // The welcome tour shows on first run. Someone updating BlueCall, who already
        // granted its permissions, has seen what they need and goes straight to Home.
        var inOnboarding by rememberSaveable { mutableStateOf(!settings.onboardingDone && !permissionsOk) }
        LaunchedEffect(Unit) {
            if (!settings.onboardingDone && !inOnboarding) save { setOnboardingDone(true) }
        }

        val permissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions(),
        ) {
            askedPermissions = true
            refreshSystemState()
            maybeGoOnline()
        }
        val bluetoothLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.StartActivityForResult(),
        ) {
            refreshSystemState()
            maybeGoOnline()
        }
        var askedWifi by rememberSaveable { mutableStateOf(false) }
        val wifiPermissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions(),
        ) {
            askedWifi = true
            refreshSystemState()
            BlueCall.controller?.refreshRadios()
            maybeGoOnline()
        }
        val requestNotifications = {
            if (!askedPermissions && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissionLauncher.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
            } else {
                openNotificationSettings()
            }
        }
        val permissionsBlocked = askedPermissions && AppPermissions.required.any {
            !AppPermissions.granted(this@MainActivity, it) && !shouldShowRequestPermissionRationale(it)
        }

        // An incoming call while BlueCall is on screen: show the call screen straight away.
        LaunchedEffect(callState) {
            if (callState is CallState.Incoming) startActivity(CallActivity.intent(this@MainActivity, answer = false))
        }
        // Opened from a missed call: leave Settings and show Home's recent calls.
        LaunchedEffect(showRecentsRequest) {
            if (showRecentsRequest > 0) {
                showSettings = false
                settingsPage = null
            }
        }

        BackHandler(enabled = showSettings && permissionsOk && !inOnboarding) {
            showSettings = false
            settingsPage = null
        }

        val screen = when {
            inOnboarding -> Screen.ONBOARDING
            !permissionsOk -> Screen.PERMISSIONS
            showSettings -> Screen.SETTINGS
            else -> Screen.HOME
        }
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                val forward = targetState.ordinal > initialState.ordinal
                val spec = spring<IntOffset>(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow)
                (slideInHorizontally(spec) { w -> if (forward) w / 4 else -w / 4 } + fadeIn(spring(stiffness = Spring.StiffnessMediumLow)))
                    .togetherWith(
                        slideOutHorizontally(spec) { w -> if (forward) -w / 4 else w / 4 } +
                            fadeOut(spring(stiffness = Spring.StiffnessMedium)),
                    )
            },
            label = "screen",
        ) { target ->
            when (target) {
                Screen.ONBOARDING -> OnboardingScreen(
                    ui = OnboardingUi(
                        settings = settings,
                        deviceName = SettingsRepository.deviceName(this@MainActivity),
                        permissionsGranted = permissionsOk,
                        permissionsBlocked = permissionsBlocked,
                        notificationsAllowed = notificationsOk,
                        fullScreenAllowed = fullScreenOk,
                        batteryUnrestricted = batteryOk,
                        isSamsung = PowerPolicy.isSamsung,
                    ),
                    actions = OnboardingActions(
                        onRequestPermissions = { permissionLauncher.launch(AppPermissions.required + AppPermissions.optional) },
                        onOpenAppSettings = { launch(PowerPolicy.appDetailsIntent(this@MainActivity)) },
                        onName = { name -> save { setDisplayName(name) } },
                        onLook = { style, palette -> save { setLook(style, palette) } },
                        onAllowNotifications = requestNotifications,
                        onAllowFullScreen = ::openFullScreenSettings,
                        onAllowBattery = { launch(PowerPolicy.requestIgnoreBatteryOptimizationsIntent(this@MainActivity)) },
                        onSamsungBattery = { launch(PowerPolicy.samsungBatterySettingsIntent(this@MainActivity)) },
                        onFinish = {
                            inOnboarding = false
                            showSettings = false
                            settingsPage = null
                            save { setOnboardingDone(true) }
                        },
                    ),
                )

                Screen.PERMISSIONS -> PermissionsScreen(
                    showOpenSettings = permissionsBlocked,
                    onContinue = { permissionLauncher.launch(AppPermissions.required + AppPermissions.optional) },
                    onOpenSettings = { launch(PowerPolicy.appDetailsIntent(this@MainActivity)) },
                )

                Screen.SETTINGS -> SettingsContent(
                    settings,
                    page = settingsPage,
                    onPage = { settingsPage = it },
                    onBack = {
                        showSettings = false
                        settingsPage = null
                    },
                    onReplayTour = {
                        inOnboarding = true
                        showSettings = false
                        settingsPage = null
                    },
                )

                Screen.HOME -> HomeContent(
                    settings = settings,
                    callState = callState,
                    onOpenSettings = { showSettings = true },
                    onEnableBluetooth = { bluetoothLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)) },
                    onAllowWifi = {
                        val wanted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            arrayOf(AwareSupport.permission)
                        } else {
                            AppPermissions.wifiOnAndroid12
                        }
                        val blocked = askedWifi && !shouldShowRequestPermissionRationale(AwareSupport.permission)
                        if (blocked) launch(PowerPolicy.appDetailsIntent(this@MainActivity)) else wifiPermissionLauncher.launch(wanted)
                    },
                    onRequestNotifications = requestNotifications,
                )
            }
        }
    }

    @Composable
    private fun SettingsContent(
        settings: AppSettings,
        page: SettingsPage?,
        onPage: (SettingsPage?) -> Unit,
        onBack: () -> Unit,
        onReplayTour: () -> Unit,
    ) {
        val availability = remember { EffectAvailability.query() }
        val versionText = remember {
            val opus = if (NativeAudio.ensureLoaded()) NativeAudio.opusVersion() else "Opus unavailable"
            "BlueCall ${BuildConfig.VERSION_NAME} · $opus · RNNoise 0.1.1"
        }
        SettingsScreen(
            ui = SettingsUi(
                settings = settings,
                deviceName = SettingsRepository.deviceName(this),
                availability = availability,
                batteryUnrestricted = batteryOk,
                isSamsung = PowerPolicy.isSamsung,
                wifiCallingSupported = remember { AwareSupport.isSupported(this) },
                systemCallingSupported = remember { SystemCall.isSupported(this) },
                versionText = versionText,
            ),
            page = page,
            onPage = onPage,
            actions = SettingsActions(
                onBack = onBack,
                onName = { name -> save { setDisplayName(name) } },
                onNoise = { noise -> save { setNoise(noise) } },
                onUltraLowLatency = { on -> save { setUltraLowLatency(on) } },
                onAutoOffline = { minutes -> save { setAutoOfflineMinutes(minutes) } },
                onAllowBattery = { launch(PowerPolicy.requestIgnoreBatteryOptimizationsIntent(this)) },
                onSamsungBattery = { launch(PowerPolicy.samsungBatterySettingsIntent(this)) },
                onStyle = { style -> save { setThemeStyle(style) } },
                onPalette = { id -> save { setThemePalette(id) } },
                onLook = { style, palette -> save { setLook(style, palette) } },
                onThemeMode = { mode -> save { setThemeMode(mode) } },
                onCustomHue = { hue -> save { setCustomHue(hue) } },
                onGlassStyle = { style -> save { setGlassStyle(style) } },
                onAnimatedBackgrounds = { on -> save { setAnimatedBackgrounds(on) } },
                onWifiCalling = { on -> save { setWifiCalling(on) } },
                onSystemCalling = { on -> save { setSystemCalling(on) } },
                onSaveCallHistory = { on -> save { setSaveCallHistory(on) } },
                onClearRecents = { lifecycleScope.launch { history.clearRecents() } },
                onResetPhoneId = { PhoneIdentity.reset(this) },
                onAppIcon = { id ->
                    AppIcons.apply(this, id)
                    save { setAppIcon(id) }
                },
                onReplayTour = onReplayTour,
            ),
        )
    }

    @Composable
    private fun HomeContent(
        settings: AppSettings,
        callState: CallState,
        onOpenSettings: () -> Unit,
        onEnableBluetooth: () -> Unit,
        onAllowWifi: () -> Unit,
        onRequestNotifications: () -> Unit,
    ) {
        val presence by BlueCall.presence.collectAsStateWithLifecycle()
        val peers by BlueCall.peers.collectAsStateWithLifecycle()
        val entries by history.entries.collectAsStateWithLifecycle(emptyList())
        val favourites by history.favourites.collectAsStateWithLifecycle(emptyList())
        HomeScreen(
            ui = HomeUi(
                presence = presence,
                peers = peers,
                lastEnd = (callState as? CallState.Idle)?.lastEnd,
                bluetoothOn = bluetoothOn,
                wifiNeedsLocationPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU,
                notificationsAllowed = notificationsOk,
                fullScreenAllowed = fullScreenOk,
                batteryUnrestricted = batteryOk,
                batteryCardDismissed = settings.batteryCardDismissed,
                isSamsung = PowerPolicy.isSamsung,
                favourites = Contacts.favourites(favourites, peers),
                favouriteIds = favourites.mapTo(HashSet()) { it.phoneId },
                recents = Contacts.recents(entries, peers, favourites),
                saveCallHistory = settings.saveCallHistory,
                showRecentsRequest = showRecentsRequest,
            ),
            actions = HomeActions(
                onCall = { peer, transport ->
                    val controller = BlueCall.controller
                    if (controller != null) {
                        controller.dial(peer, transport)
                        startActivity(CallActivity.intent(this, answer = false))
                    }
                },
                onOpenSettings = onOpenSettings,
                onExit = ::exitApp,
                onEnableBluetooth = onEnableBluetooth,
                onEnableWifi = { launch(Intent(Settings.Panel.ACTION_WIFI)) },
                onAllowWifi = onAllowWifi,
                onLocationSettings = { launch(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) },
                onAllowNotifications = onRequestNotifications,
                onAllowFullScreen = ::openFullScreenSettings,
                onAllowBattery = { launch(PowerPolicy.requestIgnoreBatteryOptimizationsIntent(this)) },
                onDismissBattery = { save { setBatteryCardDismissed(true) } },
                onSamsungBattery = { launch(PowerPolicy.samsungBatterySettingsIntent(this)) },
                onToggleFavourite = { id, name -> lifecycleScope.launch { history.toggleFavourite(id, name) } },
                onRemoveRecent = { entry -> lifecycleScope.launch { history.remove(entry) } },
            ),
        )
    }
}
