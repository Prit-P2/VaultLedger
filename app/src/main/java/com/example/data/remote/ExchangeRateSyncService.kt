package com.example.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class RemoteRatesResponse(
    val ratesPerUsd: Map<String, Double>,
    val sourceLabel: String
)

object ExchangeRateSyncService {

    private const val PRIMARY_URL = "https://open.er-api.com/v6/latest/USD"
    private const val FALLBACK_URL =
        "https://cdn.jsdelivr.net/npm/@fawazahmed0/currency-api@latest/v1/currencies/usd.json"

    suspend fun fetchLatestUsdRates(): Result<RemoteRatesResponse> = withContext(Dispatchers.IO) {
        // Try primary open exchange rate API first
        runCatching {
            val json = httpGet(PRIMARY_URL)
            val root = JSONObject(json)
            val ratesObj = root.getJSONObject("rates")
            val parsed = mutableMapOf<String, Double>()
            val keys = ratesObj.keys()
            while (keys.hasNext()) {
                val code = keys.next().uppercase()
                val value = ratesObj.optDouble(code, -1.0)
                if (code.length == 3 && value > 0.0 && value.isFinite()) {
                    parsed[code] = value
                }
            }
            if (parsed.isEmpty()) error("Empty rates payload")
            parsed["USD"] = 1.0
            RemoteRatesResponse(ratesPerUsd = parsed, sourceLabel = "open.er-api.com")
        }.recoverCatching {
            // Fallback to jsDelivr currency-api if primary fails
            val json = httpGet(FALLBACK_URL)
            val root = JSONObject(json)
            val ratesObj = root.getJSONObject("usd")
            val parsed = mutableMapOf<String, Double>()
            val keys = ratesObj.keys()
            while (keys.hasNext()) {
                val rawKey = keys.next()
                val code = rawKey.uppercase()
                val value = ratesObj.optDouble(rawKey, -1.0)
                if (code.length == 3 && code.all { it.isLetter() } && value > 0.0 && value.isFinite()) {
                    parsed[code] = value
                }
            }
            if (parsed.isEmpty()) error("Empty fallback rates payload")
            parsed["USD"] = 1.0
            RemoteRatesResponse(ratesPerUsd = parsed, sourceLabel = "currency-api")
        }
    }

    private fun httpGet(urlString: String): String {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8_000
            readTimeout = 8_000
            setRequestProperty("Accept", "application/json")
        }
        return try {
            val code = connection.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            BufferedReader(InputStreamReader(connection.inputStream)).use { reader ->
                reader.readText()
            }
        } finally {
            connection.disconnect()
        }
    }
}
