package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.data.local.OperationOrderEntity
import com.example.data.model.BusinessNiche
import com.example.data.model.DeliveryStatus
import com.example.data.model.OperationMode
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NexusBg
import com.example.ui.theme.NexusBorder
import com.example.ui.theme.NexusCard
import com.example.ui.theme.NexusCardElevated
import com.example.ui.theme.NexusTextPrimary
import com.example.ui.theme.NexusTextSecondary
import com.example.ui.theme.StatusSuccess
import com.example.util.Formatters
import com.example.util.GeoTrackingUtils
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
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
import java.util.Locale

@Composable
fun OperationsScreen(
    niche: BusinessNiche,
    operations: List<OperationOrderEntity>,
    operationMode: OperationMode,
    onModeChange: (OperationMode) -> Unit,
    onAdvanceStage: (OperationOrderEntity) -> Unit,
    onAdvanceDelivery: (OperationOrderEntity) -> Unit,
    onUpdateGpsAndDriver: (OperationOrderEntity, String, String, Double, Double) -> Unit,
    onNotify: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var gpsTarget by remember { mutableStateOf<OperationOrderEntity?>(null) }
    var selectedOrderId by remember(operations) {
        mutableStateOf(
            operations.firstOrNull { it.deliveryStatus != DeliveryStatus.ENTREGADO.name }?.id
                ?: operations.firstOrNull()?.id
        )
    }
    var isSimulatingRoute by remember { mutableStateOf(false) }
    var simulatedProgress by remember { mutableFloatStateOf(0.45f) }
    var verifiedDeviceCoords by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var pendingGpsModalApply by remember { mutableStateOf(false) }

    var hasLocationPermission by remember {
        mutableStateOf(hasAnyLocationPermission(context))
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission = granted
        if (granted) {
            fetchDeviceLocation(
                context = context,
                onLocation = { lat, lng, acc ->
                    verifiedDeviceCoords = lat to lng
                    onNotify("GPS verificado: ${GeoTrackingUtils.formatCoords(lat, lng)} (±${acc.toInt()}m)")
                },
                onError = { msg ->
                    pendingGpsModalApply = false
                    onNotify(msg)
                }
            )
        } else {
            pendingGpsModalApply = false
            onNotify("Permiso de ubicación denegado. Puedes ingresar coordenadas manualmente o tocar el mapa.")
        }
    }

    val selectedOrder = operations.firstOrNull { it.id == selectedOrderId } ?: operations.firstOrNull()

    // Live courier movement simulator when enabled
    LaunchedEffect(isSimulatingRoute, selectedOrder?.id) {
        if (isSimulatingRoute && selectedOrder != null) {
            val baseStatus = DeliveryStatus.fromName(selectedOrder.deliveryStatus)
            simulatedProgress = when (baseStatus) {
                DeliveryStatus.EN_LOCAL -> 0.08f
                DeliveryStatus.ASIGNADO -> 0.25f
                DeliveryStatus.EN_RUTA -> 0.45f
                DeliveryStatus.ENTREGADO -> 0.10f
            }
            while (isSimulatingRoute) {
                delay(650L)
                simulatedProgress += 0.04f
                if (simulatedProgress >= 1.0f) {
                    simulatedProgress = 1.0f
                    isSimulatingRoute = false
                    onNotify("${selectedOrder.ticketNumber} llegó al punto destino en simulación")
                }
            }
        }
    }

    val stages = niche.pipelineStages
    val accent = niche.accentColor

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NexusBg)
    ) {
        // Dual Mode Switcher (Pipeline vs Delivery/Ruta)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                OperationMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = mode == operationMode,
                        onClick = { onModeChange(mode) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = OperationMode.entries.size),
                        icon = {
                            Icon(
                                imageVector = if (mode == OperationMode.PIPELINE) Icons.Default.Build else Icons.Default.Route,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = if (mode == OperationMode.PIPELINE) "Pipeline 4 Pasos" else "Delivery / Google Maps",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        modifier = Modifier.testTag("ops_mode_${mode.name}")
                    )
                }
            }
        }

        if (operationMode == OperationMode.PIPELINE) {
            // Stage Counters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                stages.forEachIndexed { idx, stageLabel ->
                    val stageNum = idx + 1
                    val count = operations.count { it.stage == stageNum }
                    Surface(
                        color = NexusCard,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (count > 0) accent.copy(alpha = 0.5f) else NexusBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "$count",
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = if (count > 0) accent else NexusTextSecondary
                            )
                            Text(
                                "$stageNum. $stageLabel",
                                fontSize = 10.sp,
                                color = NexusTextSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            if (operations.isEmpty()) {
                EmptyOpsState("Sin órdenes en Pipeline para ${niche.defaultBusinessName}")
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(operations, key = { it.id }) { op ->
                        val currentIdx = (op.stage - 1).coerceIn(0, 3)
                        val isCompleted = op.stage >= 4
                        Surface(
                            color = NexusCard,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, if (isCompleted) StatusSuccess.copy(alpha = 0.5f) else NexusBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${op.ticketNumber} • ${op.customerName}",
                                        fontWeight = FontWeight.Bold,
                                        color = NexusTextPrimary,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = Formatters.timeOnly(op.updatedAt),
                                        fontFamily = JetBrainsMono,
                                        fontSize = 11.sp,
                                        color = NexusTextSecondary
                                    )
                                }

                                Text(op.summary, fontSize = 12.sp, color = NexusTextSecondary)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    stages.forEachIndexed { idx, label ->
                                        val reached = (idx + 1) <= op.stage
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(3.dp))
                                                    .background(if (reached) accent else NexusBorder)
                                            )
                                            Spacer(Modifier.height(3.dp))
                                            Text(
                                                text = label,
                                                fontSize = 9.sp,
                                                fontWeight = if (idx == currentIdx) FontWeight.Bold else FontWeight.Normal,
                                                color = if (reached) accent else NexusTextSecondary,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    if (!isCompleted) {
                                        Button(
                                            onClick = { onAdvanceStage(op) },
                                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = NexusBg),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.height(40.dp)
                                        ) {
                                            Text("Avanzar a ${stages[(op.stage).coerceAtMost(3)]}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Spacer(Modifier.width(4.dp))
                                            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(15.dp))
                                        }
                                    } else {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.CheckCircle, null, tint = StatusSuccess, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Completado", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = StatusSuccess)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // DELIVERY / GOOGLE MAPS LIVE TRACKING MODE
            val activeOrder = selectedOrder
            val activeStatus = activeOrder?.let { DeliveryStatus.fromName(it.deliveryStatus) } ?: DeliveryStatus.EN_LOCAL
            val progressFraction = if (isSimulatingRoute) {
                simulatedProgress
            } else {
                when (activeStatus) {
                    DeliveryStatus.EN_LOCAL -> 0.08f
                    DeliveryStatus.ASIGNADO -> 0.25f
                    DeliveryStatus.EN_RUTA -> 0.62f
                    DeliveryStatus.ENTREGADO -> 1.0f
                }
            }

            val destLat = activeOrder?.lat ?: 10.4961
            val destLng = activeOrder?.lng ?: -66.8510
            val (courierLat, courierLng) = GeoTrackingUtils.interpolateCoordinate(
                GeoTrackingUtils.STORE_ORIGIN_LAT,
                GeoTrackingUtils.STORE_ORIGIN_LNG,
                destLat,
                destLng,
                progressFraction
            )
            val remainingKm = GeoTrackingUtils.haversineDistanceKm(courierLat, courierLng, destLat, destLng)
            val totalKm = GeoTrackingUtils.haversineDistanceKm(
                GeoTrackingUtils.STORE_ORIGIN_LAT,
                GeoTrackingUtils.STORE_ORIGIN_LNG,
                destLat,
                destLng
            )
            val etaMin = GeoTrackingUtils.estimateEtaMinutes(remainingKm)
            val isMapsConfigured = remember { GeoTrackingUtils.isGoogleMapsKeyConfigured() }

            // Order selector chips + Live Telemetry Toolbar
            if (operations.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(operations, key = { it.id }) { op ->
                        val isSel = op.id == activeOrder?.id
                        FilterChip(
                            selected = isSel,
                            onClick = {
                                selectedOrderId = op.id
                                isSimulatingRoute = false
                            },
                            label = {
                                Text(
                                    "${op.ticketNumber} • ${op.customerName.substringBefore(" ")}",
                                    fontSize = 11.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent.copy(alpha = 0.22f),
                                selectedLabelColor = accent,
                                containerColor = NexusCard,
                                labelColor = NexusTextSecondary
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Map Viewport Card (Real GoogleMap SDK when MAPS_API_KEY active, Tactical Interactive Radar fallback otherwise)
            Surface(
                color = NexusCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (isMapsConfigured) accent.copy(alpha = 0.55f) else NexusBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .height(240.dp)
                    .testTag("delivery_map_container")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (isMapsConfigured) {
                        RealGoogleDeliveryMap(
                            selectedOrder = activeOrder,
                            courierLat = courierLat,
                            courierLng = courierLng,
                            hasLocationPermission = hasLocationPermission,
                            onTapUpdateDestination = { latLng ->
                                activeOrder?.let { ord ->
                                    onUpdateGpsAndDriver(
                                        ord,
                                        ord.driverName,
                                        ord.addressLabel,
                                        latLng.latitude,
                                        latLng.longitude
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        TacticalDeliveryMapCanvas(
                            orders = operations,
                            selectedOrderId = activeOrder?.id,
                            liveProgress = progressFraction,
                            accentColor = accent,
                            onTapRelativeCoord = { normX, normY ->
                                activeOrder?.let { ord ->
                                    val mappedLat = GeoTrackingUtils.STORE_ORIGIN_LAT + (0.5f - normY) * 0.045
                                    val mappedLng = GeoTrackingUtils.STORE_ORIGIN_LNG + (normX - 0.25f) * 0.065
                                    onUpdateGpsAndDriver(
                                        ord,
                                        ord.driverName,
                                        ord.addressLabel,
                                        mappedLat,
                                        mappedLng
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Top Left Legend & API Status Pill
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            color = NexusBg.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, NexusBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LegendDot(accent, "Local")
                                LegendDot(AccentAmber, "Motorizado")
                                LegendDot(AccentCyan, "Destino")
                            }
                        }
                        Surface(
                            color = if (isMapsConfigured) StatusSuccess.copy(alpha = 0.90f) else NexusBg.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, if (isMapsConfigured) StatusSuccess else AccentAmber.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = if (isMapsConfigured) "GOOGLE MAPS SDK ACTIVO • TOCA PARA FIJAR PIN" else "RADAR GPS LOCAL • TOCA PARA MOVER PIN",
                                fontFamily = JetBrainsMono,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isMapsConfigured) NexusBg else AccentAmber,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }

                    // Bottom Right Live Telemetry Quick Controls
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            onClick = { isSimulatingRoute = !isSimulatingRoute },
                            color = if (isSimulatingRoute) AccentAmber else NexusBg.copy(alpha = 0.90f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, AccentAmber),
                            modifier = Modifier.testTag("toggle_route_simulation_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSimulatingRoute) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Simular movimiento en ruta",
                                    tint = if (isSimulatingRoute) NexusBg else AccentAmber,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isSimulatingRoute) "Pausar" else "Simular Ruta",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSimulatingRoute) NexusBg else AccentAmber
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                if (hasLocationPermission) {
                                    fetchDeviceLocation(
                                        context = context,
                                        onLocation = { lat, lng, acc ->
                                            verifiedDeviceCoords = lat to lng
                                            onNotify("GPS dispositivo: ${GeoTrackingUtils.formatCoords(lat, lng)} (±${acc.toInt()}m)")
                                        },
                                        onError = { msg -> onNotify(msg) }
                                    )
                                } else {
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            },
                            color = NexusBg.copy(alpha = 0.90f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, AccentCyan),
                            modifier = Modifier.testTag("verify_device_gps_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MyLocation,
                                    contentDescription = "Verificar GPS del dispositivo",
                                    tint = AccentCyan,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Mi GPS",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentCyan
                                )
                            }
                        }
                    }
                }
            }

            // Live Telemetry HUD Card
            if (activeOrder != null) {
                Surface(
                    color = NexusCardElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NexusBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "En vivo: ${activeOrder.ticketNumber} • ${activeOrder.driverName}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NexusTextPrimary
                                )
                                Text(
                                    text = "Unidad: ${GeoTrackingUtils.formatCoords(courierLat, courierLng)} | Restan ${String.format(Locale.US, "%.2f", remainingKm)} / ${String.format(Locale.US, "%.2f", totalKm)} km • ETA $etaMin min",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 10.sp,
                                    color = AccentCyan
                                )
                                verifiedDeviceCoords?.let { (vLat, vLng) ->
                                    Text(
                                        text = "GPS Operador verificado: ${GeoTrackingUtils.formatCoords(vLat, vLng)}",
                                        fontFamily = JetBrainsMono,
                                        fontSize = 9.sp,
                                        color = StatusSuccess
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    val launched = GeoTrackingUtils.launchExternalGoogleMaps(
                                        context = context,
                                        destLat = destLat,
                                        destLng = destLng,
                                        label = "${activeOrder.ticketNumber} ${activeOrder.addressLabel}"
                                    )
                                    if (!launched) {
                                        onNotify("No se encontró aplicación Google Maps o navegador")
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .height(34.dp)
                                    .testTag("open_external_google_maps_button")
                            ) {
                                Icon(Icons.Default.Map, null, modifier = Modifier.size(14.dp), tint = accent)
                                Spacer(Modifier.width(4.dp))
                                Text("Google Maps", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = accent)
                            }
                        }
                        LinearProgressIndicator(
                            progress = { progressFraction },
                            color = if (progressFraction >= 0.99f) StatusSuccess else AccentAmber,
                            trackColor = NexusBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }
                }
            }

            if (operations.isEmpty()) {
                EmptyOpsState("No hay pedidos en ruta activos")
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(operations, key = { it.id }) { op ->
                        val dStatus = DeliveryStatus.fromName(op.deliveryStatus)
                        val distKm = GeoTrackingUtils.haversineDistanceKm(
                            GeoTrackingUtils.STORE_ORIGIN_LAT,
                            GeoTrackingUtils.STORE_ORIGIN_LNG,
                            op.lat,
                            op.lng
                        )
                        Surface(
                            color = NexusCard,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (op.id == activeOrder?.id) accent.copy(alpha = 0.7f) else NexusBorder
                            ),
                            onClick = { selectedOrderId = op.id }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${op.ticketNumber} • ${op.customerName}", fontWeight = FontWeight.Bold, color = NexusTextPrimary, fontSize = 14.sp)
                                    Surface(
                                        color = AccentAmber.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            dStatus.label,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (dStatus == DeliveryStatus.ENTREGADO) StatusSuccess else AccentAmber,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Text("Destino: ${op.addressLabel}", fontSize = 12.sp, color = NexusTextPrimary)
                                Text(
                                    "Unidad: ${op.driverName} • GPS: ${GeoTrackingUtils.formatCoords(op.lat, op.lng)} (${String.format(Locale.US, "%.2f", distKm)} km)",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 11.sp,
                                    color = NexusTextSecondary
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { gpsTarget = op },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.GpsFixed, null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Asignar GPS", fontSize = 12.sp)
                                    }
                                    if (dStatus != DeliveryStatus.ENTREGADO) {
                                        Button(
                                            onClick = { onAdvanceDelivery(op) },
                                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = NexusBg),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.LocalShipping, null, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("-> ${dStatus.next().label}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // GPS Coordinate Assignment Modal with Real Device GPS Capture
    gpsTarget?.let { target ->
        var driver by remember(target.id) { mutableStateOf(target.driverName) }
        var address by remember(target.id) { mutableStateOf(target.addressLabel) }
        var latText by remember(target.id) { mutableStateOf(String.format(Locale.US, "%.5f", target.lat)) }
        var lngText by remember(target.id) { mutableStateOf(String.format(Locale.US, "%.5f", target.lng)) }

        LaunchedEffect(verifiedDeviceCoords, pendingGpsModalApply) {
            if (pendingGpsModalApply) {
                verifiedDeviceCoords?.let { (vLat, vLng) ->
                    latText = String.format(Locale.US, "%.5f", vLat)
                    lngText = String.format(Locale.US, "%.5f", vLng)
                    pendingGpsModalApply = false
                }
            }
        }

        AlertDialog(
            onDismissRequest = { gpsTarget = null },
            containerColor = NexusCard,
            title = { Text("Coordenadas GPS & Motorizado", color = NexusTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = driver, onValueChange = { driver = it }, label = { Text("Motorizado / Unidad") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Dirección Destino") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = latText, onValueChange = { latText = it }, label = { Text("Latitud") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = lngText, onValueChange = { lngText = it }, label = { Text("Longitud") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedButton(
                        onClick = {
                            if (hasAnyLocationPermission(context)) {
                                fetchDeviceLocation(
                                    context = context,
                                    onLocation = { lat, lng, acc ->
                                        latText = String.format(Locale.US, "%.5f", lat)
                                        lngText = String.format(Locale.US, "%.5f", lng)
                                        verifiedDeviceCoords = lat to lng
                                        onNotify("Coordenadas capturadas (±${acc.toInt()}m)")
                                    },
                                    onError = { msg -> onNotify(msg) }
                                )
                            } else {
                                pendingGpsModalApply = true
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.MyLocation, null, modifier = Modifier.size(16.dp), tint = AccentCyan)
                        Spacer(Modifier.width(6.dp))
                        Text("Capturar GPS Real del Dispositivo", fontSize = 12.sp, color = AccentCyan)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val lat = latText.replace(",", ".").toDoubleOrNull() ?: target.lat
                        val lng = lngText.replace(",", ".").toDoubleOrNull() ?: target.lng
                        onUpdateGpsAndDriver(target, driver, address, lat, lng)
                        gpsTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = NexusBg)
                ) {
                    Text("Guardar Ruta", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { gpsTarget = null }) {
                    Text("Cancelar", color = NexusTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun RealGoogleDeliveryMap(
    selectedOrder: OperationOrderEntity?,
    courierLat: Double,
    courierLng: Double,
    hasLocationPermission: Boolean,
    onTapUpdateDestination: (LatLng) -> Unit,
    modifier: Modifier = Modifier
) {
    val originLatLng = remember {
        LatLng(GeoTrackingUtils.STORE_ORIGIN_LAT, GeoTrackingUtils.STORE_ORIGIN_LNG)
    }
    val destLatLng = remember(selectedOrder?.lat, selectedOrder?.lng) {
        LatLng(selectedOrder?.lat ?: 10.4961, selectedOrder?.lng ?: -66.8510)
    }
    val courierLatLng = LatLng(courierLat, courierLng)

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(courierLatLng, 13.4f)
    }
    val originMarkerState = remember { MarkerState(position = originLatLng) }
    val courierMarkerState = remember { MarkerState(position = courierLatLng) }
    val destMarkerState = remember { MarkerState(position = destLatLng) }

    LaunchedEffect(courierLatLng) {
        courierMarkerState.position = courierLatLng
    }
    LaunchedEffect(destLatLng) {
        destMarkerState.position = destLatLng
    }
    LaunchedEffect(selectedOrder?.id, destLatLng) {
        val midLat = (originLatLng.latitude + destLatLng.latitude) / 2.0
        val midLng = (originLatLng.longitude + destLatLng.longitude) / 2.0
        cameraPositionState.animate(
            CameraUpdateFactory.newLatLngZoom(LatLng(midLat, midLng), 13.2f),
            durationMs = 550
        )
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
            mapToolbarEnabled = true,
            compassEnabled = true
        )
    }

    GoogleMap(
        modifier = modifier,
        cameraPositionState = cameraPositionState,
        properties = mapProperties,
        uiSettings = mapUiSettings,
        onMapClick = onTapUpdateDestination
    ) {
        Marker(
            state = originMarkerState,
            title = GeoTrackingUtils.STORE_ORIGIN_LABEL,
            snippet = "Punto de despacho",
            icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
        )
        Marker(
            state = courierMarkerState,
            title = selectedOrder?.driverName ?: "Motorizado en Ruta",
            snippet = "GPS: ${GeoTrackingUtils.formatCoords(courierLat, courierLng)}",
            icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE)
        )
        Marker(
            state = destMarkerState,
            title = selectedOrder?.ticketNumber ?: "Destino",
            snippet = selectedOrder?.addressLabel ?: "Cliente Destino",
            icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_CYAN)
        )
        // Completed route leg
        Polyline(
            points = listOf(originLatLng, courierLatLng),
            color = StatusSuccess,
            width = 10f
        )
        // Remaining route leg
        Polyline(
            points = listOf(courierLatLng, destLatLng),
            color = AccentCyan,
            width = 8f
        )
    }
}

@Composable
private fun TacticalDeliveryMapCanvas(
    orders: List<OperationOrderEntity>,
    selectedOrderId: String?,
    liveProgress: Float,
    accentColor: Color,
    onTapRelativeCoord: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .background(Color(0xFF0E1525))
            .pointerInput(selectedOrderId) {
                detectTapGestures { offset ->
                    val normX = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0.05f, 0.95f)
                    val normY = (offset.y / size.height.coerceAtLeast(1)).coerceIn(0.05f, 0.95f)
                    onTapRelativeCoord(normX, normY)
                }
            }
    ) {
        val w = size.width
        val h = size.height
        val gridColor = Color(0xFF1E293B)

        val cols = 8
        val rows = 5
        for (c in 1 until cols) {
            val x = w * c / cols
            drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1.5f)
        }
        for (r in 1 until rows) {
            val y = h * r / rows
            drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.5f)
        }

        val storePos = Offset(w * 0.22f, h * 0.55f)

        orders.take(4).forEachIndexed { idx, op ->
            val isSelected = op.id == selectedOrderId || (selectedOrderId == null && idx == 0)
            val dLat = (op.lat - GeoTrackingUtils.STORE_ORIGIN_LAT).toFloat()
            val dLng = (op.lng - GeoTrackingUtils.STORE_ORIGIN_LNG).toFloat()
            val mappedX = (w * (0.25f + (dLng / 0.065f))).coerceIn(w * 0.35f, w * 0.92f)
            val mappedY = (h * (0.50f - (dLat / 0.045f))).coerceIn(h * 0.16f, h * 0.86f)
            val destPos = Offset(mappedX, mappedY)

            val t = if (isSelected) {
                liveProgress
            } else {
                when (DeliveryStatus.fromName(op.deliveryStatus)) {
                    DeliveryStatus.EN_LOCAL -> 0.10f
                    DeliveryStatus.ASIGNADO -> 0.30f
                    DeliveryStatus.EN_RUTA -> 0.65f
                    DeliveryStatus.ENTREGADO -> 0.96f
                }
            }
            val bikePos = Offset(
                storePos.x + (destPos.x - storePos.x) * t,
                storePos.y + (destPos.y - storePos.y) * t
            )

            // Remaining dashed leg
            drawLine(
                color = AccentCyan.copy(alpha = if (isSelected) 0.85f else 0.35f),
                start = bikePos,
                end = destPos,
                strokeWidth = if (isSelected) 4f else 2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
            )
            // Completed solid emerald leg
            drawLine(
                color = StatusSuccess.copy(alpha = if (isSelected) 0.9f else 0.4f),
                start = storePos,
                end = bikePos,
                strokeWidth = if (isSelected) 5f else 2.5f
            )

            // Destination Pin
            drawCircle(color = AccentCyan, radius = if (isSelected) 13f else 9f, center = destPos)
            drawCircle(color = NexusBg, radius = 5f, center = destPos)

            // Moving Motorizado Pin
            if (isSelected) {
                drawCircle(color = AccentAmber.copy(alpha = 0.25f), radius = 22f, center = bikePos)
            }
            drawCircle(color = AccentAmber, radius = if (isSelected) 11f else 8f, center = bikePos)
        }

        // Local Comercial Pin
        drawCircle(color = accentColor.copy(alpha = 0.25f), radius = 26f, center = storePos)
        drawCircle(color = accentColor, radius = 14f, center = storePos)
    }
}

private fun hasAnyLocationPermission(context: Context): Boolean {
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    return fine || coarse
}

@SuppressLint("MissingPermission")
private fun fetchDeviceLocation(
    context: Context,
    onLocation: (lat: Double, lng: Double, accuracyMeters: Float) -> Unit,
    onError: (String) -> Unit
) {
    if (!hasAnyLocationPermission(context)) {
        onError("Permiso de ubicación requerido")
        return
    }
    val client = LocationServices.getFusedLocationProviderClient(context)
    client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
        .addOnSuccessListener { location ->
            if (location != null) {
                onLocation(location.latitude, location.longitude, location.accuracy)
            } else {
                client.lastLocation
                    .addOnSuccessListener { last ->
                        if (last != null) {
                            onLocation(last.latitude, last.longitude, last.accuracy)
                        } else {
                            onError("GPS sin señal aún. Activa ubicación en el emulador o dispositivo.")
                        }
                    }
                    .addOnFailureListener {
                        onError("No se pudo obtener ubicación GPS")
                    }
            }
        }
        .addOnFailureListener {
            onError("Error consultando GPS: ${it.localizedMessage ?: "desconocido"}")
        }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color)
        )
        Text(label, fontSize = 10.sp, color = NexusTextPrimary, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun EmptyOpsState(message: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.Route, null, tint = NexusTextSecondary, modifier = Modifier.size(40.dp))
        Spacer(Modifier.height(8.dp))
        Text(message, color = NexusTextSecondary)
    }
}
