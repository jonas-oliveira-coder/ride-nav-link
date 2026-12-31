package com.custom.ridenavlink

import android.app.Notification
import android.app.PendingIntent
import android.app.Person
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import java.util.Locale

class MapsNotificationListener : NotificationListenerService() {

    private var isMapsRouteActive: Boolean = false
    private var lastMapsTurnDistanceMeters: Int? = null
    private var lastMapsTotalDistanceMeters: Int? = null
    private var lastMapsSolidManeuver: Byte? = null
    private var lastMapsRoundaboutExit: Int = 0
    private var prefsInstance: AppPreferences? = null
    private fun getPrefs(): AppPreferences {
        val p = prefsInstance
        if (p != null) return p
        val created = AppPreferences(this)
        prefsInstance = created
        return created
    }

    private val activeAlertSignatures = LinkedHashMap<String, Pair<Long, String>>()
    private val recentAlertTimestamps = LinkedHashMap<String, Long>()
    private val recentRoadAlertTimestamps = LinkedHashMap<String, Long>()
    private val activeMonitoredAlertKeys = LinkedHashSet<String>()
    private val activeCallKeys = LinkedHashSet<String>()
    private val activeMissedCallKeys = LinkedHashSet<String>()

    private val mainHandler = Handler(Looper.getMainLooper())
    private var mediaSessionManager: MediaSessionManager? = null
    private var activeMediaController: MediaController? = null
    private var sessionsListenerRegistered = false
    private var mediaTickerRunning = false
    private var lastSentMusicSignature = ""
    private var lastSentMusicTimeMs = 0L

    private val mediaTickerRunnable = object : Runnable {
        override fun run() {
            if (!mediaTickerRunning) return
            val ctrl = activeMediaController
            if (ctrl != null && isControllerPlaying(ctrl.playbackState)) {
                dispatchCurrentMediaState(ctrl, force = false)
                mainHandler.postDelayed(this, 1000L)
            } else {
                mediaTickerRunning = false
            }
        }
    }

