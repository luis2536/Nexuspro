package com.example.ui.screens.citysmart

import android.Manifest
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ai.AiActionRecommendation
import com.example.data.ai.MunicipalAgentType
import com.example.data.ai.MunicipalAiUiState
import com.example.data.local.MunicipalAlertEntity
import com.example.data.local.MunicipalSectorEntity
import com.example.data.local.MunicipalTaskEntity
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
import com.example.util.Formatters
import com.example.util.MunicipalDecisionSummary
import com.example.util.MunicipalNotificationHelper
import kotlin.math.max

@Composable
fun CitySmartDecisionsTab(
    subMode: Int,
    onChangeSubMode: (Int) -> Unit,
    decisionSummary: MunicipalDecisionSummary,
    sectors: List<MunicipalSectorEntity>,
    tasks: List<MunicipalTaskEntity>,
    alerts: List<MunicipalAlertEntity>,
    autoWatchEnabled: Boolean,
    aiState: MunicipalAiUiState,
    activeTerritoryLabel: String = "Venezuela • Gestión Territorial",
    isFirebaseReady: Boolean = true,
    onToggleAutoWatch: (Boolean) -> Unit,
    onRunAutoAlarmAudit: (Boolean) -> Unit,
    onCreateManualAlarm: (severity: String, sectorName: String, title: String, message: String) -> Unit,
    onAcknowledgeAlert: (String) -> Unit,
    onJumpToSectorOnMap: (String) -> Unit,
    onRunAgent: (MunicipalAgentType, String) -> Unit,
    onRunStructuredPlan: () -> Unit,
    onAnalyzeFieldPhoto: (Uri, MunicipalSectorEntity, String) -> Unit,
    onExecuteRecommendation: (AiActionRecommendation, MunicipalSectorEntity) -> Unit,
    onCreateOrderFromPhoto: (String, MunicipalSectorEntity, String, String, String, String, String) -> Unit,
    onPublishAiPauta: (String, String, MunicipalSectorEntity) -> Unit
) {
    val unackCount = alerts.count { !it.isAcknowledged }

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
                onClick = { onChangeSubMode(0) },
                shape = SegmentedButtonDefaults.itemShape(0, 3),
                icon = { Icon(Icons.Default.BarChart, null, modifier = Modifier.size(14.dp)) },
                label = { Text("Decisiones", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("decisions_subtab_analytics")
            )
            SegmentedButton(
                selected = subMode == 1,
                onClick = { onChangeSubMode(1) },
                shape = SegmentedButtonDefaults.itemShape(1, 3),
                icon = { Icon(Icons.Default.NotificationsActive, null, modifier = Modifier.size(14.dp)) },
                label = { Text("Alarmas ($unackCount)", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("decisions_subtab_alarms")
            )
            SegmentedButton(
                selected = subMode == 2,
                onClick = { onChangeSubMode(2) },
                shape = SegmentedButtonDefaults.itemShape(2, 3),
                icon = { Icon(Icons.Default.Psychology, null, modifier = Modifier.size(14.dp)) },
                label = { Text("Agentes IA", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("decisions_subtab_ai")
            )
        }

        when (subMode) {
            0 -> DecisionsAnalyticsSection(
                summary = decisionSummary,
                sectors = sectors,
                tasks = tasks,
                onJumpToSectorOnMap = onJumpToSectorOnMap
            )

            1 -> AlarmsCenterSection(
                alerts = alerts,
                sectors = sectors,
                autoWatchEnabled = autoWatchEnabled,
                onToggleAutoWatch = onToggleAutoWatch,
                onRunAutoAlarmAudit = onRunAutoAlarmAudit,
                onCreateManualAlarm = onCreateManualAlarm,
                onAcknowledgeAlert = onAcknowledgeAlert
            )

            else -> CitySmartAiConsoleSection(
                aiState = aiState,
                sectors = sectors,
                activeTerritoryLabel = activeTerritoryLabel,
                isFirebaseReady = isFirebaseReady,
                onRunAgent = onRunAgent,
                onRunStructuredPlan = onRunStructuredPlan,
                onAnalyzeFieldPhoto = onAnalyzeFieldPhoto,
                onExecuteRecommendation = onExecuteRecommendation,
                onCreateOrderFromPhoto = onCreateOrderFromPhoto,
                onPublishAiPauta = onPublishAiPauta
            )
        }
    }
}

@Composable
private fun DecisionsAnalyticsSection(
    summary: MunicipalDecisionSummary,
    sectors: List<MunicipalSectorEntity>,
    tasks: List<MunicipalTaskEntity>,
    onJumpToSectorOnMap: (String) -> Unit
) {
    val healthColor = when {
        summary.healthScore >= 85 -> StatusSuccess
        summary.healthScore >= 70 -> AccentCyan
        summary.healthScore >= 50 -> AccentAmber
        else -> StatusDanger
    }

    val taskSlices = remember(tasks) {
        listOf(
            Triple("Obras", tasks.count { it.category == "OBRA" }.coerceAtLeast(1), AccentCyan),
            Triple("Basura", tasks.count { it.category == "BASURA" }.coerceAtLeast(1), AccentEmerald),
            Triple("Fallas", tasks.count { it.category == "FALLA" }.coerceAtLeast(1), StatusDanger),
            Triple("Censo/Viv", tasks.count { it.category == "VIVIENDA_CENSO" }.coerceAtLeast(1), AccentAmber),
            Triple("Pautas", tasks.count { it.category == "PAUTA" }.coerceAtLeast(1), AccentViolet)
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. Municipal Health Gauge
        item {
            Surface(
                color = NexusCardElevated,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, healthColor.copy(alpha = 0.55f)),
                modifier = Modifier.testTag("municipal_health_gauge_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(94.dp)) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = 14f
                            val diameter = size.minDimension - strokeW
                            val topLeft = Offset(strokeW / 2f, strokeW / 2f)
                            drawArc(
                                color = NexusBorder,
                                startAngle = 135f,
                                sweepAngle = 270f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = Size(diameter, diameter),
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = healthColor,
                                startAngle = 135f,
                                sweepAngle = 270f * (summary.healthScore / 100f),
                                useCenter = false,
                                topLeft = topLeft,
                                size = Size(diameter, diameter),
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${summary.healthScore}", fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = healthColor)
                            Text(summary.healthGrade, fontFamily = JetBrainsMono, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = NexusTextPrimary)
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("ÍNDICE DE SALUD MUNICIPAL", fontFamily = JetBrainsMono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = healthColor)
                        Text("Aseo: ${summary.wasteAveragePct}% • Fuerza Activa: ${summary.workforceActivePct}%", fontSize = 11.sp, color = NexusTextPrimary)
                        Text("KPI LOPPM: ${summary.deptKpiAveragePct}% • Avance Tareas: ${summary.taskCompletionPct}%", fontSize = 11.sp, color = NexusTextSecondary)
                        Text("Fallas Críticas: ${summary.criticalFaultsCount} • Stock Bajo: ${summary.lowStockCount}", fontSize = 11.sp, color = if (summary.lowStockCount > 0 || summary.criticalFaultsCount > 0) AccentAmber else StatusSuccess)
                    }
                }
            }
        }

        // 2. Fiscal LOPPM Canvas Comparison Bars
        item {
            Surface(
                color = NexusCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, NexusBorder)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Balance Fiscal LOPPM (Hacienda vs Egresos)", style = MaterialTheme.typography.titleSmall, color = NexusTextPrimary, fontWeight = FontWeight.Bold)
                        Text(summary.fiscal.fiscalHealthLabel, fontFamily = JetBrainsMono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (summary.fiscal.netFiscalBalanceUsd >= 0) StatusSuccess else StatusDanger)
                    }
                    val maxBar = max(summary.fiscal.totalIncomeUsd, summary.fiscal.totalExpensesUsd + summary.fiscal.committedBudgetUsd).coerceAtLeast(1.0)
                    FiscalCanvasBar("Tributos Propios", summary.fiscal.ownTaxRevenueUsd, maxBar, AccentCyan)
                    FiscalCanvasBar("Situado Const.", summary.fiscal.situadoRevenueUsd, maxBar, AccentAmber)
                    FiscalCanvasBar("Ejecutado + Nómina", summary.fiscal.totalExpensesUsd + summary.fiscal.committedBudgetUsd, maxBar, StatusDanger)
                    Text(
                        text = "Disponibilidad Neta: ${Formatters.usd(summary.fiscal.netFiscalBalanceUsd)} • Nómina Pendiente: ${Formatters.usd(summary.pendingPayrollUsd)}",
                        fontFamily = JetBrainsMono,
                        fontSize = 10.sp,
                        color = NexusTextSecondary
                    )
                }
            }
        }

        // 3. Top Executive Decision Actions
        if (summary.topDecisionActions.isNotEmpty()) {
            item {
                Surface(
                    color = NexusCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("AGENDA DE DECISIÓN INMEDIATA (DESPACHO)", fontFamily = JetBrainsMono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AccentCyan)
                        summary.topDecisionActions.forEach { action ->
                            Text(action, fontSize = 11.sp, color = NexusTextPrimary)
                        }
                    }
                }
            }
        }

        // 4. Sector Risk Ranking Cards
        item {
            Text("Ranking de Riesgo y Prioridad por Sector", style = MaterialTheme.typography.titleSmall, color = NexusTextPrimary, fontWeight = FontWeight.Bold)
        }
        items(summary.sectorRisks, key = { it.sectorId }) { risk ->
            val rColor = when (risk.riskLevel) {
                "CRÍTICO" -> StatusDanger
                "ALTO" -> AccentAmber
                else -> StatusSuccess
            }
            Surface(
                color = NexusCard,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, rColor.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${risk.zoneCode} • ${risk.sectorName}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = NexusTextPrimary, modifier = Modifier.weight(1f))
                        Text("RIESGO ${risk.riskScore}/100 (${risk.riskLevel})", fontFamily = JetBrainsMono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = rColor)
                    }
                    Text("Brecha Aseo: ${risk.wasteGapPct}% • Fallas: ${risk.openFaults} • Fuerza: ${risk.staffingPct}%", fontFamily = JetBrainsMono, fontSize = 10.sp, color = NexusTextSecondary)
                    Text(risk.recommendedAction, fontSize = 11.sp, color = NexusTextPrimary)
                    OutlinedButton(
                        onClick = { onJumpToSectorOnMap(risk.sectorId) },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(Icons.Default.Map, null, modifier = Modifier.size(14.dp), tint = AccentCyan)
                        Spacer(Modifier.width(4.dp))
                        Text("Ver en Mapa", fontSize = 10.sp, color = AccentCyan)
                    }
                }
            }
        }

        // 5. Operational Distribution Donut & Sector Coverage
        item {
            Surface(
                color = NexusCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, NexusBorder),
                modifier = Modifier.testTag("stats_donut_card")
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Distribución Operativa del Municipio", style = MaterialTheme.typography.titleSmall, color = NexusTextPrimary, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                        val totalCount = taskSlices.sumOf { it.second }.coerceAtLeast(1)
                        Canvas(modifier = Modifier.size(120.dp)) {
                            var startAngle = -90f
                            val strokeW = 24f
                            val diameter = size.minDimension - strokeW
                            val topLeft = Offset(strokeW / 2f, strokeW / 2f)
                            taskSlices.forEach { (_, count, color) ->
                                val sweep = (count.toFloat() / totalCount.toFloat()) * 360f
                                drawArc(
                                    color = color,
                                    startAngle = startAngle,
                                    sweepAngle = (sweep - 4f).coerceAtLeast(4f),
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = Size(diameter, diameter),
                                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                )
                                startAngle += sweep
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            taskSlices.forEach { (label, count, color) ->
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(color))
                                    Text("$label: $count", fontSize = 11.sp, color = NexusTextPrimary, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    sectors.forEach { sec ->
                        val activeRatio = if (sec.totalWorkers > 0) sec.activeWorkersNow.toFloat() / sec.totalWorkers.toFloat() else 0f
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(sec.zoneCode, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NexusTextPrimary)
                                Text("Aseo ${sec.wasteProgressPct}% | Pers ${sec.activeWorkersNow}/${sec.totalWorkers}", fontFamily = JetBrainsMono, fontSize = 10.sp, color = AccentCyan)
                            }
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(NexusCardElevated)
                            ) {
                                drawRect(color = AccentEmerald, size = Size(size.width * (sec.wasteProgressPct / 100f), size.height * 0.55f))
                                drawRect(color = AccentCyan, topLeft = Offset(0f, size.height * 0.58f), size = Size(size.width * activeRatio, size.height * 0.42f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AlarmsCenterSection(
    alerts: List<MunicipalAlertEntity>,
    sectors: List<MunicipalSectorEntity>,
    autoWatchEnabled: Boolean,
    onToggleAutoWatch: (Boolean) -> Unit,
    onRunAutoAlarmAudit: (Boolean) -> Unit,
    onCreateManualAlarm: (String, String, String, String) -> Unit,
    onAcknowledgeAlert: (String) -> Unit
) {
    val context = LocalContext.current
    var showNewAlarmDialog by remember { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onRunAutoAlarmAudit(granted)
    }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                color = NexusCardElevated,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("CENTRAL DE ALARMAS Y NOTIFICACIONES", fontFamily = JetBrainsMono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StatusDanger)
                            Text("Vigilancia de fallas, stock bajo, sobretiempo y KPIs LOPPM", fontSize = 11.sp, color = NexusTextSecondary)
                        }
                        Switch(checked = autoWatchEnabled, onCheckedChange = onToggleAutoWatch)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !MunicipalNotificationHelper.hasNotificationPermission(context)
                                ) {
                                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onRunAutoAlarmAudit(true)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StatusDanger, contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(46.dp)
                                .testTag("run_alarm_audit_push_button")
                        ) {
                            Icon(Icons.Default.NotificationsActive, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Auditar & Notificar Push", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { showNewAlarmDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("emit_manual_alarm_button")
                        ) {
                            Icon(Icons.Default.AddAlert, null, modifier = Modifier.size(16.dp), tint = AccentAmber)
                            Spacer(Modifier.width(4.dp))
                            Text("Emitir Alerta", fontSize = 11.sp, color = AccentAmber)
                        }
                    }
                }
            }
        }

        items(alerts, key = { it.id }) { alert ->
            val sevColor = when {
                alert.isAcknowledged -> StatusSuccess
                alert.severity == "CRITICA" -> StatusDanger
                alert.severity == "ALTA" -> AccentAmber
                else -> AccentCyan
            }
            Surface(
                color = NexusCard,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, sevColor.copy(alpha = if (alert.isAcknowledged) 0.25f else 0.6f))
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Icon(
                                imageVector = if (alert.isAcknowledged) Icons.Default.CheckCircle else Icons.Default.Warning,
                                contentDescription = null,
                                tint = sevColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "${alert.severity} • ${alert.category}",
                                fontFamily = JetBrainsMono,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = sevColor
                            )
                        }
                        Text(Formatters.timeOnly(alert.createdAt), fontFamily = JetBrainsMono, fontSize = 10.sp, color = NexusTextSecondary)
                    }
                    Text(alert.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = NexusTextPrimary)
                    Text("${alert.sectorName} • ${alert.departmentName}", fontSize = 11.sp, color = AccentCyan)
                    Text(alert.message, fontSize = 11.sp, color = NexusTextSecondary)
                    if (!alert.isAcknowledged) {
                        OutlinedButton(
                            onClick = { onAcknowledgeAlert(alert.id) },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(14.dp), tint = StatusSuccess)
                            Spacer(Modifier.width(4.dp))
                            Text("Atender / Archivar", fontSize = 10.sp, color = StatusSuccess)
                        }
                    }
                }
            }
        }
    }

    if (showNewAlarmDialog) {
        var severity by remember { mutableStateOf("CRITICA") }
        var sectorName by remember { mutableStateOf(sectors.firstOrNull()?.name ?: "Todo el Municipio") }
        var title by remember { mutableStateOf("") }
        var message by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showNewAlarmDialog = false },
            containerColor = NexusCard,
            title = { Text("Emitir Alarma / Orden Urgente", color = NexusTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("CRITICA", "ALTA", "MEDIA")) { sev ->
                            FilterChip(selected = severity == sev, onClick = { severity = sev }, label = { Text(sev, fontSize = 10.sp) })
                        }
                    }
                    OutlinedTextField(value = sectorName, onValueChange = { sectorName = it }, label = { Text("Sector") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título de la Alarma *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Detalle / Instrucción") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank(),
                    onClick = {
                        onCreateManualAlarm(severity, sectorName, title, message)
                        showNewAlarmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusDanger, contentColor = Color.White)
                ) { Text("Emitir Push", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showNewAlarmDialog = false }) { Text("Cancelar", color = NexusTextSecondary) }
            }
        )
    }
}

@Composable
private fun FiscalCanvasBar(label: String, valueUsd: Double, maxUsd: Double, color: Color) {
    val ratio = (valueUsd / maxUsd).toFloat().coerceIn(0.03f, 1f)
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 11.sp, color = NexusTextPrimary)
            Text(Formatters.usd(valueUsd), fontFamily = JetBrainsMono, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(NexusCardElevated)
        ) {
            drawRect(color = color, size = Size(size.width * ratio, size.height))
        }
    }
}
