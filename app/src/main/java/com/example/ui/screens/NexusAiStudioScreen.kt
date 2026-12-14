package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ai.GeminiChatModel
import com.example.data.ai.GeminiPersona
import com.example.data.ai.GroundingSourceType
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
import com.example.ui.viewmodel.NexusAiStudioViewModel
import com.example.ui.viewmodel.StudioOpState
import com.example.util.GeoTrackingUtils
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.ai.type.AspectRatio

@Composable
fun NexusAiStudioScreen(
    uidKey: String,
    activeLat: Double,
    activeLng: Double,
    territoryLabel: String,
    accentColor: Color,
    onClose: () -> Unit
) {
    val vm: NexusAiStudioViewModel = viewModel(key = "ai_studio_$uidKey")
    var tabIndex by remember { mutableIntStateOf(0) }

    BackHandler {
        onClose()
    }

    Scaffold(
        containerColor = NexusBg,
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            Surface(
                color = NexusCard,
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IconButton(
                                onClick = onClose,
                                modifier = Modifier.testTag("close_ai_studio_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver",
                                    tint = NexusTextPrimary
                                )
                            }
                            Column {
                                Text(
                                    text = "ESTUDIO IA GEMINI",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor
                                )
                                Text(
                                    text = "Chat • Search • Maps • Imagen Nano Banana • Voz",
                                    fontSize = 10.sp,
                                    color = NexusTextSecondary
                                )
                            }
                        }
                        Surface(
                            color = AccentViolet.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, AccentViolet.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "FIREBASE AI",
                                fontFamily = JetBrainsMono,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentViolet,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    HorizontalDivider(color = NexusBorder)
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = NexusCard,
                windowInsets = WindowInsets.navigationBars
            ) {
                val tabs = listOf(
                    Triple("Chat IA", Icons.Default.Chat, "ai_tab_chat"),
                    Triple("Search/Maps", Icons.Default.Public, "ai_tab_grounding"),
                    Triple("Imagen", Icons.Default.Brush, "ai_tab_image"),
                    Triple("Audio Voz", Icons.Default.Mic, "ai_tab_audio")
                )
                tabs.forEachIndexed { idx, (label, icon, tag) ->
                    val sel = tabIndex == idx
                    NavigationBarItem(
                        selected = sel,
                        onClick = { tabIndex = idx },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, fontSize = 10.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = accentColor,
                            selectedTextColor = accentColor,
                            indicatorColor = accentColor.copy(alpha = 0.16f),
                            unselectedIconColor = NexusTextSecondary,
                            unselectedTextColor = NexusTextSecondary
                        ),
                        modifier = Modifier.testTag(tag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (tabIndex) {
                0 -> GeminiChatbotTab(vm = vm, accentColor = accentColor)
                1 -> GeminiGroundingTab(
                    vm = vm,
                    initialLat = activeLat,
                    initialLng = activeLng,
                    territoryLabel = territoryLabel,
                    accentColor = accentColor
                )
                2 -> GeminiImageStudioTab(vm = vm, accentColor = accentColor)
                else -> GeminiAudioTranscribeTab(vm = vm, accentColor = accentColor)
            }
        }
    }
}

@Composable
private fun GeminiChatbotTab(
    vm: NexusAiStudioViewModel,
    accentColor: Color
) {
    val selectedModel by vm.selectedModel.collectAsStateWithLifecycle()
    val selectedPersona by vm.selectedPersona.collectAsStateWithLifecycle()
    val messages by vm.chatMessages.collectAsStateWithLifecycle()
    val isStreaming by vm.isChatStreaming.collectAsStateWithLifecycle()
    val chatError by vm.chatError.collectAsStateWithLifecycle()

    var input by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(NexusCardElevated)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Modelo & Rol IA", fontFamily = JetBrainsMono, fontSize = 10.sp, color = accentColor, fontWeight = FontWeight.Bold)
                OutlinedButton(
                    onClick = vm::clearChat,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Icon(Icons.Default.DeleteSweep, null, modifier = Modifier.size(13.dp), tint = NexusTextSecondary)
                    Spacer(Modifier.width(4.dp))
                    Text("Reiniciar", fontSize = 10.sp, color = NexusTextSecondary)
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(GeminiChatModel.entries) { model ->
                    FilterChip(
                        selected = model == selectedModel,
                        onClick = { vm.selectModel(model) },
                        label = { Text(model.label, fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accentColor.copy(alpha = 0.22f),
                            selectedLabelColor = accentColor
                        )
                    )
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(GeminiPersona.entries) { persona ->
                    FilterChip(
                        selected = persona == selectedPersona,
                        onClick = { vm.selectPersona(persona) },
                        label = { Text(persona.label, fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentViolet.copy(alpha = 0.22f),
                            selectedLabelColor = AccentViolet
                        )
                    )
                }
            }
        }

        if (chatError != null) {
            Surface(
                color = StatusDanger.copy(alpha = 0.14f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.5f))
            ) {
                Text(
                    text = chatError!!,
                    color = StatusDanger,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (msg.isUser) accentColor.copy(alpha = 0.18f) else NexusCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            if (msg.isUser) accentColor.copy(alpha = 0.6f) else NexusBorder
                        ),
                        modifier = Modifier.fillMaxWidth(0.90f)
                    ) {
                        Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = if (msg.isUser) "TÚ" else msg.modelLabel.ifBlank { "Gemini" },
                                fontFamily = JetBrainsMono,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (msg.isUser) accentColor else AccentViolet
                            )
                            Text(msg.text, fontSize = 13.sp, color = NexusTextPrimary)
                        }
                    }
                }
            }
        }

        Surface(color = NexusCard, border = BorderStroke(1.dp, NexusBorder)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Pregunta al asistente Gemini...", fontSize = 12.sp) },
                    maxLines = 3,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("gemini_chat_input")
                )
                Button(
                    onClick = {
                        val txt = input
                        input = ""
                        vm.sendChatMessage(txt)
                    },
                    enabled = input.isNotBlank() && !isStreaming,
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = NexusBg),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("gemini_chat_send")
                ) {
                    if (isStreaming) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = NexusBg, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar mensaje")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GeminiGroundingTab(
    vm: NexusAiStudioViewModel,
    initialLat: Double,
    initialLng: Double,
    territoryLabel: String,
    accentColor: Color
) {
    val context = LocalContext.current
    val groundingState by vm.groundingState.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var gpsLat by remember(initialLat) { mutableDoubleStateOf(initialLat) }
    var gpsLng by remember(initialLng) { mutableDoubleStateOf(initialLng) }
    var gpsStatus by remember(territoryLabel) { mutableStateOf("Zona activa: $territoryLabel") }

    val gpsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchDeviceGps(context) { lat, lng ->
                gpsLat = lat
                gpsLng = lng
                gpsStatus = "GPS Dispositivo: ${GeoTrackingUtils.formatCoords(lat, lng)}"
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                color = NexusCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Inteligencia Conectada: Google Search & Google Maps",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = AccentCyan
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(gpsStatus, fontFamily = JetBrainsMono, fontSize = 10.sp, color = AccentEmerald, modifier = Modifier.weight(1f))
                        OutlinedButton(
                            onClick = {
                                val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                if (hasPerm) {
                                    fetchDeviceGps(context) { lat, lng ->
                                        gpsLat = lat
                                        gpsLng = lng
                                        gpsStatus = "GPS Dispositivo: ${GeoTrackingUtils.formatCoords(lat, lng)}"
                                    }
                                } else {
                                    gpsLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.MyLocation, null, tint = AccentEmerald, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Usar Mi GPS", fontSize = 10.sp, color = AccentEmerald)
                        }
                    }

                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text("Consulta en vivo (ej. Tasa BCV hoy o ferreterías cercanas)") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("grounding_query_input")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { vm.runGoogleSearchGrounding(query) },
                            enabled = query.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = NexusBg),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("run_google_search_grounding")
                        ) {
                            Icon(Icons.Default.Search, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Google Search", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { vm.runGoogleMapsGrounding(query, gpsLat, gpsLng) },
                            enabled = query.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald, contentColor = NexusBg),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("run_google_maps_grounding")
                        ) {
                            Icon(Icons.Default.Map, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Google Maps", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            when (val st = groundingState) {
                is StudioOpState.Idle -> {
                    Surface(color = NexusCard, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, NexusBorder)) {
                        Text(
                            text = "Consulta datos web verificados en tiempo real con Google Search o ubica proveedores, comercios y puntos críticos con Google Maps Grounding.",
                            fontSize = 12.sp,
                            color = NexusTextSecondary,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
                is StudioOpState.Loading -> {
                    Surface(color = NexusCard, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f))) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = accentColor)
                            Text(st.label, fontSize = 12.sp, color = NexusTextPrimary)
                        }
                    }
                }
                is StudioOpState.Error -> {
                    Surface(color = StatusDanger.copy(alpha = 0.14f), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, StatusDanger)) {
                        Text(st.message, color = StatusDanger, fontSize = 12.sp, modifier = Modifier.padding(14.dp))
                    }
                }
                is StudioOpState.Success -> {
                    val res = st.data
                    Surface(color = NexusCard, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.6f))) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "RESPUESTA CONECTADA • ${res.sourceType.label.uppercase()}",
                                fontFamily = JetBrainsMono,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusSuccess
                            )
                            Text(res.text, fontSize = 13.sp, color = NexusTextPrimary)

                            if (res.searchQueries.isNotEmpty()) {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    res.searchQueries.forEach { q ->
                                        Surface(color = NexusCardElevated, shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, NexusBorder)) {
                                            Text("🔍 $q", fontSize = 10.sp, color = AccentCyan, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                        }
                                    }
                                }
                            }

                            if (res.mapPlaces.isNotEmpty()) {
                                HorizontalDivider(color = NexusBorder)
                                Text("Lugares Verificados en Google Maps:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentEmerald)
                                res.mapPlaces.forEach { place ->
                                    Surface(
                                        color = NexusCardElevated,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                runCatching {
                                                    context.startActivity(
                                                        Intent(Intent.ACTION_VIEW, Uri.parse(place.uri)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    )
                                                }
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                Icon(Icons.Default.Place, null, tint = AccentEmerald, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text(place.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = NexusTextPrimary)
                                            }
                                            Icon(Icons.Default.OpenInNew, "Abrir en Maps", tint = AccentEmerald, modifier = Modifier.size(15.dp))
                                        }
                                    }
                                }
                            }

                            if (res.webLinks.isNotEmpty()) {
                                HorizontalDivider(color = NexusBorder)
                                Text("Fuentes Web (${res.webLinks.size}):", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentCyan)
                                res.webLinks.forEach { link ->
                                    Surface(
                                        color = NexusCardElevated,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, NexusBorder),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                runCatching {
                                                    context.startActivity(
                                                        Intent(Intent.ACTION_VIEW, Uri.parse(link.uri)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    )
                                                }
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(link.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = NexusTextPrimary)
                                                if (link.domain.isNotBlank()) {
                                                    Text(link.domain, fontSize = 10.sp, color = AccentCyan)
                                                }
                                            }
                                            Icon(Icons.Default.OpenInNew, "Abrir enlace", tint = AccentCyan, modifier = Modifier.size(15.dp))
                                        }
                                    }
                                }
                            }

                            res.searchEntryPointHtml?.takeIf { it.isNotBlank() }?.let { renderedHtml ->
                                SearchEntryPointWebView(html = renderedHtml)
                            }
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SearchEntryPointWebView(html: String) {
    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(8.dp)),
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = false
                settings.allowFileAccess = false
                webViewClient = WebViewClient()
                loadDataWithBaseURL("https://www.google.com", html, "text/html", "UTF-8", null)
            }
        }
    )
}

