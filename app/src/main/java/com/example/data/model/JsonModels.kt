package com.example.data.model

import org.json.JSONArray
import org.json.JSONObject

data class RecipeIngredient(
    val inventoryItemId: String,
    val inventoryItemName: String,
    val quantityRequired: Double,
    val unit: String
)

data class SaleLineItem(
    val productId: String,
    val sku: String,
    val productName: String,
    val quantity: Int,
    val unitPriceUsd: Double,
    val lineTotalUsd: Double
)

data class PaymentEntry(
    val methodCode: String,
    val methodLabel: String,
    val amountUsd: Double,
    val amountBs: Double,
    val referenceCode: String = "",
    val batchCode: String = "",
    val cashTenderedUsd: Double = 0.0,
    val changeUsd: Double = 0.0,
    val bankCode: String = ""
)

data class CartItem(
    val productId: String,
    val sku: String,
    val name: String,
    val category: String,
    val priceUsd: Double,
    val quantity: Int,
    val recipe: List<RecipeIngredient>,
    val requiresOperationsPipeline: Boolean,
    val isServiceOrder: Boolean,
    val thumbnailUri: String = ""
) {
    val lineTotalUsd: Double get() = priceUsd * quantity
}

data class WebhookLogEntry(
    val id: String,
    val eventType: String,
    val url: String,
    val statusCode: Int,
    val success: Boolean,
    val message: String,
    val timestamp: Long
)

object JsonCodec {
    fun encodeRecipe(items: List<RecipeIngredient>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(JSONObject().apply {
                put("inventoryItemId", item.inventoryItemId)
                put("inventoryItemName", item.inventoryItemName)
                put("quantityRequired", item.quantityRequired)
                put("unit", item.unit)
            })
        }
        return arr.toString()
    }

    fun decodeRecipe(json: String): List<RecipeIngredient> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { idx ->
                val obj = arr.getJSONObject(idx)
                RecipeIngredient(
                    inventoryItemId = obj.optString("inventoryItemId"),
                    inventoryItemName = obj.optString("inventoryItemName"),
                    quantityRequired = obj.optDouble("quantityRequired", 0.0),
                    unit = obj.optString("unit", "UNIDAD")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun encodeSaleItems(items: List<SaleLineItem>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(JSONObject().apply {
                put("productId", item.productId)
                put("sku", item.sku)
                put("productName", item.productName)
                put("quantity", item.quantity)
                put("unitPriceUsd", item.unitPriceUsd)
                put("lineTotalUsd", item.lineTotalUsd)
            })
        }
        return arr.toString()
    }

    fun decodeSaleItems(json: String): List<SaleLineItem> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { idx ->
                val obj = arr.getJSONObject(idx)
                SaleLineItem(
                    productId = obj.optString("productId"),
                    sku = obj.optString("sku"),
                    productName = obj.optString("productName"),
                    quantity = obj.optInt("quantity", 1),
                    unitPriceUsd = obj.optDouble("unitPriceUsd", 0.0),
                    lineTotalUsd = obj.optDouble("lineTotalUsd", 0.0)
                )
            }
        }.getOrDefault(emptyList())
    }

    fun encodePayments(items: List<PaymentEntry>): String {
        val arr = JSONArray()
        items.forEach { p ->
            arr.put(JSONObject().apply {
                put("methodCode", p.methodCode)
                put("methodLabel", p.methodLabel)
                put("amountUsd", p.amountUsd)
                put("amountBs", p.amountBs)
                put("referenceCode", p.referenceCode)
                put("batchCode", p.batchCode)
                put("cashTenderedUsd", p.cashTenderedUsd)
                put("changeUsd", p.changeUsd)
                put("bankCode", p.bankCode)
            })
        }
        return arr.toString()
    }

    fun decodePayments(json: String): List<PaymentEntry> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { idx ->
                val obj = arr.getJSONObject(idx)
                PaymentEntry(
                    methodCode = obj.optString("methodCode"),
                    methodLabel = obj.optString("methodLabel"),
                    amountUsd = obj.optDouble("amountUsd", 0.0),
                    amountBs = obj.optDouble("amountBs", 0.0),
                    referenceCode = obj.optString("referenceCode"),
                    batchCode = obj.optString("batchCode"),
                    cashTenderedUsd = obj.optDouble("cashTenderedUsd", 0.0),
                    changeUsd = obj.optDouble("changeUsd", 0.0),
                    bankCode = obj.optString("bankCode", "")
                )
            }
        }.getOrDefault(emptyList())
    }
}
