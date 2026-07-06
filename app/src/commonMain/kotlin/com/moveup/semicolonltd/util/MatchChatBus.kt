package com.moveup.semicolonltd.util

import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * A simple event bus to handle real-time chat messages via FCM while
 * the match details screen is active.
 */
object MatchChatBus {
    // Stores the ID of the match currently being viewed the foreground
    var currentActiveMatchId: String? = null

    private val _newMessages = MutableSharedFlow<RemoteMessage>(extraBufferCapacity = 10)
    val newMessages = _newMessages.asSharedFlow()

    fun emitMessage(message: RemoteMessage) {
        _newMessages.tryEmit(message)
    }
}