@Composable
private fun GeminiImageStudioTab(
    vm: NexusAiStudioViewModel,
    accentColor: Color
) {
    val context = LocalContext.current
    val imageState by vm.imageState.collectAsStateWithLifecycle()
    val refBitmap by vm.referenceBitmap.collectAsStateWithLifecycle()
    var prompt by remember { mutableStateOf("") }
    var aspectRatio by remember { mutableStateOf(AspectRatio.SQUARE_1x1) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        vm.setReferenceImageUri(context, uri)
    }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(color = NexusCard, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, AccentViolet.copy(alpha = 0.55f))) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Estudio de Imagen • Nano Banana 2.1",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = AccentViolet
                    )
                    Text(
                        text = "Genera flyers promocionales, fotos de productos o edita una imagen de tu galería.",
                        fontSize = 11.sp,
                        color = NexusTextSecondary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            AspectRatio.SQUARE_1x1 to "1:1",
                            AspectRatio.LANDSCAPE_16x9 to "16:9",
                            AspectRatio.PORTRAIT_9x16 to "9:16"
                        ).forEach { (ar, lbl) ->
                            FilterChip(
                                selected = aspectRatio == ar,
                                onClick = { aspectRatio = ar },
                                label = { Text(lbl, fontSize = 10.sp) }
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, null, tint = accentColor, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (refBitmap == null) "Foto Base (Edición)" else "Cambiar Foto Base", fontSize = 11.sp, color = accentColor)
                        }
                        if (refBitmap != null) {
                            IconButton(onClick = { vm.setReferenceImageUri(context, null) }) {
                                Icon(Icons.Default.Close, "Quitar foto base", tint = StatusDanger)
                            }
                        }
                    }

                    refBitmap?.let { bmp ->
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Imagen base seleccionada",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                    }

                    OutlinedTextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        label = { Text("Describe la imagen o la edición a aplicar *") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("image_studio_prompt_input")
                    )

                    Button(
                        onClick = { vm.generateOrEditImage(prompt, aspectRatio) },
                        enabled = prompt.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentViolet, contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("generate_image_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (refBitmap != null) "EDITAR IMAGEN CON IA" else "GENERAR IMAGEN CON IA", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            when (val st = imageState) {
                is StudioOpState.Idle -> {}
                is StudioOpState.Loading -> {
                    Surface(color = NexusCard, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, AccentViolet.copy(alpha = 0.5f))) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = AccentViolet)
                            Text(st.label, fontSize = 12.sp, color = NexusTextPrimary)
                        }
                    }
                }
                is StudioOpState.Error -> {
                    Surface(color = StatusDanger.copy(alpha = 0.14f), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, StatusDanger)) {
                        Text(st.message, color = StatusDanger, fontSize = 12.sp, modifier = Modifier.padding(14.dp))
                    }
                }
                is StudioOpState.Success -> {
                    Surface(color = NexusCard, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.6f))) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("RESULTADO NANO BANANA 2.1", fontFamily = JetBrainsMono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StatusSuccess)
                            Image(
                                bitmap = st.data.bitmap.asImageBitmap(),
                                contentDescription = "Imagen generada por Gemini",
                                contentScale = ContentScale.FillWidth,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            st.data.caption?.takeIf { it.isNotBlank() }?.let {
                                Text(it, fontSize = 12.sp, color = NexusTextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GeminiAudioTranscribeTab(
    vm: NexusAiStudioViewModel,
    accentColor: Color
) {
    val context = LocalContext.current
    val isRecording by vm.isRecordingAudio.collectAsStateWithLifecycle()
    val audioState by vm.audioState.collectAsStateWithLifecycle()

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            vm.startVoiceRecording()
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(color = NexusCard, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.55f))) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (isRecording) Icons.Default.GraphicEq else Icons.Default.Mic,
                        contentDescription = "Micrófono",
                        tint = if (isRecording) StatusDanger else AccentAmber,
                        modifier = Modifier.size(42.dp)
                    )
                    Text(
                        text = if (isRecording) "Grabando Audio en Vivo..." else "Transcripción & Resumen de Voz con Gemini",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = NexusTextPrimary
                    )
                    Text(
                        text = "Dicta reportes de campo, pedidos o instrucciones ejecutivas y Gemini los transcribirá al instante.",
                        fontSize = 12.sp,
                        color = NexusTextSecondary
                    )
                    Button(
                        onClick = {
                            if (isRecording) {
                                vm.stopAndTranscribeVoice()
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    vm.startVoiceRecording()
                                } else {
                                    audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRecording) StatusDanger else accentColor,
                            contentColor = if (isRecording) Color.White else NexusBg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("voice_record_toggle_button")
                    ) {
                        Icon(if (isRecording) Icons.Default.Stop else Icons.Default.Mic, null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (isRecording) "DETENER Y TRANSCRIBIR CON GEMINI" else "GRABAR NOTA DE VOZ",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            when (val st = audioState) {
                is StudioOpState.Idle -> {}
                is StudioOpState.Loading -> {
                    Surface(color = NexusCard, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.5f))) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = AccentAmber)
                            Text(st.label, fontSize = 12.sp, color = NexusTextPrimary)
                        }
                    }
                }
                is StudioOpState.Error -> {
                    Surface(color = StatusDanger.copy(alpha = 0.14f), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, StatusDanger)) {
                        Text(st.message, color = StatusDanger, fontSize = 12.sp, modifier = Modifier.padding(14.dp))
                    }
                }
                is StudioOpState.Success -> {
                    Surface(color = NexusCard, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.6f))) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("TRANSCRIPCIÓN Y ACCIONES CLAVE", fontFamily = JetBrainsMono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StatusSuccess)
                            Text(st.data, fontSize = 13.sp, color = NexusTextPrimary)
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun fetchDeviceGps(
    context: android.content.Context,
    onCoords: (Double, Double) -> Unit
) {
    runCatching {
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { loc ->
                if (loc != null) {
                    onCoords(loc.latitude, loc.longitude)
                } else {
                    client.lastLocation.addOnSuccessListener { last ->
                        if (last != null) onCoords(last.latitude, last.longitude)
                    }
                }
            }
    }
}
