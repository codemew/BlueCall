package com.codemew.bluecall

import android.app.PictureInPictureParams
import android.app.RemoteAction
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.app.PictureInPictureModeChangedInfo
import androidx.core.util.Consumer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.codemew.bluecall.audio.EffectAvailability
import com.codemew.bluecall.call.CallState
import com.codemew.bluecall.call.Transport
import com.codemew.bluecall.call.isCallInProgress
import com.codemew.bluecall.call.peer
import com.codemew.bluecall.data.AppSettings
import com.codemew.bluecall.data.SettingsRepository
import com.codemew.bluecall.service.BlueCall
import com.codemew.bluecall.service.CallNotifications
import com.codemew.bluecall.ui.CallActions
import com.codemew.bluecall.ui.CallScreen
import com.codemew.bluecall.ui.adaptive.LocalFold
import com.codemew.bluecall.ui.adaptive.rememberFold
import com.codemew.bluecall.ui.theme.BlueCallTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/**
 * The call screen. It can show over the lock screen and turn the screen on,
 * so an incoming call can be answered without unlocking. It closes itself
 * when the call ends.
 *
 * Multitasking: it runs in its own task, so it can sit next to BlueCall's home
 * screen or another app in split screen or a pop-up window. Going Home (or
 * Back) during a call shrinks it into a picture-in-picture window with Mute
 * and Hang up buttons.
 */
class CallActivity : ComponentActivity() {

