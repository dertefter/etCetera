package com.dertefter.data.repository

import android.util.Log
import com.dertefter.data.datasource.local.LocalDataSource
import com.dertefter.data.dto.messenger.MessageDto
import com.dertefter.data.dto.messenger.WebSocketEventDto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.atomic.AtomicBoolean

class MessengerWebSocketManager(
    private val okHttpClient: OkHttpClient,
    private val localDataSource: LocalDataSource,
    private val json: Json,
    private val onMessageReceived: (chatId: String, message: MessageDto) -> Unit = { _, _ -> },
    private val onMessagesReadReceived: (chatId: String, userId: String, lastReadMessageId: String) -> Unit = { _, _, _ -> },
    private val onPresenceReceived: (userId: String, isOnline: Boolean) -> Unit = { _, _ -> }
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var webSocket: WebSocket? = null
    private val isConnected = AtomicBoolean(false)
    private var pingJob: kotlinx.coroutines.Job? = null

    fun connect() {
        if (isConnected.get()) return
        val request = Request.Builder()
            .url("wss://xn--d1ah4a.com/api/v1/messenger/ws?capabilities=chat_settings_v2")
            .build()

        webSocket = okHttpClient.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                isConnected.set(true)
                Log.d("MessengerWS", "Connected to messenger websocket")
                startPingLoop()
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    if (text == "pong") return
                    val event = json.decodeFromString<WebSocketEventDto>(text)
                    when (event.type) {
                        "new_messages", "own_messages" -> {
                            event.chatId?.let { chatId ->
                                event.messages?.forEach { msg ->
                                    scope.launch {
                                        localDataSource.saveMessage(msg, chatId)
                                        onMessageReceived(chatId, msg)
                                    }
                                }
                            }
                        }
                        "messages_read" -> {
                            val chatId = event.chatId
                            val userId = event.userId
                            val lastReadMessage = event.lastReadMessage
                            if (chatId != null && userId != null && lastReadMessage != null) {
                                scope.launch {
                                    onMessagesReadReceived(chatId, userId, lastReadMessage)
                                }
                            }
                        }
                        "presence" -> {
                            val userId = event.userId
                            val online = event.online
                            if (userId != null && online != null) {
                                scope.launch {
                                    localDataSource.updateUserOnline(userId, online)
                                    onPresenceReceived(userId, online)
                                }
                            }
                        }
                        else -> {
                            // Other events
                        }
                    }
                } catch (e: Exception) {
                    Log.e("MessengerWS", "Failed to parse websocket message: $text", e)
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                isConnected.set(false)
                stopPingLoop()
                Log.e("MessengerWS", "WebSocket failure, reconnecting...", t)
                reconnect()
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                isConnected.set(false)
                stopPingLoop()
                Log.d("MessengerWS", "WebSocket closed: $reason")
                reconnect()
            }
        })
    }

    private fun startPingLoop() {
        stopPingLoop()
        pingJob = scope.launch {
            while (isActive && isConnected.get()) {
                delay(10_000)
                webSocket?.send("ping")
            }
        }
    }

    private fun stopPingLoop() {
        pingJob?.cancel()
        pingJob = null
    }

    private fun reconnect() {
        scope.launch {
            delay(5_000)
            if (!isConnected.get()) {
                connect()
            }
        }
    }

    fun disconnect() {
        stopPingLoop()
        isConnected.set(false)
        webSocket?.close(1000, "Client disconnecting")
        webSocket = null
    }
}
