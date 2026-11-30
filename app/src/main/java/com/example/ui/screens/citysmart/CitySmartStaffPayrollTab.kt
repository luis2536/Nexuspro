package com.example.ui.screens.citysmart

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MunicipalPayrollEntity
import com.example.data.local.MunicipalSectorEntity
import com.example.data.local.MunicipalWorkerEntity
import com.example.data.model.VenezuelaBanksData
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NexusBg
import com.example.ui.theme.NexusBorder
import com.example.ui.theme.NexusCard
import com.example.ui.theme.NexusCardElevated
import com.example.ui.theme.NexusTextPrimary
import com.example.ui.theme.NexusTextSecondary
import com.example.ui.theme.StatusSuccess
import com.example.util.Formatters
import com.example.util.GeoTrackingUtils
import java.util.Locale

@Composable
fun CitySmartStaffPayrollTab(
    sectors: List<MunicipalSectorEntity>,
    workers: List<MunicipalWorkerEntity>,
    payrollRecords: List<MunicipalPayrollEntity>,
    exchangeRateBs: Double,
    isMayorMode: Boolean,
    onWorkerCheckIn: (
        worker: MunicipalWorkerEntity,
        status: String,
        addHours: Double,
        lat: Double,
        lng: Double,
        note: String
    ) -> Unit,
    onAddWorker: (
        fullName: String,
        cedula: String,
        phone: String,
        roleType: String,
        sector: MunicipalSectorEntity,
        residenceAddress: String,
        hourlyRateUsd: Double
    ) -> Unit,
    onSettlePayroll: (
        worker: MunicipalWorkerEntity,
        paymentMethod: String,
        referenceCode: String
    ) -> Unit
) {
    var checkInTarget by remember { mutableStateOf<MunicipalWorkerEntity?>(null) }
    var payrollTarget by remember { mutableStateOf<MunicipalWorkerEntity?>(null) }
    var showNewWorkerDialog by remember { mutableStateOf(false) }

    val pendingPayrollUsd = workers.sumOf { it.hoursWorkedPeriod * it.hourlyRateUsd }
    val paidPayrollUsd = payrollRecords.sumOf { it.amountUsd }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(NexusBg)
    ) {
        // 1. Payroll & Workforce Summary Banner
        item {
            Surface(
                color = NexusCardElevated,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isMayorMode) "CONTROL DE PERSONAL & NÓMINA" else "CHECK-IN & REPORTE TRABAJADOR",
                                fontFamily = JetBrainsMono,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentEmerald
                            )
                            Text(
                                text = "${workers.count { it.workStatus == "EN_CAMPO" || it.workStatus == "EN_RUTA" }} activos en campo • ${workers.size} registrados",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = NexusTextPrimary
                            )
                        }
                        if (isMayorMode) {
                            OutlinedButton(
                                onClick = { showNewWorkerDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .height(36.dp)
                                    .testTag("add_worker_button")
                            ) {
                                Icon(Icons.Default.PersonAdd, null, modifier = Modifier.size(14.dp), tint = AccentCyan)
                                Spacer(Modifier.width(4.dp))
                                Text("Alta", fontSize = 11.sp, color = AccentCyan, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = NexusCard,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, NexusBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text("Nómina por Pagar", fontSize = 10.sp, color = NexusTextSecondary)
                                Text(Formatters.usd(pendingPayrollUsd), fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = AccentAmber)
                                Text(Formatters.bs(pendingPayrollUsd * exchangeRateBs), fontFamily = JetBrainsMono, fontSize = 10.sp, color = NexusTextSecondary)
                            }
                        }
                        Surface(
                            color = NexusCard,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, NexusBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text("Nómina Pagada", fontSize = 10.sp, color = NexusTextSecondary)
                                Text(Formatters.usd(paidPayrollUsd), fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = StatusSuccess)
                                Text("${payrollRecords.size} recibos emitidos", fontSize = 10.sp, color = NexusTextSecondary)
                            }
                        }
                    }
                }
            }
        }

        // 2. Workers Cards
        items(workers, key = { it.id }) { worker ->
            val owedUsd = worker.hoursWorkedPeriod * worker.hourlyRateUsd
            val statusColor = when (worker.workStatus) {
                "EN_CAMPO", "EN_RUTA" -> StatusSuccess
                "EN_BASE" -> AccentCyan
                else -> AccentAmber
            }
            Surface(
                color = NexusCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, NexusBorder),
                modifier = Modifier.testTag("worker_card_${worker.id}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(worker.fullName, fontWeight = FontWeight.Bold, color = NexusTextPrimary, fontSize = 14.sp)
                            Text("${worker.roleType} • ${worker.cedula} • ${worker.sectorName}", fontSize = 11.sp, color = AccentCyan)
                        }
                        Surface(
                            color = statusColor.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = worker.workStatus,
                                fontFamily = JetBrainsMono,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = statusColor,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.Home, null, tint = AccentEmerald, modifier = Modifier.size(13.dp))
                        Text("Vive: ${worker.residenceAddress}", fontSize = 11.sp, color = NexusTextSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.LocationOn, null, tint = AccentAmber, modifier = Modifier.size(13.dp))
                        Text(
                            text = "GPS: ${GeoTrackingUtils.formatCoords(worker.lat, worker.lng)} • ${worker.lastNote}",
                            fontFamily = JetBrainsMono,
                            fontSize = 10.sp,
                            color = NexusTextSecondary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${String.format(Locale.US, "%.1f", worker.hoursWorkedPeriod)}h × ${Formatters.usd(worker.hourlyRateUsd)} = ${Formatters.usd(owedUsd)}",
                            fontFamily = JetBrainsMono,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = NexusTextPrimary
                        )
                        Text(
                            text = Formatters.bs(owedUsd * exchangeRateBs),
                            fontFamily = JetBrainsMono,
                            fontSize = 10.sp,
                            color = NexusTextSecondary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { checkInTarget = worker },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("checkin_worker_${worker.id}")
                        ) {
                            Icon(Icons.Default.Schedule, null, modifier = Modifier.size(15.dp), tint = AccentCyan)
                            Spacer(Modifier.width(4.dp))
                            Text("Estado / +Horas", fontSize = 11.sp, color = AccentCyan)
                        }
                        if (isMayorMode && owedUsd > 0.0) {
                            Button(
                                onClick = { payrollTarget = worker },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald, contentColor = NexusBg),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pay_worker_${worker.id}")
                            ) {
                                Icon(Icons.Default.Payments, null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Pagar Nómina", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 3. Recent Payroll History
        if (payrollRecords.isNotEmpty()) {
            item {
                Text(
                    text = "Historial Reciente de Pagos de Nómina",
                    style = MaterialTheme.typography.titleSmall,
                    color = NexusTextPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            items(payrollRecords.take(8), key = { it.id }) { pay ->
                Surface(
                    color = NexusCardElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NexusBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${pay.workerName} (${pay.hoursPaid}h)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = NexusTextPrimary)
                            Text("${pay.paymentMethod} • Ref: ${pay.referenceCode} • ${pay.sectorName}", fontSize = 10.sp, color = NexusTextSecondary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(Formatters.usd(pay.amountUsd), fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = StatusSuccess)
                            Text(Formatters.bs(pay.amountBs), fontFamily = JetBrainsMono, fontSize = 10.sp, color = NexusTextSecondary)
                        }
                    }
                }
            }
        }
    }

    // Dialog: Worker Field Check-in / Status / Hours
    checkInTarget?.let { worker ->
        var status by remember(worker.id) { mutableStateOf(worker.workStatus) }
        var hoursText by remember { mutableStateOf("4.0") }
        var note by remember(worker.id) { mutableStateOf(worker.lastNote) }

        AlertDialog(
            onDismissRequest = { checkInTarget = null },
            containerColor = NexusCard,
            title = { Text("Reporte en Campo • ${worker.fullName}", color = NexusTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Estado Operativo Actual", fontSize = 12.sp, color = NexusTextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("EN_CAMPO", "EN_RUTA", "EN_BASE", "DESCANSO")) { st ->
                            FilterChip(
                                selected = status == st,
                                onClick = { status = st },
                                label = { Text(st, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AccentCyan.copy(alpha = 0.22f),
                                    selectedLabelColor = AccentCyan
                                )
                            )
                        }
                    }
                    OutlinedTextField(
                        value = hoursText,
                        onValueChange = { hoursText = it },
                        label = { Text("Sumar Horas Trabajadas") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Bitácora / Actividad realizada") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val addH = hoursText.replace(",", ".").toDoubleOrNull() ?: 0.0
                        onWorkerCheckIn(worker, status, addH, worker.lat, worker.lng, note)
                        checkInTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = NexusBg)
                ) {
                    Text("Registrar Check-In", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { checkInTarget = null }) {
                    Text("Cancelar", color = NexusTextSecondary)
                }
            }
        )
    }

    // Dialog: Settle Payroll
    payrollTarget?.let { worker ->
        val amountUsd = worker.hoursWorkedPeriod * worker.hourlyRateUsd
        val amountBs = amountUsd * exchangeRateBs
        var method by remember { mutableStateOf("Pago Móvil") }
        var selectedBank by remember { mutableStateOf(VenezuelaBanksData.BANKS.first()) }
        var refCode by remember { mutableStateOf("PM-${System.currentTimeMillis().toString().takeLast(6)}") }

        AlertDialog(
            onDismissRequest = { payrollTarget = null },
            containerColor = NexusCard,
            title = { Text("Liquidar Nómina • ${worker.fullName}", color = NexusTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = NexusCardElevated,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, NexusBorder)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                            Text("Horas a liquidar: ${worker.hoursWorkedPeriod}h", fontSize = 12.sp, color = NexusTextSecondary)
                            Text("Total USD: ${Formatters.usd(amountUsd)}", fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = StatusSuccess)
                            Text("Total Bs (Tasa ${String.format(Locale.US, "%.2f", exchangeRateBs)}): ${Formatters.bs(amountBs)}", fontFamily = JetBrainsMono, fontSize = 12.sp, color = AccentAmber)
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Pago Móvil", "Transferencia", "Efectivo USD", "Efectivo Bs")) { m ->
                            FilterChip(
                                selected = method == m,
                                onClick = { method = m },
                                label = { Text(m, fontSize = 10.sp) }
                            )
                        }
                    }
                    if (method == "Pago Móvil" || method == "Transferencia") {
                        Text("Banco Emisor Nacional (SUDEBAN)", fontSize = 11.sp, color = NexusTextSecondary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(VenezuelaBanksData.BANKS, key = { it.code }) { bank ->
                                FilterChip(
                                    selected = selectedBank.code == bank.code,
                                    onClick = { selectedBank = bank },
                                    label = { Text(bank.displayLabel, fontSize = 10.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AccentEmerald.copy(alpha = 0.22f),
                                        selectedLabelColor = AccentEmerald
                                    )
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = refCode,
                        onValueChange = { refCode = it },
                        label = { Text("Referencia / Comprobante") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val methodSummary = if (method == "Pago Móvil" || method == "Transferencia") {
                            "$method (${selectedBank.code} ${selectedBank.shortName})"
                        } else {
                            method
                        }
                        onSettlePayroll(worker, methodSummary, refCode)
                        payrollTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald, contentColor = NexusBg)
                ) {
                    Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Confirmar Pago", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { payrollTarget = null }) {
                    Text("Cancelar", color = NexusTextSecondary)
                }
            }
        )
    }

    // Dialog: Add New Municipal Worker
    if (showNewWorkerDialog && sectors.isNotEmpty()) {
        var fullName by remember { mutableStateOf("") }
        var cedula by remember { mutableStateOf("V-") }
        var phone by remember { mutableStateOf("58412") }
        var roleType by remember { mutableStateOf("Cuadrilla Aseo") }
        var selectedSector by remember { mutableStateOf(sectors.first()) }
        var residence by remember { mutableStateOf("") }
        var rateText by remember { mutableStateOf("3.20") }

        AlertDialog(
            onDismissRequest = { showNewWorkerDialog = false },
            containerColor = NexusCard,
            title = { Text("Alta de Trabajador Municipal", color = NexusTextPrimary) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Nombre Completo *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = cedula, onValueChange = { cedula = it }, label = { Text("Cédula") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = rateText, onValueChange = { rateText = it }, label = { Text("Tarifa $/h") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Teléfono") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = residence, onValueChange = { residence = it }, label = { Text("Dirección donde vive") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("Rol Operativo", fontSize = 11.sp, color = NexusTextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Cuadrilla Aseo", "Obras Públicas", "Inspector Fallas", "Promotor Censo", "Operador Maquinaria", "Supervisor Sector")) { r ->
                            FilterChip(selected = roleType == r, onClick = { roleType = r }, label = { Text(r, fontSize = 10.sp) })
                        }
                    }
                    Text("Sector Asignado", fontSize = 11.sp, color = NexusTextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(sectors, key = { it.id }) { s ->
                            FilterChip(selected = selectedSector.id == s.id, onClick = { selectedSector = s }, label = { Text(s.zoneCode, fontSize = 10.sp) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = fullName.isNotBlank(),
                    onClick = {
                        onAddWorker(
                            fullName,
                            cedula,
                            phone,
                            roleType,
                            selectedSector,
                            residence,
                            rateText.replace(",", ".").toDoubleOrNull() ?: 3.0
                        )
                        showNewWorkerDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald, contentColor = NexusBg)
                ) {
                    Text("Registrar Personal", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewWorkerDialog = false }) {
                    Text("Cancelar", color = NexusTextSecondary)
                }
            }
        )
    }
}
