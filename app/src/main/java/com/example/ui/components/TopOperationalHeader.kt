package com.example.ui.components

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppConfigEntity
import com.example.data.local.ShiftEntity
import com.example.data.model.BusinessNiche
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

@Composable
fun TopOperationalHeader(
    config: AppConfigEntity,
    activeShift: ShiftEntity?,
    liveClockText: String,
    niche: BusinessNiche,
    onOpenNicheSwitcher: () -> Unit,
    onOpenRateEditor: () -> Unit,
    onOpenCloseShift: () -> Unit,
    onOpenCitySmart: () -> Unit = {},
    onOpenAiStudio: () -> Unit = {},
    showCitySmartButton: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "db_pulse")
    val pulseColor by infiniteTransition.animateColor(
        initialValue = StatusSuccess,
        targetValue = StatusSuccess.copy(alpha = 0.35f),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_dot"
    )

    Surface(
        color = NexusCard,
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Row 1: Brand + Live Clock + Red CERRAR TURNO button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onOpenNicheSwitcher() }
                        .padding(end = 8.dp, top = 2.dp, bottom = 2.dp)
                        .testTag("niche_switcher_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(niche.accentColor.copy(alpha = 0.18f))
                            .border(1.dp, niche.accentColor.copy(alpha = 0.5f), RoundedCornerShape(9.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storefront,
                            contentDescription = "Perfil de empresa",
                            tint = niche.accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = config.businessName,
                                style = MaterialTheme.typography.titleSmall,
                                color = NexusTextPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = "Cambiar rubro",
                                tint = niche.accentColor,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = "NEXUS OPS PRO • ${niche.profileTitle}",
                            style = MaterialTheme.typography.bodySmall,
                            color = NexusTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = liveClockText,
                        fontFamily = JetBrainsMono,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = NexusTextPrimary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(NexusBg)
                            .border(1.dp, NexusBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )

                    if (activeShift != null) {
                        Button(
                            onClick = onOpenCloseShift,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StatusDanger,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                horizontal = 10.dp,
                                vertical = 6.dp
                            ),
                            modifier = Modifier
                                .height(34.dp)
                                .testTag("close_shift_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "CERRAR TURNO",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Row 2: Local DB Status + Operator + Live Exchange Rate
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(StatusSuccess.copy(alpha = 0.12f))
                        .border(1.dp, StatusSuccess.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(pulseColor)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Icon(
                        imageVector = Icons.Default.Wifi,
                        contentDescription = null,
                        tint = StatusSuccess,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Local DB Activa",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StatusSuccess
                    )
                }

                if (activeShift != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(NexusCardElevated)
                            .border(1.dp, NexusBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = NexusTextSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${activeShift.operatorName} • ${activeShift.shiftType}",
                            fontSize = 11.sp,
                            color = NexusTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(niche.accentColor.copy(alpha = 0.12f))
                        .border(1.dp, niche.accentColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .clickable { onOpenRateEditor() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("exchange_rate_pill")
                ) {
                    Icon(
                        imageVector = Icons.Default.CurrencyExchange,
                        contentDescription = "Tasa BCV",
                        tint = niche.accentColor,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${String.format(java.util.Locale.US, "%.2f", config.exchangeRateBs)} Bs/$",
                        fontFamily = JetBrainsMono,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = niche.accentColor
                    )
                }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(com.example.ui.theme.AccentViolet.copy(alpha = 0.16f))
                            .border(1.dp, com.example.ui.theme.AccentViolet.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .clickable { onOpenAiStudio() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("open_ai_studio_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Abrir Estudio Gemini IA",
                            tint = com.example.ui.theme.AccentViolet,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "IA",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = com.example.ui.theme.AccentViolet
                        )
                    }

                if (showCitySmartButton) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(com.example.ui.theme.AccentCyan.copy(alpha = 0.16f))
                            .border(1.dp, com.example.ui.theme.AccentCyan.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .clickable { onOpenCitySmart() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("open_city_smart_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalance,
                            contentDescription = "Abrir módulo City Smart Alcaldías",
                            tint = com.example.ui.theme.AccentCyan,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "City Smart",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = com.example.ui.theme.AccentCyan
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = NexusBorder, thickness = 1.dp)
    }
}

@Composable
fun NicheSwitcherDialog(
    currentNiche: BusinessNiche,
    onSelectNiche: (BusinessNiche) -> Unit,
    onDismiss: () -> Unit,
    showCitySmartOption: Boolean = false,
    onOpenCitySmart: () -> Unit = {}
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NexusCard,
        title = {
            Text(
                text = "Motor Multi-Nicho en 1 Clic",
                style = MaterialTheme.typography.headlineSmall,
                color = NexusTextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Cambia el perfil empresarial para cargar catálogo, escandallo de insumos y pipeline operativo al instante.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NexusTextSecondary
                )
                BusinessNiche.entries.forEach { niche ->
                    val selected = niche == currentNiche
                    Surface(
                        color = if (selected) niche.accentColor.copy(alpha = 0.14f) else NexusCardElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) niche.accentColor else NexusBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectNiche(niche)
                                onDismiss()
                            }
                            .testTag("niche_option_${niche.code}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = niche.profileTitle,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = niche.accentColor
                                )
                                Text(
                                    text = niche.defaultBusinessName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NexusTextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = niche.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NexusTextSecondary
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Seleccionado",
                                    tint = niche.accentColor
                                )
                            }
                        }
                    }
                }

                if (showCitySmartOption) {
                    Surface(
                        color = com.example.ui.theme.AccentCyan.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, com.example.ui.theme.AccentCyan.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onDismiss()
                                onOpenCitySmart()
                            }
                            .testTag("niche_option_city_smart")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Perfil E: Gobierno Digital & Municipios",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = com.example.ui.theme.AccentCyan
                                )
                                Text(
                                    text = "City Smart • Alcaldías LOPPM",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NexusTextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "24 Estados VE, Mapas Live, 7 Agentes IA y Despacho",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NexusTextSecondary
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.AccountBalance,
                                contentDescription = "Abrir City Smart",
                                tint = com.example.ui.theme.AccentCyan
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = NexusTextSecondary)
            }
        }
    )
}

@Composable
fun ExchangeRateDialog(
    currentRate: Double,
    accentColor: Color,
    onConfirm: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    var rateText by remember { mutableStateOf(String.format(java.util.Locale.US, "%.2f", currentRate)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NexusCard,
        title = {
            Text(
                text = "Actualizar Tasa de Cambio (Bs/$)",
                style = MaterialTheme.typography.titleMedium,
                color = NexusTextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Todos los precios del terminal POS y reportes se recalcularán en vivo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NexusTextSecondary
                )
                OutlinedTextField(
                    value = rateText,
                    onValueChange = { rateText = it },
                    label = { Text("Tasa BCV (Bs por 1 USD)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = rateText.replace(",", ".").toDoubleOrNull()
                    if (parsed != null && parsed > 0.0) {
                        onConfirm(parsed)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = NexusBg)
            ) {
                Text("Aplicar Tasa", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = NexusTextSecondary)
            }
        }
    )
}

@Composable
fun CloseShiftAuditDialog(
    shift: ShiftEntity,
    summary: ShiftFinancialSummary,
    onSendWhatsApp: () -> Unit,
    onPrintReport: () -> Unit,
    onConfirmClose: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NexusCard,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Auditoría & Cierre de Turno",
                    style = MaterialTheme.typography.headlineSmall,
                    color = NexusTextPrimary
                )
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Cerrar",
                    tint = NexusTextSecondary,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onDismiss() }
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = NexusCardElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, NexusBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Turno ${shift.shiftType} • ${shift.operatorName}",
                            style = MaterialTheme.typography.titleSmall,
                            color = NexusTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "ID: ${shift.id}",
                            fontFamily = JetBrainsMono,
                            fontSize = 11.sp,
                            color = NexusTextSecondary
                        )
                        HorizontalDivider(color = NexusBorder, modifier = Modifier.padding(vertical = 4.dp))
                        AuditLine("Ventas Brutas (${summary.transactionCount} ops)", Formatters.usd(summary.grossSalesUsd))
                        AuditLine("Equivalente Bs", Formatters.bs(summary.grossSalesBs))
                        AuditLine("Fondo Inicial USD", Formatters.usd(summary.initialCashUsd))
                        AuditLine("Compras / Egresos", "-${Formatters.usd(summary.supplyExpensesUsd)}", StatusDanger)
                        HorizontalDivider(color = NexusBorder, modifier = Modifier.padding(vertical = 4.dp))
                        AuditLine(
                            "EFECTIVO NETO A ENTREGAR",
                            Formatters.usd(summary.netCashToDeliverUsd),
                            StatusSuccess,
                            bold = true
                        )
                    }
                }

                Text(
                    text = "Desglose por Método de Pago",
                    style = MaterialTheme.typography.labelLarge,
                    color = NexusTextSecondary
                )
                PaymentMethod.entries.forEach { method ->
                    val amount = summary.paymentBreakdown[method] ?: 0.0
                    AuditLine(method.displayName, Formatters.usd(amount))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onSendWhatsApp,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("WhatsApp", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = onPrintReport,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Print, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("PDF / 80mm", fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmClose()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = StatusDanger, contentColor = Color.White),
                modifier = Modifier.testTag("confirm_close_shift_button")
            ) {
                Text("Confirmar Cierre", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Volver", color = NexusTextSecondary)
            }
        }
    )
}

@Composable
private fun AuditLine(
    label: String,
    value: String,
    valueColor: Color = NexusTextPrimary,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = if (bold) NexusTextPrimary else NexusTextSecondary
        )
        Text(
            text = value,
            fontFamily = JetBrainsMono,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}
