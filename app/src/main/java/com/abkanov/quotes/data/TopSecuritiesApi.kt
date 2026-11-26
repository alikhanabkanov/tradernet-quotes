package com.abkanov.quotes.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import javax.inject.Inject

/** `getTopSecurities` from the Tradernet public API (optional part of the assignment). */
class TopSecuritiesApi @Inject constructor(
    private val client: OkHttpClient,
) {

    suspend fun russianStocks(limit: Int = 30): List<String> = withContext(Dispatchers.IO) {
        val query = buildJsonObject {
            put("cmd", "getTopSecurities")
            putJsonObject("params") {
                put("type", "stocks")
                put("exchange", "russia")
                put("gainers", 0)
                put("limit", limit)
            }
        }
        val url = API_URL.toHttpUrl().newBuilder()
            .addQueryParameter("q", query.toString())
            .build()

        client.newCall(Request.Builder().url(url).build()).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            parseTickers(response.body?.string().orEmpty())
        }
    }

    internal companion object {
        private const val API_URL = "https://tradernet.com/api/"

        fun parseTickers(body: String): List<String> {
            val root = Json.parseToJsonElement(body) as? JsonObject
                ?: throw IOException("Unexpected response")
            val tickers = root["tickers"] as? JsonArray
                ?: throw IOException("No tickers in response")
            return tickers.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }.distinct()
        }
    }
}
