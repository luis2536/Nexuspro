package com.example.util

import com.example.data.local.ShiftEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.JsonCodec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class WebhookDispatchResult(
    val success: Boolean,
    val statusCode: Int,
    val message: String
)

object WebhookClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .writeTimeout(8, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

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
            if (url.isBlank() || (!url.startsWith("http://") && !url.startsWith("https://"))) {
                return@withContext WebhookDispatchResult(
                    success = false,
                    statusCode = 0,
                    message = "URL inválida (debe iniciar con http:// o https://)"
                )
            }
            runCatching {
                val request = Request.Builder()
                    .url(url.trim())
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
