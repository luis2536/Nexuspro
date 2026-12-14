package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Http
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ai.MunicipalAiUiState
import com.example.data.local.AppConfigEntity
import com.example.data.local.ProductEntity
import com.example.data.local.SocialCampaignEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.BusinessNiche
import com.example.data.model.UserRole
import com.example.data.model.VenezuelaBanksData
import com.example.data.model.WebhookLogEntry
import com.example.ui.components.SocialHubSection
import com.example.ui.components.SyntropyLabsCertificateCard
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NexusBg
import com.example.ui.theme.NexusBorder
import com.example.ui.theme.NexusCard
import com.example.ui.theme.NexusCardElevated
import com.example.ui.theme.NexusTextPrimary
import com.example.ui.theme.NexusTextSecondary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess
import com.example.util.FacebookGraphResult
import com.example.util.Formatters

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConnectionsScreen(
    config: AppConfigEntity,
    activeUser: UserAccountEntity?,
    currentNiche: BusinessNiche,
    webhookLogs: List<WebhookLogEntry>,
    onLogout: () -> Unit,
    onSwitchNiche: (BusinessNiche) -> Unit,
    onSaveConfig: (
        businessName: String,
        businessAddress: String,
        ownerPhone: String,
        webhookUrl: String,
        clientTemplate: String,
        shiftTemplate: String
    ) -> Unit,
    onForceSendShiftWhatsApp: () -> Unit,
    onTestWebhook: (String) -> Unit,
    onExportJsonBackup: () -> Unit,
    onImportJsonBackup: () -> Unit,
    onResetDemo: () -> Unit,
    onWipeAll: () -> Unit,
    onOpenCitySmart: () -> Unit = {},
    activeRole: UserRole = UserRole.ADMIN,
    socialCampaigns: List<SocialCampaignEntity> = emptyList(),
    products: List<ProductEntity> = emptyList(),
    socialAiState: MunicipalAiUiState = MunicipalAiUiState.Idle,
    onSaveMerchantBanking: (bankCode: String, phone: String, documentId: String) -> Unit = { _, _, _ -> },
    onSaveSocialHandles: (whatsapp: String, instagram: String, tiktok: String, facebook: String, telegram: String) -> Unit = { _, _, _, _, _ -> },
    onUpsertSocialCampaign: (title: String, message: String, discountBadge: String, targetNetwork: String, linkedProductId: String) -> Unit = { _, _, _, _, _ -> },
    onToggleSocialCampaign: (SocialCampaignEntity) -> Unit = {},
    onDeleteSocialCampaign: (String) -> Unit = {},
    onShareSocialCampaign: (SocialCampaignEntity) -> Unit = {},
    onGenerateSocialAiCopy: (productName: String, offerDetails: String, network: String) -> Unit = { _, _, _ -> },
    onClearSocialAiState: () -> Unit = {},
    onRequireProLicense: (String) -> Unit = {},
    facebookResult: FacebookGraphResult? = null,
    isFetchingFacebook: Boolean = false,
    onFetchFacebookGraph: (pageOrHandle: String, accessToken: String) -> Unit = { _, _ -> },
    cloudSyncStatus: String = "",
    onSyncCloudFirestore: () -> Unit = {},
    onSwitchRole: (UserRole) -> Unit = {},
    onOpenAiStudio: () -> Unit = {}
) {
    val accent = currentNiche.accentColor

    var businessName by remember(config.businessName) { mutableStateOf(config.businessName) }
    var businessAddress by remember(config.businessAddress) { mutableStateOf(config.businessAddress) }
    var ownerPhone by remember(config.ownerPhone) { mutableStateOf(config.ownerPhone) }
    var webhookUrl by remember(config.webhookUrl) { mutableStateOf(config.webhookUrl) }
    var clientTemplate by remember(config.clientReceiptTemplate) { mutableStateOf(config.clientReceiptTemplate) }
    var shiftTemplate by remember(config.shiftCloseTemplate) { mutableStateOf(config.shiftCloseTemplate) }

    var bankCode by remember(config.merchantBankCode) { mutableStateOf(config.merchantBankCode) }
    var bankPhone by remember(config.merchantPagoMovilPhone) { mutableStateOf(config.merchantPagoMovilPhone) }
    var bankDocId by remember(config.merchantDocumentId) { mutableStateOf(config.merchantDocumentId) }

    // Danger Zone Double-Confirmation State: 0 = idle, 1 = step1, 2 = step2
    var dangerAction by remember { mutableStateOf<String?>(null) } // "RESET" or "WIPE"
    var dangerStep by remember { mutableIntStateOf(0) }

    val templateVariables = listOf("{cliente}", "{ticket}", "{total}", "{bs}", "{turno}", "{neto}")

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(NexusBg)
    ) {
        // 0. SaaS User Account Card
        if (activeUser != null) {
            item {
                Surface(
                    color = NexusCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_enterprise_badge_1794571746391),
                                contentDescription = "Cuenta SaaS",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(activeUser.fullName, fontWeight = FontWeight.Bold, color = NexusTextPrimary, fontSize = 14.sp)
                                Text("${activeUser.email} • ${activeUser.role}", fontSize = 11.sp, color = accent)
                                Text("Workspace: ${activeUser.companyName}", fontSize = 11.sp, color = NexusTextSecondary)
                            }
                        }
                        OutlinedButton(
                            onClick = onLogout,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.6f))
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, null, tint = StatusDanger, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Salir", color = StatusDanger, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // 0-AI. Estudio IA Gemini (Chat, Google Search, Google Maps, Imagen, Audio) & Cloud Firestore
        item {
            Surface(
                color = com.example.ui.theme.AccentViolet.copy(alpha = 0.12f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, com.example.ui.theme.AccentViolet.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenAiStudio() }
                    .testTag("connections_ai_studio_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Estudio IA Gemini",
                            tint = com.example.ui.theme.AccentViolet,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "ESTUDIO GEMINI IA • MULTIMODAL",
                                fontWeight = FontWeight.Bold,
                                color = com.example.ui.theme.AccentViolet,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Chat IA, Search y Maps Grounding GPS, Creación/Edición de Imágenes y Voz",
                                fontSize = 11.sp,
                                color = NexusTextSecondary
                            )
                        }
                    }
                    Text(
                        text = "Abrir →",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = com.example.ui.theme.AccentViolet
                    )
                }
            }
        }

        // 0-CLOUD. Cloud Firestore Sync & Workspace Role Switcher
        item {
            Surface(
                color = NexusCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CLOUD FIRESTORE & ROL ACTIVO",
                                fontFamily = JetBrainsMono,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentCyan
                            )
                            Text(
                                text = cloudSyncStatus.ifBlank { "Conectado a Firebase Firestore" },
                                fontSize = 11.sp,
                                color = NexusTextSecondary
                            )
                        }
                        OutlinedButton(
                            onClick = onSyncCloudFirestore,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.6f)),
                            modifier = Modifier.testTag("sync_cloud_firestore_button")
                        ) {
                            Icon(Icons.Default.CloudSync, null, tint = AccentCyan, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Sync Nube", fontSize = 11.sp, color = AccentCyan, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(
                        text = "Cambiar vista de rol SaaS (Admin, Alcalde, Cajero, Campo o Cliente):",
                        fontSize = 11.sp,
                        color = NexusTextSecondary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        UserRole.entries.forEach { role ->
                            FilterChip(
                                selected = role == activeRole,
                                onClick = { onSwitchRole(role) },
                                label = { Text(role.label, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent.copy(alpha = 0.22f),
                                    selectedLabelColor = accent
                                ),
                                modifier = Modifier.testTag("switch_role_chip_${role.name}")
                            )
                        }
                    }
                }
            }
        }

        // 0A. Estado de Uso Total & Licencia Comercial Nexus Ops Pro
        item {
            Surface(
                color = StatusSuccess.copy(alpha = 0.12f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.dp,
                    StatusSuccess.copy(alpha = 0.55f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = if (config.isProLicensed) Icons.Default.Verified else Icons.Default.WorkspacePremium,
                            contentDescription = "Licencia Pro",
                            tint = StatusSuccess,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (config.isProLicensed) "PRO ACTIVA • ${config.licenseCode}" else "USO TOTAL ACTIVO • SYNTROPY LABS",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = StatusSuccess
                            )
                            Text(
                                text = if (config.isProLicensed) {
                                    "Licencia comercial verificada • Todos los módulos operativos activos"
                                } else {
                                    "Multi-Vista, City Smart 24 Estados, 7 Agentes IA y JSON habilitados para uso real"
                                },
                                fontSize = 11.sp,
                                color = NexusTextSecondary
                            )
                        }
                    }
                    if (!config.isProLicensed) {
                        OutlinedButton(
                            onClick = { onRequireProLicense("Registro de Licencia Comercial") },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.65f)),
                            modifier = Modifier.testTag("activate_pro_license_button")
                        ) {
                            Text("Licencia", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentAmber)
                        }
                    }
                }
            }
        }

        // 0B. City Smart Municipal Governance Suite Card (Only for Alcalde / Gobernador / Admin SaaS)
        if (activeRole.canAccessCitySmartFull) {
            item {
                Surface(
                    color = AccentCyan.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenCitySmart() }
                        .testTag("connections_city_smart_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Default.AccountBalance,
                                contentDescription = "City Smart Alcaldías",
                                tint = AccentCyan,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "CITY SMART • ALCALDÍAS DIGITALES (LOPPM)",
                                    fontWeight = FontWeight.Bold,
                                    color = AccentCyan,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "14 órganos/direcciones LOPPM, 24 Estados VE, mapas Google Maps, nómina y Agentes IA",
                                    fontSize = 11.sp,
                                    color = NexusTextSecondary
                                )
                            }
                        }
                        Text(
                            text = "Abrir →",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentCyan
                        )
                    }
                }
            }
        }

        // 1. Multi-Niche Quick Demo Switcher
        item {
            Surface(
                color = NexusCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, NexusBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Motor Multi-Nicho (Demo Instantánea)", style = MaterialTheme.typography.titleSmall, color = NexusTextPrimary, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        BusinessNiche.entries.forEach { niche ->
                            val selected = niche == currentNiche
                            Surface(
                                color = if (selected) niche.accentColor.copy(alpha = 0.2f) else NexusCardElevated,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (selected) niche.accentColor else NexusBorder),
                                modifier = Modifier.clickable { onSwitchNiche(niche) }
                            ) {
                                Text(
                                    text = niche.defaultBusinessName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) niche.accentColor else NexusTextPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 1B. Banca Nacional & Pago Móvil Venezuela
        item {
            Surface(
                color = NexusCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, NexusBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccountBalance, null, tint = accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Banca Nacional & Pago Móvil Venezuela",
                            style = MaterialTheme.typography.titleSmall,
                            color = NexusTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Selecciona el banco receptor SUDEBAN mostrado en POS y Portal Cliente.",
                        fontSize = 11.sp,
                        color = NexusTextSecondary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(VenezuelaBanksData.BANKS, key = { it.code }) { bank ->
                            FilterChip(
                                selected = bank.code == bankCode,
                                onClick = { bankCode = bank.code },
                                label = { Text(bank.displayLabel, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent.copy(alpha = 0.22f),
                                    selectedLabelColor = accent
                                )
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = bankPhone,
                            onValueChange = { bankPhone = it },
                            label = { Text("Tel. Pago Móvil") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = bankDocId,
                            onValueChange = { bankDocId = it },
                            label = { Text("RIF / Cédula") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = { onSaveMerchantBanking(bankCode, bankPhone, bankDocId) },
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = NexusBg),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_merchant_bank_button")
                    ) {
                        Icon(Icons.Default.Save, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Guardar Datos Pago Móvil", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 1C. Social Media Hub & AI Copywriter
        item {
            SocialHubSection(
                config = config,
                campaigns = socialCampaigns,
                products = products,
                socialAiState = socialAiState,
                accentColor = accent,
                onSaveHandles = onSaveSocialHandles,
                onCreateCampaign = onUpsertSocialCampaign,
                onToggleCampaign = onToggleSocialCampaign,
                onDeleteCampaign = onDeleteSocialCampaign,
                onShareCampaign = onShareSocialCampaign,
                onGenerateAiCopy = onGenerateSocialAiCopy,
                onClearAiState = onClearSocialAiState,
                onRequireProLicense = onRequireProLicense,
                facebookResult = facebookResult,
                isFetchingFacebook = isFetchingFacebook,
                onFetchFacebookGraph = onFetchFacebookGraph
            )
        }

        // 2. WhatsApp Business Automation & Force Shift Close
        item {
            Surface(
                color = NexusCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, NexusBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Automatización WhatsApp (https://wa.me/)", style = MaterialTheme.typography.titleSmall, color = NexusTextPrimary, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = businessName,
                        onValueChange = { businessName = it },
                        label = { Text("Nombre Comercial") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = businessAddress,
                        onValueChange = { businessAddress = it },
                        label = { Text("Dirección Local") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = ownerPhone,
                        onValueChange = { ownerPhone = it },
                        label = { Text("Teléfono Dueño / Admin (Ej. 584125550199)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("owner_phone_input")
                    )

                    Text("Variables dinámicas (toca para insertar en Plantilla Cierre):", fontSize = 11.sp, color = NexusTextSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        templateVariables.forEach { v ->
                            AssistChip(
                                onClick = { shiftTemplate = "$shiftTemplate $v" },
                                label = { Text(v, fontFamily = JetBrainsMono, fontSize = 11.sp, color = accent) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = clientTemplate,
                        onValueChange = { clientTemplate = it },
                        label = { Text("1. Plantilla Comprobante Digital Cliente") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = shiftTemplate,
                        onValueChange = { shiftTemplate = it },
                        label = { Text("2. Plantilla Cierre de Turno Oficial Admin") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onSaveConfig(businessName, businessAddress, ownerPhone, webhookUrl, clientTemplate, shiftTemplate)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = NexusBg),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Save, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Guardar", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                onSaveConfig(businessName, businessAddress, ownerPhone, webhookUrl, clientTemplate, shiftTemplate)
                                onForceSendShiftWhatsApp()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess, contentColor = NexusBg),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("force_whatsapp_shift_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Forzar Envío Cuadre", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 3. Webhook URL (n8n / Make / FastAPI / Google Sheets)
        item {
            Surface(
                color = NexusCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, NexusBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Http, null, tint = accent)
                        Spacer(Modifier.width(6.dp))
                        Text("Webhook API (n8n / Make / FastAPI)", style = MaterialTheme.typography.titleSmall, color = NexusTextPrimary, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "Cada venta y cierre de turno dispara automáticamente un JSON POST hacia tu servidor local o en la nube.",
                        fontSize = 12.sp,
                        color = NexusTextSecondary
                    )
                    OutlinedTextField(
                        value = webhookUrl,
                        onValueChange = { webhookUrl = it },
                        placeholder = { Text("https://n8n.tudominio.com/webhook/nexus-ops") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("webhook_url_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                onSaveConfig(businessName, businessAddress, ownerPhone, webhookUrl, clientTemplate, shiftTemplate)
                                onTestWebhook(webhookUrl)
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Probar Webhook", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    if (webhookLogs.isNotEmpty()) {
                        HorizontalDivider(color = NexusBorder)
                        Text("Últimos Disparos", fontSize = 11.sp, color = NexusTextSecondary)
                        webhookLogs.take(4).forEach { log ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${log.eventType} • ${log.message}", fontFamily = JetBrainsMono, fontSize = 11.sp, color = if (log.success) StatusSuccess else StatusDanger, modifier = Modifier.weight(1f))
                                Text(Formatters.timeOnly(log.timestamp), fontFamily = JetBrainsMono, fontSize = 10.sp, color = NexusTextSecondary)
                            }
                        }
                    }
                }
            }
        }

        // 4. Local Database JSON Export / Import (Full real use unlocked + Admin/Mayor write guard)
        item {
            Surface(
                color = NexusCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, NexusBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Backup, null, tint = accent)
                        Spacer(Modifier.width(6.dp))
                        Text("Base de Datos Local • Respaldo JSON", style = MaterialTheme.typography.titleSmall, color = NexusTextPrimary, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onExportJsonBackup,
                            colors = ButtonDefaults.buttonColors(containerColor = NexusCardElevated, contentColor = NexusTextPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Download, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Exportar JSON", fontSize = 12.sp)
                        }
                        if (activeRole.canManageDatabase) {
                            OutlinedButton(
                                onClick = onImportJsonBackup,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.UploadFile, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Importar JSON", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // 5. Danger Zone (Double Confirmation, strictly hidden from Cashier/Worker/Client)
        if (activeRole.canManageDatabase) {
            item {
                Surface(
                    color = StatusDanger.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, null, tint = StatusDanger)
                            Spacer(Modifier.width(6.dp))
                            Text("Zona de Peligro", style = MaterialTheme.typography.titleSmall, color = StatusDanger, fontWeight = FontWeight.Bold)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    dangerAction = "RESET"
                                    dangerStep = 1
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, StatusDanger),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("reset_demo_button")
                            ) {
                                Icon(Icons.Default.RestartAlt, null, tint = StatusDanger, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Resetear Demo", color = StatusDanger, fontSize = 12.sp)
                            }
                            Button(
                                onClick = {
                                    dangerAction = "WIPE"
                                    dangerStep = 1
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = StatusDanger, contentColor = Color.White),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("wipe_all_button")
                            ) {
                                Icon(Icons.Default.DeleteForever, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Borrar Todo", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 6. Syntropy Labs Authenticity Certificate & Signature
        item {
            SyntropyLabsCertificateCard(accentColor = accent)
        }
    }

    // Double Confirmation Dialogs
    if (dangerStep == 1 && dangerAction != null) {
        AlertDialog(
            onDismissRequest = { dangerStep = 0; dangerAction = null },
            containerColor = NexusCard,
            title = { Text("Confirmación (1/2)", color = StatusDanger) },
            text = {
                Text(
                    if (dangerAction == "RESET") {
                        "Esto cerrará el turno activo, borrará las ventas actuales y restaurará los datos de demostración iniciales."
                    } else {
                        "Esto eliminará permanentemente turnos, ventas, compras, inventario y clientes locales."
                    },
                    color = NexusTextPrimary
                )
            },
            confirmButton = {
                Button(
                    onClick = { dangerStep = 2 },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusDanger, contentColor = Color.White)
                ) {
                    Text("Continuar (Paso 2)", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { dangerStep = 0; dangerAction = null }) {
                    Text("Cancelar", color = NexusTextSecondary)
                }
            }
        )
    }

    if (dangerStep == 2 && dangerAction != null) {
        AlertDialog(
            onDismissRequest = { dangerStep = 0; dangerAction = null },
            containerColor = NexusCard,
            title = { Text("Confirmación Final (2/2)", color = StatusDanger) },
            text = {
                Text(
                    "¿Estás 100% seguro de ejecutar esta acción irreversible?",
                    color = NexusTextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (dangerAction == "RESET") onResetDemo() else onWipeAll()
                        dangerStep = 0
                        dangerAction = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusDanger, contentColor = Color.White)
                ) {
                    Text("SÍ, EJECUTAR AHORA", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { dangerStep = 0; dangerAction = null }) {
                    Text("Abortar", color = NexusTextSecondary)
                }
            }
        )
    }
}
