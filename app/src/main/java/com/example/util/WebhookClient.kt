package com.example.util

import com.example.data.local.ShiftEntity
import com.example.data.local.TransactionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit

data class WebhookDispatchResult(
    val success: Boolean,
    val statusCode: Int,
    val message: String
)

data class WebhookValidationResult(
    val isValid: Boolean,
    val normalizedUrl: String = "",
    val errorMessage: String = ""
)

object WebhookClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .writeTimeout(8, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    fun validateWebhookUrl(rawUrl: String): WebhookValidationResult {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) {
            return WebhookValidationResult(false, errorMessage = "Ingresa una URL de Webhook")
        }
        val parsed = trimmed.toHttpUrlOrNull()
            ?: return WebhookValidationResult(false, errorMessage = "URL inválida (usa https://... o http://localhost/...)")

        val host = parsed.host.lowercase(Locale.ROOT)
        if (host.isBlank()) {
            return WebhookValidationResult(false, errorMessage = "Host inválido en la URL")
        }

        // Block cloud metadata & unspecified / link-local endpoints
        if (
            host == "169.254.169.254" ||
            host.startsWith("169.254.") ||
            host == "0.0.0.0" ||
            host == "metadata.google.internal" ||
            host.endsWith(".internal")
        ) {
            return WebhookValidationResult(false, errorMessage = "Destino restringido por protocolo de seguridad de red")
        }

        // Allow HTTP cleartext strictly for local loopback / emulator / private LAN hosts
        if (!parsed.isHttps) {
            if (!isLocalOrLanHost(host)) {
                return WebhookValidationResult(
                    false,
                    errorMessage = "Las conexiones externas requieren HTTPS obligatorio"
                )
            }
        }

        return WebhookValidationResult(isValid = true, normalizedUrl = parsed.toString())
    }

    private fun isLocalOrLanHost(host: String): Boolean {
        if (host == "localhost" || host == "127.0.0.1" || host == "10.0.2.2" || host.endsWith(".local")) {
            return true
        }
        val parts = host.split(".")
        if (parts.size != 4) return false
        val octets = parts.map { it.toIntOrNull() ?: return false }
        if (octets.any { it !in 0..255 }) return false
        return when {
            octets[0] == 10 -> true
            octets[0] == 192 && octets[1] == 168 -> true
            octets[0] == 172 && octets[1] in 16..31 -> true
            else -> false
        }
    }

    suspend fun sendSaleWebhook(
        url: String,
        businessName: String,
        tx: TransactionEntity
    ): WebhookDispatchResult {
        val payload = JSONObject().apply {
            put("event", "nexus.sale.completed")
            put("businessName", businessName)
            put("shiftId", tx.shiftId)
            put("niche", tx.nicheCode)
            put("ticket", tx.ticketNumber)
            put("customer", tx.customerName)
            put("totalUsd", tx.totalUsd)
            put("totalBs", tx.totalBs)
            put("exchangeRate", tx.exchangeRate)
            put("createdAt", tx.createdAt)
            put("items", JSONArray(tx.itemsJson))
            put("payments", JSONArray(tx.paymentsJson))
        }
        return postJson(url, payload.toString())
    }

    suspend fun sendShiftCloseWebhook(
        url: String,
        businessName: String,
        shift: ShiftEntity,
        grossSalesUsd: Double,
        expensesUsd: Double,
        netCashUsd: Double,
        txCount: Int
    ): WebhookDispatchResult {
        val payload = JSONObject().apply {
            put("event", "nexus.shift.closed")
            put("businessName", businessName)
            put("shiftId", shift.id)
            put("shiftType", shift.shiftType)
            put("operator", shift.operatorName)
            put("niche", shift.nicheCode)
            put("grossSalesUsd", grossSalesUsd)
            put("expensesUsd", expensesUsd)
            put("netCashUsd", netCashUsd)
            put("transactionsCount", txCount)
            put("closedAt", System.currentTimeMillis())
        }
        return postJson(url, payload.toString())
    }

    suspend fun sendTestPing(url: String, businessName: String, shiftId: String?): WebhookDispatchResult {
        val payload = JSONObject().apply {
            put("event", "nexus.webhook.ping")
            put("source", "Nexus Ops Pro Android")
            put("businessName", businessName)
            put("activeShiftId", shiftId ?: "NONE")
            put("timestamp", System.currentTimeMillis())
        }
        return postJson(url, payload.toString())
    }

    private suspend fun postJson(url: String, jsonBody: String): WebhookDispatchResult =
        withContext(Dispatchers.IO) {
            val validation = validateWebhookUrl(url)
            if (!validation.isValid) {
                return@withContext WebhookDispatchResult(
                    success = false,
                    statusCode = 0,
                    message = validation.errorMessage
                )
            }
            runCatching {
                val request = Request.Builder()
                    .url(validation.normalizedUrl)
                    .post(jsonBody.toRequestBody(jsonMediaType))
                    .addHeader("Content-Type", "application/json")
                    .addHeader("X-Nexus-Ops-Source", "local-first-pos")
                    .build()
                client.newCall(request).execute().use { response ->
                    val code = response.code
                    WebhookDispatchResult(
                        success = response.isSuccessful,
                        statusCode = code,
                        message = if (response.isSuccessful) "HTTP $code OK" else "HTTP $code ${response.message}"
                    )
                }
            }.getOrElse { ex ->
                WebhookDispatchResult(
                    success = false,
                    statusCode = -1,
                    message = ex.localizedMessage ?: "Error de red local"
                )
            }
        }
}
