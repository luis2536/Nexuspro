package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ai.MunicipalAiUiState
import com.example.data.local.AppConfigEntity
import com.example.data.local.ProductEntity
import com.example.data.local.SocialCampaignEntity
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
import com.example.util.FacebookGraphResult
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SocialHubSection(
    config: AppConfigEntity,
    campaigns: List<SocialCampaignEntity>,
    products: List<ProductEntity>,
    socialAiState: MunicipalAiUiState,
    accentColor: Color,
    onSaveHandles: (whatsapp: String, instagram: String, tiktok: String, facebook: String, telegram: String) -> Unit,
    onCreateCampaign: (title: String, message: String, discountBadge: String, targetNetwork: String, linkedProductId: String) -> Unit,
    onToggleCampaign: (SocialCampaignEntity) -> Unit,
    onDeleteCampaign: (String) -> Unit,
    onShareCampaign: (SocialCampaignEntity) -> Unit,
    onGenerateAiCopy: (productName: String, offerDetails: String, network: String) -> Unit,
    onClearAiState: () -> Unit,
    onRequireProLicense: (String) -> Unit = {},
    facebookResult: FacebookGraphResult? = null,
    isFetchingFacebook: Boolean = false,
    onFetchFacebookGraph: (pageOrHandle: String, accessToken: String) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    var whatsapp by remember(config.whatsappHandle) { mutableStateOf(config.whatsappHandle) }
    var instagram by remember(config.instagramHandle) { mutableStateOf(config.instagramHandle) }
    var tiktok by remember(config.tiktokHandle) { mutableStateOf(config.tiktokHandle) }
    var facebook by remember(config.facebookPage) { mutableStateOf(config.facebookPage) }
    var telegram by remember(config.telegramChannel) { mutableStateOf(config.telegramChannel) }

    var fbSearchQuery by remember { mutableStateOf(config.facebookPage.ifBlank { config.businessName }) }
    var fbGraphToken by remember { mutableStateOf("") }
    var showNewCampaignDialog by remember { mutableStateOf(false) }

    Surface(
        color = NexusCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, AccentViolet.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Campaign, null, tint = AccentViolet, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Hub Redes Sociales & Campañas IA",
                            style = MaterialTheme.typography.titleSmall,
                            color = NexusTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Conecta WhatsApp, Instagram, TikTok, Facebook y Telegram",
                            fontSize = 11.sp,
                            color = NexusTextSecondary
                        )
                    }
                }
                OutlinedButton(
                    onClick = { showNewCampaignDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("social_new_campaign_button")
                ) {
                    Icon(Icons.Default.AddCircleOutline, null, tint = AccentViolet, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Nueva", fontSize = 11.sp, color = AccentViolet, fontWeight = FontWeight.Bold)
                }
            }

            // Handles editor
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = whatsapp,
                    onValueChange = { whatsapp = it },
                    label = { Text("WhatsApp") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = instagram,
                    onValueChange = { instagram = it },
                    label = { Text("Instagram") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = tiktok,
                    onValueChange = { tiktok = it },
                    label = { Text("TikTok") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = facebook,
                    onValueChange = { facebook = it },
                    label = { Text("Facebook") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = telegram,
                    onValueChange = { telegram = it },
                    label = { Text("Telegram") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { onSaveHandles(whatsapp, instagram, tiktok, facebook, telegram) },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentViolet, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(50.dp)
                ) {
                    Icon(Icons.Default.Save, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Guardar Redes", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            HorizontalDivider(color = NexusBorder)

            Text(
                text = "Campañas Activas (se muestran también en Portal Cliente):",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = NexusTextSecondary
            )

            if (campaigns.isEmpty()) {
                Text(
                    text = "No hay campañas publicadas todavía.",
                    fontSize = 12.sp,
                    color = NexusTextSecondary
                )
            } else {
                campaigns.forEach { camp ->
                    Surface(
                        color = NexusCardElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (camp.isActive) accentColor.copy(alpha = 0.5f) else NexusBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            color = AccentAmber.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = camp.discountBadge,
                                                fontFamily = JetBrainsMono,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AccentAmber,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = camp.targetNetwork,
                                            fontFamily = JetBrainsMono,
                                            fontSize = 10.sp,
                                            color = AccentCyan,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = camp.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = NexusTextPrimary
                                    )
                                }
                                Switch(
                                    checked = camp.isActive,
                                    onCheckedChange = { onToggleCampaign(camp) }
                                )
                            }
                            Text(camp.message, fontSize = 11.sp, color = NexusTextSecondary)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Compartido ${camp.sharesCount} veces",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 10.sp,
                                    color = StatusSuccess
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onDeleteCampaign(camp.id) },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, "Eliminar campaña", tint = StatusDanger, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(
                                        onClick = {
                                            CalendarAndSocialApis.scheduleCalendarEvent(
                                                context = context,
                                                title = "Campaña: ${camp.title}",
                                                description = "${camp.message}\nRed: ${camp.targetNetwork} • ${camp.discountBadge}",
                                                location = config.businessName
                                            )
                                        },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(Icons.Default.Event, "Agendar campaña en Calendario", tint = AccentAmber, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(
                                        onClick = {
                                            val waMsg = "🔥 *${camp.title}* [${camp.discountBadge}]\n${camp.message}\n\n🏬 ${config.businessName} • Tasa: ${String.format(Locale.US, "%.2f", config.exchangeRateBs)} Bs/$"
                                            CalendarAndSocialApis.launchWhatsAppBusinessOrPersonal(
                                                context = context,
                                                phoneDigitsRaw = config.whatsappHandle.ifBlank { config.ownerPhone },
                                                message = waMsg
                                            )
                                        },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Chat, "Enviar por WhatsApp Business", tint = AccentEmerald, modifier = Modifier.size(18.dp))
                                    }
                                    Button(
                                        onClick = { onShareCampaign(camp) },
                                        colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = NexusBg),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.Share, null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Publicar", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = NexusBorder)

            // Facebook Search & Meta Graph API Explorer
            Surface(
                color = NexusCardElevated,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Public, null, tint = AccentCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Buscador Facebook & Meta Graph API v21.0",
                            fontFamily = JetBrainsMono,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentCyan
                        )
                    }
                    OutlinedTextField(
                        value = fbSearchQuery,
                        onValueChange = { fbSearchQuery = it },
                        label = { Text("Palabra clave / Página / @usuario") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = fbGraphToken,
                        onValueChange = { fbGraphToken = it },
                        label = { Text("Meta Graph Access Token (opcional para API JSON)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { CalendarAndSocialApis.launchFacebookSearch(context, fbSearchQuery) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Search, null, tint = AccentCyan, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Buscar en FB", fontSize = 11.sp, color = AccentCyan, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { onFetchFacebookGraph(fbSearchQuery, fbGraphToken) },
                            enabled = !isFetchingFacebook,
                            colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = NexusBg),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1.1f)
                        ) {
                            Text(if (isFetchingFacebook) "Consultando..." else "Consultar Graph API", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (facebookResult != null) {
                        Surface(
                            color = NexusCard,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                1.dp,
                                if (facebookResult.success) StatusSuccess.copy(alpha = 0.5f) else AccentAmber.copy(alpha = 0.5f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = facebookResult.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (facebookResult.success) StatusSuccess else AccentAmber
                                )
                                Text(facebookResult.summary, fontSize = 11.sp, color = NexusTextPrimary)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewCampaignDialog) {
        var title by remember { mutableStateOf("") }
        var message by remember { mutableStateOf("") }
        var badge by remember { mutableStateOf("PROMO 2x1") }
        var network by remember { mutableStateOf("Instagram + WhatsApp") }
        var selectedProduct by remember(products) { mutableStateOf(products.firstOrNull()) }

        AlertDialog(
            onDismissRequest = {
                onClearAiState()
                showNewCampaignDialog = false
            },
            containerColor = NexusCard,
            title = { Text("Crear Campaña en Redes + Copywriter IA", color = NexusTextPrimary, fontSize = 16.sp) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Red Social Destino:", fontSize = 11.sp, color = NexusTextSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Instagram + WhatsApp", "TikTok", "Facebook", "Telegram").forEach { net ->
                            FilterChip(
                                selected = network == net,
                                onClick = { network = net },
                                label = { Text(net, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AccentViolet.copy(alpha = 0.22f),
                                    selectedLabelColor = AccentViolet
                                )
                            )
                        }
                    }

                    if (products.isNotEmpty()) {
                        Text("Producto vinculado (opcional):", fontSize = 11.sp, color = NexusTextSecondary)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            products.take(4).forEach { prod ->
                                FilterChip(
                                    selected = selectedProduct?.id == prod.id,
                                    onClick = { selectedProduct = prod },
                                    label = { Text(prod.name.take(16), fontSize = 10.sp) }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Título de la Campaña *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = badge,
                        onValueChange = { badge = it },
                        label = { Text("Etiqueta Oferta (Ej. -15%, 2x1, ENVÍO GRATIS)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Texto / Copy para publicar *") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            onGenerateAiCopy(
                                selectedProduct?.name ?: config.businessName,
                                title.ifBlank { badge },
                                network
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentViolet,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("social_ai_copywriter_button")
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Redactar Copy con Gemini IA",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    when (socialAiState) {
                        is MunicipalAiUiState.Loading -> {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = AccentViolet)
                                Text("Generando copy para $network...", fontSize = 11.sp, color = NexusTextSecondary)
                            }
                        }
                        is MunicipalAiUiState.Streaming -> {
                            Text(socialAiState.text, fontSize = 11.sp, color = AccentCyan)
                        }
                        is MunicipalAiUiState.Success -> {
                            Surface(
                                color = NexusCardElevated,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, AccentViolet.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(socialAiState.text, fontSize = 11.sp, color = NexusTextPrimary)
                                    TextButton(onClick = {
                                        if (title.isBlank()) title = "Promo ${selectedProduct?.name ?: config.businessName}"
                                        message = socialAiState.text
                                    }) {
                                        Text("Usar este texto en la campaña", color = AccentCyan, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        is MunicipalAiUiState.Error -> {
                            Text(socialAiState.message, fontSize = 11.sp, color = StatusDanger)
                        }
                        MunicipalAiUiState.Idle -> Unit
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank() && message.isNotBlank(),
                    onClick = {
                        onCreateCampaign(title, message, badge, network, selectedProduct?.id.orEmpty())
                        onClearAiState()
                        showNewCampaignDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = NexusBg)
                ) {
                    Text("Publicar Campaña", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    onClearAiState()
                    showNewCampaignDialog = false
                }) {
                    Text("Cancelar", color = NexusTextSecondary)
                }
            }
        )
    }
}
