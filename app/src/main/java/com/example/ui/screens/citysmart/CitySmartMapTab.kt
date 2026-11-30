package com.example.ui.screens.citysmart

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.local.MunicipalSectorEntity
import com.example.data.local.MunicipalWorkerEntity
import com.example.data.model.GovernmentLevel
import com.example.data.model.VenezuelaMunicipality
import com.example.data.model.VenezuelaState
import com.example.data.model.VenezuelaTerritoryData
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
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess
import com.example.util.Formatters
import com.example.util.GeoTrackingUtils
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.delay

@Composable
fun CitySmartMapTab(
    sectors: List<MunicipalSectorEntity>,
    workers: List<MunicipalWorkerEntity>,
    selectedSectorId: String?,
    onSelectSector: (String?) -> Unit,
    onUpdateSectorReportAndWaste: (
        sector: MunicipalSectorEntity,
        title: String,
        body: String,
        author: String,
        wasteStatus: String,
        wasteProgressPct: Int
    ) -> Unit,
    onAddSector: (
        zoneCode: String,
        name: String,
        supervisorName: String,
        supervisorPhone: String,
        personnelBreakdown: String,
        residenceAreasSummary: String,
        totalWorkers: Int,
        householdsCensused: Int,
        lat: Double,
        lng: Double
    ) -> Unit,
    onSendSectorWhatsApp: (MunicipalSectorEntity) -> Unit,
    activeAlertsCount: Int = 0,
    topAlertTitle: String? = null,
    sectorRiskMap: Map<String, String> = emptyMap(),
    onOpenAlerts: () -> Unit = {},
    activeGovLevel: String = "ALCALDE",
    activeStateId: String = "miranda",
    activeMunicipalityId: String = "chacao",
    isProLicensed: Boolean = false,
    onSelectTerritoryScope: (GovernmentLevel, VenezuelaState, VenezuelaMunicipality) -> Unit = { _, _, _ -> },
    onRequestProLicense: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val activeSector = sectors.firstOrNull { it.id == selectedSectorId } ?: sectors.firstOrNull()
    val isMapsConfigured = remember { GeoTrackingUtils.isGoogleMapsKeyConfigured() }

    var selectedLevel by remember(activeGovLevel) {
        mutableStateOf(GovernmentLevel.fromCode(activeGovLevel))
    }
    var selectedState by remember(activeStateId) {
        mutableStateOf(VenezuelaTerritoryData.findState(activeStateId))
    }
    var selectedMunicipality by remember(activeStateId, activeMunicipalityId) {
        mutableStateOf(VenezuelaTerritoryData.findMunicipality(activeStateId, activeMunicipalityId))
    }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        hasLocationPermission = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    var simulateTrucks by remember { mutableStateOf(true) }
    var truckPhase by remember { mutableFloatStateOf(0.25f) }
    var editReportTarget by remember { mutableStateOf<MunicipalSectorEntity?>(null) }
    var showNewSectorDialog by remember { mutableStateOf(false) }

    LaunchedEffect(simulateTrucks) {
        while (simulateTrucks) {
            delay(800L)
            truckPhase = (truckPhase + 0.06f) % 1.0f
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(NexusBg)
    ) {
        if (activeAlertsCount > 0) {
            item {
                Surface(
                    onClick = onOpenAlerts,
                    color = StatusDanger.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth().testTag("map_active_alert_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⚠ $activeAlertsCount Alarma(s): ${topAlertTitle ?: "Revisar Sala Situacional"}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = StatusDanger,
                            modifier = Modifier.weight(1f)
                        )
                        Text("VER", fontFamily = JetBrainsMono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StatusDanger)
                    }
                }
            }
        }

        // 0B. Territorio Venezuela & Nivel de Gobierno (Alcalde / Gobernador / Presidente)
        item {
            Surface(
                color = NexusCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.45f)),
                modifier = Modifier.testTag("territory_scope_card")
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Public, null, tint = AccentCyan, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Territorio Venezuela • ${selectedLevel.scopeTitle}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentCyan
                            )
                        }
                        Text(
                            text = "${VenezuelaTerritoryData.STATES.size} Estados",
                            fontFamily = JetBrainsMono,
                            fontSize = 10.sp,
                            color = NexusTextSecondary
                        )
                    }

                    // Level selector
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(GovernmentLevel.entries) { lvl ->
                            val locked = lvl.requiresProLicense && !isProLicensed
                            FilterChip(
                                selected = selectedLevel == lvl,
                                onClick = {
                                    if (locked) {
                                        onRequestProLicense("Nivel ${lvl.label} Venezuela")
                                    } else {
                                        selectedLevel = lvl
                                    }
                                },
                                leadingIcon = if (locked) {
                                    { Icon(Icons.Default.Lock, null, tint = AccentAmber, modifier = Modifier.size(13.dp)) }
                                } else null,
                                label = { Text(lvl.label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AccentCyan.copy(alpha = 0.22f),
                                    selectedLabelColor = AccentCyan
                                )
                            )
                        }
                    }

                    // State selector (24 entidades)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(VenezuelaTerritoryData.STATES, key = { it.id }) { st ->
                            FilterChip(
                                selected = selectedState.id == st.id,
                                onClick = {
                                    selectedState = st
                                    selectedMunicipality = st.municipalities.first()
                                },
                                label = { Text(st.name, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AccentEmerald.copy(alpha = 0.22f),
                                    selectedLabelColor = AccentEmerald
                                )
                            )
                        }
                    }

                    // Municipality selector
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(selectedState.municipalities, key = { it.id }) { mun ->
                            FilterChip(
                                selected = selectedMunicipality.id == mun.id,
                                onClick = { selectedMunicipality = mun },
                                label = { Text("Mun. ${mun.name}", fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AccentAmber.copy(alpha = 0.22f),
                                    selectedLabelColor = AccentAmber
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (selectedLevel.requiresProLicense && !isProLicensed) {
                                    onRequestProLicense("Nivel ${selectedLevel.label} Venezuela")
                                } else {
                                    onSelectTerritoryScope(selectedLevel, selectedState, selectedMunicipality)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = NexusBg),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sync_territory_button")
                        ) {
                            Text("Sincronizar en Mapa", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                GeoTrackingUtils.launchExternalGoogleMaps(
                                    context = context,
                                    destLat = selectedMunicipality.lat,
                                    destLng = selectedMunicipality.lng,
                                    label = "${selectedMunicipality.name}, ${selectedState.name}"
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("open_territory_gmaps_button")
                        ) {
                            Icon(Icons.Default.Map, null, tint = AccentEmerald, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Google Maps", fontSize = 11.sp, color = AccentEmerald, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 1. Sector Selector + Quick Action Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mapa Municipal por Sectores (${sectors.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = NexusTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                OutlinedButton(
                    onClick = { showNewSectorDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("add_sector_button")
                ) {
                    Icon(Icons.Default.AddLocationAlt, null, modifier = Modifier.size(15.dp), tint = AccentCyan)
                    Spacer(Modifier.width(4.dp))
                    Text("Nuevo Sector", fontSize = 11.sp, color = AccentCyan, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (sectors.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(sectors, key = { it.id }) { sec ->
                        val isSel = sec.id == activeSector?.id
                        FilterChip(
                            selected = isSel,
                            onClick = { onSelectSector(sec.id) },
                            label = {
                                Text(
                                    "${sec.zoneCode} • ${sec.name.substringBefore("•").trim()}",
                                    fontSize = 11.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentCyan.copy(alpha = 0.22f),
                                selectedLabelColor = AccentCyan,
                                containerColor = NexusCard,
                                labelColor = NexusTextSecondary
                            )
                        )
                    }
                }
            }
        }

        // 2. Interactive Municipal Map (Google Maps SDK or Tactical Municipal Map)
        item {
            Surface(
                color = NexusCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .testTag("city_smart_map_viewport")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (isMapsConfigured) {
                        MunicipalGoogleMapView(
                            sectors = sectors,
                            workers = workers,
                            selectedSector = activeSector,
                            truckPhase = truckPhase,
                            hasLocationPermission = hasLocationPermission,
                            onSelectSector = { onSelectSector(it) },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        MunicipalTacticalMapCanvas(
                            sectors = sectors,
                            workers = workers,
                            selectedSectorId = activeSector?.id,
                            truckPhase = truckPhase,
                            onSelectSector = { onSelectSector(it) },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Top Status Badge
                    Surface(
                        color = NexusBg.copy(alpha = 0.90f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = if (isMapsConfigured) "GOOGLE MAPS MUNICIPAL • TOCA UN SECTOR" else "MAPA TÁCTICO MUNICIPAL • TOCA UN SECTOR",
                            fontFamily = JetBrainsMono,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    // Bottom Fleet Simulation & GPS Controls
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            onClick = { simulateTrucks = !simulateTrucks },
                            color = if (simulateTrucks) AccentEmerald else NexusBg.copy(alpha = 0.90f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, AccentEmerald)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (simulateTrucks) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Simular camiones y personal GPS",
                                    tint = if (simulateTrucks) NexusBg else AccentEmerald,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (simulateTrucks) "Flota Live" else "Reanudar",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (simulateTrucks) NexusBg else AccentEmerald
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                val lat = activeSector?.lat ?: selectedMunicipality.lat
                                val lng = activeSector?.lng ?: selectedMunicipality.lng
                                val label = activeSector?.name ?: "${selectedMunicipality.name}, ${selectedState.name}"
                                GeoTrackingUtils.launchExternalGoogleMaps(context, lat, lng, label)
                            },
                            color = NexusBg.copy(alpha = 0.90f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, AccentCyan)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Map, null, tint = AccentCyan, modifier = Modifier.size(13.dp))
                                Text(
                                    text = "Google Maps",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentCyan
                                )
                            }
                        }

                        if (!hasLocationPermission) {
                            Surface(
                                onClick = {
                                    permissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                },
                                color = NexusBg.copy(alpha = 0.90f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, AccentAmber)
                            ) {
                                Text(
                                    text = "Activar GPS",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentAmber,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Centralized Sector Executive Card (All required info for the Mayor!)
        if (activeSector != null) {
            item {
                val sectorWorkers = workers.filter { it.sectorId == activeSector.id }
                Surface(
                    color = NexusCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("selected_sector_detail_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                val riskTag = sectorRiskMap[activeSector.id]
                                Text(
                                    text = "${activeSector.zoneCode} • CENTRAL SECTORIAL${if (riskTag != null) " • RIESGO $riskTag" else ""}",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (riskTag == "CRÍTICO") StatusDanger else AccentCyan
                                )
                                Text(
                                    text = activeSector.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NexusTextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Surface(
                                color = StatusSuccess.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${activeSector.activeWorkersNow}/${activeSector.totalWorkers} Activos",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusSuccess,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Supervisor & Personnel & Residences
                        SectorInfoRow(
                            icon = Icons.Default.SupervisorAccount,
                            label = "Supervisor del Sector",
                            value = "${activeSector.supervisorName} (${activeSector.supervisorPhone})",
                            tint = AccentAmber
                        )
                        SectorInfoRow(
                            icon = Icons.Default.Groups,
                            label = "Tipo de Personal",
                            value = activeSector.personnelBreakdown,
                            tint = AccentCyan
                        )
                        SectorInfoRow(
                            icon = Icons.Default.Home,
                            label = "Dónde Viven (Residencia)",
                            value = activeSector.residenceAreasSummary,
                            tint = AccentEmerald
                        )

                        if (sectorWorkers.isNotEmpty()) {
                            Text(
                                text = "Personal Nominado en este Sector (${sectorWorkers.size}):",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = NexusTextSecondary
                            )
                            sectorWorkers.forEach { w ->
                                Text(
                                    text = "• ${w.fullName} (${w.roleType}) • Vive: ${w.residenceAddress} [${w.workStatus}]",
                                    fontSize = 11.sp,
                                    color = NexusTextPrimary
                                )
                            }
                        }

                        HorizontalDivider(color = NexusBorder)

                        // Waste Collection & Census/Works/Faults
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniSectorMetric("Obras", "${activeSector.activeWorksCount}", AccentCyan, Modifier.weight(1f))
                            MiniSectorMetric("Fallas", "${activeSector.openFaultsCount}", if (activeSector.openFaultsCount > 2) StatusDanger else AccentAmber, Modifier.weight(1f))
                            MiniSectorMetric("Censo Fam.", "${activeSector.householdsCensused}", AccentEmerald, Modifier.weight(1f))
                            MiniSectorMetric("Viviendas+", "${activeSector.housingUnitsImproved}", AccentCyan, Modifier.weight(1f))
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.DeleteSweep, null, tint = AccentEmerald, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "Basura: ${activeSector.wasteSchedule}",
                                        fontSize = 11.sp,
                                        color = NexusTextPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(
                                    text = "${activeSector.wasteStatus} (${activeSector.wasteProgressPct}%)",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (activeSector.wasteProgressPct >= 90) StatusSuccess else AccentAmber
                                )
                            }
                            LinearProgressIndicator(
                                progress = { activeSector.wasteProgressPct / 100f },
                                color = if (activeSector.wasteProgressPct >= 90) StatusSuccess else AccentEmerald,
                                trackColor = NexusBorder,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                        }

                        // Latest Report / Announcement Box
                        Surface(
                            color = NexusCardElevated,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Default.Campaign, null, tint = AccentAmber, modifier = Modifier.size(15.dp))
                                        Text(
                                            text = "ÚLTIMO REPORTE / ANUNCIO",
                                            fontFamily = JetBrainsMono,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AccentAmber
                                        )
                                    }
                                    Text(
                                        text = Formatters.timeOnly(activeSector.latestReportUpdatedAt),
                                        fontFamily = JetBrainsMono,
                                        fontSize = 10.sp,
                                        color = NexusTextSecondary
                                    )
                                }
                                Text(
                                    text = activeSector.latestReportTitle,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NexusTextPrimary
                                )
                                Text(
                                    text = activeSector.latestReportBody,
                                    fontSize = 12.sp,
                                    color = NexusTextSecondary
                                )
                                Text(
                                    text = "Actualizado por: ${activeSector.latestReportBy}",
                                    fontSize = 10.sp,
                                    color = AccentCyan
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Button(
                                onClick = { editReportTarget = activeSector },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = NexusBg),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("update_sector_report_button")
                            ) {
                                Icon(Icons.Default.EditNote, null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reporte/Aseo", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    GeoTrackingUtils.launchExternalGoogleMaps(
                                        context = context,
                                        destLat = activeSector.lat,
                                        destLng = activeSector.lng,
                                        label = "${activeSector.zoneCode} • ${activeSector.name}"
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("sector_open_google_maps_button")
                            ) {
                                Icon(Icons.Default.Map, null, modifier = Modifier.size(15.dp), tint = AccentCyan)
                                Spacer(Modifier.width(4.dp))
                                Text("Mapa", fontSize = 11.sp, color = AccentCyan, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { onSendSectorWhatsApp(activeSector) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(0.75f)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, null, modifier = Modifier.size(15.dp), tint = StatusSuccess)
                                Spacer(Modifier.width(4.dp))
                                Text("WA", fontSize = 11.sp, color = StatusSuccess, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog: Update Sector Report & Waste Progress
    editReportTarget?.let { target ->
        var title by remember(target.id) { mutableStateOf(target.latestReportTitle) }
        var body by remember(target.id) { mutableStateOf(target.latestReportBody) }
        var author by remember(target.id) { mutableStateOf(target.supervisorName) }
        var wasteStatus by remember(target.id) { mutableStateOf(target.wasteStatus) }
        var wastePct by remember(target.id) { mutableIntStateOf(target.wasteProgressPct) }

        AlertDialog(
            onDismissRequest = { editReportTarget = null },
            containerColor = NexusCard,
            title = { Text("Actualizar Sector • ${target.zoneCode}", color = NexusTextPrimary) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título del Anuncio / Reporte") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Detalle Operativo") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("Reportado por (Supervisor / Operador)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("Estado Recolección Basura", fontSize = 12.sp, color = NexusTextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("PENDIENTE", "EN_RUTA", "COMPLETADO").forEach { st ->
                            FilterChip(
                                selected = wasteStatus == st,
                                onClick = {
                                    wasteStatus = st
                                    if (st == "COMPLETADO") wastePct = 100
                                },
                                label = { Text(st, fontSize = 10.sp) }
                            )
                        }
                    }
                    Text("Avance Ruta Aseo: $wastePct%", fontSize = 12.sp, color = AccentEmerald, fontFamily = JetBrainsMono)
                    Slider(
                        value = wastePct.toFloat(),
                        onValueChange = { wastePct = it.toInt() },
                        valueRange = 0f..100f
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateSectorReportAndWaste(target, title, body, author, wasteStatus, wastePct)
                        editReportTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = NexusBg)
                ) {
                    Text("Publicar en Mapa", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editReportTarget = null }) {
                    Text("Cancelar", color = NexusTextSecondary)
                }
            }
        )
    }

    // Dialog: Add New Municipal Sector
    if (showNewSectorDialog) {
        var zoneCode by remember { mutableStateOf("SEC-06") }
        var name by remember { mutableStateOf("") }
        var supervisor by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("58414") }
        var breakdown by remember { mutableStateOf("6 Aseo • 4 Obras • 2 Inspectores") }
        var residence by remember { mutableStateOf("Residen en la misma parroquia") }
        var totalWorkersText by remember { mutableStateOf("12") }
        var censusText by remember { mutableStateOf("450") }

        AlertDialog(
            onDismissRequest = { showNewSectorDialog = false },
            containerColor = NexusCard,
            title = { Text("Registrar Nuevo Sector Municipal", color = NexusTextPrimary) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = zoneCode, onValueChange = { zoneCode = it }, label = { Text("Código") }, singleLine = true, modifier = Modifier.weight(0.4f))
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre Sector / Parroquia *") }, singleLine = true, modifier = Modifier.weight(0.6f))
                    }
                    OutlinedTextField(value = supervisor, onValueChange = { supervisor = it }, label = { Text("Supervisor Asignado") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Teléfono Supervisor") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = breakdown, onValueChange = { breakdown = it }, label = { Text("Desglose de Personal") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = residence, onValueChange = { residence = it }, label = { Text("Zonas donde viven") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = totalWorkersText, onValueChange = { totalWorkersText = it }, label = { Text("Personal") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = censusText, onValueChange = { censusText = it }, label = { Text("Censo Familias") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = name.isNotBlank(),
                    onClick = {
                        val base = activeSector
                        val newLat = (base?.lat ?: 10.4880) + 0.012
                        val newLng = (base?.lng ?: -66.8790) + 0.012
                        onAddSector(
                            zoneCode,
                            name,
                            supervisor,
                            phone,
                            breakdown,
                            residence,
                            totalWorkersText.toIntOrNull() ?: 10,
                            censusText.toIntOrNull() ?: 200,
                            newLat,
                            newLng
                        )
                        showNewSectorDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = NexusBg)
                ) {
                    Text("Guardar Sector", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewSectorDialog = false }) {
                    Text("Cancelar", color = NexusTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun MunicipalGoogleMapView(
    sectors: List<MunicipalSectorEntity>,
    workers: List<MunicipalWorkerEntity>,
    selectedSector: MunicipalSectorEntity?,
    truckPhase: Float,
    hasLocationPermission: Boolean,
    onSelectSector: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val center = selectedSector?.let { LatLng(it.lat, it.lng) } ?: LatLng(10.4850, -66.8600)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(center, 12.2f)
    }

    LaunchedEffect(selectedSector?.id) {
        selectedSector?.let {
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngZoom(LatLng(it.lat, it.lng), 13.0f),
                durationMs = 500
            )
        }
    }

    val mapProperties = remember(hasLocationPermission) {
        MapProperties(
            mapStyleOptions = MapStyleOptions(GeoTrackingUtils.MAP_STYLE_DARK_JSON),
            isMyLocationEnabled = hasLocationPermission
        )
    }
    val mapUiSettings = remember(hasLocationPermission) {
        MapUiSettings(
            zoomControlsEnabled = true,
            myLocationButtonEnabled = hasLocationPermission,
            compassEnabled = true
        )
    }

    GoogleMap(
        modifier = modifier,
        cameraPositionState = cameraPositionState,
        properties = mapProperties,
        uiSettings = mapUiSettings
    ) {
        sectors.forEach { sec ->
            val hue = when {
                sec.id == selectedSector?.id -> BitmapDescriptorFactory.HUE_CYAN
                sec.openFaultsCount >= 3 -> BitmapDescriptorFactory.HUE_RED
                else -> BitmapDescriptorFactory.HUE_GREEN
            }
            Marker(
                state = MarkerState(position = LatLng(sec.lat, sec.lng)),
                title = "${sec.zoneCode} • ${sec.name}",
                snippet = "Sup: ${sec.supervisorName} | Activos: ${sec.activeWorkersNow}/${sec.totalWorkers}",
                icon = BitmapDescriptorFactory.defaultMarker(hue),
                onClick = {
                    onSelectSector(sec.id)
                    false
                }
            )
        }

        // Active workers GPS markers
        workers.forEach { w ->
            val offsetLat = if (w.workStatus == "EN_RUTA") (truckPhase - 0.5f) * 0.004 else 0.0
            val offsetLng = if (w.workStatus == "EN_RUTA") (0.5f - truckPhase) * 0.004 else 0.0
            Marker(
                state = MarkerState(position = LatLng(w.lat + offsetLat, w.lng + offsetLng)),
                title = "${w.fullName} (${w.roleType})",
                snippet = "${w.workStatus} • ${w.lastNote}",
                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE)
            )
        }

        if (sectors.size >= 2) {
            Polyline(
                points = sectors.map { LatLng(it.lat, it.lng) },
                color = AccentCyan.copy(alpha = 0.65f),
                width = 6f
            )
        }
    }
}

@Composable
private fun MunicipalTacticalMapCanvas(
    sectors: List<MunicipalSectorEntity>,
    workers: List<MunicipalWorkerEntity>,
    selectedSectorId: String?,
    truckPhase: Float,
    onSelectSector: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val minLat = sectors.minOfOrNull { it.lat } ?: 10.45
    val maxLat = (sectors.maxOfOrNull { it.lat } ?: 10.51).coerceAtLeast(minLat + 0.02)
    val minLng = sectors.minOfOrNull { it.lng } ?: -66.92
    val maxLng = (sectors.maxOfOrNull { it.lng } ?: -66.79).coerceAtLeast(minLng + 0.02)

    Canvas(
        modifier = modifier
            .background(Color(0xFF0A1222))
            .pointerInput(sectors) {
                detectTapGestures { tap ->
                    val w = size.width.toFloat().coerceAtLeast(1f)
                    val h = size.height.toFloat().coerceAtLeast(1f)
                    var bestId: String? = null
                    var bestDist = Float.MAX_VALUE
                    sectors.forEach { sec ->
                        val nx = ((sec.lng - minLng) / (maxLng - minLng)).toFloat()
                        val ny = 1f - ((sec.lat - minLat) / (maxLat - minLat)).toFloat()
                        val px = w * (0.14f + nx * 0.72f)
                        val py = h * (0.20f + ny * 0.62f)
                        val dx = tap.x - px
                        val dy = tap.y - py
                        val dist = dx * dx + dy * dy
                        if (dist < bestDist) {
                            bestDist = dist
                            bestId = sec.id
                        }
                    }
                    bestId?.let(onSelectSector)
                }
            }
    ) {
        val w = size.width
        val h = size.height
        val gridColor = Color(0xFF1E293B)
        for (c in 1 until 8) {
            drawLine(gridColor, Offset(w * c / 8f, 0f), Offset(w * c / 8f, h), strokeWidth = 1.5f)
        }
        for (r in 1 until 5) {
            drawLine(gridColor, Offset(0f, h * r / 5f), Offset(w, h * r / 5f), strokeWidth = 1.5f)
        }

        val sectorCenters = sectors.map { sec ->
            val nx = ((sec.lng - minLng) / (maxLng - minLng)).toFloat()
            val ny = 1f - ((sec.lat - minLat) / (maxLat - minLat)).toFloat()
            sec to Offset(w * (0.14f + nx * 0.72f), h * (0.20f + ny * 0.62f))
        }

        // Route links between sectors
        for (i in 0 until sectorCenters.size - 1) {
            drawLine(
                color = AccentCyan.copy(alpha = 0.35f),
                start = sectorCenters[i].second,
                end = sectorCenters[i + 1].second,
                strokeWidth = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
            )
        }

        // Sector pins
        sectorCenters.forEach { (sec, pos) ->
            val isSel = sec.id == selectedSectorId
            val pinColor = when {
                isSel -> AccentCyan
                sec.openFaultsCount >= 3 -> StatusDanger
                else -> AccentEmerald
            }
            if (isSel) {
                drawCircle(color = AccentCyan.copy(alpha = 0.22f), radius = 34f, center = pos)
            }
            drawCircle(color = pinColor.copy(alpha = 0.28f), radius = 22f, center = pos)
            drawCircle(color = pinColor, radius = if (isSel) 13f else 10f, center = pos)
            drawCircle(color = NexusBg, radius = 4f, center = pos)
        }

        // Moving waste truck & field workers
        if (sectorCenters.size >= 2) {
            val idx = ((truckPhase * (sectorCenters.size - 1)).toInt()).coerceIn(0, sectorCenters.size - 2)
            val localT = (truckPhase * (sectorCenters.size - 1)) - idx
            val a = sectorCenters[idx].second
            val b = sectorCenters[idx + 1].second
            val truckPos = Offset(a.x + (b.x - a.x) * localT, a.y + (b.y - a.y) * localT)
            drawCircle(color = AccentAmber.copy(alpha = 0.28f), radius = 18f, center = truckPos)
            drawCircle(color = AccentAmber, radius = 9f, center = truckPos)
        }

        workers.forEach { wrk ->
            val nx = ((wrk.lng - minLng) / (maxLng - minLng)).toFloat().coerceIn(0f, 1f)
            val ny = (1f - ((wrk.lat - minLat) / (maxLat - minLat)).toFloat()).coerceIn(0f, 1f)
            val wPos = Offset(w * (0.14f + nx * 0.72f), h * (0.20f + ny * 0.62f))
            drawCircle(color = Color.White, radius = 5f, center = wPos)
        }
    }
}

@Composable
private fun SectorInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    tint: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(16.dp).padding(top = 2.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, fontSize = 10.sp, color = NexusTextSecondary, fontWeight = FontWeight.Medium)
            Text(value, fontSize = 12.sp, color = NexusTextPrimary, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun MiniSectorMetric(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        color = NexusCardElevated,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, NexusBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = color)
            Text(label, fontSize = 9.sp, color = NexusTextSecondary, maxLines = 1)
        }
    }
}
