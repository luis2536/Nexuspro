package com.example.ui.screens.citysmart

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.SatelliteAlt
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.local.MunicipalSectorEntity
import com.example.data.local.MunicipalWorkerEntity
import com.example.data.model.GovernmentLevel
import com.example.data.model.VenezuelaMunicipality
import com.example.data.model.VenezuelaState
import com.example.data.model.VenezuelaTerritoryData
import com.example.ui.components.GeoMapDisplayMode
import com.example.ui.components.LiveInteractiveGeoMap
import com.example.ui.components.SectorMiniatureMapCard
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
import com.example.util.GeoTrackingUtils
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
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
    isProLicensed: Boolean = true,
    centralSyncStatus: String = "Listo • Room local + Servidor Central",
    isSyncingCentral: Boolean = false,
    onSyncCentralServer: () -> Unit = {},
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
    var stateDropdownExpanded by remember { mutableStateOf(false) }
    var municipalityDropdownExpanded by remember { mutableStateOf(false) }
    var mapDisplayMode by remember { mutableStateOf(GeoMapDisplayMode.LIVE_MAP) }

    var deviceGpsCoords by remember { mutableStateOf<Pair<Double, Double>?>(null) }

    val fetchDeviceGps: () -> Unit = {
        runCatching {
            val client = LocationServices.getFusedLocationProviderClient(context)
            client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        deviceGpsCoords = loc.latitude to loc.longitude
                    }
                }
        }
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
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission = granted
        if (granted) fetchDeviceGps()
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

    // Consolidated territory stats across sectors
    val totalActiveWorkers = sectors.sumOf { it.activeWorkersNow }
    val totalWorks = sectors.sumOf { it.activeWorksCount }
    val totalFaults = sectors.sumOf { it.openFaultsCount }
    val totalCensus = sectors.sumOf { it.householdsCensused }
    val avgWastePct = if (sectors.isEmpty()) 0 else sectors.sumOf { it.wasteProgressPct } / sectors.size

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

        // 0B. Validated Territory Selector (Level -> Estado Dropdown -> Municipio Dropdown -> Validar)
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
                                text = "Jurisdicción Venezuela • ${selectedLevel.scopeTitle}",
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

                    // Government Level Selector (All Unlocked)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(GovernmentLevel.entries) { lvl ->
                            FilterChip(
                                selected = selectedLevel == lvl,
                                onClick = { selectedLevel = lvl },
                                label = { Text(lvl.label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AccentCyan.copy(alpha = 0.22f),
                                    selectedLabelColor = AccentCyan
                                )
                            )
                        }
                    }

                    // Step 1 & 2 Validated Dropdowns (Estado -> Municipio)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            Surface(
                                color = NexusCardElevated,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { stateDropdownExpanded = true }
                                    .testTag("state_dropdown_trigger")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("1. Estado", fontSize = 9.sp, color = AccentEmerald, fontFamily = JetBrainsMono)
                                        Text(
                                            selectedState.name,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = NexusTextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(Icons.Default.ArrowDropDown, "Elegir Estado", tint = AccentEmerald)
                                }
                            }
                            DropdownMenu(
                                expanded = stateDropdownExpanded,
                                onDismissRequest = { stateDropdownExpanded = false },
                                modifier = Modifier.heightIn(max = 320.dp).background(NexusCard)
                            ) {
                                VenezuelaTerritoryData.STATES.forEach { st ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "${st.name} (${st.municipalities.size} mun.)",
                                                fontSize = 12.sp,
                                                color = if (st.id == selectedState.id) AccentEmerald else NexusTextPrimary,
                                                fontWeight = if (st.id == selectedState.id) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            selectedState = st
                                            selectedMunicipality = st.municipalities.first()
                                            stateDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            Surface(
                                color = NexusCardElevated,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { municipalityDropdownExpanded = true }
                                    .testTag("municipality_dropdown_trigger")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("2. Municipio", fontSize = 9.sp, color = AccentAmber, fontFamily = JetBrainsMono)
                                        Text(
                                            selectedMunicipality.name,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = NexusTextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(Icons.Default.ArrowDropDown, "Elegir Municipio", tint = AccentAmber)
                                }
                            }
                            DropdownMenu(
                                expanded = municipalityDropdownExpanded,
                                onDismissRequest = { municipalityDropdownExpanded = false },
                                modifier = Modifier.heightIn(max = 300.dp).background(NexusCard)
                            ) {
                                selectedState.municipalities.forEach { mun ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "Mun. ${mun.name}",
                                                fontSize = 12.sp,
                                                color = if (mun.id == selectedMunicipality.id) AccentAmber else NexusTextPrimary,
                                                fontWeight = if (mun.id == selectedMunicipality.id) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            selectedMunicipality = mun
                                            municipalityDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                onSelectTerritoryScope(selectedLevel, selectedState, selectedMunicipality)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = NexusBg),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("sync_territory_button")
                        ) {
                            Icon(Icons.Default.Verified, null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Validar y Sectorizar", fontSize = 11.sp, fontWeight = FontWeight.Bold)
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

        // 0C. Central Server Sync Card (Admin <-> Workers Live Telemetry)
        item {
            Surface(
                color = NexusCardElevated,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AccentViolet.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SERVIDOR CENTRAL • ${workers.count { it.workStatus == "EN_CAMPO" || it.workStatus == "EN_RUTA" }}/${workers.size} Trabajadores GPS",
                            fontFamily = JetBrainsMono,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentViolet
                        )
                        Text(
                            text = centralSyncStatus,
                            fontSize = 10.sp,
                            color = NexusTextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = onSyncCentralServer,
                        enabled = !isSyncingCentral,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("central_server_sync_button")
                    ) {
                        Icon(Icons.Default.CloudSync, null, tint = AccentViolet, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isSyncingCentral) "Sync..." else "Sincronizar", fontSize = 10.sp, color = AccentViolet, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 0D. Consolidated Territory KPIs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MiniSectorMetric("Sectores", "${sectors.size}", AccentCyan, Modifier.weight(1f))
                MiniSectorMetric("Personal", "$totalActiveWorkers", AccentEmerald, Modifier.weight(1f))
                MiniSectorMetric("Aseo Avg", "$avgWastePct%", if (avgWastePct >= 75) StatusSuccess else AccentAmber, Modifier.weight(1f))
                MiniSectorMetric("Obras/Fallas", "$totalWorks/$totalFaults", if (totalFaults > 5) StatusDanger else AccentAmber, Modifier.weight(1f))
                MiniSectorMetric("Censo", "$totalCensus", AccentViolet, Modifier.weight(1f))
            }
        }

        // 1. Live Map Header + Display Mode Switcher (2D / Radar / 3D Twin / GPS)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = deviceGpsCoords?.let { (la, ln) ->
                        "Mapa en Vivo (${selectedMunicipality.name}) • GPS ${GeoTrackingUtils.formatCoords(la, ln)}"
                    } ?: "Mapa en Vivo (${selectedMunicipality.name})",
                    style = MaterialTheme.typography.titleSmall,
                    color = NexusTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = mapDisplayMode == GeoMapDisplayMode.LIVE_MAP,
                            onClick = { mapDisplayMode = GeoMapDisplayMode.LIVE_MAP },
                            leadingIcon = { Icon(Icons.Default.SatelliteAlt, null, modifier = Modifier.size(13.dp)) },
                            label = { Text(if (isMapsConfigured) "GMaps" else "Mapa Live", fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentCyan.copy(alpha = 0.22f),
                                selectedLabelColor = AccentCyan
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = mapDisplayMode == GeoMapDisplayMode.TACTICAL_RADAR,
                            onClick = { mapDisplayMode = GeoMapDisplayMode.TACTICAL_RADAR },
                            leadingIcon = { Icon(Icons.Default.Radar, null, modifier = Modifier.size(13.dp)) },
                            label = { Text("Radar", fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentEmerald.copy(alpha = 0.22f),
                                selectedLabelColor = AccentEmerald
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = mapDisplayMode == GeoMapDisplayMode.DIGITAL_TWIN_3D,
                            onClick = { mapDisplayMode = GeoMapDisplayMode.DIGITAL_TWIN_3D },
                            leadingIcon = { Icon(Icons.Default.ViewInAr, null, modifier = Modifier.size(13.dp)) },
                            label = { Text("3D Twin", fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentViolet.copy(alpha = 0.22f),
                                selectedLabelColor = AccentViolet
                            ),
                            modifier = Modifier.testTag("map_mode_3d_twin_chip")
                        )
                    }
                    item {
                        FilterChip(
                            selected = deviceGpsCoords != null,
                            onClick = {
                                if (hasLocationPermission) {
                                    fetchDeviceGps()
                                } else {
                                    permissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            },
                            leadingIcon = { Icon(Icons.Default.MyLocation, null, modifier = Modifier.size(13.dp)) },
                            label = { Text("Mi GPS", fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentAmber.copy(alpha = 0.22f),
                                selectedLabelColor = AccentAmber
                            ),
                            modifier = Modifier.testTag("map_capture_gps_chip")
                        )
                    }
                }
            }
        }

        // 2. Interactive Municipal Map (Google Maps SDK / OSM Street Live WebView / Radar Táctico / 3D Digital Twin)
        item {
            Surface(
                color = NexusCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(275.dp)
                    .testTag("city_smart_map_viewport")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    LiveInteractiveGeoMap(
                        mode = mapDisplayMode,
                        sectors = sectors,
                        workers = workers,
                        selectedSector = activeSector,
                        centerLat = deviceGpsCoords?.first ?: selectedMunicipality.lat,
                        centerLng = deviceGpsCoords?.second ?: selectedMunicipality.lng,
                        truckPhase = truckPhase,
                        hasLocationPermission = hasLocationPermission,
                        onSelectSector = { onSelectSector(it) },
                        modifier = Modifier.fillMaxSize()
                    )

                    Surface(
                        color = NexusBg.copy(alpha = 0.90f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        val badgeText = when {
                            mapDisplayMode == GeoMapDisplayMode.DIGITAL_TWIN_3D -> "GEMELO DIGITAL 3D • TOCA EDIFICIOS"
                            mapDisplayMode == GeoMapDisplayMode.TACTICAL_RADAR -> "RADAR TÁCTICO • TOCA UN SECTOR"
                            isMapsConfigured -> "GOOGLE MAPS LIVE • ${selectedMunicipality.name.uppercase()}"
                            else -> "MAPA CALLES EN VIVO (OSM) • ${selectedMunicipality.name.uppercase()}"
                        }
                        Text(
                            text = badgeText,
                            fontFamily = JetBrainsMono,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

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
                                GeoTrackingUtils.launchExternalGoogleMapsDirections(context, lat, lng)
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
                                Icon(Icons.Default.Directions, null, tint = AccentCyan, modifier = Modifier.size(13.dp))
                                Text(
                                    text = "Cómo Llegar",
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
                                    text = "GPS",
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

        // 2B. Sectorized Miniature Map Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mapas Sectorizados en Miniatura (${sectors.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = NexusTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                OutlinedButton(
                    onClick = { showNewSectorDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .testTag("add_sector_button")
                ) {
                    Icon(Icons.Default.AddLocationAlt, null, modifier = Modifier.size(14.dp), tint = AccentCyan)
                    Spacer(Modifier.width(4.dp))
                    Text("Nuevo Sector", fontSize = 10.sp, color = AccentCyan, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (sectors.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(sectors, key = { it.id }) { sec ->
                        val secWorkers = workers.filter { it.sectorId == sec.id }
                        SectorMiniatureMapCard(
                            sector = sec,
                            sectorWorkers = secWorkers,
                            isSelected = sec.id == activeSector?.id,
                            onClick = { onSelectSector(sec.id) }
                        )
                    }
                }
            }
        }

        // 3. Centralized Sector Executive Card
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
                                    text = "• ${w.fullName} (${w.roleType}) • GPS ${GeoTrackingUtils.formatCoords(w.lat, w.lng)} [${w.workStatus}]",
                                    fontSize = 11.sp,
                                    color = NexusTextPrimary
                                )
                            }
                        }

                        HorizontalDivider(color = NexusBorder)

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
                        val newLat = (base?.lat ?: selectedMunicipality.lat) + 0.012
                        val newLng = (base?.lng ?: selectedMunicipality.lng) + 0.012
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
            Text(value, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = color)
            Text(label, fontSize = 9.sp, color = NexusTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