    private val activeSessionsChangedListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        bindBestMediaController(controllers)
    }

    private val mediaControllerCallback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) {
            val ctrl = activeMediaController ?: return
            dispatchCurrentMediaState(ctrl, force = true)
            updateMediaTickerState(ctrl.playbackState)
        }

        override fun onPlaybackStateChanged(state: PlaybackState?) {
            val ctrl = activeMediaController ?: return
            dispatchCurrentMediaState(ctrl, force = true)
            updateMediaTickerState(state)
        }

        override fun onSessionDestroyed() {
            unbindMediaController()
            refreshActiveMediaSessions()
        }
    }

    companion object {
        private const val TAG = "RideNavListener"
        private const val MAPS_PACKAGE = "com.google.android.apps.maps"

        private val CALL_PACKAGES = setOf(
            "com.whatsapp",
            "com.whatsapp.w4b"
        )

        @Volatile
        private var activeInstance: MapsNotificationListener? = null

        @Volatile
        private var lastCallDeclineIntent: PendingIntent? = null

        fun declineActiveNotificationCall(): Boolean {
            val intent = lastCallDeclineIntent ?: return false
            lastCallDeclineIntent = null
            return try {
                intent.send()
                Log.d(TAG, "Chamada recusada via ação da notificação")
                true
            } catch (e: Exception) {
                Log.w(TAG, "Falha ao recusar chamada via notificação: ${e.message}")
                false
            }
        }

        fun isEnabledInSettings(context: Context): Boolean {
            return try {
                val flat = Settings.Secure.getString(
                    context.contentResolver,
                    "enabled_notification_listeners"
                ) ?: return false
                val component = ComponentName(context, MapsNotificationListener::class.java)
                flat.contains(component.flattenToString()) || flat.contains(component.flattenToShortString())
            } catch (_: Exception) {
                false
            }
        }

        fun requestRebindIfEnabled(context: Context) {
            if (!isEnabledInSettings(context)) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                try {
                    requestRebind(ComponentName(context, MapsNotificationListener::class.java))
                } catch (_: Exception) {
                }
            }
        }

        fun playMedia(): Boolean {
            val inst = activeInstance ?: return false
            return inst.performTransportAction { it.play() }
        }

        fun pauseMedia(): Boolean {
            val inst = activeInstance ?: return false
            return inst.performTransportAction { it.pause() }
        }

        fun skipToNext(): Boolean {
            val inst = activeInstance ?: return false
            return inst.performTransportAction { it.skipToNext() }
        }

        // Invoke skipToPrevious() twice to restart track or seek previous per handlebar switch convention
        fun skipToPreviousTwice(): Boolean {
            val inst = activeInstance ?: return false
            return inst.performTransportAction { controls ->
                controls.skipToPrevious()
                controls.skipToPrevious()
            }
        }

        fun stopMedia(): Boolean {
            val inst = activeInstance ?: return false
            return inst.performTransportAction { it.stop() }
        }

        fun getActiveMediaPackage(): String? {
            return activeInstance?.activeMediaController?.packageName
        }

        fun launchMediaPlayer(context: Context, preferredPkg: String = ""): Boolean {
            val pm = context.packageManager
            val candidates = linkedSetOf<String>()
            activeInstance?.activeMediaController?.packageName?.takeIf { it.isNotBlank() }?.let {
                candidates.add(it)
            }
            if (preferredPkg.isNotBlank()) {
                candidates.add(preferredPkg)
            }
            candidates.addAll(
                listOf(
                    "com.spotify.music",
                    "com.google.android.apps.youtube.music",
                    "deezer.android.app",
                    "com.amazon.mp3",
                    "com.sec.android.app.music",
                    "com.apple.android.music",
                    "com.soundcloud.android",
                    "com.google.android.youtube"
                )
            )

            for (pkg in candidates) {
                try {
                    val launchIntent = pm.getLaunchIntentForPackage(pkg)
                    if (launchIntent != null) {
                        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(launchIntent)
                        return true
                    }
                } catch (_: Exception) {
                }
            }

            return try {
                val fallback = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_APP_MUSIC)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
                true
            } catch (_: Exception) {
                try {
                    val legacy = Intent("android.intent.action.MUSIC_PLAYER").apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(legacy)
                    true
                } catch (_: Exception) {
                    false
                }
            }
        }
    }

    private fun appOrNull(): BajajBridgeApp? = BajajBridgeApp.instance ?: (applicationContext as? BajajBridgeApp)

    private fun performTransportAction(action: (MediaController.TransportControls) -> Unit): Boolean {
        val ctrl = activeMediaController ?: run {
            refreshActiveMediaSessions()
            activeMediaController
        } ?: return false
        return try {
            action(ctrl.transportControls)
            true
        } catch (e: Exception) {
            Log.w(TAG, "Erro ao controlar MediaController: ${e.message}")
            false
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        activeInstance = this
        val app = appOrNull()
        app?.bleManager?.setNotificationListenerConnected(true)
        if (app != null && app.preferences.isAutoStartEnabled() && !BajajForegroundService.isRunning) {
            try {
                BajajForegroundService.startService(applicationContext)
            } catch (_: Exception) {
            }
        }

        setupMediaSessionMonitoring()

        Log.d(TAG, "NotificationListener conectado; verificando notificações ativas")
        try {
            activeNotifications?.forEach { sbn ->
                if (sbn.packageName == MAPS_PACKAGE ||
                    isCallCandidate(sbn.packageName, sbn.notification)
                ) {
                    onNotificationPosted(sbn)
                }
            }
        } catch (_: Exception) {
        }
    }

    override fun onListenerDisconnected() {
        if (activeInstance === this) {
            activeInstance = null
        }
        teardownMediaSessionMonitoring()
        activeCallKeys.clear()
        resetMapsSession()
        appOrNull()?.bleManager?.setNotificationListenerConnected(false)
        super.onListenerDisconnected()
    }

    override fun onDestroy() {
        if (activeInstance === this) {
            activeInstance = null
        }
        teardownMediaSessionMonitoring()
        super.onDestroy()
    }

    private fun setupMediaSessionMonitoring() {
        try {
            val mgr = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager ?: return
            mediaSessionManager = mgr
            val component = ComponentName(this, MapsNotificationListener::class.java)
            if (!sessionsListenerRegistered) {
                mgr.addOnActiveSessionsChangedListener(activeSessionsChangedListener, component, mainHandler)
                sessionsListenerRegistered = true
            }
            val current = mgr.getActiveSessions(component)
            bindBestMediaController(current)
        } catch (e: Exception) {
            Log.w(TAG, "MediaSessionManager indisponível: ${e.message}")
        }
    }

    private fun refreshActiveMediaSessions() {
        try {
            val mgr = mediaSessionManager ?: (getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager)
                ?: return
            val component = ComponentName(this, MapsNotificationListener::class.java)
            bindBestMediaController(mgr.getActiveSessions(component))
        } catch (_: Exception) {
        }
    }

    private fun teardownMediaSessionMonitoring() {
        stopMediaTicker()
        unbindMediaController()
        if (sessionsListenerRegistered) {
            try {
                mediaSessionManager?.removeOnActiveSessionsChangedListener(activeSessionsChangedListener)
            } catch (_: Exception) {
            }
            sessionsListenerRegistered = false
        }
    }

    private fun bindBestMediaController(controllers: List<MediaController>?) {
        if (controllers.isNullOrEmpty()) {
            unbindMediaController()
            appOrNull()?.bleManager?.sendMusic(
                title = "",
                artist = "",
                album = "",
                durationSec = 0,
                positionSec = 0,
                isPlaying = false,
                playStatusOverride = BajajProtocol.PLAY_STATUS_NONE
            )
            return
        }

        val chosen = controllers.firstOrNull { isControllerPlaying(it.playbackState) }
            ?: controllers.firstOrNull {
                val title = it.metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)
                !title.isNullOrBlank()
            }
            ?: controllers.first()

        if (activeMediaController?.sessionToken != chosen.sessionToken) {
            unbindMediaController()
            activeMediaController = chosen
            try {
                chosen.registerCallback(mediaControllerCallback, mainHandler)
            } catch (_: Exception) {
            }
        }

        dispatchCurrentMediaState(chosen, force = true)
        updateMediaTickerState(chosen.playbackState)
    }

    private fun unbindMediaController() {
        stopMediaTicker()
        val prev = activeMediaController ?: return
        activeMediaController = null
        try {
            prev.unregisterCallback(mediaControllerCallback)
        } catch (_: Exception) {
        }
    }

    private fun updateMediaTickerState(state: PlaybackState?) {
        if (isControllerPlaying(state)) {
            if (!mediaTickerRunning) {
                mediaTickerRunning = true
                mainHandler.removeCallbacks(mediaTickerRunnable)
                mainHandler.postDelayed(mediaTickerRunnable, 1000L)
            }
        } else {
            stopMediaTicker()
        }
    }

    private fun stopMediaTicker() {
        mediaTickerRunning = false
        mainHandler.removeCallbacks(mediaTickerRunnable)
    }

    private fun isControllerPlaying(state: PlaybackState?): Boolean {
        val code = state?.state ?: return false
        return code == PlaybackState.STATE_PLAYING ||
            code == PlaybackState.STATE_FAST_FORWARDING ||
            code == PlaybackState.STATE_REWINDING
    }

    private fun dispatchCurrentMediaState(controller: MediaController, force: Boolean) {
        val bleManager = appOrNull()?.bleManager ?: return
        val metadata = controller.metadata
        val playbackState = controller.playbackState

        val title = (
            metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)
                ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
                ?: ""
            ).trim()
        val artist = (
            metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
                ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
                ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)
                ?: ""
            ).trim()
        val album = (
            metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM)
                ?: ""
            ).trim()

        val durationMs = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.coerceAtLeast(0L) ?: 0L
        val durationSec = (durationMs / 1000L).toInt().coerceIn(0, 65535)

        val stateCode = playbackState?.state ?: PlaybackState.STATE_NONE
        val isStatePlaying = isControllerPlaying(playbackState)

        val audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val isAudioActive = audioManager?.isMusicActive ?: isStatePlaying

        var positionMs = playbackState?.position?.coerceAtLeast(0L) ?: 0L
        if (isStatePlaying && playbackState != null && playbackState.lastPositionUpdateTime > 0L) {
            val delta = SystemClock.elapsedRealtime() - playbackState.lastPositionUpdateTime
            if (delta > 0L) {
                val speed = if (playbackState.playbackSpeed > 0f) playbackState.playbackSpeed else 1.0f
                positionMs += (delta * speed).toLong()
            }
        }
        if (durationMs > 0L && positionMs > durationMs) {
            positionMs = durationMs
        }
        val positionSec = (positionMs / 1000L).toInt().coerceIn(0, 65535)

        val playStatus: Byte = when {
            title.isEmpty() || stateCode == PlaybackState.STATE_NONE || stateCode == PlaybackState.STATE_STOPPED ->
                BajajProtocol.PLAY_STATUS_NONE
            isStatePlaying && isAudioActive ->
                BajajProtocol.PLAY_STATUS_PLAY
            else ->
                BajajProtocol.PLAY_STATUS_PAUSED
        }

        val now = System.currentTimeMillis()
        val sig = "$title|$artist|$album|$playStatus|$durationSec"
        if (!force && sig == lastSentMusicSignature && (now - lastSentMusicTimeMs) < 950L) {
            return
        }
        lastSentMusicSignature = sig
        lastSentMusicTimeMs = now

        bleManager.sendMusic(
            title = title,
            artist = artist,
            album = album,
            durationSec = durationSec,
            positionSec = positionSec,
            isPlaying = playStatus == BajajProtocol.PLAY_STATUS_PLAY,
            playStatusOverride = playStatus
        )
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        try {
            handleNotificationPostedInternal(sbn)
        } catch (t: Throwable) {
            DebugLogManager.logError("ERROR", "Listener onNotificationPosted pkg=${sbn?.packageName}", t)
        }
    }

    private fun handleNotificationPostedInternal(sbn: StatusBarNotification?) {
        val notification = sbn?.notification ?: return
        val pkg = sbn.packageName ?: return
        val extras = notification.extras ?: return
        val app = appOrNull() ?: return
        val bleManager = app.bleManager
        val preferences = app.preferences

        bleManager.setNotificationListenerConnected(true)

        // Ignore RideNav Link own notifications
        if (pkg == packageName) return

        // 1. Intercept real-time calls (Telephony / Samsung InCallUI / Google Dialer / WhatsApp / W4B)
        // Note: WhatsApp sets FLAG_GROUP_SUMMARY on its real VoIP call notification, so check calls first!
        if (isCallCandidate(pkg, notification)) {
            val callOutcome = extractCallStateAndCaller(notification, extras, pkg, bleManager)
            if (callOutcome != null) {
                val (callState, callerName) = callOutcome
                val callKey = sbn.key ?: "$pkg:${sbn.id}"
                activeCallKeys.add(callKey)
                val sourceTag = when (pkg) {
                    "com.whatsapp" -> "WhatsApp"
                    "com.whatsapp.w4b" -> "WhatsApp Business"
                    else -> "Telefone"
                }
                Log.d(TAG, "Ligação em tempo real ($sourceTag, state=$callState): $callerName")
                bleManager.updateNotificationCallState(
                    active = true,
                    callState = callState,
                    callerCandidate = callerName,
                    sourceLabel = sourceTag,
                    callKey = callKey
                )
                return
            }
        }

        // Ignore group summary notifications for non-call notifications (avoids duplicates and false triggers)
        if ((notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) {
            return
        }

        // 2. Intercept Navigation (Google Maps)
        if (pkg == MAPS_PACKAGE) {
            handleMapsNavigationNotification(notification, extras, bleManager)
            return
        }

        // 3. Media playback notification fallback only if no active MediaController is bound
        val isOngoing = (notification.flags and Notification.FLAG_ONGOING_EVENT) != 0 ||
            (notification.flags and Notification.FLAG_FOREGROUND_SERVICE) != 0
        if (isOngoing && activeMediaController == null &&
            (pkg == "com.spotify.music" || pkg == "com.google.android.apps.youtube.music" || pkg.contains("music") || pkg.contains("audio"))
        ) {
            val trackTitle = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim() ?: ""
            val artistName = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim() ?: "Música"
            if (trackTitle.isNotEmpty()) {
                val audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                val playing = audioManager?.isMusicActive ?: true
                bleManager.sendMusic(
                    title = trackTitle,
                    artist = artistName,
                    album = "",
                    durationSec = 0,
                    positionSec = 0,
                    isPlaying = playing,
                    playStatusOverride = if (playing) BajajProtocol.PLAY_STATUS_PLAY else BajajProtocol.PLAY_STATUS_PAUSED
                )
            }
            return
        }

        // 4. Configurable alerts for selected apps (CHAR_ALERTS flashing)
        if (isOngoing) {
            return
        }

        val cat = notification.category
        if (cat == Notification.CATEGORY_PROGRESS ||
            cat == Notification.CATEGORY_SERVICE ||
            cat == Notification.CATEGORY_SYSTEM ||
            cat == Notification.CATEGORY_STATUS ||
            cat == Notification.CATEGORY_TRANSPORT
        ) {
            return
        }

        val sbnKey = sbn.key ?: "$pkg:${sbn.id}"
        val rawTitle = (
            extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
                ?: extras.getCharSequence("android.title")?.toString()
                ?: ""
            ).trim()
        val rawText = (
            extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
                ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
                ?: extras.getCharSequence("android.text")?.toString()
                ?: ""
            ).trim()
        if (isMissedCallNotification(rawTitle, rawText)) {
            activeMissedCallKeys.add(sbnKey)
        }

        if (!preferences.isPackageSelectedForAlerts(pkg)) {
            return
        }

        var title = cleanGroupMessageCountSuffix(rawTitle)
        var text = rawText
        if (text.isBlank() || isMessageCountSummaryText(text)) {
            extractLatestMessagingStyleText(extras)?.let { (sender, msgBody) ->
                if (msgBody.isNotBlank()) {
                    text = if (sender.isNotBlank() &&
                        !sender.equals(title, ignoreCase = true) &&
                        !msgBody.startsWith("$sender:", ignoreCase = true)
                    ) {
                        "$sender: $msgBody"
                    } else {
                        msgBody
                    }
                }
                if (title.isBlank() && sender.isNotBlank()) {
                    title = sender
                }
            }
        }

        if (!isValidMessageAlert(title, text)) {
            return
        }

        // Ignore stale re-posts (e.g. notification history or silent service bootstrap updates)
        val postTime = sbn.postTime
        val now = System.currentTimeMillis()
        if (postTime > 0L && (now - postTime) > 60_000L) {
            return
        }

        // Avoid re-flashing cluster only when the notification content is identical
        val contentSig = "$pkg|$title|$text"
        val prev = activeAlertSignatures[sbnKey]
        if (prev != null && prev.second == contentSig) {
            return
        }
        activeAlertSignatures[sbnKey] = postTime to contentSig
        if (activeAlertSignatures.size > 64) {
            val oldest = activeAlertSignatures.keys.firstOrNull()
            if (oldest != null) activeAlertSignatures.remove(oldest)
        }
        activeMonitoredAlertKeys.add(sbnKey)

        val appLabel = resolveAppLabel(pkg)
        dispatchAlertDeduped(pkg, contentSig, appLabel, title, text, bleManager)
    }

    private fun isCallCandidate(pkg: String?, notification: Notification?): Boolean {
        if (pkg.isNullOrBlank() || notification == null) return false
        val isKnownCallPkg = CALL_PACKAGES.contains(pkg) ||
            pkg.contains("dialer") ||
            pkg.contains("telecom") ||
            pkg.contains("incallui") ||
            pkg.contains("phone") ||
            pkg.contains("call") ||
            pkg.contains("telegram") ||
            pkg.contains("signal") ||
            pkg.contains("teams") ||
            pkg.contains("meet") ||
            pkg.contains("zoom")
        val rawCallType = notification.extras?.getInt("android.callType", -1) ?: -1
        if (rawCallType in 1..3) return true
        if (!isKnownCallPkg) return false
        if (notification.category == Notification.CATEGORY_CALL) return true

        val hasCallStyle = notification.extras?.containsKey("android.callPerson") == true ||
            notification.extras?.containsKey("android.callType") == true
        if (hasCallStyle) return true

        return notification.actions?.any { action ->
            val label = action.title?.toString()?.lowercase(Locale.getDefault()) ?: ""
            label.contains("atender") ||
                label.contains("recusar") ||
                label.contains("rejeitar") ||
                label.contains("desligar") ||
                label.contains("answer") ||
                label.contains("decline") ||
                label.contains("reject") ||
                label.contains("hang up") ||
                label.contains("end call")
        } == true
    }

    private fun extractCallStateAndCaller(
        notification: Notification,
        extras: Bundle,
        pkg: String,
        bleManager: BajajBleManager
    ): Pair<Int, String>? {
        val actionLabels = notification.actions?.mapNotNull {
            it.title?.toString()?.lowercase(Locale.getDefault())
        } ?: emptyList()

        val rawCallType = extras.getInt("android.callType", -1)
        val isRealCallStyle = (rawCallType in 1..3) || notification.category == Notification.CATEGORY_CALL

        val hasAnswerAction = actionLabels.any {
            it.contains("atender") || it.contains("answer") || it.contains("aceitar") || it.contains("accept")
        }
        val hasEndOnlyAction = !hasAnswerAction && actionLabels.any {
            it.contains("desligar") || it.contains("encerrar") || it.contains("hang up") ||
                it.contains("end call") ||
                (isRealCallStyle && (it.contains("silenciar") || it.contains("mute") ||
                    it.contains("speaker") || it.contains("alto-falante")))
        }

        val textLower = (
            extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
                ?: extras.getCharSequence("android.text")?.toString()
                ?: ""
            ).lowercase(Locale.getDefault())

        // Notification.CallStyle: CALL_TYPE_INCOMING = 1, CALL_TYPE_ONGOING = 2, CALL_TYPE_SCREENING = 3
        val callState = when {
            hasAnswerAction || rawCallType == 1 || textLower.contains("recebida") || textLower.contains("incoming") || textLower.contains("tocando") ->
                BajajProtocol.CALL_INCOMING
            hasEndOnlyAction || rawCallType == 2 || textLower.contains("em andamento") || textLower.contains("ongoing") ||
                (isRealCallStyle && "\\b\\d{1,2}:\\d{2}\\b".toRegex().containsMatchIn(textLower)) ->
                BajajProtocol.CALL_ACTIVE
            notification.category == Notification.CATEGORY_CALL ->
                BajajProtocol.CALL_INCOMING
            else -> return null
        }

        if (callState == BajajProtocol.CALL_INCOMING) {
            val declineAction = notification.actions?.firstOrNull { action ->
                val label = action.title?.toString()?.lowercase(Locale.getDefault()) ?: ""
                label.contains("recusar") || label.contains("rejeitar") || label.contains("decline") ||
                    label.contains("reject") || label.contains("desligar") || label.contains("hang up")
            }
            if (declineAction != null) {
                lastCallDeclineIntent = declineAction.actionIntent
            }
        }

        val conversationTitle = extras.getCharSequence("android.conversationTitle")?.toString()?.trim()
        val isGroupCall = extras.getBoolean(Notification.EXTRA_IS_GROUP_CONVERSATION, false) ||
            !conversationTitle.isNullOrBlank() ||
            textLower.contains("grupo") ||
            textLower.contains("group")

        val candidates = mutableListOf<String>()
        val callPersonName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            extras.getParcelable("android.callPerson", Person::class.java)?.name?.toString()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            @Suppress("DEPRECATION")
            (extras.get("android.callPerson") as? Person)?.name?.toString()
        } else {
            null
        }

        if (isGroupCall) {
            conversationTitle?.let { candidates.add(it) }
            extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.let { candidates.add(it) }
            extras.getCharSequence(Notification.EXTRA_TITLE_BIG)?.toString()?.let { candidates.add(it) }
            extras.getCharSequence("android.title")?.toString()?.let { candidates.add(it) }
            callPersonName?.let { candidates.add(it) }
        } else {
            extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.let { candidates.add(it) }
            callPersonName?.let { candidates.add(it) }
            extras.getCharSequence(Notification.EXTRA_TITLE_BIG)?.toString()?.let { candidates.add(it) }
            conversationTitle?.let { candidates.add(it) }
            extras.getCharSequence("android.title")?.toString()?.let { candidates.add(it) }
        }
        extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.let { candidates.add(it) }
        extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()?.let { candidates.add(it) }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            extras.getParcelableArrayList("android.people.list", Person::class.java)?.forEach { person ->
                person?.name?.toString()?.let { candidates.add(it) }
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            @Suppress("DEPRECATION")
            val people = extras.getParcelableArrayList<Person>("android.people.list")
            people?.forEach { person ->
                person?.name?.toString()?.let { candidates.add(it) }
            }
        }

        notification.tickerText?.toString()?.let { candidates.add(it) }

        val bestCandidate = candidates
            .map { stripCallPrefix(cleanCandidateText(it)) }
            .firstOrNull { !isGenericCallPlaceholder(it, pkg) }
            ?: ""

        val resolved = if (bestCandidate.isNotEmpty() && looksLikePhoneNumber(bestCandidate)) {
            bleManager.resolveContactNameIfPossible(bestCandidate) ?: bestCandidate
        } else {
            bestCandidate
        }

        return callState to resolved
    }

    private fun stripCallPrefix(text: String): String {
        val prefixes = listOf(
            "chamada recebida de ",
            "ligação recebida de ",
            "ligacao recebida de ",
            "chamada de voz de ",
            "chamada de vídeo de ",
            "chamada de video de ",
            "chamada de ",
            "ligação de ",
            "ligacao de ",
            "incoming call from ",
            "voice call from ",
            "video call from ",
            "call from "
        )
        val low = text.lowercase(Locale.getDefault())
        for (prefix in prefixes) {
            if (low.startsWith(prefix) && text.length > prefix.length) {
                return text.substring(prefix.length).trim()
            }
        }
        return text
    }

    private fun cleanCandidateText(raw: String): String {
        return raw.replace("[\\p{So}\\p{Cn}\\p{Cf}]".toRegex(), "")
            .replace("\\s+".toRegex(), " ")
            .trim()
    }

    private fun looksLikePhoneNumber(text: String): Boolean {
        val digits = text.count { it.isDigit() }
        return digits >= 6 && text.all { it.isDigit() || it in setOf('+', '-', ' ', '(', ')') }
    }

    private fun isGenericCallPlaceholder(text: String, pkg: String): Boolean {
        if (text.isBlank()) return true
        val norm = GoogleMapsNotificationParser.normalizeForMatch(text)
        if (norm == "whatsapp" || norm == "whatsapp business" || norm == "telefone" ||
            norm == "phone" || norm == "voce" || norm == "you" || norm == "me" ||
            norm == "samsung" || norm == "android"
        ) return true
        if ("^\\d{1,2}:\\d{2}(:\\d{2})?$".toRegex().matches(norm)) return true
        val genericPhrases = listOf(
            "chamada de voz em grupo",
            "chamada de video em grupo",
            "chamada em grupo",
            "chamada do whatsapp",
            "ligacao do whatsapp",
            "recebendo chamada",
            "em chamada",
            "chamada de voz",
            "chamada de video",
            "chamada recebida",
            "chamada em andamento",
            "chamada em espera",
            "chamada ativa",
            "chamada perdida",
            "chamada criptografada",
            "ligacao de voz",
            "ligacao de video",
            "ligacao recebida",
            "ligacao em andamento",
            "criptografada de ponta a ponta",
            "end-to-end encrypted",
            "group voice call",
            "group video call",
            "group call",
            "incoming call",
            "incoming voice call",
            "incoming video call",
            "whatsapp voice call",
            "whatsapp video call",
            "voice call",
            "video call",
            "ongoing call",
            "calling",
            "ringing",
            "tocando",
            "chamando"
        )
        if (genericPhrases.any { norm == it || norm.startsWith("$it ") || norm.startsWith("$it •") || norm.contains(it) }) {
            return true
        }
        return pkg.contains("whatsapp") && (norm.contains("whatsapp") && (norm.contains("chamada") || norm.contains("ligacao") || norm.contains("call")))
    }

    private fun handleMapsNavigationNotification(
        notification: Notification,
        extras: Bundle,
        bleManager: BajajBleManager
    ) {
        val title = (
            extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
                ?: extras.getCharSequence(Notification.EXTRA_TITLE_BIG)?.toString()
                ?: extras.getCharSequence("android.title")?.toString()
                ?: ""
            ).trim()
        val text = (
            extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
                ?: extras.getCharSequence("android.text")?.toString()
                ?: ""
            ).trim()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim() ?: ""
        val subTextRaw = (
            extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()
                ?: extras.getCharSequence("android.subText")?.toString()
                ?: ""
            ).trim()
        val summaryText = extras.getCharSequence(Notification.EXTRA_SUMMARY_TEXT)?.toString()?.trim() ?: ""
        val subText = subTextRaw.ifEmpty { summaryText }
        val infoText = extras.getCharSequence(Notification.EXTRA_INFO_TEXT)?.toString()?.trim() ?: ""
        val baseTextLines = extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
            ?.mapNotNull { it?.toString()?.trim() }
            ?.filter { it.isNotEmpty() }
            ?: emptyList()
        val shortCriticalText = extras.getCharSequence("android.shortCriticalText")?.toString()?.trim().orEmpty()
        val remoteViewsTexts = if (subText.isBlank() || GoogleMapsNotificationParser.parseDistanceMeters(subText) == null) {
            extractRemoteViewsTexts(notification)
        } else {
            emptyList()
        }
        val summaryExtraLines = (listOf(shortCriticalText).filter { it.isNotEmpty() } + remoteViewsTexts).distinct()

        val isOngoingOrNav = (notification.flags and Notification.FLAG_ONGOING_EVENT) != 0 ||
            (notification.flags and Notification.FLAG_NO_CLEAR) != 0 ||
            (notification.flags and Notification.FLAG_FOREGROUND_SERVICE) != 0 ||
            notification.category == Notification.CATEGORY_NAVIGATION

        if (getPrefs().isMapsRoadAlertsEnabled()) {
            GoogleMapsNotificationParser.detectRoadAlert(
                title = title,
                text = text,
                subText = subText,
                bigText = bigText,
                textLines = baseTextLines,
                infoText = infoText
            )?.let { roadAlert ->
                dispatchRoadAlertDeduped(roadAlert, bleManager)
            }
        }

        if (!isOngoingOrNav) {
            DebugLogManager.log("MAPS", "Skipped non-ongoing TBT/icon parse: t='$title' x='$text'")
            if (isMapsRouteActive && !hasActiveGoogleMapsNotification()) {
                resetMapsSession()
                bleManager.onMapsNotificationCleared()
            }
            return
        }

        if (!isMapsRouteActive && subText.isBlank() && shortCriticalText.isBlank() &&
            GoogleMapsNotificationParser.isAmbientSummaryOnly(title, text, bigText)
        ) {
            DebugLogManager.log("MAPS", "Skipped ambient-only: t='$title' x='$text' b='$bigText'")
            return
        }

        val isCounterClockwise = getPrefs().isRoundaboutCounterClockwise()
        val iconManeuver = GoogleMapsIconParser.extractManeuverFromNotification(
            notification = notification,
            extras = extras,
            context = this,
            counterClockwise = isCounterClockwise
        )

        val parsed = GoogleMapsNotificationParser.parse(
            title = title,
            text = text,
            subText = subText,
            bigText = bigText,
            textLines = baseTextLines,
            infoText = infoText,
            fallbackTurnDistanceMeters = if (isMapsRouteActive) lastMapsTurnDistanceMeters else null,
            fallbackTotalDistanceMeters = if (isMapsRouteActive) lastMapsTotalDistanceMeters else null,
            fallbackSolidManeuver = if (isMapsRouteActive) lastMapsSolidManeuver else null,
            fallbackRoundaboutExit = if (isMapsRouteActive) lastMapsRoundaboutExit else 0,
            provider = NavProvider.GOOGLE_MAPS,
            roundaboutCounterClockwise = isCounterClockwise,
            useAngularRoundaboutSpokes = getPrefs().getBikeClusterProfile().usesAngularRoundaboutSpokes,
            iconManeuverCode = iconManeuver?.maneuverCode,
            iconRoundaboutExit = iconManeuver?.roundaboutExit ?: 0,
            iconConfidenceScore = iconManeuver?.confidenceScore ?: 0f,
            summaryExtraLines = summaryExtraLines,
            shortCriticalText = shortCriticalText
        ) ?: run {
            DebugLogManager.log(
                "MAPS",
                "Parsed=null t='$title' x='$text' s='$subText' b='$bigText' sc='$shortCriticalText' ic=${iconManeuver?.source ?: "none"}"
            )
            if (isMapsRouteActive && !isOngoingOrNav && !hasActiveGoogleMapsNotification()) {
                resetMapsSession()
                bleManager.onMapsNotificationCleared()
            }
            return
        }

        if (!parsed.isArrival && !isOngoingOrNav && (!parsed.isTurnDistanceExact || parsed.isAmbientStatusOnly)) {
            DebugLogManager.log(
                "MAPS",
                "Ignored non-ongoing/ambient: t='$title' x='$text' s='$subText' exact=${parsed.isTurnDistanceExact} ambient=${parsed.isAmbientStatusOnly}"
            )
            if (isMapsRouteActive && !hasActiveGoogleMapsNotification()) {
                resetMapsSession()
                bleManager.onMapsNotificationCleared()
            }
            return
        }

        isMapsRouteActive = true
        lastMapsTurnDistanceMeters = parsed.distanceMeters
        lastMapsTotalDistanceMeters = if (parsed.hasRealTotalDistance && parsed.totalDistanceMeters >= 0) {
            parsed.totalDistanceMeters
        } else {
            null
        }
        lastMapsSolidManeuver = parsed.solidManeuverCode
        lastMapsRoundaboutExit = parsed.roundaboutExit

        val mapsDebugLine =
            "dist=${parsed.distanceMeters}m etd=${parsed.totalDistanceMeters}m code=${parsed.maneuverCode.toInt().toChar()} exit=${parsed.roundaboutExit} arrival=${parsed.isArrival} street='${parsed.displayStreetText}' raw=[t='$title'|x='$text'|s='$subText'|b='$bigText'|sc='$shortCriticalText'|ic='${iconManeuver?.source ?: "none"}'(${String.format(Locale.US, "%.2f", iconManeuver?.confidenceScore ?: 0f)})]"
        Log.d(TAG, "Google Maps TBT: $mapsDebugLine")
        DebugLogManager.log("MAPS", mapsDebugLine)

        bleManager.onMapsNavigationAnchor(parsed, NavProvider.GOOGLE_MAPS)
    }

    @Suppress("DEPRECATION")
    private fun extractRemoteViewsTexts(notification: Notification): List<String> {
        val viewsList = listOfNotNull(notification.bigContentView, notification.contentView)
        if (viewsList.isEmpty()) return emptyList()
        val collected = mutableListOf<String>()
        val targetContext = runCatching {
            createPackageContext(MAPS_PACKAGE, Context.CONTEXT_IGNORE_SECURITY)
        }.getOrElse { this }
        val dummyParent = android.widget.FrameLayout(this)
        val ignoredButtons = setOf(
            "sair",
            "sair da navegacao",
            "exit",
            "exit navigation",
            "stop",
            "parar",
            "silenciar",
            "mudo",
            "mute",
            "recentralizar",
            "re-center"
        )

        fun walkView(v: android.view.View) {
            if (v is android.widget.Button) return
            if (v is android.widget.TextView) {
                val txt = v.text?.toString()?.trim().orEmpty()
                if (txt.isNotEmpty() && !ignoredButtons.contains(GoogleMapsNotificationParser.normalizeForMatch(txt))) {
                    collected.add(txt)
                }
            } else if (v is android.view.ViewGroup) {
                for (i in 0 until v.childCount) {
                    walkView(v.getChildAt(i))
                }
            }
        }

        for (rv in viewsList) {
            runCatching {
                val inflated = rv.apply(targetContext, dummyParent)
                walkView(inflated)
            }
        }
        return collected.distinct()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        try {
            handleNotificationRemovedInternal(sbn)
        } catch (t: Throwable) {
            DebugLogManager.logError("ERROR", "Listener onNotificationRemoved pkg=${sbn?.packageName}", t)
        }
    }

    private fun handleNotificationRemovedInternal(sbn: StatusBarNotification?) {
        val pkg = sbn?.packageName ?: return
        val notification = sbn.notification ?: return
        val bleManager = appOrNull()?.bleManager ?: return

        val key = sbn.key
        val fallbackKey = key ?: "$pkg:${sbn.id}"
        activeAlertSignatures.remove(fallbackKey)
        val wasMonitoredKey = activeMonitoredAlertKeys.remove(fallbackKey)
        val wasTrackedCall = activeCallKeys.remove(fallbackKey) ||
            (key != null && activeCallKeys.remove(key)) ||
            (notification.category == Notification.CATEGORY_CALL &&
                (CALL_PACKAGES.contains(pkg) || pkg.contains("incallui") || pkg.contains("dialer") || pkg.contains("telecom")))

        if (wasTrackedCall && (activeCallKeys.isEmpty() || !hasActiveCallNotifications())) {
            activeCallKeys.clear()
            lastCallDeclineIntent = null
            bleManager.updateNotificationCallState(
                active = false,
                callState = BajajProtocol.CALL_NO_CALL,
                callerCandidate = "",
                sourceLabel = ""
            )
            return
        }

        val prefs = getPrefs()
        val wasMissedCallKey = activeMissedCallKeys.remove(fallbackKey)
        val removedTitle = notification.extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val removedText = notification.extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        if (wasMissedCallKey || isMissedCallNotification(removedTitle, removedText)) {
            if (!hasActiveMissedCallNotifications()) {
                activeMissedCallKeys.clear()
                bleManager.clearMissedCallIfActive()
            }
        }

        if (wasMonitoredKey || prefs.isPackageSelectedForAlerts(pkg)) {
            if (!hasActiveMonitoredAppNotifications(prefs)) {
                activeMonitoredAlertKeys.clear()
                bleManager.clearSmartAppAlertsIfActive()
            }
        }

        if (pkg != MAPS_PACKAGE) return
        if ((notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) {
            return
        }
        if (hasActiveGoogleMapsNotification()) {
            return
        }

        val wasSessionActive = isMapsRouteActive
        resetMapsSession()
        if (wasSessionActive) {
            bleManager.onMapsNotificationCleared()
        }
    }

    private fun hasActiveGoogleMapsNotification(): Boolean {
        return try {
            activeNotifications?.any { active ->
                if (active.packageName != MAPS_PACKAGE) return@any false
                val n = active.notification ?: return@any false
                if ((n.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return@any false
                val isNavFlag = (n.flags and Notification.FLAG_ONGOING_EVENT) != 0 ||
                    (n.flags and Notification.FLAG_NO_CLEAR) != 0 ||
                    (n.flags and Notification.FLAG_FOREGROUND_SERVICE) != 0 ||
                    n.category == Notification.CATEGORY_NAVIGATION
                if (!isNavFlag) return@any false
                val ex = n.extras ?: return@any true
                val t = ex.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
                val x = ex.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
                val b = ex.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim().orEmpty()
                !GoogleMapsNotificationParser.isAmbientSummaryOnly(t, x, b)
            } == true
        } catch (_: Exception) {
            false
        }
    }

    private fun resetMapsSession() {
        isMapsRouteActive = false
        lastMapsTurnDistanceMeters = null
        lastMapsTotalDistanceMeters = null
        lastMapsSolidManeuver = null
        lastMapsRoundaboutExit = 0
    }

    private fun resolveAppLabel(pkg: String): String {
        return try {
            val info = packageManager.getApplicationInfo(pkg, 0)
            packageManager.getApplicationLabel(info)?.toString()?.trim().orEmpty().ifBlank { pkg }
        } catch (_: Exception) {
            pkg
        }
    }

    private fun hasActiveCallNotifications(): Boolean {
        return try {
            activeNotifications?.any { active ->
                isCallCandidate(active.packageName, active.notification)
            } == true
        } catch (_: Exception) {
            false
        }
    }

    private fun cleanGroupMessageCountSuffix(title: String): String {
        if (title.isBlank()) return ""
        return title.replace("\\s*\\(\\d+\\s+(?:mensagens|novas\\s+mensagens|messages|new\\s+messages)\\)\\s*$".toRegex(RegexOption.IGNORE_CASE), "")
            .trim()
    }

    private fun isMessageCountSummaryText(text: String): Boolean {
        val norm = GoogleMapsNotificationParser.normalizeForMatch(text)
        return norm.matches("^\\d+\\s+(?:novas\\s+mensagens|mensagens|new\\s+messages|messages).*$".toRegex())
    }

    @Suppress("DEPRECATION")
    private fun extractLatestMessagingStyleText(extras: Bundle): Pair<String, String>? {
        val parcelables = extras.getParcelableArray(Notification.EXTRA_MESSAGES) ?: return null
        if (parcelables.isEmpty()) return null
        val lastBundle = parcelables.lastOrNull() as? Bundle ?: return null
        val msgBody = lastBundle.getCharSequence("text")?.toString()?.trim().orEmpty()
        if (msgBody.isEmpty()) return null
        val senderPerson = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            lastBundle.getParcelable("sender_person", Person::class.java)?.name?.toString()?.trim()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            (lastBundle.get("sender_person") as? Person)?.name?.toString()?.trim()
        } else {
            null
        }
        val sender = senderPerson?.takeIf { it.isNotEmpty() }
            ?: lastBundle.getCharSequence("sender")?.toString()?.trim().orEmpty()
        return sender to msgBody
    }

    private fun isValidMessageAlert(title: String, text: String): Boolean {
        if (title.isEmpty() && text.isEmpty()) return false
        val normTitle = GoogleMapsNotificationParser.normalizeForMatch(title)
        val normText = GoogleMapsNotificationParser.normalizeForMatch(text)
        if (normText.matches("^\\d+\\s+(?:novas\\s+mensagens|mensagens|new\\s+messages).*$".toRegex())) {
            return false
        }
        if (normTitle.matches("^\\d+\\s+(?:conversas|chats).*$".toRegex())) {
            return false
        }
        val noisyStatus = listOf(
            "verificando novas mensagens",
            "checking for new messages",
            "fazendo backup",
            "backing up",
            "whatsapp web",
            "dispositivos conectados",
            "linked devices",
            "carregando mensagens",
            "loading messages",
            "conectado",
            "voce apagou esta mensagem",
            "mensagem apagada"
        )
        if (noisyStatus.any { normText.contains(it) || normTitle == it }) {
            return false
        }
        return true
    }

    private fun isMissedCallNotification(title: String, text: String): Boolean {
        val norm = GoogleMapsNotificationParser.normalizeForMatch("$title $text")
        if (norm.isBlank()) return false
        return norm.contains("chamada perdida") ||
            norm.contains("chamadas perdidas") ||
            norm.contains("ligacao perdida") ||
            norm.contains("ligacoes perdidas") ||
            norm.contains("missed call") ||
            norm.contains("missed voice call") ||
            norm.contains("missed video call")
    }

    private fun hasActiveMissedCallNotifications(): Boolean {
        return try {
            activeNotifications?.any { active ->
                val ex = active.notification?.extras ?: return@any false
                val t = ex.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
                val x = ex.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
                isMissedCallNotification(t, x)
            } == true
        } catch (_: Exception) {
            false
        }
    }

    private fun hasActiveMonitoredAppNotifications(prefs: AppPreferences): Boolean {
        val selectedPkgs = prefs.getSelectedNotificationPackages()
        if (selectedPkgs.isEmpty()) return false
        return try {
            activeNotifications?.any { active ->
                val pkg = active.packageName ?: return@any false
                if (!selectedPkgs.contains(pkg)) return@any false
                val n = active.notification ?: return@any false
                if ((n.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return@any false
                val isOngoing = (n.flags and Notification.FLAG_ONGOING_EVENT) != 0 ||
                    (n.flags and Notification.FLAG_FOREGROUND_SERVICE) != 0
                if (isOngoing) return@any false
                n.category != Notification.CATEGORY_CALL
            } == true
        } catch (_: Exception) {
            false
        }
    }

    private fun dispatchRoadAlertDeduped(
        roadAlert: ParsedMapsRoadAlert,
        bleManager: BajajBleManager
    ) {
        val now = System.currentTimeMillis()
        val key = "${roadAlert.type.name}:${roadAlert.rawSnippet.trim().take(48).lowercase(Locale.US)}"
        val lastSent = recentRoadAlertTimestamps[key]
        if (lastSent != null && (now - lastSent) < 12_000L) {
            return
        }
        recentRoadAlertTimestamps[key] = now
        if (recentRoadAlertTimestamps.size > 32) {
            val oldest = recentRoadAlertTimestamps.keys.firstOrNull()
            if (oldest != null) recentRoadAlertTimestamps.remove(oldest)
        }
        Log.d(TAG, "Maps road alert -> breve chamada no painel: ${roadAlert.panelMessage} (raw='${roadAlert.rawSnippet}')")
        bleManager.sendRoadAlertAsBriefCall(roadAlert.panelMessage)
    }

    private fun dispatchAlertDeduped(
        pkg: String,
        contentSig: String,
        appLabel: String,
        title: String,
        text: String,
        bleManager: BajajBleManager
    ) {
        val now = System.currentTimeMillis()
        val lastSent = recentAlertTimestamps[contentSig]
        if (lastSent != null && (now - lastSent) < 8000L) {
            return
        }
        recentAlertTimestamps[contentSig] = now
        if (recentAlertTimestamps.size > 32) {
            val oldest = recentAlertTimestamps.keys.firstOrNull()
            if (oldest != null) recentAlertTimestamps.remove(oldest)
        }
        bleManager.sendSmartAppAlert(appLabel, title, text, pkg)
    }
}
