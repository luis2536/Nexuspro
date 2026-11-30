package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.local.MunicipalSectorEntity
import com.example.data.local.MunicipalTaskEntity
import com.example.data.local.MunicipalWorkerEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.VenezuelaMunicipality
import com.example.data.model.VenezuelaState
import com.example.data.model.VenezuelaTerritoryData
import com.example.ui.components.SyntropyLabsSignatureFooter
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
import com.example.util.CalendarAndSocialApis
import com.example.util.GeoTrackingUtils
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerFieldScreen(
    activeUser: UserAccountEntity,
    liveClockText: String,
    sectors: List<MunicipalSectorEntity>,
    workers: List<MunicipalWorkerEntity>,
    tasks: List<MunicipalTaskEntity>,
    snackbarHostState: SnackbarHostState,
    onLogout: () -> Unit,
    onWorkerCheckIn: (worker: MunicipalWorkerEntity, status: String, addHours: Double, lat: Double, lng: Double, note: String) -> Unit,
    onUpdateTaskProgress: (task: MunicipalTaskEntity, status: String, progressPct: Int, addHours: Double, photoUri: String) -> Unit,
    onSubmitFaultReport: (category: String, sector: MunicipalSectorEntity, title: String, desc: String, photoUri: String) -> Unit,
    activeStateId: String = "miranda",
    activeMunicipalityId: String = "chacao",
    centralSyncStatus: String = "Listo • Room Local + Servidor Central",
    isSyncingCentral: Boolean = false,
    onSyncTerritory: (VenezuelaState, VenezuelaMunicipality) -> Unit = { _, _ -> },
    onSyncCentralServer: () -> Unit = {},
    onNotify: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val myWorker = remember(workers, activeUser) {
        workers.firstOrNull { it.fullName.equals(activeUser.fullName, ignoreCase = true) }
            ?: workers.firstOrNull()
    }

    var selectedState by remember(activeStateId) {
        mutableStateOf(VenezuelaTerritoryData.findState(activeStateId))
    }
    var selectedMun by remember(activeStateId, activeMunicipalityId) {
        mutableStateOf(VenezuelaTerritoryData.findMunicipality(selectedState.id, activeMunicipalityId))
    }
    var stateDropdownExpanded by remember { mutableStateOf(false) }
    var munDropdownExpanded by remember { mutableStateOf(false) }

    var showCheckInDialog by remember { mutableStateOf(false) }
    var showFaultDialog by remember { mutableStateOf(false) }
    var taskToUpdate by remember { mutableStateOf<MunicipalTaskEntity?>(null) }

    @SuppressLint("MissingPermission")
    fun captureDeviceGpsForWorker(worker: MunicipalWorkerEntity) {
        val fused = LocationServices.getFusedLocationProviderClient(context)
        fused.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                onWorkerCheckIn(
                    worker,
                    "EN_CAMPO",
                    0.0,
                    loc.latitude,
                    loc.longitude,
                    "GPS real capturado (${selectedMun.name})"
                )
            } else {
                fused.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .addOnSuccessListener { fresh ->
                        if (fresh != null) {
                            onWorkerCheckIn(
                                worker,
                                "EN_CAMPO",
                                0.0,
                                fresh.latitude,
                                fresh.longitude,
                                "GPS alta precisión (${selectedMun.name})"
                            )
                        } else {
                            val sec = sectors.firstOrNull { it.id == worker.sectorId } ?: sectors.firstOrNull()
                            val lat = sec?.lat ?: selectedMun.lat
                            val lng = sec?.lng ?: selectedMun.lng
                            onWorkerCheckIn(
                                worker,
                                "EN_CAMPO",
                                0.0,
                                lat,
                                lng,
                                "Check-in geocodificado en ${selectedMun.name}"
                            )
                        }
                    }
                    .addOnFailureListener {
                        onNotify("No se pudo obtener señal GPS del dispositivo")
                    }
            }
        }.addOnFailureListener {
            onNotify("Activa el GPS del equipo para capturar coordenadas exactas")
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted && myWorker != null) {
            captureDeviceGpsForWorker(myWorker)
        } else {
            onNotify("Permiso de ubicación requerido para telemetría GPS real")
        }
    }

    Scaffold(
        containerColor = NexusBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(
                color = NexusCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "OPERACIONES EN CAMPO • TRABAJADOR",
                                fontFamily = JetBrainsMono,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentAmber
                            )
                            Text(
                                text = activeUser.fullName,
                                style = MaterialTheme.typography.titleSmall,
                                color = NexusTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$liveClockText • ${selectedMun.name}, ${selectedState.name} (Solo Campo)",
                                fontFamily = JetBrainsMono,
                                fontSize = 10.sp,
                                color = NexusTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = onLogout, modifier = Modifier.testTag("worker_logout_button")) {
                            Icon(Icons.AutoMirrored.Filled.Logout, "Salir", tint = StatusDanger)
                        }
                    }
                    HorizontalDivider(color = NexusBorder)
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .background(NexusBg)
        ) {
            // 0. Validated State -> Municipality Territory Sync Card
            item {
                Surface(
                    color = NexusCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Public, null, tint = AccentCyan, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "UBICACIÓN DE TRABAJO • SERVIDOR CENTRAL",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentCyan
                                )
                            }
                            if (isSyncingCentral) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = AccentEmerald)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ExposedDropdownMenuBox(
                                expanded = stateDropdownExpanded,
                                onExpandedChange = { stateDropdownExpanded = !stateDropdownExpanded },
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedTextField(
                                    value = selectedState.name,
                                    onValueChange = {},
                                    readOnly = true,
                                    singleLine = true,
                                    label = { Text("1. Estado", fontSize = 11.sp) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateDropdownExpanded) },
                                    modifier = Modifier
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                                        .fillMaxWidth()
                                        .testTag("worker_state_dropdown")
                                )
                                ExposedDropdownMenu(
                                    expanded = stateDropdownExpanded,
                                    onDismissRequest = { stateDropdownExpanded = false }
                                ) {
                                    VenezuelaTerritoryData.STATES.forEach { st ->
                                        DropdownMenuItem(
                                            text = { Text(st.name, fontSize = 13.sp) },
                                            onClick = {
                                                selectedState = st
                                                selectedMun = st.municipalities.first()
                                                stateDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            ExposedDropdownMenuBox(
                                expanded = munDropdownExpanded,
                                onExpandedChange = { munDropdownExpanded = !munDropdownExpanded },
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedTextField(
                                    value = selectedMun.name,
                                    onValueChange = {},
                                    readOnly = true,
                                    singleLine = true,
                                    label = { Text("2. Municipio", fontSize = 11.sp) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = munDropdownExpanded) },
                                    modifier = Modifier
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                                        .fillMaxWidth()
                                        .testTag("worker_municipality_dropdown")
                                )
                                ExposedDropdownMenu(
                                    expanded = munDropdownExpanded,
                                    onDismissRequest = { munDropdownExpanded = false }
                                ) {
                                    selectedState.municipalities.forEach { mun ->
                                        DropdownMenuItem(
                                            text = { Text(mun.name, fontSize = 13.sp) },
                                            onClick = {
                                                selectedMun = mun
                                                munDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onSyncTerritory(selectedState, selectedMun) },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = NexusBg),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .testTag("worker_sync_territory_button")
                            ) {
                                Icon(Icons.Default.CloudSync, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Validar Municipio", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onSyncCentralServer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Push Central", fontSize = 11.sp, color = AccentEmerald, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }

                        Text(
                            text = centralSyncStatus,
                            fontFamily = JetBrainsMono,
                            fontSize = 10.sp,
                            color = NexusTextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 1. My Field Status & Check-in Card
            if (myWorker != null) {
                item {
                    Surface(
                        color = NexusCardElevated,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.55f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("MI FICHA DE CAMPO", fontFamily = JetBrainsMono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AccentCyan)
                                    Text("${myWorker.roleType} • ${myWorker.sectorName}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = NexusTextPrimary)
                                }
                                Surface(
                                    color = StatusSuccess.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        myWorker.workStatus,
                                        fontFamily = JetBrainsMono,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = StatusSuccess,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.LocationOn, null, tint = AccentAmber, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "GPS: ${GeoTrackingUtils.formatCoords(myWorker.lat, myWorker.lng)} • ${String.format(Locale.US, "%.1f", myWorker.hoursWorkedPeriod)}h",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 11.sp,
                                    color = NexusTextSecondary
                                )
                            }
                            Text("Bitácora: ${myWorker.lastNote}", fontSize = 12.sp, color = NexusTextPrimary)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Button(
                                    onClick = { showCheckInDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = NexusBg),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f).testTag("worker_self_checkin_button")
                                ) {
                                    Icon(Icons.Default.Schedule, null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Check-In", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = {
                                        val fineOk = ContextCompat.checkSelfPermission(
                                            context, Manifest.permission.ACCESS_FINE_LOCATION
                                        ) == PackageManager.PERMISSION_GRANTED
                                        val coarseOk = ContextCompat.checkSelfPermission(
                                            context, Manifest.permission.ACCESS_COARSE_LOCATION
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (fineOk || coarseOk) {
                                            captureDeviceGpsForWorker(myWorker)
                                        } else {
                                            locationPermissionLauncher.launch(
                                                arrayOf(
                                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                                )
                                            )
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f).testTag("worker_capture_gps_button")
                                ) {
                                    Icon(Icons.Default.MyLocation, null, tint = AccentAmber, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("GPS Real", fontSize = 11.sp, color = AccentAmber, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = {
                                        GeoTrackingUtils.launchExternalGoogleMaps(context, myWorker.lat, myWorker.lng, myWorker.sectorName)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Map, null, tint = AccentEmerald, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Maps", fontSize = 11.sp, color = AccentEmerald, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            // 2. Quick Fault Report Action
            item {
                Button(
                    onClick = { showFaultDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentAmber, contentColor = NexusBg),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("worker_report_fault_button")
                ) {
                    Icon(Icons.Default.ReportProblem, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("REPORTAR FALLA O NOVEDAD EN SECTOR", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            // 3. Field Tasks & Works Assigned
            item {
                Text(
                    text = "Órdenes de Trabajo & Fallas en Sectores (${tasks.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = NexusTextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            items(tasks, key = { it.id }) { task ->
                Surface(
                    color = NexusCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, NexusBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${task.category} • ${task.sectorName}", fontFamily = JetBrainsMono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AccentCyan, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.width(6.dp))
                            Text("${task.progressPct}% • ${task.status}", fontFamily = JetBrainsMono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StatusSuccess)
                        }
                        Text(task.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = NexusTextPrimary)
                        if (task.description.isNotBlank()) {
                            Text(task.description, fontSize = 11.sp, color = NexusTextSecondary)
                        }
                        LinearProgressIndicator(
                            progress = { task.progressPct / 100f },
                            color = if (task.progressPct >= 90) StatusSuccess else AccentCyan,
                            trackColor = NexusBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { taskToUpdate = task },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Engineering, null, tint = AccentCyan, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Avance", fontSize = 11.sp, color = AccentCyan, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    CalendarAndSocialApis.scheduleCalendarEvent(
                                        context = context,
                                        title = "[${task.category}] ${task.title}",
                                        description = "${task.description}\nCuadrilla: ${task.assignedCrew}\nSector: ${task.sectorName}",
                                        location = "${task.sectorName}, ${selectedMun.name}"
                                    )
                                },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Event, null, tint = AccentAmber, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Agendar", fontSize = 11.sp, color = AccentAmber, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    GeoTrackingUtils.launchExternalGoogleMapsDirections(context, task.lat, task.lng)
                                },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Map, null, tint = AccentEmerald, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Ruta", fontSize = 11.sp, color = AccentEmerald, maxLines = 1)
                            }
                        }
                    }
                }
            }

            item {
                SyntropyLabsSignatureFooter(accentColor = AccentAmber)
            }
        }
    }

    // Worker Self Check-In Dialog
    if (showCheckInDialog && myWorker != null) {
        var status by remember { mutableStateOf(myWorker.workStatus) }
        var hoursText by remember { mutableStateOf("2.0") }
        var note by remember { mutableStateOf(myWorker.lastNote) }

        AlertDialog(
            onDismissRequest = { showCheckInDialog = false },
            containerColor = NexusCard,
            title = { Text("Actualizar Estado en Campo", color = NexusTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("EN_CAMPO", "EN_RUTA", "EN_BASE", "DESCANSO")) { st ->
                            FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st, fontSize = 10.sp) })
                        }
                    }
                    OutlinedTextField(
                        value = hoursText,
                        onValueChange = { hoursText = it },
                        label = { Text("Horas Trabajadas a Sumar") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Bitácora de campo") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val h = hoursText.replace(",", ".").toDoubleOrNull() ?: 0.0
                        onWorkerCheckIn(myWorker, status, h, myWorker.lat, myWorker.lng, note)
                        showCheckInDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = NexusBg)
                ) {
                    Text("Guardar Check-In", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCheckInDialog = false }) {
                    Text("Cancelar", color = NexusTextSecondary)
                }
            }
        )
    }

    // Update Task Progress + Evidence Photo Dialog
    taskToUpdate?.let { task ->
        var status by remember(task.id) { mutableStateOf(task.status) }
        var pct by remember(task.id) { mutableIntStateOf(task.progressPct) }
        var addHoursText by remember { mutableStateOf("2.0") }
        var photoUri by remember(task.id) { mutableStateOf(task.photoUri) }

        val photoLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) photoUri = uri.toString()
        }

        AlertDialog(
            onDismissRequest = { taskToUpdate = null },
            containerColor = NexusCard,
            title = { Text("Avance: ${task.title}", color = NexusTextPrimary, fontSize = 15.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("REPORTADO", "EN_EJECUCION", "COMPLETADO")) { st ->
                            FilterChip(
                                selected = status == st,
                                onClick = {
                                    status = st
                                    if (st == "COMPLETADO") pct = 100
                                },
                                label = { Text(st, fontSize = 10.sp) }
                            )
                        }
                    }
                    Text("Avance: $pct%", fontFamily = JetBrainsMono, fontSize = 12.sp, color = AccentCyan)
                    Slider(value = pct.toFloat(), onValueChange = { pct = it.toInt() }, valueRange = 0f..100f)
                    OutlinedTextField(
                        value = addHoursText,
                        onValueChange = { addHoursText = it },
                        label = { Text("Horas invertidas") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = {
                            photoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PhotoCamera, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (photoUri.isBlank()) "Adjuntar Foto de Evidencia" else "Foto Adjuntada OK", fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val h = addHoursText.replace(",", ".").toDoubleOrNull() ?: 0.0
                        onUpdateTaskProgress(task, status, pct, h, photoUri)
                        taskToUpdate = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald, contentColor = NexusBg)
                ) {
                    Text("Guardar Avance", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { taskToUpdate = null }) {
                    Text("Cancelar", color = NexusTextSecondary)
                }
            }
        )
    }

    // Worker Fault Report Dialog
    if (showFaultDialog && sectors.isNotEmpty()) {
        var selectedSector by remember(sectors) { mutableStateOf(sectors.first()) }
        var category by remember { mutableStateOf("FALLA") }
        var title by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var photoUri by remember { mutableStateOf("") }

        val photoLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) photoUri = uri.toString()
        }

        AlertDialog(
            onDismissRequest = { showFaultDialog = false },
            containerColor = NexusCard,
            title = { Text("Reportar Falla / Novedad", color = NexusTextPrimary) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(sectors, key = { it.id }) { sec ->
                            FilterChip(
                                selected = selectedSector.id == sec.id,
                                onClick = { selectedSector = sec },
                                label = { Text(sec.zoneCode, fontSize = 10.sp) }
                            )
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("FALLA", "BASURA", "OBRA")) { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat, fontSize = 10.sp) })
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Detalle técnico en campo") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { photoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PhotoCamera, null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (photoUri.isBlank()) "Foto" else "Foto OK", fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = { GeoTrackingUtils.launchExternalGoogleMaps(context, selectedSector.lat, selectedSector.lng, selectedSector.name) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Map, null, tint = AccentCyan, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Google Maps", fontSize = 11.sp, color = AccentCyan)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank(),
                    onClick = {
                        onSubmitFaultReport(category, selectedSector, title, description, photoUri)
                        showFaultDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentAmber, contentColor = NexusBg)
                ) {
                    Text("Enviar Reporte", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFaultDialog = false }) {
                    Text("Cancelar", color = NexusTextSecondary)
                }
            }
        )
    }
}
