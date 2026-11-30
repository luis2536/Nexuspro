package com.example.ui.screens.citysmart

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ai.AiActionRecommendation
import com.example.data.ai.MunicipalAgentType
import com.example.data.ai.MunicipalAiUiState
import com.example.data.local.MunicipalSectorEntity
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
import com.example.util.CalendarAndSocialApis
import com.example.util.Formatters

@Composable
fun CitySmartAiConsoleSection(
    aiState: MunicipalAiUiState,
    sectors: List<MunicipalSectorEntity>,
    activeTerritoryLabel: String = "Venezuela • Gestión Territorial",
    isFirebaseReady: Boolean = true,
    onRunAgent: (MunicipalAgentType, String) -> Unit,
    onRunStructuredPlan: () -> Unit,
    onAnalyzeFieldPhoto: (Uri, MunicipalSectorEntity, String) -> Unit,
    onExecuteRecommendation: (AiActionRecommendation, MunicipalSectorEntity) -> Unit,
    onCreateOrderFromPhoto: (
        category: String,
        sector: MunicipalSectorEntity,
        title: String,
        description: String,
        crew: String,
        priority: String,
        photoUri: String
    ) -> Unit,
    onPublishAiPauta: (title: String, body: String, sector: MunicipalSectorEntity) -> Unit
) {
    val context = LocalContext.current
    var customQuery by remember { mutableStateOf("") }
    var selectedPhotoSectorId by remember(sectors) {
        mutableStateOf(sectors.firstOrNull()?.id.orEmpty())
    }
    var lastPhotoUri by remember { mutableStateOf("") }

    val selectedSector = sectors.firstOrNull { it.id == selectedPhotoSectorId } ?: sectors.firstOrNull()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && selectedSector != null) {
            lastPhotoUri = uri.toString()
            onAnalyzeFieldPhoto(uri, selectedSector, customQuery)
        }
    }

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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Psychology, null, tint = AccentViolet, modifier = Modifier.size(22.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "7 Agentes IA LOPPM & Visión Multimodal",
                                style = MaterialTheme.typography.titleSmall,
                                color = NexusTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "$activeTerritoryLabel • Salud, Hacienda, GPS y Almacén",
                                fontSize = 11.sp,
                                color = NexusTextSecondary
                            )
                        }
                    }

                    Surface(
                        color = if (isFirebaseReady) StatusSuccess.copy(alpha = 0.14f) else AccentAmber.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (isFirebaseReady) StatusSuccess.copy(alpha = 0.45f) else AccentAmber.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Default.Verified,
                                contentDescription = null,
                                tint = if (isFirebaseReady) StatusSuccess else AccentAmber,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isFirebaseReady) {
                                    "Gemini 3.8 Flash • FirebaseApp Inicializado y Listo"
                                } else {
                                    "FirebaseApp pendiente de configuración"
                                },
                                fontFamily = JetBrainsMono,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isFirebaseReady) StatusSuccess else AccentAmber
                            )
                        }
                    }

                    OutlinedTextField(
                        value = customQuery,
                        onValueChange = { customQuery = it },
                        label = { Text("Directriz opcional (Ej. Audita Petare y Situado)") },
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
                                    Text(
                                        agent.badge,
                                        fontFamily = JetBrainsMono,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentViolet
                                    )
                                    Text(
                                        agent.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = NexusTextPrimary
                                    )
                                    Text(
                                        agent.subtitle,
                                        fontSize = 11.sp,
                                        color = NexusTextSecondary
                                    )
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
                        Text("GENERAR PLAN DE DECISIÓN LOPPM (JSON)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    if (sectors.isNotEmpty()) {
                        HorizontalDivider(color = NexusBorder)
                        Text(
                            "Inspección Visual de Campo / Almacén (Foto + Gemini):",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentEmerald
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(sectors, key = { it.id }) { sec ->
                                FilterChip(
                                    selected = sec.id == selectedSector?.id,
                                    onClick = { selectedPhotoSectorId = sec.id },
                                    label = { Text(sec.zoneCode, fontSize = 10.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AccentEmerald.copy(alpha = 0.22f),
                                        selectedLabelColor = AccentEmerald
                                    )
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("inspect_photo_ai_button")
                        ) {
                            Icon(Icons.Default.PhotoCamera, null, tint = AccentEmerald, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "INSPECCIONAR FOTO CON IA (${selectedSector?.zoneCode ?: "SECTOR"})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentEmerald
                            )
                        }
                    }
                }
            }
        }

        // AI Result Area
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
                                text = "Selecciona un agente LOPPM, genera un Plan JSON ejecutable o inspecciona una fotografía de falla/almacén con Gemini.",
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
                            Text(
                                "Ejecutando ${aiState.agentTitle}...",
                                color = NexusTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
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
                            Text(
                                "${aiState.agentTitle} • Transmitiendo...",
                                fontFamily = JetBrainsMono,
                                fontSize = 11.sp,
                                color = AccentCyan,
                                fontWeight = FontWeight.Bold
                            )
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
                            Text(
                                aiState.agentTitle,
                                fontFamily = JetBrainsMono,
                                fontSize = 11.sp,
                                color = StatusSuccess,
                                fontWeight = FontWeight.Bold
                            )
                            Text(aiState.text, fontSize = 13.sp, color = NexusTextPrimary)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        CalendarAndSocialApis.scheduleCalendarEvent(
                                            context = context,
                                            title = "Acción IA: ${aiState.agentTitle}",
                                            description = aiState.text.take(600),
                                            location = activeTerritoryLabel
                                        )
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).testTag("ai_schedule_calendar_button")
                                ) {
                                    Icon(Icons.Default.CalendarMonth, null, tint = AccentCyan, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Agendar Calendario", fontSize = 10.sp, color = AccentCyan, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        CalendarAndSocialApis.launchWhatsAppBusinessOrPersonal(
                                            context = context,
                                            phoneDigitsRaw = selectedSector?.supervisorPhone ?: "",
                                            message = "*${aiState.agentTitle}*\n$activeTerritoryLabel\n\n${aiState.text.take(900)}"
                                        )
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).testTag("ai_whatsapp_dispatch_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, null, tint = StatusSuccess, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("WhatsApp Bus.", fontSize = 10.sp, color = StatusSuccess, fontWeight = FontWeight.Bold)
                                }
                            }

                            aiState.photoDiagnosis?.let { diag ->
                                HorizontalDivider(color = NexusBorder)
                                Surface(
                                    color = NexusCardElevated,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.5f))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            "[${diag.category} • ${diag.severity}] ${diag.title}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = AccentEmerald
                                        )
                                        Text("Dirección LOPPM: ${diag.recommendedDepartment}", fontSize = 11.sp, color = AccentCyan)
                                        Text("Materiales/Almacén: ${diag.materialsNeeded}", fontSize = 11.sp, color = NexusTextSecondary)
                                        if (selectedSector != null) {
                                            Button(
                                                onClick = {
                                                    onCreateOrderFromPhoto(
                                                        diag.category,
                                                        selectedSector,
                                                        diag.title,
                                                        "${diag.technicalDiagnosis} | Materiales: ${diag.materialsNeeded}",
                                                        diag.recommendedDepartment,
                                                        diag.severity,
                                                        lastPhotoUri
                                                    )
                                                },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = AccentEmerald,
                                                    contentColor = NexusBg
                                                ),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(44.dp)
                                            ) {
                                                Icon(Icons.Default.AddTask, null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Crear Orden desde Diagnóstico Visual", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }

                            aiState.structuredPlan?.let { plan ->
                                HorizontalDivider(color = NexusBorder)
                                Text(
                                    "Sector Crítico: ${plan.criticalSector}",
                                    fontWeight = FontWeight.Bold,
                                    color = AccentAmber,
                                    fontSize = 12.sp
                                )
                                if (plan.fiscalAlert.isNotBlank()) {
                                    Text("Alerta Fiscal: ${plan.fiscalAlert}", fontSize = 11.sp, color = AccentCyan)
                                }
                                if (plan.loppmComplianceNote.isNotBlank()) {
                                    Text("Control LOPPM: ${plan.loppmComplianceNote}", fontSize = 11.sp, color = NexusTextSecondary)
                                }

                                plan.recommendations.forEach { rec ->
                                    Surface(
                                        color = NexusCardElevated,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, NexusBorder)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    "[${rec.priority}] ${rec.sector}",
                                                    fontFamily = JetBrainsMono,
                                                    fontSize = 10.sp,
                                                    color = AccentCyan,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    Formatters.usd(rec.estimatedCostUsd),
                                                    fontFamily = JetBrainsMono,
                                                    fontSize = 10.sp,
                                                    color = AccentAmber,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Text(rec.actionTitle, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = NexusTextPrimary)
                                            Text("${rec.department} • ${rec.resourcePlan}", fontSize = 11.sp, color = NexusTextSecondary)
                                            if (selectedSector != null) {
                                                OutlinedButton(
                                                    onClick = { onExecuteRecommendation(rec, selectedSector) },
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    modifier = Modifier.align(Alignment.End)
                                                ) {
                                                    Icon(Icons.Default.AddTask, null, modifier = Modifier.size(14.dp), tint = AccentEmerald)
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("Ejecutar en Campo", fontSize = 10.sp, color = AccentEmerald)
                                                }
                                            }
                                        }
                                    }
                                }

                                if (plan.officialAnnouncement.isNotBlank() && sectors.isNotEmpty()) {
                                    Surface(
                                        color = AccentViolet.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, AccentViolet.copy(alpha = 0.5f))
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text("Pauta Oficial Sugerida:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentViolet)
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
                                                Text("Publicar Pauta Oficial", fontSize = 11.sp, color = AccentViolet)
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
