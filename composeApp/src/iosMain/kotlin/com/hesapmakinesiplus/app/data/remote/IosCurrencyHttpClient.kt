package com.hesapmakinesiplus.app.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText

/**
 * Ktor `Darwin` engine HTTP fetcher for iOS exchange-rate requests.
 */
class IosCurrencyHttpClient {
    private val client = HttpClient(Darwin) {
        engine {
            configureRequest {
                setTimeoutInterval(8.0)
            }
        }
    }

    suspend fun fetchText(url: String): String? = runCatching {
        val response = client.get(url) {
            header("Accept", "application/json")
        }
        if (response.status.value in 200..299) {
            response.bodyAsText()
        } else {
            null
        }
    }.getOrNull()
}
