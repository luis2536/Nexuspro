package com.example.ui.screens.citysmart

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ai.MunicipalAgentType
import com.example.data.ai.MunicipalAiUiState
import com.example.data.local.MunicipalPayrollEntity
import com.example.data.local.MunicipalSectorEntity
import com.example.data.local.MunicipalTaskEntity
import com.example.data.local.MunicipalWarehouseEntity
import com.example.data.local.MunicipalWorkerEntity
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
import java.util.Locale

@Composable
fun CitySmartStatsTab(
    sectors: List<MunicipalSectorEntity>,
    workers: List<MunicipalWorkerEntity>,
    tasks: List<MunicipalTaskEntity>,
    payroll: List<MunicipalPayrollEntity>,
    warehouse: List<MunicipalWarehouseEntity>,
    exchangeRateBs: Double
) {
    val totalCensus = sectors.sumOf { it.householdsCensused }
    val totalHousing = sectors.sumOf { it.housingUnitsImproved }
    val totalHours = tasks.sumOf { it.hoursLogged } + workers.sumOf { it.hoursWorkedPeriod }
    val totalBudget = tasks.sumOf { it.budgetUsd }
    val totalPaid = payroll.sumOf { it.amountUsd }
    val avgWaste = if (sectors.isEmpty()) 0 else sectors.sumOf { it.wasteProgressPct } / sectors.size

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
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(NexusBg)
    ) {
        // 1. Top Executive KPI Matrix
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExecKpiTile("Censo Familias", "$totalCensus", "Viviendas+: $totalHousing", AccentEmerald, Modifier.weight(1f))
                ExecKpiTile("Horas Obra/Campo", "${String.format(Locale.US, "%.0f", totalHours)}h", "Aseo prom: $avgWaste%", AccentCyan, Modifier.weight(1f))
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExecKpiTile("Presupuesto Obras", Formatters.usd(totalBudget), Formatters.bs(totalBudget * exchangeRateBs), AccentAmber, Modifier.weight(1f))
                ExecKpiTile("Nómina Liquidada", Formatters.usd(totalPaid), "Almacén: ${warehouse.size} rubros", AccentViolet, Modifier.weight(1f))
            }
        }

        // 2. Canvas Donut Chart: Distribution by Operational Category
        item {
            Surface(
                color = NexusCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, NexusBorder),
                modifier = Modifier.testTag("stats_donut_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.BarChart, null, tint = AccentCyan, modifier = Modifier.size(18.dp))
                        Text("Distribución Operativa del Municipio", style = MaterialTheme.typography.titleSmall, color = NexusTextPrimary, fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val totalCount = taskSlices.sumOf { it.second }.coerceAtLeast(1)
                        Canvas(modifier = Modifier.size(136.dp)) {
                            var startAngle = -90f
                            val strokeW = 28f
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

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            taskSlices.forEach { (label, count, color) ->
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
                                    Text("$label: $count", fontSize = 12.sp, color = NexusTextPrimary, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Sector Performance Canvas Bar Chart
        item {
            Surface(
                color = NexusCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, NexusBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Cobertura de Aseo Urbano y Fuerza Activa por Sector", style = MaterialTheme.typography.titleSmall, color = NexusTextPrimary, fontWeight = FontWeight.Bold)
                    sectors.forEach { sec ->
                        val activeRatio = if (sec.totalWorkers > 0) sec.activeWorkersNow.toFloat() / sec.totalWorkers.toFloat() else 0f
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${sec.zoneCode} • ${sec.name.substringBefore("•").trim()}", fontSize = 11.sp, color = NexusTextPrimary, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "Aseo ${sec.wasteProgressPct}% | Pers. ${sec.activeWorkersNow}/${sec.totalWorkers}",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 10.sp,
                                    color = AccentCyan
                                )
                            }
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(NexusCardElevated)
                            ) {
                                drawRect(
                                    color = AccentEmerald,
                                    size = Size(width = size.width * (sec.wasteProgressPct / 100f), height = size.height * 0.55f)
                                )
                                drawRect(
                                    color = AccentCyan,
                                    topLeft = Offset(0f, size.height * 0.58f),
                                    size = Size(width = size.width * activeRatio, height = size.height * 0.42f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CitySmartAiAgentsTab(
    aiState: MunicipalAiUiState,
    sectors: List<MunicipalSectorEntity>,
    onRunAgent: (MunicipalAgentType, String) -> Unit,
    onRunStructuredPlan: () -> Unit,
    onPublishAiPauta: (title: String, body: String, sector: MunicipalSectorEntity) -> Unit
) {
    var customQuery by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(NexusBg)
    ) {
        item {
            Surface(
                color = NexusCardElevated,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, AccentViolet.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Psychology, null, tint = AccentViolet, modifier = Modifier.size(22.dp))
                        Column {
                            Text("Agentes Inteligentes Automáticos", style = MaterialTheme.typography.titleSmall, color = NexusTextPrimary, fontWeight = FontWeight.Bold)
                            Text("Conectados a tus sectores, cuadrillas, obras, censo y almacén en vivo", fontSize = 11.sp, color = NexusTextSecondary)
                        }
                    }

                    OutlinedTextField(
                        value = customQuery,
                        onValueChange = { customQuery = it },
                        label = { Text("Instrucción opcional para el Agente (Ej. Prioriza Petare)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    MunicipalAgentType.entries.forEach { agent ->
                        Surface(
                            onClick = { onRunAgent(agent, customQuery) },
                            color = NexusCard,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, AccentViolet.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("run_agent_${agent.name}")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(agent.badge, fontFamily = JetBrainsMono, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = AccentViolet)
                                    Text(agent.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = NexusTextPrimary)
                                    Text(agent.subtitle, fontSize = 11.sp, color = NexusTextSecondary)
                                }
                                Icon(Icons.AutoMirrored.Filled.Send, null, tint = AccentViolet, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    Button(
                        onClick = onRunStructuredPlan,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = NexusBg),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("run_structured_ai_plan_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("GENERAR PLAN DE ACCIÓN ESTRUCTURADO", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // AI Output Panel
        item {
            when (aiState) {
                is MunicipalAiUiState.Idle -> {
                    Surface(
                        color = NexusCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, NexusBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, null, tint = AccentCyan, modifier = Modifier.size(28.dp))
                            Text(
                                text = "Selecciona cualquiera de los agentes automáticos arriba para auditar la alcaldía en tiempo real.",
                                fontSize = 12.sp,
                                color = NexusTextSecondary
                            )
                        }
                    }
                }

                is MunicipalAiUiState.Loading -> {
                    Surface(
                        color = NexusCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AccentViolet.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = AccentViolet, modifier = Modifier.size(24.dp))
                            Text("Ejecutando ${aiState.agentTitle}...", color = NexusTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                is MunicipalAiUiState.Streaming -> {
                    Surface(
                        color = NexusCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("${aiState.agentTitle} • Generando en vivo...", fontFamily = JetBrainsMono, fontSize = 11.sp, color = AccentCyan, fontWeight = FontWeight.Bold)
                            Text(aiState.text, fontSize = 13.sp, color = NexusTextPrimary)
                        }
                    }
                }

                is MunicipalAiUiState.Success -> {
                    Surface(
                        color = NexusCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(aiState.agentTitle, fontFamily = JetBrainsMono, fontSize = 11.sp, color = StatusSuccess, fontWeight = FontWeight.Bold)
                            Text(aiState.text, fontSize = 13.sp, color = NexusTextPrimary)

                            aiState.structuredPlan?.let { plan ->
                                HorizontalDivider(color = NexusBorder)
                                Text("Sector Crítico: ${plan.criticalSector}", fontWeight = FontWeight.Bold, color = AccentAmber, fontSize = 12.sp)
                                plan.recommendations.forEach { rec ->
                                    Surface(
                                        color = NexusCardElevated,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, NexusBorder)
                                    ) {
                                        Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text("[${rec.priority}] ${rec.sector}", fontFamily = JetBrainsMono, fontSize = 10.sp, color = AccentCyan, fontWeight = FontWeight.Bold)
                                            Text(rec.actionTitle, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = NexusTextPrimary)
                                            Text("Recursos: ${rec.resourcePlan}", fontSize = 11.sp, color = NexusTextSecondary)
                                        }
                                    }
                                }
                                if (plan.officialAnnouncement.isNotBlank() && sectors.isNotEmpty()) {
                                    Surface(
                                        color = AccentViolet.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, AccentViolet.copy(alpha = 0.5f))
                                    ) {
                                        Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text("Pauta Ciudadana Sugerida:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentViolet)
                                            Text(plan.officialAnnouncement, fontSize = 12.sp, color = NexusTextPrimary)
                                            OutlinedButton(
                                                onClick = {
                                                    val targetSec = sectors.firstOrNull {
                                                        it.name.contains(plan.criticalSector, ignoreCase = true)
                                                    } ?: sectors.first()
                                                    onPublishAiPauta("Pauta Oficial IA: ${plan.criticalSector}", plan.officialAnnouncement, targetSec)
                                                },
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Icon(Icons.Default.Campaign, null, modifier = Modifier.size(15.dp), tint = AccentViolet)
                                                Spacer(Modifier.width(4.dp))
                                                Text("Publicar como Pauta Oficial", fontSize = 11.sp, color = AccentViolet)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                is MunicipalAiUiState.Error -> {
                    Surface(
                        color = StatusDanger.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.65f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Error del Agente Gemini", fontWeight = FontWeight.Bold, color = StatusDanger, fontSize = 13.sp)
                            Text(aiState.message, fontSize = 12.sp, color = NexusTextPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExecKpiTile(
    label: String,
    value: String,
    sub: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = NexusCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, fontSize = 11.sp, color = NexusTextSecondary)
            Text(value, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = color)
            Text(sub, fontSize = 10.sp, color = NexusTextSecondary)
        }
    }
}
