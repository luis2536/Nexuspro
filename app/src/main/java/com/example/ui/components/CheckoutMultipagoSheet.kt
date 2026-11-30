package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppConfigEntity
import com.example.data.local.CustomerEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.CartItem
import com.example.data.model.JsonCodec
import com.example.data.model.PaymentEntry
import com.example.data.model.PaymentMethod
import com.example.data.model.VenezuelaBanksData
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NexusBg
import com.example.ui.theme.NexusBorder
import com.example.ui.theme.NexusCard
import com.example.ui.theme.NexusCardElevated
import com.example.ui.theme.NexusTextPrimary
import com.example.ui.theme.NexusTextSecondary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess
import com.example.util.Formatters
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CheckoutMultipagoSheet(
    cartItems: List<CartItem>,
    customer: CustomerEntity,
    exchangeRateBs: Double,
    accentColor: Color,
    onIncrement: (CartItem) -> Unit,
    onDecrement: (String) -> Unit,
    onClearCart: () -> Unit,
    onConfirmSale: (
        payments: List<PaymentEntry>,
        discountUsd: Double,
        sendToDeliveryRoute: Boolean,
        deliveryAddress: String,
        deliveryLat: Double,
        deliveryLng: Double,
        redeemLoyaltyReward: Boolean
    ) -> Unit,
    onDismiss: () -> Unit,
    config: AppConfigEntity? = null
) {
    BackHandler(onBack = onDismiss)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val subtotalUsd = cartItems.sumOf { it.lineTotalUsd }
    val canRedeemLoyalty = customer.id != "cust_general" && customer.loyaltyPoints >= customer.loyaltyTarget
    var redeemLoyalty by remember { mutableStateOf(false) }

    // Loyalty reward gives up to $5.00 or 100% off lowest item
    val discountUsd = if (redeemLoyalty && canRedeemLoyalty) {
        cartItems.minOfOrNull { it.priceUsd } ?: 0.0
    } else {
        0.0
    }
    val totalDueUsd = (subtotalUsd - discountUsd).coerceAtLeast(0.0)
    val totalDueBs = totalDueUsd * exchangeRateBs

    val paymentEntries = remember { mutableStateListOf<PaymentEntry>() }
    val paidSoFarUsd = paymentEntries.sumOf { it.amountUsd }
    val remainingUsd = (totalDueUsd - paidSoFarUsd).coerceAtLeast(0.0)

    var selectedMethod by remember { mutableStateOf(PaymentMethod.CASH_USD) }
    var amountInput by remember(remainingUsd) {
        mutableStateOf(String.format(java.util.Locale.US, "%.2f", if (remainingUsd > 0.0) remainingUsd else totalDueUsd))
    }
    var cashTenderedInput by remember(remainingUsd) {
        mutableStateOf(String.format(java.util.Locale.US, "%.2f", if (remainingUsd > 0.0) remainingUsd else totalDueUsd))
    }
    var referenceInput by remember { mutableStateOf("") }
    var batchInput by remember { mutableStateOf("") }
    var selectedBank by remember(config?.merchantBankCode) {
        mutableStateOf(VenezuelaBanksData.findByCode(config?.merchantBankCode ?: "0102"))
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    var sendToDelivery by remember { mutableStateOf(false) }
    var deliveryAddress by remember { mutableStateOf("Av. Francisco de Miranda, Chacao") }
    var deliveryLat by remember { mutableStateOf(10.4910) }
    var deliveryLng by remember { mutableStateOf(-66.8535) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NexusCard
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pasarela Multipago & Despacho",
                    style = MaterialTheme.typography.headlineSmall,
                    color = NexusTextPrimary
                )
                TextButton(onClick = {
                    onClearCart()
                    onDismiss()
                }) {
                    Text("Vaciar", color = StatusDanger)
                }
            }

            // Cart summary items
            Surface(
                color = NexusCardElevated,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, NexusBorder)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    cartItems.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.bodyMedium, color = NexusTextPrimary, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${Formatters.usd(item.priceUsd)} c/u",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 11.sp,
                                    color = NexusTextSecondary
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onDecrement(item.productId) }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Default.Remove, "Restar", tint = NexusTextPrimary, modifier = Modifier.size(16.dp))
                                }
                                Text(
                                    "${item.quantity}",
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                                IconButton(onClick = { onIncrement(item) }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Default.Add, "Sumar", tint = NexusTextPrimary, modifier = Modifier.size(16.dp))
                                }
                                Text(
                                    Formatters.usd(item.lineTotalUsd),
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    color = NexusTextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Loyalty 10/10 Redemption Banner
            if (canRedeemLoyalty) {
                Surface(
                    color = AccentAmber.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Stars, null, tint = AccentAmber)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("¡${customer.loyaltyPoints}/${customer.loyaltyTarget} Fidelidad Completa!", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AccentAmber)
                                Text("Canjear 1 ítem gratis en esta orden", fontSize = 11.sp, color = NexusTextSecondary)
                            }
                        }
                        Switch(checked = redeemLoyalty, onCheckedChange = { redeemLoyalty = it })
                    }
                }
            }

            // Total KPI Card
            Surface(
                color = accentColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("TOTAL A COBRAR", fontSize = 11.sp, color = accentColor, fontWeight = FontWeight.Bold)
                        Text(Formatters.usd(totalDueUsd), fontFamily = JetBrainsMono, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = NexusTextPrimary)
                        Text(Formatters.bs(totalDueBs), fontFamily = JetBrainsMono, fontSize = 13.sp, color = NexusTextSecondary)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("RESTANTE", fontSize = 11.sp, color = NexusTextSecondary)
                        Text(
                            Formatters.usd(remainingUsd),
                            fontFamily = JetBrainsMono,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (remainingUsd <= 0.009) StatusSuccess else AccentAmber
                        )
                    }
                }
            }

            // Added Payment Lines
            if (paymentEntries.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Pagos Agregados", style = MaterialTheme.typography.labelLarge, color = NexusTextSecondary)
                    paymentEntries.forEachIndexed { idx, entry ->
                        Surface(
                            color = NexusCardElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, NexusBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.methodLabel, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = NexusTextPrimary)
                                    val detail = buildString {
                                        if (entry.bankCode.isNotBlank()) append("Banco: ${entry.bankCode} ")
                                        if (entry.referenceCode.isNotBlank()) append("Ref: ${entry.referenceCode} ")
                                        if (entry.batchCode.isNotBlank()) append("Lote: ${entry.batchCode} ")
                                        if (entry.changeUsd > 0) append("Vuelto: ${Formatters.usd(entry.changeUsd)}")
                                    }
                                    if (detail.isNotBlank()) {
                                        Text(detail, fontFamily = JetBrainsMono, fontSize = 11.sp, color = NexusTextSecondary)
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(Formatters.usd(entry.amountUsd), fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, color = StatusSuccess)
                                    IconButton(onClick = { paymentEntries.removeAt(idx) }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Default.Delete, "Eliminar pago", tint = StatusDanger, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Add Payment Method Builder (shown while remaining > 0.01)
            if (remainingUsd > 0.009 || paymentEntries.isEmpty()) {
                Text("Agregar Método de Pago", style = MaterialTheme.typography.titleSmall, color = NexusTextPrimary, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PaymentMethod.entries.forEach { method ->
                        val active = method == selectedMethod
                        FilterChip(
                            selected = active,
                            onClick = {
                                selectedMethod = method
                                validationError = null
                            },
                            label = { Text(method.displayName, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accentColor.copy(alpha = 0.22f),
                                selectedLabelColor = accentColor
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it },
                        label = { Text(if (selectedMethod == PaymentMethod.CASH_BS) "Monto a abonar (USD eq.)" else "Monto USD ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    if (selectedMethod == PaymentMethod.CASH_USD) {
                        OutlinedTextField(
                            value = cashTenderedInput,
                            onValueChange = { cashTenderedInput = it },
                            label = { Text("Billete Recibido ($)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (selectedMethod == PaymentMethod.CASH_USD) {
                    val amt = amountInput.replace(",", ".").toDoubleOrNull() ?: 0.0
                    val tendered = cashTenderedInput.replace(",", ".").toDoubleOrNull() ?: 0.0
                    val change = (tendered - amt).coerceAtLeast(0.0)
                    Text(
                        text = "Calculadora de Vuelto: ${Formatters.usd(change)} (${Formatters.bs(change * exchangeRateBs)})",
                        fontFamily = JetBrainsMono,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (change > 0) StatusSuccess else NexusTextSecondary
                    )
                }

                if (selectedMethod == PaymentMethod.CASH_BS) {
                    val amtUsd = amountInput.replace(",", ".").toDoubleOrNull() ?: 0.0
                    Text(
                        text = "Equivalente a recibir en Bs: ${Formatters.bs(amtUsd * exchangeRateBs)}",
                        fontFamily = JetBrainsMono,
                        fontSize = 12.sp,
                        color = accentColor
                    )
                }

                if (selectedMethod == PaymentMethod.PAGO_MOVIL) {
                    if (config != null) {
                        Surface(
                            color = NexusCardElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "RECEPTOR PAGO MÓVIL COMERCIO",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor
                                )
                                Text(
                                    text = "${config.merchantBankCode} • ${config.merchantBankName} | ${config.merchantDocumentId}",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NexusTextPrimary
                                )
                                Text(
                                    text = "Teléfono: ${config.merchantPagoMovilPhone} • Tasa ${String.format(java.util.Locale.US, "%.2f", exchangeRateBs)} Bs/$",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 11.sp,
                                    color = NexusTextSecondary
                                )
                            }
                        }
                    }

                    Text("Banco Emisor (SUDEBAN Venezuela)", fontSize = 11.sp, color = NexusTextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(VenezuelaBanksData.BANKS, key = { it.code }) { bank ->
                            FilterChip(
                                selected = selectedBank.code == bank.code,
                                onClick = { selectedBank = bank },
                                label = { Text(bank.displayLabel, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accentColor.copy(alpha = 0.22f),
                                    selectedLabelColor = accentColor
                                )
                            )
                        }
                    }
                }

                if (selectedMethod.requiresReference) {
                    OutlinedTextField(
                        value = referenceInput,
                        onValueChange = {
                            referenceInput = it
                            validationError = null
                        },
                        label = {
                            Text(
                                if (selectedMethod == PaymentMethod.PAGO_MOVIL) {
                                    "Número de Referencia (Obligatorio)"
                                } else {
                                    "Referencia / Hash Zelle / Cripto / Stripe"
                                }
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payment_reference_input")
                    )
                }

                if (selectedMethod.requiresBatch) {
                    OutlinedTextField(
                        value = batchInput,
                        onValueChange = {
                            batchInput = it
                            validationError = null
                        },
                        label = { Text("Código de Lote / Aprobación POS (Obligatorio)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payment_batch_input")
                    )
                }

                validationError?.let { err ->
                    Text(err, color = StatusDanger, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = {
                        val rawAmt = amountInput.replace(",", ".").toDoubleOrNull() ?: 0.0
                        val targetCap = if (remainingUsd > 0.0) remainingUsd else totalDueUsd
                        val amtUsd = rawAmt.coerceAtMost(targetCap).coerceAtLeast(0.0)
                        if (amtUsd <= 0.0) {
                            validationError = "Ingresa un monto válido mayor a 0"
                            return@OutlinedButton
                        }
                        if (selectedMethod == PaymentMethod.PAGO_MOVIL && referenceInput.isBlank()) {
                            validationError = "El número de referencia es obligatorio para Pago Móvil / Transferencia"
                            return@OutlinedButton
                        }
                        if (selectedMethod == PaymentMethod.POS_CARD && batchInput.isBlank()) {
                            validationError = "El código de lote/aprobación es obligatorio para Punto de Venta"
                            return@OutlinedButton
                        }
                        val tendered = if (selectedMethod == PaymentMethod.CASH_USD) {
                            cashTenderedInput.replace(",", ".").toDoubleOrNull() ?: amtUsd
                        } else amtUsd
                        val change = if (selectedMethod == PaymentMethod.CASH_USD) {
                            (tendered - amtUsd).coerceAtLeast(0.0)
                        } else 0.0

                        paymentEntries.add(
                            PaymentEntry(
                                methodCode = selectedMethod.code,
                                methodLabel = if (selectedMethod == PaymentMethod.PAGO_MOVIL) {
                                    "Pago Móvil (${selectedBank.shortName})"
                                } else {
                                    selectedMethod.displayName
                                },
                                amountUsd = amtUsd,
                                amountBs = amtUsd * exchangeRateBs,
                                referenceCode = referenceInput.trim(),
                                batchCode = batchInput.trim(),
                                cashTenderedUsd = tendered,
                                changeUsd = change,
                                bankCode = if (selectedMethod == PaymentMethod.PAGO_MOVIL) selectedBank.code else ""
                            )
                        )
                        referenceInput = ""
                        batchInput = ""
                        validationError = null
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("add_payment_entry_button")
                ) {
                    Icon(Icons.Default.Payments, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Agregar Pago al Ticket", fontWeight = FontWeight.SemiBold)
                }
            }

            HorizontalDivider(color = NexusBorder)

            // Delivery / Route Toggle
            Surface(
                color = NexusCardElevated,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, NexusBorder)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocalShipping, null, tint = accentColor)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Enviar a Ruta / Delivery", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = NexusTextPrimary)
                                Text("Genera orden con rastreo GPS", fontSize = 11.sp, color = NexusTextSecondary)
                            }
                        }
                        Switch(checked = sendToDelivery, onCheckedChange = { sendToDelivery = it })
                    }

                    if (sendToDelivery) {
                        OutlinedTextField(
                            value = deliveryAddress,
                            onValueChange = { deliveryAddress = it },
                            label = { Text("Dirección Destino") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = abs(deliveryLat - 10.4910) < 0.001,
                                onClick = { deliveryLat = 10.4910; deliveryLng = -66.8535; deliveryAddress = "Chacao / Altamira" },
                                label = { Text("Zona Este", fontSize = 11.sp) }
                            )
                            FilterChip(
                                selected = abs(deliveryLat - 10.4806) < 0.001,
                                onClick = { deliveryLat = 10.4806; deliveryLng = -66.9036; deliveryAddress = "Centro / Plaza Vzla" },
                                label = { Text("Zona Centro", fontSize = 11.sp) }
                            )
                            FilterChip(
                                selected = abs(deliveryLat - 10.4650) < 0.001,
                                onClick = { deliveryLat = 10.4650; deliveryLng = -66.8750; deliveryAddress = "Las Mercedes" },
                                label = { Text("Zona Sur", fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }

            val isFullyCovered = remainingUsd <= 0.01 && (paymentEntries.isNotEmpty() || totalDueUsd == 0.0)

            Button(
                onClick = {
                    val finalPayments = if (paymentEntries.isEmpty() && totalDueUsd == 0.0) {
                        listOf(PaymentEntry("LOYALTY_REWARD", "Canje Fidelidad", 0.0, 0.0))
                    } else {
                        paymentEntries.toList()
                    }
                    onConfirmSale(
                        finalPayments,
                        discountUsd,
                        sendToDelivery,
                        deliveryAddress,
                        deliveryLat,
                        deliveryLng,
                        redeemLoyalty
                    )
                    onDismiss()
                },
                enabled = isFullyCovered,
                colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = NexusBg),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("confirm_sale_button")
            ) {
                Icon(Icons.Default.CheckCircle, null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isFullyCovered) "CONFIRMAR VENTA Y DESCONTAR STOCK" else "FALTA CUBRIR ${Formatters.usd(remainingUsd)}",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun PostSaleReceiptDialog(
    transaction: TransactionEntity,
    accentColor: Color,
    onSendWhatsApp: () -> Unit,
    onPrintThermal: () -> Unit,
    onDismiss: () -> Unit
) {
    val items = remember(transaction.itemsJson) { JsonCodec.decodeSaleItems(transaction.itemsJson) }
    val payments = remember(transaction.paymentsJson) { JsonCodec.decodePayments(transaction.paymentsJson) }
    val totalChange = payments.sumOf { it.changeUsd }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NexusCard,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, null, tint = StatusSuccess)
                    Spacer(Modifier.width(8.dp))
                    Text("Venta ${transaction.ticketNumber}", style = MaterialTheme.typography.headlineSmall, color = NexusTextPrimary)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, "Cerrar", tint = NexusTextSecondary)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Cliente: ${transaction.customerName}", color = NexusTextSecondary, fontSize = 13.sp)
                Surface(color = NexusCardElevated, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, NexusBorder)) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items.forEach { line ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${line.quantity}x ${line.productName}", fontSize = 12.sp, color = NexusTextPrimary)
                                Text(Formatters.usd(line.lineTotalUsd), fontFamily = JetBrainsMono, fontSize = 12.sp, color = NexusTextPrimary)
                            }
                        }
                        HorizontalDivider(color = NexusBorder, modifier = Modifier.padding(vertical = 4.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("TOTAL", fontWeight = FontWeight.Bold, color = NexusTextPrimary)
                            Text("${Formatters.usd(transaction.totalUsd)} (${Formatters.bs(transaction.totalBs)})", fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, color = accentColor)
                        }
                        if (totalChange > 0.0) {
                            Text(
                                "Vuelto entregado: ${Formatters.usd(totalChange)}",
                                fontFamily = JetBrainsMono,
                                fontSize = 12.sp,
                                color = StatusSuccess
                            )
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onSendWhatsApp,
                        colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess, contentColor = NexusBg),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("WhatsApp", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = onPrintThermal,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Print, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Ticket 80mm", fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = NexusBg)
            ) {
                Text("Nueva Venta", fontWeight = FontWeight.Bold)
            }
        }
    )
}
