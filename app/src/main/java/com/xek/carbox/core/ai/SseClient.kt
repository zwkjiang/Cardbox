package com.xek.carbox.core.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.sse.EventSource
import okhttp3.sse.EventSourceListener
import okhttp3.sse.EventSources
import okio.IOException
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit


class SseClient(
    private val apikey: String
) {
    private val client  = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.SECONDS)
        .build()


    fun chat(prompt: String): Flow<String> = callbackFlow {
        val payload = JSONObject().apply {
            put("model", "deepseek-chat")
            put("stream", true)
            put("messages", JSONArray().put(JSONObject().apply {
                put("role", "user")
                put("content", prompt)
            }))
        }.toString()

        val request = Request.Builder()
            .url("https://api.deepseek.com/chat/completions")
            .addHeader("Authorization", "Bearer $apikey")
            .addHeader("Content-Type", "application/json")
            .addHeader("Accept", "text/event-stream")     // ★ 少了就退化成一次性返回
            .post(payload.toRequestBody("application/json".toMediaType()))
            .build()

        val listener = object : EventSourceListener() {
            override fun onEvent(
                eventSource: EventSource,
                id: String?,
                type: String?,
                data: String
            ) {
                android.util.Log.d("SSE", "原始数据: $data")
                if (data == "[DONE]") {          // ★ 不处理流永远不结束
                    close()
                    return
                }
                runCatching {
                    val content = JSONObject(data)
                        .getJSONArray("choices")
                        .getJSONObject(0)
                        .optJSONObject("delta")
                        ?.optString("content")
                    if (!content.isNullOrEmpty()) trySend(content)
                }
            }

            override fun onFailure(
                eventSource: EventSource,
                t: Throwable?,
                response: Response?
            ) {
                close(t ?: IOException("HTTP ${response?.code}"))
            }

            override fun onClosed(eventSource: EventSource) {
                close()
            }
        }

        val source = EventSources.createFactory(client).newEventSource(request, listener)
        awaitClose { source.cancel() }            // ★ 不写就连接泄漏
    }.flowOn(Dispatchers.IO)
}