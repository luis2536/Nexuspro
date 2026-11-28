package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.local.InventoryItemEntity
import com.example.data.local.ProductEntity
import com.example.data.local.ShiftEntity
import com.example.data.local.SupplyPurchaseEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.JsonCodec
import com.example.data.model.PaymentMethod
import java.net.URLEncoder
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.floor

object Formatters {
    private val usdFormat = NumberFormat.getCurrencyInstance(Locale.US)
    private val veLocale = Locale.Builder().setLanguage("es").setRegion("VE").build()

    fun usd(amount: Double): String = usdFormat.format(amount)

    fun bs(amount: Double): String = String.format(veLocale, "Bs. %,.2f", amount)

    fun qty(amount: Double, unit: String): String {
        val formatted = if (amount % 1.0 == 0.0) {
            String.format(Locale.US, "%.0f", amount)
        } else {
            String.format(Locale.US, "%.2f", amount)
        }
        return "$formatted $unit"
    }

    fun dateTime(millis: Long): String =
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(millis))

    fun timeOnly(millis: Long): String =
        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(millis))

    fun applyTemplate(
        template: String,
        cliente: String,
        ticket: String,
        totalUsd: Double,
        totalBs: Double,
        turno: String,
        netoUsd: Double
    ): String {
        return template
            .replace("{cliente}", cliente)
            .replace("{ticket}", ticket)
            .replace("{total}", usd(totalUsd))
            .replace("{bs}", bs(totalBs))
            .replace("{turno}", turno)
            .replace("{neto}", usd(netoUsd))
    }

    fun buildWhatsAppUri(rawPhone: String, message: String): Uri {
        val cleanDigits = rawPhone.filter { it.isDigit() }.ifBlank { "584120000000" }
        val encoded = URLEncoder.encode(message, "UTF-8").replace("+", "%20")
        return Uri.parse("https://wa.me/$cleanDigits?text=$encoded")
    }

    fun launchWhatsApp(context: Context, rawPhone: String, message: String): Boolean {
        return runCatching {
            val uri = buildWhatsAppUri(rawPhone, message)
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun maxCraftableUnits(
        product: ProductEntity,
        inventoryMap: Map<String, InventoryItemEntity>
    ): Int {
        val recipe = JsonCodec.decodeRecipe(product.recipeJson)
        if (recipe.isEmpty()) return 99
        var minUnits = Int.MAX_VALUE
        recipe.forEach { ing ->
            val stockItem = inventoryMap[ing.inventoryItemId]
            val available = stockItem?.currentStock ?: 0.0
            val possible = if (ing.quantityRequired > 0) {
                floor(available / ing.quantityRequired).toInt()
            } else {
                99
            }
            if (possible < minUnits) minUnits = possible
        }
        return if (minUnits == Int.MAX_VALUE) 99 else minUnits.coerceAtLeast(0)
    }

    fun buildShiftCsv(
        shift: ShiftEntity,
        businessName: String,
        transactions: List<TransactionEntity>,
        purchases: List<SupplyPurchaseEntity>
    ): String {
        val sb = StringBuilder()
        // UTF-8 BOM for seamless Excel compatibility
        sb.append('\uFEFF')
        sb.appendLine("NEXUS OPS PRO - AUDITORIA DE TURNO")
        sb.appendLine("Empresa,${escapeCsv(businessName)}")
        sb.appendLine("ID Turno,${escapeCsv(shift.id)}")
        sb.appendLine("Turno,${escapeCsv(shift.shiftType)}")
        sb.appendLine("Operador,${escapeCsv(shift.operatorName)}")
        sb.appendLine("Tasa BCV Apertura,${shift.exchangeRateAtOpen}")
        sb.appendLine("Fondo Inicial USD,${shift.initialCashUsd}")
        sb.appendLine()
        sb.appendLine("Ticket,Fecha,Cliente,Items,Subtotal USD,Descuento USD,Total USD,Total Bs,Tasa,Metodos de Pago,Referencias,Webhook Sync")
        transactions.forEach { tx ->
            val items = JsonCodec.decodeSaleItems(tx.itemsJson)
                .joinToString(" | ") { "${it.quantity}x ${it.productName}" }
            val payments = JsonCodec.decodePayments(tx.paymentsJson)
            val methodSummary = payments.joinToString(" | ") { "${it.methodLabel}: ${usd(it.amountUsd)}" }
            val refs = payments.mapNotNull {
                val r = listOf(it.referenceCode, it.batchCode).filter { s -> s.isNotBlank() }.joinToString("/")
                r.ifBlank { null }
            }.joinToString(" | ")

            sb.appendLine(
                listOf(
                    tx.ticketNumber,
                    dateTime(tx.createdAt),
                    tx.customerName,
                    items,
                    String.format(Locale.US, "%.2f", tx.subtotalUsd),
                    String.format(Locale.US, "%.2f", tx.discountUsd),
                    String.format(Locale.US, "%.2f", tx.totalUsd),
                    String.format(Locale.US, "%.2f", tx.totalBs),
                    String.format(Locale.US, "%.2f", tx.exchangeRate),
                    methodSummary,
                    refs.ifBlank { "N/A" },
                    if (tx.webhookSynced) "SI" else "LOCAL"
                ).joinToString(",") { escapeCsv(it) }
            )
        }
        if (purchases.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("COMPRAS / ABASTECIMIENTO DEL TURNO")
            sb.appendLine("Fecha,Insumo,Cantidad,Unidad,Costo USD,Proveedor,Notas")
            purchases.forEach { p ->
                sb.appendLine(
                    listOf(
                        dateTime(p.createdAt),
                        p.inventoryItemName,
                        String.format(Locale.US, "%.2f", p.quantityAdded),
                        p.unit,
                        String.format(Locale.US, "%.2f", p.totalCostUsd),
                        p.supplierName,
                        p.notes
                    ).joinToString(",") { escapeCsv(it) }
                )
            }
        }
        return sb.toString()
    }

    private fun escapeCsv(raw: String): String {
        val escaped = raw.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun calculatePaymentBreakdown(transactions: List<TransactionEntity>): Map<PaymentMethod, Double> {
        val totals = PaymentMethod.entries.associateWith { 0.0 }.toMutableMap()
        transactions.forEach { tx ->
            JsonCodec.decodePayments(tx.paymentsJson).forEach { entry ->
                val method = PaymentMethod.fromCode(entry.methodCode)
                totals[method] = (totals[method] ?: 0.0) + entry.amountUsd
            }
        }
        return totals
    }
}
