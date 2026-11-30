package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AppConfigEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.BusinessNiche
import com.example.data.model.ShiftType
import com.example.ui.components.SyntropyLabsSignatureFooter
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NexusBg
import com.example.ui.theme.NexusBorder
import com.example.ui.theme.NexusCard
import com.example.ui.theme.NexusTextPrimary
import com.example.ui.theme.NexusTextSecondary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess

@Composable
fun ShiftOpeningScreen(
    config: AppConfigEntity,
    activeUser: UserAccountEntity?,
    liveClockText: String,
    onLogout: () -> Unit,
    onOpenShift: (ShiftType, String, Double, Double, Double, BusinessNiche) -> Unit,
    onOpenCitySmartPilot: () -> Unit = {},
    showCitySmartButton: Boolean = true
) {
    var selectedNiche by remember(config.activeNicheCode) {
        mutableStateOf(BusinessNiche.fromCode(config.activeNicheCode))
    }
    var launchCitySmartOnOpen by remember { mutableStateOf(false) }
    var selectedShiftType by remember { mutableStateOf(ShiftType.MORNING) }
    var operatorName by remember(activeUser?.id) {
        mutableStateOf(activeUser?.fullName ?: "Carlos Mendoza")
    }
    var initialCashUsd by remember { mutableStateOf("100.00") }
    var initialCashBs by remember { mutableStateOf("1500.00") }
    var exchangeRate by remember(config.exchangeRateBs) {
        mutableStateOf(String.format(java.util.Locale.US, "%.2f", config.exchangeRateBs))
    }

    val accent = if (launchCitySmartOnOpen) AccentCyan else selectedNiche.accentColor
    val glow = if (launchCitySmartOnOpen) AccentCyan else selectedNiche.secondaryGlow

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(NexusBg, accent.copy(alpha = 0.12f), NexusBg)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Enterprise Workspace & User Header
            Surface(
                color = NexusCard,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(
                    1.dp,
                    Brush.linearGradient(listOf(accent.copy(alpha = 0.75f), glow.copy(alpha = 0.35f)))
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_enterprise_badge_1794571746391),
                                contentDescription = "Workspace emblem",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = activeUser?.companyName ?: config.businessName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NexusTextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${activeUser?.fullName ?: "Operador"} • ${activeUser?.role ?: "SaaS"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = accent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = liveClockText,
                                fontFamily = JetBrainsMono,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = NexusTextPrimary
                            )
                            IconButton(onClick = onLogout, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.AutoMirrored.Filled.Logout, "Cambiar usuario", tint = StatusDanger, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = StatusSuccess,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Apertura obligatoria de caja • Base de datos SQLite local activa",
                            style = MaterialTheme.typography.bodySmall,
                            color = NexusTextSecondary
                        )
                    }
                }
            }

            // 1. Multi-Niche Selector
            Text(
                text = "1. Selecciona Rubro / Plantilla Empresarial",
                style = MaterialTheme.typography.titleSmall,
                color = NexusTextPrimary,
                fontWeight = FontWeight.Bold
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BusinessNiche.entries.forEach { niche ->
                    val isSelected = !launchCitySmartOnOpen && niche == selectedNiche
                    Surface(
                        color = if (isSelected) niche.accentColor.copy(alpha = 0.16f) else NexusCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) niche.accentColor else NexusBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                launchCitySmartOnOpen = false
                                selectedNiche = niche
                            }
                            .testTag("open_niche_${niche.code}")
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
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Seleccionado",
                                    tint = niche.accentColor
                                )
                            }
                        }
                    }
                }

                if (showCitySmartButton) {
                    Surface(
                        color = if (launchCitySmartOnOpen) AccentCyan.copy(alpha = 0.18f) else NexusCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = if (launchCitySmartOnOpen) 1.6.dp else 1.dp,
                            color = if (launchCitySmartOnOpen) AccentCyan else AccentCyan.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                launchCitySmartOnOpen = true
                            }
                            .testTag("open_niche_city_smart")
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
                                    color = AccentCyan
                                )
                                Text(
                                    text = "City Smart • Alcaldías LOPPM (24 Estados)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NexusTextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Mapas Live por sector, 7 Agentes IA Gemini, Aseo, Obras y Nómina",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NexusTextSecondary
                                )
                            }
                            Icon(
                                imageVector = if (launchCitySmartOnOpen) Icons.Default.CheckCircle else Icons.Default.AccountBalance,
                                contentDescription = "City Smart Alcaldías",
                                tint = AccentCyan
                            )
                        }
                    }
                }
            }

            // 2. Shift Type & Operator
            Text(
                text = "2. Control de Turno y Encargado",
                style = MaterialTheme.typography.titleSmall,
                color = NexusTextPrimary,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ShiftType.entries.forEach { type ->
                    val active = type == selectedShiftType
                    Surface(
                        color = if (active) accent.copy(alpha = 0.22f) else NexusCard,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (active) accent else NexusBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable { selectedShiftType = type }
                            .testTag("shift_type_${type.name}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = if (active) accent else NexusTextSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = type.label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) accent else NexusTextPrimary
                            )
                        }
                    }
                }
            }

            Surface(
                color = NexusCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, NexusBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = operatorName,
                        onValueChange = { operatorName = it },
                        label = { Text("Nombre del Encargado / Operador") },
                        leadingIcon = { Icon(Icons.Default.Person, null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("operator_name_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = initialCashUsd,
                            onValueChange = { initialCashUsd = it },
                            label = { Text("Fondo Caja ($)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = initialCashBs,
                            onValueChange = { initialCashBs = it },
                            label = { Text("Fondo Caja (Bs)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = exchangeRate,
                        onValueChange = { exchangeRate = it },
                        label = { Text("Tasa de Cambio en Vivo (Bs / 1 USD)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_shift_rate_input")
                    )
                }
            }

            Button(
                onClick = {
                    val usd = initialCashUsd.replace(",", ".").toDoubleOrNull() ?: 0.0
                    val bs = initialCashBs.replace(",", ".").toDoubleOrNull() ?: 0.0
                    val rate = (exchangeRate.replace(",", ".").toDoubleOrNull() ?: config.exchangeRateBs)
                        .coerceAtLeast(0.01)
                    onOpenShift(
                        selectedShiftType,
                        operatorName.ifBlank { if (launchCitySmartOnOpen) "Despacho Alcaldía" else "Operador Principal" },
                        usd,
                        bs,
                        rate,
                        selectedNiche
                    )
                    if (launchCitySmartOnOpen && showCitySmartButton) {
                        onOpenCitySmartPilot()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = NexusBg),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("open_shift_submit_button")
            ) {
                Icon(if (launchCitySmartOnOpen) Icons.Default.AccountBalance else Icons.Default.LockOpen, null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (launchCitySmartOnOpen) "ENTRAR A CITY SMART • ALCALDÍA" else "ABRIR TURNO OPERATIVO",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            if (showCitySmartButton && !launchCitySmartOnOpen) {
                androidx.compose.material3.OutlinedButton(
                    onClick = {
                        val usd = initialCashUsd.replace(",", ".").toDoubleOrNull() ?: 0.0
                        val bs = initialCashBs.replace(",", ".").toDoubleOrNull() ?: 0.0
                        val rate = (exchangeRate.replace(",", ".").toDoubleOrNull() ?: config.exchangeRateBs)
                            .coerceAtLeast(0.01)
                        onOpenShift(
                            selectedShiftType,
                            operatorName.ifBlank { "Despacho Alcaldía" },
                            usd,
                            bs,
                            rate,
                            selectedNiche
                        )
                        onOpenCitySmartPilot()
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("open_city_smart_pilot_button")
                ) {
                    Icon(Icons.Default.AccountBalance, null, tint = AccentCyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "ACCESO DIRECTO CITY SMART • LOPPM",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = AccentCyan
                    )
                }
            }

            SyntropyLabsSignatureFooter(accentColor = accent)
        }
    }
}
