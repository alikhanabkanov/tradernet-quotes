package com.abkanov.quotes.data

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonArray
import kotlinx.serialization.json.buildJsonArray
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.io.IOException
import javax.inject.Inject

sealed interface SocketEvent {
    data object Connected : SocketEvent
    data class Update(val update: QuoteUpdate) : SocketEvent
}

/** A single connection session. The flow fails when the connection drops. */
fun interface QuotesSource {
    fun connect(tickers: List<String>): Flow<SocketEvent>
}

class TradernetQuotesSource @Inject constructor(
    private val client: OkHttpClient,
) : QuotesSource {

    override fun connect(tickers: List<String>): Flow<SocketEvent> = callbackFlow {
        val request = Request.Builder().url(SOCKET_URL).build()
        val socket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                webSocket.send(subscribeFrame(tickers))
                trySend(SocketEvent.Connected)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                QuoteMessageParser.parse(text)?.let { trySend(SocketEvent.Update(it)) }
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(NORMAL_CLOSURE, null)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                close(IOException("Socket closed by server: $code $reason"))
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                close(t)
            }
        })
        awaitClose { socket.close(NORMAL_CLOSURE, null) }
    }.buffer(Channel.UNLIMITED)

    companion object {
        const val SOCKET_URL = "wss://wss.tradernet.com"
        private const val NORMAL_CLOSURE = 1000

        fun subscribeFrame(tickers: List<String>): String = buildJsonArray {
            add("quotes")
            addJsonArray { tickers.forEach { add(it) } }
        }.toString()
    }
}
