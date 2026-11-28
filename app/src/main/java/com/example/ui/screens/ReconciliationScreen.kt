package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ShiftEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.JsonCodec
import com.example.data.model.PaymentMethod
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NexusBg
import com.example.ui.theme.NexusBorder
import com.example.ui.theme.NexusCard
import com.example.ui.theme.NexusCardElevated
import com.example.ui.theme.NexusTextPrimary
import com.example.ui.theme.NexusTextSecondary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess
import com.example.ui.viewmodel.ShiftFinancialSummary
import com.example.util.Formatters
import java.util.Locale

@Composable
fun ReconciliationScreen(
    businessName: String,
    activeShift: ShiftEntity?,
    summary: ShiftFinancialSummary,
    transactions: List<TransactionEntity>,
    accentColor: Color,
    onExportCsv: () -> Unit,
    onPrintReport: (isThermal80mm: Boolean) -> Unit
) {
    var showPrintPreview by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(NexusBg)
    ) {
        // KPI Cards Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FinancialKpiCard(
                        title = "Ventas Brutas",
                        value = Formatters.usd(summary.grossSalesUsd),
                        subtitle = Formatters.bs(summary.grossSalesBs),
                        valueColor = accentColor,
                        modifier = Modifier.weight(1f)
                    )
                    FinancialKpiCard(
                        title = "Compras / Gastos",
                        value = "-${Formatters.usd(summary.supplyExpensesUsd)}",
                        subtitle = "Abastecimiento turno",
                        valueColor = StatusDanger,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FinancialKpiCard(
                        title = "Efectivo Neto a Entregar",
                        value = Formatters.usd(summary.netCashToDeliverUsd),
                        subtitle = "Fondo ${Formatters.usd(summary.initialCashUsd)} + Efec. - Gastos",
                        valueColor = StatusSuccess,
                        modifier = Modifier.weight(1f)
                    )
                    FinancialKpiCard(
                        title = "Utilidad Bruta Est.",
                        value = Formatters.usd(summary.estimatedGrossProfitUsd),
                        subtitle = "${summary.transactionCount} transacciones",
                        valueColor = NexusTextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Export Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onExportCsv,
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = NexusBg),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("export_csv_button")
                ) {
                    Icon(Icons.Default.Download, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Excel (.CSV)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { showPrintPreview = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("open_formal_report_button")
                ) {
                    Icon(Icons.Default.Print, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("PDF / 80mm", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Executive Graphic Analytics Chart (Canvas)
        item {
            PaymentAnalyticsChartCard(
                summary = summary,
                accentColor = accentColor
            )
        }

        // Payment Method Exact Breakdown
        item {
            Surface(
                color = NexusCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, NexusBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Desglose por Método de Pago",
                        style = MaterialTheme.typography.titleSmall,
                        color = NexusTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    HorizontalDivider(color = NexusBorder)
                    PaymentMethod.entries.forEach { method ->
                        val amount = summary.paymentBreakdown[method] ?: 0.0
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(method.displayName, fontSize = 13.sp, color = NexusTextSecondary)
                            Text(
                                Formatters.usd(amount),
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                color = if (amount > 0) NexusTextPrimary else NexusTextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Transaction Ledger Header
        item {
            Text(
                text = "Libro Inmutable del Turno (${transactions.size})",
                style = MaterialTheme.typography.titleSmall,
                color = NexusTextPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        if (transactions.isEmpty()) {
            item {
                Surface(
                    color = NexusCard,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NexusBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ReceiptLong, null, tint = NexusTextSecondary)
                        Spacer(Modifier.width(8.dp))
                        Text("Aún no hay ventas en este turno", color = NexusTextSecondary)
                    }
                }
            }
        } else {
            items(transactions, key = { it.id }) { tx ->
                val payments = remember(tx.paymentsJson) { JsonCodec.decodePayments(tx.paymentsJson) }
                Surface(
                    color = NexusCard,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NexusBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    tx.ticketNumber,
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(tx.customerName, fontWeight = FontWeight.SemiBold, color = NexusTextPrimary, fontSize = 13.sp)
                            }
                            Text(
                                Formatters.usd(tx.totalUsd),
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                color = StatusSuccess
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                payments.joinToString(" + ") { it.methodLabel },
                                fontSize = 11.sp,
                                color = NexusTextSecondary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (tx.webhookSynced) {
                                    Icon(Icons.Default.CloudDone, null, tint = StatusSuccess, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(4.dp))
                                }
                                Text(
                                    Formatters.timeOnly(tx.createdAt),
                                    fontFamily = JetBrainsMono,
                                    fontSize = 11.sp,
                                    color = NexusTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Formal Report Print Preview (80mm Thermal vs Letter PDF)
    if (showPrintPreview && activeShift != null) {
        var isThermal by remember { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = { showPrintPreview = false },
            containerColor = NexusCard,
            title = { Text("Vista de Impresión & PDF", color = NexusTextPrimary) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = isThermal,
                            onClick = { isThermal = true },
                            shape = SegmentedButtonDefaults.itemShape(0, 2),
                            label = { Text("Térmica 80mm", fontSize = 12.sp) }
                        )
                        SegmentedButton(
                            selected = !isThermal,
                            onClick = { isThermal = false },
                            shape = SegmentedButtonDefaults.itemShape(1, 2),
                            label = { Text("Carta Formal", fontSize = 12.sp) }
                        )
                    }

                    // Crisp In-App Paper Preview
                    Surface(
                        color = Color(0xFFF8FAFC),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = businessName.uppercase(Locale.getDefault()),
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "REPORTE ${if (isThermal) "80MM" else "FORMAL CARTA"} • ${activeShift.id}",
                                fontFamily = JetBrainsMono,
                                fontSize = 10.sp,
                                color = Color(0xFF475569)
                            )
                            HorizontalDivider(color = Color(0xFFCBD5E1))
                            Text("Operador: ${activeShift.operatorName} (${activeShift.shiftType})", fontFamily = JetBrainsMono, fontSize = 11.sp, color = Color(0xFF0F172A))
                            Text("Ventas Brutas: ${Formatters.usd(summary.grossSalesUsd)} (${Formatters.bs(summary.grossSalesBs)})", fontFamily = JetBrainsMono, fontSize = 11.sp, color = Color(0xFF0F172A))
                            Text("Gastos Turno: -${Formatters.usd(summary.supplyExpensesUsd)}", fontFamily = JetBrainsMono, fontSize = 11.sp, color = Color(0xFFDC2626))
                            Text("Neto a Entregar: ${Formatters.usd(summary.netCashToDeliverUsd)}", fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF059669))
                            HorizontalDivider(color = Color(0xFFCBD5E1))
                            Text("Transacciones: ${transactions.size}", fontFamily = JetBrainsMono, fontSize = 10.sp, color = Color(0xFF475569))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onPrintReport(isThermal)
                        showPrintPreview = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = NexusBg)
                ) {
                    Icon(Icons.Default.Description, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Imprimir / Guardar PDF", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPrintPreview = false }) {
                    Text("Cerrar", color = NexusTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun PaymentAnalyticsChartCard(
    summary: ShiftFinancialSummary,
    accentColor: Color
) {
    val palette = listOf(
        Color(0xFF10B981),
        Color(0xFF06B6D4),
        Color(0xFFF59E0B),
        Color(0xFF8B5CF6),
        Color(0xFFEC4899)
    )
    val total = PaymentMethod.entries.sumOf { summary.paymentBreakdown[it] ?: 0.0 }.coerceAtLeast(0.01)

    Surface(
        color = NexusCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Distribución Gráfica de Ingresos",
                style = MaterialTheme.typography.titleSmall,
                color = NexusTextPrimary,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .background(NexusCardElevated, RoundedCornerShape(7.dp))
                    .padding(2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                val hasSales = PaymentMethod.entries.any { (summary.paymentBreakdown[it] ?: 0.0) > 0.0 }
                if (!hasSales) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(NexusBorder, RoundedCornerShape(5.dp))
                    )
                } else {
                    PaymentMethod.entries.forEachIndexed { idx, method ->
                        val amt = summary.paymentBreakdown[method] ?: 0.0
                        if (amt > 0.0) {
                            val weight = (amt / total).toFloat().coerceAtLeast(0.05f)
                            Box(
                                modifier = Modifier
                                    .weight(weight)
                                    .fillMaxSize()
                                    .background(palette[idx % palette.size], RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }
            }

            PaymentMethod.entries.forEachIndexed { idx, method ->
                val amt = summary.paymentBreakdown[method] ?: 0.0
                val pct = if (summary.grossSalesUsd > 0) (amt / total * 100.0) else 0.0
                val barColor = palette[idx % palette.size]
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(method.displayName, fontSize = 11.sp, color = NexusTextSecondary)
                        Text(
                            "${Formatters.usd(amt)} (${String.format(Locale.US, "%.0f", pct)}%)",
                            fontFamily = JetBrainsMono,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (amt > 0) barColor else NexusTextSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .background(NexusCardElevated, RoundedCornerShape(3.dp))
                    ) {
                        if (pct > 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((pct / 100.0).toFloat().coerceIn(0.03f, 1f))
                                    .height(5.dp)
                                    .background(barColor, RoundedCornerShape(3.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FinancialKpiCard(
    title: String,
    value: String,
    subtitle: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = NexusCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, NexusBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(title, fontSize = 11.sp, color = NexusTextSecondary, fontWeight = FontWeight.Medium)
            Text(
                value,
                fontFamily = JetBrainsMono,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
            Text(subtitle, fontSize = 10.sp, color = NexusTextSecondary, maxLines = 1)
        }
    }
}
