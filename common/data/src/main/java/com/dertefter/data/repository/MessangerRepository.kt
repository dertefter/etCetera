package com.dertefter.data.repository

import android.content.Context
import android.net.Uri
import com.dertefter.data.dto.messenger.ChatDto
import com.dertefter.data.dto.messenger.MessageDto
import com.dertefter.data.dto.messenger.SendMessageResponseDto
import com.jamal_aliev.paginator.cursor.MutableCursorPaginator
import kotlinx.coroutines.flow.Flow

interface MessangerRepository {

    fun getChatsPaginator(): MutableCursorPaginator<String, ChatDto>

    fun getMessagesPaginatorForChat(chatId: String): MutableCursorPaginator<String, MessageDto>

    fun getChat(chatId: String): Flow<ChatDto?>

    suspend fun updateChat(chatId: String): Result<ChatDto>

    suspend fun sendMessage(
        chatId: String,
        text: String,
        replyToId: String? = null,
        attachments: List<String> = emptyList()
    ): Result<SendMessageResponseDto>

    suspend fun uploadMedia(
        context: Context,
        uri: Uri,
        onProgress: (Float) -> Unit = {}
    ): Result<String>

    suspend fun saveMessage(chatId: String, message: MessageDto)

    suspend fun markChatRead(chatId: String, lastReadMessageId: String): Result<com.dertefter.data.dto.messenger.MarkReadResponseDto>

}


