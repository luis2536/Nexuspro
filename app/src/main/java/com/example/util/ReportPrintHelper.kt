package com.example.util

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.local.ShiftEntity
import com.example.data.local.SupplyPurchaseEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.JsonCodec
import com.example.data.model.PaymentMethod
import java.util.Locale

object ReportPrintHelper {

    fun buildThermalTicketHtml(
        businessName: String,
        businessAddress: String,
        tx: TransactionEntity
    ): String {
        val items = JsonCodec.decodeSaleItems(tx.itemsJson)
        val payments = JsonCodec.decodePayments(tx.paymentsJson)
        val itemRows = items.joinToString("") {
            """
            <tr>
              <td>${it.quantity}x ${escapeHtml(it.productName)}</td>
              <td style="text-align:right">${Formatters.usd(it.lineTotalUsd)}</td>
            </tr>
            """.trimIndent()
        }
        val payRows = payments.joinToString("") { p ->
            val ref = listOf(p.referenceCode, p.batchCode).filter { it.isNotBlank() }.joinToString(" / ")
            val refHtml = if (ref.isNotBlank()) " <small>(Ref: ${escapeHtml(ref)})</small>" else ""
            val changeHtml = if (p.changeUsd > 0.0) "<br/><small>Recibido: ${Formatters.usd(p.cashTenderedUsd)} • Vuelto: ${Formatters.usd(p.changeUsd)}</small>" else ""
            """
            <tr>
              <td>${escapeHtml(p.methodLabel)}$refHtml$changeHtml</td>
              <td style="text-align:right">${Formatters.usd(p.amountUsd)}</td>
            </tr>
            """.trimIndent()
        }
        return """
        <!DOCTYPE html>
        <html>
        <head>
          <meta charset="utf-8"/>
          <style>
            @page { size: 80mm auto; margin: 4mm; }
            body { font-family: monospace; font-size: 11px; color: #111; width: 72mm; margin: 0 auto; }
            h2 { text-align:center; margin: 4px 0; font-size: 14px; }
            .center { text-align:center; }
            .line { border-top: 1px dashed #333; margin: 6px 0; }
            table { width: 100%; border-collapse: collapse; }
            td { padding: 2px 0; vertical-align: top; }
            .bold { font-weight: bold; }
          </style>
        </head>
        <body>
          <h2>${escapeHtml(businessName)}</h2>
          <div class="center">${escapeHtml(businessAddress)}</div>
          <div class="center">NEXUS OPS PRO • TICKET ${escapeHtml(tx.ticketNumber)}</div>
          <div class="line"></div>
          <div>Fecha: ${Formatters.dateTime(tx.createdAt)}</div>
          <div>Turno: ${escapeHtml(tx.shiftId)}</div>
          <div>Cliente: ${escapeHtml(tx.customerName)}</div>
          <div>Tasa BCV: ${String.format(Locale.US, "%.2f", tx.exchangeRate)} Bs/$</div>
          <div class="line"></div>
          <table>$itemRows</table>
          <div class="line"></div>
          <table>
            <tr><td>Subtotal</td><td style="text-align:right">${Formatters.usd(tx.subtotalUsd)}</td></tr>
            <tr><td>Descuento</td><td style="text-align:right">-${Formatters.usd(tx.discountUsd)}</td></tr>
            <tr class="bold"><td>TOTAL USD</td><td style="text-align:right">${Formatters.usd(tx.totalUsd)}</td></tr>
            <tr class="bold"><td>TOTAL BS</td><td style="text-align:right">${Formatters.bs(tx.totalBs)}</td></tr>
          </table>
          <div class="line"></div>
          <div class="bold">PAGOS REGISTRADOS</div>
          <table>$payRows</table>
          <div class="line"></div>
          <div class="center">¡Gracias por su preferencia!</div>
        </body>
        </html>
        """.trimIndent()
    }