    private val settingsRepository by lazy { SettingsRepository(applicationContext) }
    private val pipSupported by lazy { packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE) }
    private var inPip by mutableStateOf(false)
    private var pipWanted = false
    private var pipSource: android.graphics.Rect? = null

    private val pipListener = Consumer<PictureInPictureModeChangedInfo> { info ->
        inPip = info.isInPictureInPictureMode
    }

    /** Back during a call: keep the call on screen in a small window rather than closing it. */
    private val backToPip = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            if (!enterPip()) {
                isEnabled = false
                onBackPressedDispatcher.onBackPressed()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        // The call screen is always dark glass over vivid liquid colours: keep bar icons light.
        val transparent = AndroidColor.TRANSPARENT
        enableEdgeToEdge(SystemBarStyle.dark(transparent), SystemBarStyle.dark(transparent))

        lifecycleScope.launch { BlueCall.exitEvents.collect { finishAndRemoveTask() } }
        addOnPictureInPictureModeChangedListener(pipListener)
        inPip = isInPictureInPictureMode
        onBackPressedDispatcher.addCallback(this, backToPip)
        lifecycleScope.launch {
            combine(BlueCall.callState, BlueCall.callUi) { state, ui -> state to ui.muted }
                .distinctUntilChanged()
                .collect { (state, muted) -> updatePip(state, muted) }
        }
        lifecycleScope.launch {
            var sawCall = false
            BlueCall.callState.collect { state ->
                if (state.isCallInProgress) {
                    sawCall = true
                } else {
                    if (sawCall) delay(END_LINGER_MS)
                    finish()
                }
            }
        }

        handleIntent(intent)

        setContent {
            val settings by settingsRepository.settings.collectAsStateWithLifecycle(AppSettings())
            BlueCallTheme(settings.theme, forceDark = true) {
                val state by BlueCall.callState.collectAsStateWithLifecycle()
                val ui by BlueCall.callUi.collectAsStateWithLifecycle()
                val availability = remember { EffectAvailability.query() }
                CompositionLocalProvider(LocalFold provides rememberFold()) {
                    CallScreen(
                        state = state,
                        ui = ui,
                        noise = settings.noise,
                        availability = availability,
                        actions = CallActions(
                            onAnswer = { BlueCall.controller?.answer() },
                            onDecline = { BlueCall.controller?.decline() },
                            onHangUp = { BlueCall.controller?.hangUp() },
                            onMute = { BlueCall.controller?.toggleMute() },
                            onSpeaker = { BlueCall.controller?.toggleSpeaker() },
                            onRoute = { BlueCall.controller?.selectRoute(it) },
                            onNoise = { noise -> lifecycleScope.launch { settingsRepository.setNoise(noise) } },
                            onResume = { BlueCall.controller?.resume() },
                        ),
                        inPictureInPicture = inPip,
                        onPipSource = ::onPipSource,
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        removeOnPictureInPictureModeChangedListener(pipListener)
        super.onDestroy()
    }

    /**
     * Keeps the picture-in-picture setup in step with the call: it may open
     * automatically (on Home) only while a call is being made or is in progress,
     * never for a call still ringing here, and its buttons follow the mute state.
     */
    private fun updatePip(state: CallState, muted: Boolean) {
        pipWanted = pipSupported &&
            (state is CallState.Dialing || state is CallState.Ringing || state is CallState.Active)
        backToPip.isEnabled = pipWanted
        if (!pipSupported) return
        runCatching { setPictureInPictureParams(pipParams(state, muted)) }
            .onFailure { Log.w(TAG, "picture-in-picture unavailable", it) }
    }

    /** The avatar's area on screen, for a smooth shrink into picture-in-picture. */
    private fun onPipSource(rect: android.graphics.Rect) {
        if (rect == pipSource || inPip || rect.isEmpty) return
        pipSource = rect
        updatePip(BlueCall.callState.value, BlueCall.callUi.value.muted)
    }

    private fun pipParams(state: CallState, muted: Boolean): PictureInPictureParams {
        val actions = buildList {
            if (state is CallState.Active) {
                add(
                    remoteAction(
                        if (muted) R.drawable.ic_pip_mic_off else R.drawable.ic_pip_mic,
                        getString(if (muted) R.string.pip_unmute else R.string.pip_mute),
                        CallNotifications.ACTION_TOGGLE_MUTE,
                        PIP_REQUEST_MUTE,
                    ),
                )
            }
            if (pipWanted) {
                add(remoteAction(R.drawable.ic_pip_call_end, getString(R.string.pip_hang_up), CallNotifications.ACTION_HANGUP, PIP_REQUEST_HANGUP))
            }
        }
        val builder = PictureInPictureParams.Builder()
            .setAspectRatio(PIP_ASPECT)
            .setAutoEnterEnabled(pipWanted)
            // The content is a still picture of who's on the call, not video.
            .setSeamlessResizeEnabled(false)
            .setActions(actions)
        pipSource?.let { builder.setSourceRectHint(it) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            state.peer?.let { peer ->
                builder.setTitle(peer.name)
                builder.setSubtitle(getString(if (peer.transport == Transport.WIFI) R.string.transport_wifi else R.string.transport_bluetooth))
            }
        }
        return builder.build()
    }

    private fun remoteAction(icon: Int, title: String, action: String, requestCode: Int): RemoteAction =
        RemoteAction(
            Icon.createWithResource(this, icon),
            title,
            title,
            CallNotifications.actionIntent(this, action, requestCode),
        )

    private fun enterPip(): Boolean {
        if (!pipWanted || isInPictureInPictureMode) return false
        val state = BlueCall.callState.value
        return runCatching { enterPictureInPictureMode(pipParams(state, BlueCall.callUi.value.muted)) }.getOrDefault(false)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    override fun onStart() {
        super.onStart()
        BlueCall.activityStarted()
    }

    override fun onStop() {
        BlueCall.activityStopped()
        super.onStop()
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(EXTRA_ANSWER, false) == true) {
            intent.removeExtra(EXTRA_ANSWER)
            // This activity is visible now, so the microphone can be started for the call.
            BlueCall.controller?.answer()
        }
    }

    companion object {
        private const val TAG = "CallActivity"
        private const val EXTRA_ANSWER = "com.codemew.bluecall.extra.ANSWER"
        private const val END_LINGER_MS = 1_200L
        private const val PIP_REQUEST_MUTE = 40
        private const val PIP_REQUEST_HANGUP = 41
        private val PIP_ASPECT = Rational(3, 4)

        fun intent(context: Context, answer: Boolean): Intent =
            Intent(context, CallActivity::class.java)
                .putExtra(EXTRA_ANSWER, answer)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    }
}