/*


{

Запись websocket
URL запроса
wss://xn--d1ah4a.com/api/v1/messenger/ws?capabilities=chat_settings_v2
Метод запроса
GET


  "log": {
    "version": "1.2",
    "creator": {
      "name": "WebInspector",
      "version": "537.36"
    },
    "pages": [
      {
        "startedDateTime": "2026-12-05T15:46:36.197Z",
        "id": "page_4",
        "title": "https://xn--d1ah4a.com/chats/76a01b26-15c7-4cfa-b7e5-1a717fc9edcd",
        "pageTimings": {
          "onContentLoad": 2916.9509999992442,
          "onLoad": 2917.8869999959716
        }
      }
    ],
    "entries": [
      {
        "_initiator": {
          "type": "script",
          "stack": {
            "callFrames": [
              {
                "functionName": "connect",
                "scriptId": "260",
                "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                "lineNumber": 15,
                "columnNumber": 126228
              },
              {
                "functionName": "setToken",
                "scriptId": "260",
                "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                "lineNumber": 15,
                "columnNumber": 125524
              },
              {
                "functionName": "",
                "scriptId": "260",
                "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                "lineNumber": 15,
                "columnNumber": 125337
              },
              {
                "functionName": "Kp",
                "scriptId": "260",
                "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                "lineNumber": 15,
                "columnNumber": 93368
              },
              {
                "functionName": "",
                "scriptId": "260",
                "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                "lineNumber": 422,
                "columnNumber": 262656
              },
              {
                "functionName": "Nx",
                "scriptId": "260",
                "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                "lineNumber": 15,
                "columnNumber": 93212
              }
            ],
            "parent": {
              "description": "await",
              "callFrames": [
                {
                  "functionName": "i",
                  "scriptId": "260",
                  "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                  "lineNumber": 422,
                  "columnNumber": 262485
                },
                {
                  "functionName": "initialize",
                  "scriptId": "260",
                  "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                  "lineNumber": 422,
                  "columnNumber": 266558
                },
                {
                  "functionName": "",
                  "scriptId": "260",
                  "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                  "lineNumber": 15,
                  "columnNumber": 152745
                },
                {
                  "functionName": "th",
                  "scriptId": "260",
                  "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                  "lineNumber": 15,
                  "columnNumber": 32803
                },
                {
                  "functionName": "vT",
                  "scriptId": "260",
                  "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                  "lineNumber": 15,
                  "columnNumber": 31562
                },
                {
                  "functionName": "s",
                  "scriptId": "260",
                  "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                  "lineNumber": 15,
                  "columnNumber": 6795
                }
              ],
              "parent": {
                "description": "setTimeout",
                "callFrames": [
                  {
                    "functionName": "",
                    "scriptId": "260",
                    "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                    "lineNumber": 15,
                    "columnNumber": 23248
                  },
                  {
                    "functionName": "n",
                    "scriptId": "260",
                    "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                    "lineNumber": 15,
                    "columnNumber": 32626
                  },
                  {
                    "functionName": "s",
                    "scriptId": "260",
                    "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                    "lineNumber": 15,
                    "columnNumber": 6795
                  }
                ],
                "parent": {
                  "description": "requestAnimationFrame",
                  "callFrames": [
                    {
                      "functionName": "",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 15,
                      "columnNumber": 23306
                    },
                    {
                      "functionName": "wT",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 15,
                      "columnNumber": 32667
                    },
                    {
                      "functionName": "ht.diffed",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 15,
                      "columnNumber": 32085
                    },
                    {
                      "functionName": "Ee.diffed",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 15,
                      "columnNumber": 40522
                    },
                    {
                      "functionName": "dp",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 1,
                      "columnNumber": 7762
                    },
                    {
                      "functionName": "Cv",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 1,
                      "columnNumber": 2594
                    },
                    {
                      "functionName": "dp",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 1,
                      "columnNumber": 7259
                    },
                    {
                      "functionName": "Cv",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 1,
                      "columnNumber": 2594
                    },
                    {
                      "functionName": "dp",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 1,
                      "columnNumber": 7259
                    },
                    {
                      "functionName": "Cv",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 1,
                      "columnNumber": 2594
                    },
                    {
                      "functionName": "dp",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 1,
                      "columnNumber": 7259
                    },
                    {
                      "functionName": "Cv",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 1,
                      "columnNumber": 2594
                    },
                    {
                      "functionName": "dp",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 1,
                      "columnNumber": 7259
                    },
                    {
                      "functionName": "Cv",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 1,
                      "columnNumber": 2594
                    },
                    {
                      "functionName": "dp",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 1,
                      "columnNumber": 7259
                    },
                    {
                      "functionName": "Cv",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 1,
                      "columnNumber": 2594
                    },
                    {
                      "functionName": "dp",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 1,
                      "columnNumber": 7259
                    },
                    {
                      "functionName": "Cv",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 1,
                      "columnNumber": 2594
                    },
                    {
                      "functionName": "dp",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 1,
                      "columnNumber": 7259
                    },
                    {
                      "functionName": "Cv",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 1,
                      "columnNumber": 2594
                    },
                    {
                      "functionName": "dp",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 1,
                      "columnNumber": 7259
                    },
                    {
                      "functionName": "Ka",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 1,
                      "columnNumber": 10340
                    },
                    {
                      "functionName": "Qw",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 15,
                      "columnNumber": 38504
                    },
                    {
                      "functionName": "render",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 15,
                      "columnNumber": 49406
                    },
                    {
                      "functionName": "",
                      "scriptId": "260",
                      "url": "https://xn--d1ah4a.com/assets/index-3ed444d76091.js",
                      "lineNumber": 424,
                      "columnNumber": 318137
                    }
                  ]
                }
              }
            }
          }
        },
        "_priority": null,
        "_resourceType": "websocket",
        "cache": {},
        "request": {
          "method": "GET",
          "url": "wss://xn--d1ah4a.com/api/v1/messenger/ws?capabilities=chat_settings_v2",
          "httpVersion": "HTTP/1.1",
          "headers": [
            {
              "name": "Upgrade",
              "value": "websocket"
            },
            {
              "name": "Origin",
              "value": "https://xn--d1ah4a.com"
            },
            {
              "name": "Cache-Control",
              "value": "no-cache"
            },
            {
              "name": "Accept-Language",
              "value": "ru,en-US;q=0.9,en;q=0.8,ru-RU;q=0.7"
            },
            {
              "name": "Pragma",
              "value": "no-cache"
            },
            {
              "name": "Connection",
              "value": "Upgrade"
            },
            {
              "name": "Sec-WebSocket-Key",
              "value": "Mkc62ir4cIgpEB/w4DrsBA=="
            },
            {
              "name": "Accept-Encoding",
              "value": "gzip, deflate, br, zstd"
            },
            {
              "name": "User-Agent",
              "value": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36"
            },
            {
              "name": "Sec-WebSocket-Version",
              "value": "13"
            },
            {
              "name": "Sec-WebSocket-Protocol",
              "value": "itd.messenger.v1, bearer.eyJhbGciOiJFZERTQSIsImtpZCI6Imw3azBzcUJSYWVmRVE2V2JiWkhPWVNiZV9SWDRIWDh1MkxXWV9qVnJWVHciLCJ0eXAiOiJKV1QifQ.eyJyb2xlcyI6WyJ1c2VyIl0sInNpZCI6IjVkMDhlNjU3LWQxODItNGZhZi1iNmUxLWIyOWM3MjE0Mzk0MyIsImlzQWN0aXZlIjp0cnVlLCJzdWIiOiI2M2FiMTQ1Yi03MjEwLTQ0ZWItODQ2MC1hZTM2MmMwOGY5NTIiLCJpYXQiOjE3OTY0ODU1OTksImlzcyI6ImF1dGgtc2VydmljZSIsImV4cCI6MTc5NjQ4NjQ5OSwianRpIjoiMTgzYTliMmQtNjYyMi00ZmM3LWIxZmItNWQ0ODEzMjE0ZGVkIn0.KFHUQQpHfZh0fl2-l_uL4Z_F-AeLUpP501N3SABrauF2zzvOwTeXDFBkRvRupHPaCBDpmJoTeuvZDyuAOB_jAg"
            },
            {
              "name": "Host",
              "value": "xn--d1ah4a.com"
            },
            {
              "name": "Sec-WebSocket-Extensions",
              "value": "permessage-deflate; client_max_window_bits"
            }
          ],
          "queryString": [
            {
              "name": "capabilities",
              "value": "chat_settings_v2"
            }
          ],
          "cookies": [],
          "headersSize": 1325,
          "bodySize": 0
        },
        "response": {
          "status": 101,
          "statusText": "Switching Protocols",
          "httpVersion": "HTTP/1.1",
          "headers": [
            {
              "name": "Upgrade",
              "value": "websocket"
            },
            {
              "name": "Content-Security-Policy",
              "value": "default-src 'self'; script-src 'self' 'unsafe-inline' https://captcha.xn--d1ah4a.com https://challenges.cloudflare.com https://mc.yandex.ru https://mc.yandex.com; style-src 'self' 'unsafe-inline' https://fonts.googleapis.com; font-src 'self' https://fonts.gstatic.com; img-src 'self' data: blob: https://*.basemaps.cartocdn.com https://cdn.jsdelivr.net https://*.xn--d1ah4a.com https://mc.yandex.ru https://mc.yandex.com; media-src 'self' blob: https://*.xn--d1ah4a.com; connect-src 'self' https://challenges.cloudflare.com https://*.xn--d1ah4a.com https://mc.yandex.ru wss://mc.yandex.ru https://mc.yandex.com wss://mc.yandex.com; frame-src 'self' https://challenges.cloudflare.com https://captcha.xn--d1ah4a.com; worker-src 'self' blob:;"
            },
            {
              "name": "Cache-Control",
              "value": "private, no-store"
            },
            {
              "name": "Connection",
              "value": "upgrade"
            },
            {
              "name": "X-Content-Type-Options",
              "value": "nosniff"
            },
            {
              "name": "Referrer-Policy",
              "value": "strict-origin-when-cross-origin"
            },
            {
              "name": "Date",
              "value": "Sat, 05 Dec 2026 15:46:40 GMT"
            },
            {
              "name": "X-XSS-Protection",
              "value": "1; mode=block"
            },
            {
              "name": "Sec-WebSocket-Protocol",
              "value": "itd.messenger.v1"
            },
            {
              "name": "Sec-WebSocket-Accept",
              "value": "VwIsNcuXluCL4zy1jSSZGKaqM04="
            },
            {
              "name": "Server",
              "value": "193.233.63.184"
            },
            {
              "name": "X-Frame-Options",
              "value": "SAMEORIGIN"
            }
          ],
          "cookies": [],
          "content": {
            "size": 0,
            "mimeType": "x-unknown",
            "compression": 1177
          },
          "redirectURL": "",
          "headersSize": 1177,
          "bodySize": -1177,
          "_transferSize": 0,
          "_error": null,
          "_fetchedViaServiceWorker": false
        },
        "serverIPAddress": "",
        "startedDateTime": "2026-12-05T15:46:40.118Z",
        "time": 76822.10499999928,
        "timings": {
          "blocked": -1,
          "dns": -1,
          "ssl": -1,
          "connect": -1,
          "send": 0,
          "wait": 76822.10499999928,
          "receive": 0,
          "_blocked_queueing": -1
        },
        "pageref": "page_4",
        "_webSocketMessages": [
          {
            "type": "receive",
            "time": 1796485600.5131352,
            "opcode": 1,
            "data": "{\"type\":\"presence\",\"user_id\":\"cb1d4b52-bca1-42bd-896e-c400e4019f00\",\"online\":false}"
          },
          {
            "type": "receive",
            "time": 1796485600.5172162,
            "opcode": 1,
            "data": "{\"type\":\"presence\",\"user_id\":\"6befaf81-e77b-51ac-be16-9d0ceebaff75\",\"online\":false}"
          },
          {
            "type": "send",
            "time": 1796485605.5127792,
            "opcode": 1,
            "data": "ping"
          },
          {
            "type": "receive",
            "time": 1796485605.7480352,
            "opcode": 1,
            "data": "pong"
          },
          {
            "type": "send",
            "time": 1796485610.5166602,
            "opcode": 1,
            "data": "ping"
          },
          {
            "type": "receive",
            "time": 1796485610.7475712,
            "opcode": 1,
            "data": "pong"
          },
          {
            "type": "send",
            "time": 1796485615.5235093,
            "opcode": 1,
            "data": "ping"
          },
          {
            "type": "receive",
            "time": 1796485615.7679763,
            "opcode": 1,
            "data": "pong"
          },
          {
            "type": "receive",
            "time": 1796485618.6433282,
            "opcode": 1,
            "data": "{\"type\":\"presence\",\"user_id\":\"cb1d4b52-bca1-42bd-896e-c400e4019f00\",\"online\":false}"
          },
          {
            "type": "receive",
            "time": 1796485618.6530302,
            "opcode": 1,
            "data": "{\"type\":\"presence\",\"user_id\":\"6befaf81-e77b-51ac-be16-9d0ceebaff75\",\"online\":false}"
          },
          {
            "type": "send",
            "time": 1796485625.5128891,
            "opcode": 1,
            "data": "ping"
          },
          {
            "type": "receive",
            "time": 1796485625.7472422,
            "opcode": 1,
            "data": "pong"
          },
          {
            "type": "send",
            "time": 1796485630.5159981,
            "opcode": 1,
            "data": "ping"
          },
          {
            "type": "receive",
            "time": 1796485630.7513273,
            "opcode": 1,
            "data": "pong"
          },
          {
            "type": "receive",
            "time": 1796485631.864618,
            "opcode": 1,
            "data": "{\"type\":\"new_messages\",\"chat_id\":\"4fa8b817-2cbb-4675-8b9f-aeba6c881c79\",\"messages\":[{\"message_id\":\"22b4f6d2-f0c3-11f1-833f-1da5f5c8d07a\",\"sender_id\":\"cb1d4b52-bca1-42bd-896e-c400e4019f00\",\"text\":\"ссссссссссссссссссс\",\"attachments\":[],\"entities\":[],\"reply_to\":null,\"forwarded_from_msg\":null,\"forwarded_from_chat\":null,\"forwarded_from_sender_id\":null,\"forwarded_from_name\":null,\"edited_at\":null,\"is_deleted\":false,\"created_at\":\"2026-12-05T15:47:11.677Z\",\"reactions\":[],\"reaction_version\":\"0\",\"client_message_id\":\"01a246e3-4c2f-7a2c-8a6f-19c34b4659bb\"}],\"event_seq\":214,\"event_seq_count\":1}"
          },
          {
            "type": "receive",
            "time": 1796485632.5168831,
            "opcode": 1,
            "data": "{\"type\":\"messages_read\",\"chat_id\":\"4fa8b817-2cbb-4675-8b9f-aeba6c881c79\",\"user_id\":\"63ab145b-7210-44eb-8460-ae362c08f952\",\"last_read_message\":\"22b4f6d2-f0c3-11f1-833f-1da5f5c8d07a\",\"event_seq\":215,\"event_seq_count\":1}"
          },
          {
            "type": "send",
            "time": 1796485635.520733,
            "opcode": 1,
            "data": "ping"
          },
          {
            "type": "receive",
            "time": 1796485635.7523463,
            "opcode": 1,
            "data": "pong"
          },
          {
            "type": "send",
            "time": 1796485645.514419,
            "opcode": 1,
            "data": "ping"
          },
          {
            "type": "receive",
            "time": 1796485645.7593932,
            "opcode": 1,
            "data": "pong"
          },
          {
            "type": "receive",
            "time": 1796485648.1172442,
            "opcode": 1,
            "data": "{\"type\":\"presence\",\"user_id\":\"cb1d4b52-bca1-42bd-896e-c400e4019f00\",\"online\":false}"
          },
          {
            "type": "receive",
            "time": 1796485648.128133,
            "opcode": 1,
            "data": "{\"type\":\"presence\",\"user_id\":\"6befaf81-e77b-51ac-be16-9d0ceebaff75\",\"online\":false}"
          },
          {
            "type": "send",
            "time": 1796485650.5239832,
            "opcode": 1,
            "data": "ping"
          },
          {
            "type": "receive",
            "time": 1796485650.755901,
            "opcode": 1,
            "data": "pong"
          },
          {
            "type": "receive",
            "time": 1796485651.432727,
            "opcode": 1,
            "data": "{\"type\":\"own_messages\",\"chat_id\":\"4fa8b817-2cbb-4675-8b9f-aeba6c881c79\",\"messages\":[{\"message_id\":\"2e5dbc60-f0c3-11f1-a80e-e25e86632d68\",\"sender_id\":\"63ab145b-7210-44eb-8460-ae362c08f952\",\"text\":\"ccccc\",\"attachments\":[],\"entities\":[],\"reply_to\":null,\"forwarded_from_msg\":null,\"forwarded_from_chat\":null,\"forwarded_from_sender_id\":null,\"forwarded_from_name\":null,\"edited_at\":null,\"is_deleted\":false,\"created_at\":\"2026-12-05T15:47:31.238Z\",\"reactions\":[],\"reaction_version\":\"0\",\"client_message_id\":\"01a246e3-9c88-7893-8487-63ae199a6a9d\"}],\"event_seq\":216,\"event_seq_count\":1}"
          },
          {
            "type": "send",
            "time": 1796485660.5186641,
            "opcode": 1,
            "data": "ping"
          },
          {
            "type": "receive",
            "time": 1796485660.761207,
            "opcode": 1,
            "data": "pong"
          },
          {
            "type": "send",
            "time": 1796485670.516092,
            "opcode": 1,
            "data": "ping"
          },
          {
            "type": "receive",
            "time": 1796485670.74884,
            "opcode": 1,
            "data": "pong"
          },
          {
            "type": "send",
            "time": 1796485675.5184422,
            "opcode": 1,
            "data": "ping"
          },
          {
            "type": "receive",
            "time": 1796485675.751815,
            "opcode": 1,
            "data": "pong"
          },
          {
            "type": "receive",
            "time": 1796485676.9328032,
            "opcode": 1,
            "data": "{\"type\":\"presence\",\"user_id\":\"cb1d4b52-bca1-42bd-896e-c400e4019f00\",\"online\":false}"
          },
          {
            "type": "receive",
            "time": 1796485676.9411023,
            "opcode": 1,
            "data": "{\"type\":\"presence\",\"user_id\":\"6befaf81-e77b-51ac-be16-9d0ceebaff75\",\"online\":false}"
          }
        ]
      }
    ]
  }
}

 */