    fun buildFormalShiftReportHtml(
        businessName: String,
        businessAddress: String,
        shift: ShiftEntity,
        transactions: List<TransactionEntity>,
        purchases: List<SupplyPurchaseEntity>,
        isThermal80mm: Boolean
    ): String {
        val grossUsd = transactions.sumOf { it.totalUsd }
        val grossBs = transactions.sumOf { it.totalBs }
        val expensesUsd = purchases.sumOf { it.totalCostUsd }
        val breakdown = Formatters.calculatePaymentBreakdown(transactions)
        val cashUsdSales = breakdown[PaymentMethod.CASH_USD] ?: 0.0
        val netCashUsd = shift.initialCashUsd + cashUsdSales - expensesUsd

        val breakdownRows = PaymentMethod.entries.joinToString("") { m ->
            val v = breakdown[m] ?: 0.0
            "<tr><td>${escapeHtml(m.displayName)}</td><td style=\"text-align:right\">${Formatters.usd(v)}</td></tr>"
        }

        val txRows = transactions.joinToString("") { tx ->
            "<tr><td>${escapeHtml(tx.ticketNumber)}</td><td>${Formatters.timeOnly(tx.createdAt)}</td><td>${escapeHtml(tx.customerName)}</td><td style=\"text-align:right\">${Formatters.usd(tx.totalUsd)}</td></tr>"
        }

        val pageCss = if (isThermal80mm) {
            "@page { size: 80mm auto; margin: 4mm; } body { font-family: monospace; font-size: 11px; width: 72mm; margin: 0 auto; color: #111; }"
        } else {
            "@page { size: letter; margin: 16mm; } body { font-family: sans-serif; font-size: 12px; color: #0F172A; }"
        }

        return """
        <!DOCTYPE html>
        <html>
        <head>
          <meta charset="utf-8"/>
          <style>
            $pageCss
            h1, h2 { margin: 4px 0; }
            .header { border-bottom: 2px solid #0F172A; padding-bottom: 8px; margin-bottom: 12px; }
            .grid { width: 100%; border-collapse: collapse; margin: 8px 0; }
            .grid th, .grid td { border-bottom: 1px solid #CBD5E1; padding: 5px 4px; text-align: left; }
            .kpi { background: #F1F5F9; padding: 8px; border-radius: 6px; margin: 8px 0; }
          </style>
        </head>
        <body>
          <div class="header">
            <h2>${escapeHtml(businessName)} — AUDITORÍA DE TURNO</h2>
            <div>${escapeHtml(businessAddress)}</div>
            <div>Turno: <b>${escapeHtml(shift.shiftType)}</b> (${escapeHtml(shift.id)}) | Operador: <b>${escapeHtml(shift.operatorName)}</b></div>
            <div>Apertura: ${Formatters.dateTime(shift.openedAt)} | Tasa: ${String.format(Locale.US, "%.2f", shift.exchangeRateAtOpen)} Bs/$</div>
          </div>
          <div class="kpi">
            <div>Ventas Brutas: <b>${Formatters.usd(grossUsd)}</b> (${Formatters.bs(grossBs)})</div>
            <div>Fondo Inicial Caja: <b>${Formatters.usd(shift.initialCashUsd)}</b></div>
            <div>Compras / Egresos Turno: <b>-${Formatters.usd(expensesUsd)}</b></div>
            <div>Efectivo Neto a Entregar: <b>${Formatters.usd(netCashUsd)}</b></div>
          </div>
          <h3>Desglose por Método de Pago</h3>
          <table class="grid">
            <tr><th>Método</th><th style="text-align:right">Monto USD</th></tr>
            $breakdownRows
          </table>
          <h3>Transacciones del Turno (${transactions.size})</h3>
          <table class="grid">
            <tr><th>Ticket</th><th>Hora</th><th>Cliente</th><th style="text-align:right">Total USD</th></tr>
            $txRows
          </table>
        </body>
        </html>
        """.trimIndent()
    }

    fun printHtml(context: Context, jobName: String, html: String, isThermal80mm: Boolean) {
        val webView = WebView(context).apply {
            settings.javaScriptEnabled = false
            settings.allowFileAccess = false
            settings.allowContentAccess = false
        }
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
                val adapter = view.createPrintDocumentAdapter(jobName)
                val attrs = PrintAttributes.Builder()
                    .setMediaSize(
                        if (isThermal80mm) {
                            PrintAttributes.MediaSize("THERMAL_80MM", "Ticket 80mm", 3150, 11000)
                        } else {
                            PrintAttributes.MediaSize.NA_LETTER
                        }
                    )
                    .build()
                printManager.print(jobName, adapter, attrs)
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
    }

    private fun escapeHtml(text: String): String = text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")
}
