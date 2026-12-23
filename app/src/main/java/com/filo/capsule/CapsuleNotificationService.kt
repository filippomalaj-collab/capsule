package com.filo.capsule

import android.app.Notification
import android.content.ComponentName
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class CapsuleNotificationService : NotificationListenerService() {

    private val navApps = setOf("com.google.android.apps.maps")
    private val clockApps = setOf(
        "com.google.android.deskclock",
        "com.android.deskclock",
        "com.sec.android.app.clockpackage"
    )

    private var msm: MediaSessionManager? = null
    private var current: MediaController? = null

    private val callback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) = publish()
        override fun onPlaybackStateChanged(state: PlaybackState?) = publish()
        override fun onSessionDestroyed() {
            try { pick(msm?.getActiveSessions(component())) } catch (_: Exception) {}
        }
    }

    private val sessionsListener =
        MediaSessionManager.OnActiveSessionsChangedListener { pick(it) }

    private fun component() = ComponentName(this, CapsuleNotificationService::class.java)

    override fun onListenerConnected() {
        msm = getSystemService(MediaSessionManager::class.java)
        try {
            msm?.addOnActiveSessionsChangedListener(sessionsListener, component())
            pick(msm?.getActiveSessions(component()))
        } catch (_: Exception) {}
        try {
            activeNotifications?.forEach { handle(it, false) }
        } catch (_: Exception) {}
    }

    override fun onListenerDisconnected() {
        try { msm?.removeOnActiveSessionsChangedListener(sessionsListener) } catch (_: Exception) {}
        current?.unregisterCallback(callback)
        current = null
    }

    private fun pick(list: List<MediaController>?) {
        val chosen = list?.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING }
            ?: list?.firstOrNull()
        if (chosen?.sessionToken != current?.sessionToken) {
            current?.unregisterCallback(callback)
            current = chosen
            chosen?.registerCallback(callback)
        }
        CapsuleState.controller = chosen
        publish()
    }

    private fun publish() {
        val c = current
        val md = c?.metadata
        val title = md?.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty()
        if (c == null || md == null || title.isBlank()) {
            CapsuleState.media = null
            return
        }
        val artist = md.getString(MediaMetadata.METADATA_KEY_ARTIST).orEmpty()
        val art = md.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: md.getBitmap(MediaMetadata.METADATA_KEY_ART)
        val playing = c.playbackState?.state == PlaybackState.STATE_PLAYING
        CapsuleState.media = MediaInfo(title, artist, art, playing)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) = handle(sbn, false)

    override fun onNotificationRemoved(sbn: StatusBarNotification) = handle(sbn, true)

    private fun handle(sbn: StatusBarNotification, removed: Boolean) {
        val pkg = sbn.packageName
        val isNav = pkg in navApps
        val isClock = pkg in clockApps
        if (!isNav && !isClock) return

        if (removed) {
            if (isNav) CapsuleState.nav = null else CapsuleState.timer = null
            return
        }
        val n = sbn.notification
        if (n.flags and Notification.FLAG_ONGOING_EVENT == 0) return
        val title = n.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = n.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val info = TextInfo(title, text)
        if (isNav) CapsuleState.nav = info else CapsuleState.timer = info
    }
}
