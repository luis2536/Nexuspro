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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MunicipalDepartmentEntity
import com.example.data.local.MunicipalOrdinanceEntity
import com.example.data.local.MunicipalSectorEntity
import com.example.data.local.MunicipalTreasuryEntryEntity
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NexusBg
import com.example.ui.theme.NexusBorder
import com.example.ui.theme.NexusCard
import com.example.ui.theme.NexusCardElevated
import com.example.ui.theme.NexusTextPrimary
import com.example.ui.theme.NexusTextSecondary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess
import com.example.util.FiscalSummary
import com.example.util.Formatters

@Composable
fun CitySmartLoppmTab(
    departments: List<MunicipalDepartmentEntity>,
    treasuryEntries: List<MunicipalTreasuryEntryEntity>,
    ordinances: List<MunicipalOrdinanceEntity>,
    sectors: List<MunicipalSectorEntity>,
    fiscal: FiscalSummary,
    exchangeRateBs: Double,
    onUpdateDepartment: (MunicipalDepartmentEntity, Int, Double, String) -> Unit,
    onAddTreasuryEntry: (String, String, String, String, String, Double, String, String) -> Unit,
    onAddOrdinance: (String, String, String, String, String, String) -> Unit,
    onToggleOrdinanceStatus: (MunicipalOrdinanceEntity) -> Unit
) {
    // 0 = Órganos y Direcciones LOPPM, 1 = Hacienda y Situado, 2 = Gaceta/Ordenanzas/Contraloría
    var subMode by remember { mutableIntStateOf(0) }
    var branchFilter by remember { mutableStateOf("TODOS") }
    var editDeptTarget by remember { mutableStateOf<MunicipalDepartmentEntity?>(null) }
    var showNewTreasuryDialog by remember { mutableStateOf(false) }
    var showNewOrdinanceDialog by remember { mutableStateOf(false) }

    val filteredDepts = remember(departments, branchFilter) {
        if (branchFilter == "TODOS") departments else departments.filter { it.loppmBranch == branchFilter }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NexusBg)
    ) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            SegmentedButton(
                selected = subMode == 0,
                onClick = { subMode = 0 },
                shape = SegmentedButtonDefaults.itemShape(0, 3),
                icon = { Icon(Icons.Default.AccountBalance, null, modifier = Modifier.size(14.dp)) },
                label = { Text("LOPPM (${departments.size})", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("loppm_tab_depts")
            )
            SegmentedButton(
                selected = subMode == 1,
                onClick = { subMode = 1 },
                shape = SegmentedButtonDefaults.itemShape(1, 3),
                icon = { Icon(Icons.Default.AttachMoney, null, modifier = Modifier.size(14.dp)) },
                label = { Text("Hacienda", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("loppm_tab_treasury")
            )
            SegmentedButton(
                selected = subMode == 2,
                onClick = { subMode = 2 },
                shape = SegmentedButtonDefaults.itemShape(2, 3),
                icon = { Icon(Icons.Default.Gavel, null, modifier = Modifier.size(14.dp)) },
                label = { Text("Control/Ley", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("loppm_tab_ordinances")
            )
        }

        when (subMode) {
            0 -> {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val branches = listOf(
                        "TODOS" to "Todos (14)",
                        "EJECUTIVO" to "Alcalde",
                        "DELIBERANTE" to "Concejo",
                        "CONTROL_FISCAL" to "Contraloría",
                        "PLANIFICACION" to "CLPP",
                        "AUXILIAR" to "Sindicatura/Cronista",
                        "DIRECCION" to "8 Direcciones"
                    )
                    items(branches) { (code, label) ->
                        FilterChip(
                            selected = branchFilter == code,
                            onClick = { branchFilter = code },
                            label = { Text(label, fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentCyan.copy(alpha = 0.22f),
                                selectedLabelColor = AccentCyan
                            )
                        )
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    item {
                        Surface(
                            color = NexusCardElevated,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("ESTRUCTURA LEGAL DEL PODER PÚBLICO MUNICIPAL (LOPPM)", fontFamily = JetBrainsMono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AccentCyan)
                                Text(
                                    text = "4 Ramas (Ejecutivo, Concejo, Contraloría, CLPP), 2 Órganos Auxiliares (Sindicatura y Cronista) y 8 Direcciones Operativas de la Alcaldía.",
                                    fontSize = 11.sp,
                                    color = NexusTextSecondary
                                )
                            }
                        }
                    }

                    items(filteredDepts, key = { it.id }) { dept ->
                        val branchColor = when (dept.loppmBranch) {
                            "EJECUTIVO" -> AccentCyan
                            "DELIBERANTE" -> AccentViolet
                            "CONTROL_FISCAL" -> StatusDanger
                            "PLANIFICACION" -> AccentAmber
                            "AUXILIAR" -> AccentEmerald
                            else -> AccentCyan
                        }
                        val execPct = if (dept.allocatedBudgetUsd > 0) {
                            ((dept.executedBudgetUsd / dept.allocatedBudgetUsd) * 100.0).toInt().coerceIn(0, 100)
                        } else 0

                        Surface(
                            color = NexusCard,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, if (dept.operationalStatus == "ALERTA") AccentAmber.copy(alpha = 0.65f) else NexusBorder)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${dept.code} • ${dept.loppmBranch} • ${dept.legalBasis}",
                                        fontFamily = JetBrainsMono,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = branchColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        color = (if (dept.kpiScorePct >= 80) StatusSuccess else AccentAmber).copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "KPI ${dept.kpiScorePct}%",
                                            fontFamily = JetBrainsMono,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (dept.kpiScorePct >= 80) StatusSuccess else AccentAmber,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(dept.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = NexusTextPrimary)
                                Text("${dept.headName} (${dept.headTitle}) • ${dept.staffCount} func.", fontSize = 11.sp, color = AccentCyan)
                                Text("Maniobra LOPPM: ${dept.maneuverProtocol}", fontSize = 11.sp, color = NexusTextSecondary)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Presup: ${Formatters.usd(dept.executedBudgetUsd)} / ${Formatters.usd(dept.allocatedBudgetUsd)} ($execPct%)",
                                        fontFamily = JetBrainsMono,
                                        fontSize = 10.sp,
                                        color = NexusTextPrimary
                                    )
                                    Text(
                                        text = dept.operationalStatus,
                                        fontFamily = JetBrainsMono,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (dept.operationalStatus == "ACTIVO") StatusSuccess else AccentAmber
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { execPct / 100f },
                                    color = branchColor,
                                    trackColor = NexusBorder,
                                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp))
                                )

                                OutlinedButton(
                                    onClick = { editDeptTarget = dept },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Icon(Icons.Default.Tune, null, modifier = Modifier.size(14.dp), tint = AccentCyan)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Actualizar KPI / Ejecución", fontSize = 10.sp, color = AccentCyan)
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // Hacienda Pública Municipal & Situado Constitucional
                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    item {
                        Surface(
                            color = NexusCardElevated,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.55f))
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("HACIENDA PÚBLICA (TÍTULO V LOPPM)", fontFamily = JetBrainsMono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AccentEmerald)
                                        Text(fiscal.fiscalHealthLabel, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = NexusTextPrimary)
                                    }
                                    Button(
                                        onClick = { showNewTreasuryDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald, contentColor = NexusBg),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(36.dp).testTag("add_treasury_entry_button")
                                    ) {
                                        Icon(Icons.Default.Add, null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Asiento", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TreasuryTile("Tributos Propios", Formatters.usd(fiscal.ownTaxRevenueUsd), AccentCyan, Modifier.weight(1f))
                                    TreasuryTile("Situado Const.", Formatters.usd(fiscal.situadoRevenueUsd), AccentAmber, Modifier.weight(1f))
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TreasuryTile("Gasto + Nómina", Formatters.usd(fiscal.totalExpensesUsd + fiscal.committedBudgetUsd), StatusDanger, Modifier.weight(1f))
                                    TreasuryTile("Balance Neto", Formatters.usd(fiscal.netFiscalBalanceUsd), if (fiscal.netFiscalBalanceUsd >= 0) StatusSuccess else StatusDanger, Modifier.weight(1f))
                                }
                                Text(
                                    text = "Equivalente Neto: ${Formatters.bs(fiscal.netFiscalBalanceUsd * exchangeRateBs)} (Tasa ${String.format(java.util.Locale.US, "%.2f", exchangeRateBs)})",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 10.sp,
                                    color = NexusTextSecondary
                                )
                            }
                        }
                    }

                    items(treasuryEntries, key = { it.id }) { entry ->
                        val isIncome = entry.entryType == "INGRESO_TRIBUTARIO" || entry.entryType == "SITUADO_CONSTITUCIONAL" || entry.entryType == "MULTA_TASA"
                        val entryColor = if (isIncome) StatusSuccess else AccentAmber
                        Surface(
                            color = NexusCard,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, NexusBorder)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("${entry.entryType} • ${entry.legalRef}", fontFamily = JetBrainsMono, fontSize = 9.sp, color = entryColor, fontWeight = FontWeight.Bold)
                                    Text(entry.taxCategory, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = NexusTextPrimary)
                                    Text("${entry.sectorName} • ${entry.description}", fontSize = 11.sp, color = NexusTextSecondary)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${if (isIncome) "+" else "-"}${Formatters.usd(entry.amountUsd)}",
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = entryColor
                                    )
                                    Text(entry.status, fontFamily = JetBrainsMono, fontSize = 9.sp, color = NexusTextSecondary)
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                // Gaceta Municipal, Ordenanzas, Sindicatura, Contraloría & CLPP
                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Ordenanzas, Contraloría, Sindicatura & CLPP", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NexusTextPrimary)
                            Button(
                                onClick = { showNewOrdinanceDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentViolet, contentColor = NexusTextPrimary),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(36.dp).testTag("add_ordinance_button")
                            ) {
                                Icon(Icons.Default.Add, null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Instrumento", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    items(ordinances, key = { it.id }) { doc ->
                        val docColor = when (doc.docType) {
                            "ORDENANZA" -> AccentViolet
                            "DECRETO" -> AccentCyan
                            "AUDITORIA_CONTRALORIA" -> StatusDanger
                            "DICTAMEN_SINDICO" -> AccentEmerald
                            else -> AccentAmber
                        }
                        Surface(
                            color = NexusCard,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, docColor.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${doc.codeNumber} • ${doc.docType}", fontFamily = JetBrainsMono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = docColor)
                                    Text(doc.status, fontFamily = JetBrainsMono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (doc.status == "EN_AUDITORIA") AccentAmber else StatusSuccess)
                                }
                                Text(doc.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = NexusTextPrimary)
                                Text("${doc.issuingOrgan} • Alcance: ${doc.sectorScope}", fontSize = 11.sp, color = AccentCyan)
                                Text(doc.summary, fontSize = 11.sp, color = NexusTextSecondary)
                                OutlinedButton(
                                    onClick = { onToggleOrdinanceStatus(doc) },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(14.dp), tint = StatusSuccess)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Validar / Aprobar", fontSize = 10.sp, color = StatusSuccess)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog: Update Department KPI & Executed Budget
    editDeptTarget?.let { dept ->
        var kpi by remember(dept.id) { mutableIntStateOf(dept.kpiScorePct) }
        var extraBudget by remember { mutableStateOf("0") }
        var status by remember(dept.id) { mutableStateOf(dept.operationalStatus) }

        AlertDialog(
            onDismissRequest = { editDeptTarget = null },
            containerColor = NexusCard,
            title = { Text("${dept.code} • Ajustar Gestión", color = NexusTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(dept.name, fontSize = 12.sp, color = AccentCyan, fontWeight = FontWeight.Bold)
                    Text("Cumplimiento KPI: $kpi%", fontFamily = JetBrainsMono, fontSize = 12.sp, color = NexusTextPrimary)
                    Slider(value = kpi.toFloat(), onValueChange = { kpi = it.toInt() }, valueRange = 0f..100f)
                    OutlinedTextField(
                        value = extraBudget,
                        onValueChange = { extraBudget = it },
                        label = { Text("Sumar Ejecución Presupuestaria ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("ACTIVO", "ALERTA", "INTERVENIDO").forEach { st ->
                            FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st, fontSize = 10.sp) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val addUsd = extraBudget.replace(",", ".").toDoubleOrNull() ?: 0.0
                        onUpdateDepartment(dept, kpi, addUsd, status)
                        editDeptTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = NexusBg)
                ) {
                    Text("Guardar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editDeptTarget = null }) { Text("Cancelar", color = NexusTextSecondary) }
            }
        )
    }

    // Dialog: New Treasury Entry
    if (showNewTreasuryDialog) {
        var entryType by remember { mutableStateOf("INGRESO_TRIBUTARIO") }
        var taxCategory by remember { mutableStateOf("Actividades Económicas (Patente)") }
        var sectorName by remember { mutableStateOf(sectors.firstOrNull()?.name ?: "Todo el Municipio") }
        var desc by remember { mutableStateOf("") }
        var amountText by remember { mutableStateOf("2500") }
        var legalRef by remember { mutableStateOf("Art. 205 LOPPM") }

        AlertDialog(
            onDismissRequest = { showNewTreasuryDialog = false },
            containerColor = NexusCard,
            title = { Text("Registrar Movimiento Hacienda LOPPM", color = NexusTextPrimary) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("INGRESO_TRIBUTARIO", "SITUADO_CONSTITUCIONAL", "EGRESO_OBRA", "EGRESO_NOMINA", "MULTA_TASA")) { t ->
                            FilterChip(selected = entryType == t, onClick = { entryType = t }, label = { Text(t, fontSize = 9.sp) })
                        }
                    }
                    OutlinedTextField(value = taxCategory, onValueChange = { taxCategory = it }, label = { Text("Ramo / Tributo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = sectorName, onValueChange = { sectorName = it }, label = { Text("Sector / Parroquia") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Concepto *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = amountText, onValueChange = { amountText = it }, label = { Text("Monto USD *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = legalRef, onValueChange = { legalRef = it }, label = { Text("Base Legal") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = desc.isNotBlank(),
                    onClick = {
                        val amt = amountText.replace(",", ".").toDoubleOrNull() ?: 0.0
                        val st = if (entryType.startsWith("EGRESO")) "EJECUTADO" else "RECAUDADO"
                        onAddTreasuryEntry(entryType, taxCategory, "DIR-01", sectorName, desc, amt, st, legalRef)
                        showNewTreasuryDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald, contentColor = NexusBg)
                ) { Text("Registrar", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showNewTreasuryDialog = false }) { Text("Cancelar", color = NexusTextSecondary) }
            }
        )
    }

    // Dialog: New Ordinance / Decree / Control Document
    if (showNewOrdinanceDialog) {
        var docType by remember { mutableStateOf("DECRETO") }
        var codeNumber by remember { mutableStateOf("DEC-ALC-020") }
        var title by remember { mutableStateOf("") }
        var organ by remember { mutableStateOf("Despacho del Alcalde") }
        var scope by remember { mutableStateOf("Todo el Municipio") }
        var summary by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showNewOrdinanceDialog = false },
            containerColor = NexusCard,
            title = { Text("Publicar Instrumento LOPPM", color = NexusTextPrimary) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("DECRETO", "ORDENANZA", "AUDITORIA_CONTRALORIA", "DICTAMEN_SINDICO", "ACTA_CLPP")) { d ->
                            FilterChip(selected = docType == d, onClick = { docType = d }, label = { Text(d, fontSize = 9.sp) })
                        }
                    }
                    OutlinedTextField(value = codeNumber, onValueChange = { codeNumber = it }, label = { Text("Nro. Gaceta / Código") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = organ, onValueChange = { organ = it }, label = { Text("Órgano Emisor") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = scope, onValueChange = { scope = it }, label = { Text("Alcance / Sector") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Contenido / Resolución") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank(),
                    onClick = {
                        onAddOrdinance(docType, codeNumber, title, organ, scope, summary)
                        showNewOrdinanceDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentViolet, contentColor = NexusTextPrimary)
                ) { Text("Publicar", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showNewOrdinanceDialog = false }) { Text("Cancelar", color = NexusTextSecondary) }
            }
        )
    }
}

@Composable
private fun TreasuryTile(label: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Surface(
        color = NexusCard,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, NexusBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(label, fontSize = 10.sp, color = NexusTextSecondary)
            Text(value, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = color)
        }
    }
}
