package com.moveup.semicolonltd.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.moveup.semicolonltd.R
import com.moveup.semicolonltd.MainActivity

class MoveUpFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "Refreshed token: $token")
        // TODO: Send this token to your backend via API here
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Log.d(TAG, "From: ${remoteMessage.from}")

        val data = remoteMessage.data
        if (data.isNotEmpty()) {
            Log.d(TAG, "Message data payload: $data")
        }

        val type        = data["type"] ?: ""
        val matchId     = data["match_id"] ?: ""
        val playgroundId = data["playground_id"] ?: ""
        val title       = data["title"] ?: remoteMessage.notification?.title ?: "MoveUp"
        val body        = data["message"] ?: remoteMessage.notification?.body ?: ""

        // If this is a notification for the active match chat, suppress the system notification
        // and broadcast the message via the MatchChatBus.
        // Assuming your backend sends type="chat" or similar, or just block if matchId matches.
        if (matchId.isNotEmpty() && matchId == com.moveup.semicolonltd.util.MatchChatBus.currentActiveMatchId) {
            Log.d(TAG, "Suppressing Push Notification: User is currently viewing match chat $matchId")
            com.moveup.semicolonltd.util.MatchChatBus.emitMessage(com.moveup.semicolonltd.util.ChatMessage(remoteMessage.data))
            return
        }

        sendNotification(title, body, type, matchId, playgroundId)
    }

    private fun sendNotification(
        title: String,
        messageBody: String,
        type: String,
        matchId: String,
        playgroundId: String
    ) {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra(EXTRA_NOTIFICATION_TYPE, type)
            putExtra(EXTRA_MATCH_ID, matchId)
            putExtra(EXTRA_PLAYGROUND_ID, playgroundId)
        }

        val pendingIntent = PendingIntent.getActivity(
            this, System.currentTimeMillis().toInt(), intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val channelId = "move_up_high_priority_channel"
        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(messageBody)
            .setAutoCancel(true)
            .setSound(defaultSoundUri)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "MoveUp General Notifications",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        notificationManager.notify(System.currentTimeMillis().toInt(), notificationBuilder.build())
    }

    companion object {
        private const val TAG = "MoveUpFCMService"
        const val EXTRA_NOTIFICATION_TYPE = "notification_type"
        const val EXTRA_MATCH_ID          = "match_id"
        const val EXTRA_PLAYGROUND_ID     = "playground_id"
    }
}
