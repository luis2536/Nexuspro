package com.example.ui.components

import android.annotation.SuppressLint
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.local.MunicipalSectorEntity
import com.example.data.local.MunicipalWorkerEntity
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
import org.json.JSONArray
import org.json.JSONObject

enum class GeoMapDisplayMode {
    LIVE_MAP,
    TACTICAL_RADAR,
    DIGITAL_TWIN_3D
}

private class OsmMapJsBridge(
    private val onSelectSector: (String) -> Unit
) {
    @JavascriptInterface
    fun selectSector(sectorId: String) {
        onSelectSector(sectorId)
    }
}

@Composable
fun LiveInteractiveGeoMap(
    mode: GeoMapDisplayMode,
    sectors: List<MunicipalSectorEntity>,
    workers: List<MunicipalWorkerEntity>,
    selectedSector: MunicipalSectorEntity?,
    centerLat: Double,
    centerLng: Double,
    truckPhase: Float,
    hasLocationPermission: Boolean,
    onSelectSector: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isGoogleMapsKeyValid = remember { GeoTrackingUtils.isGoogleMapsKeyConfigured() }

    when {
        mode == GeoMapDisplayMode.DIGITAL_TWIN_3D -> {
            CitySmart3DWebView(
                sectors = sectors,
                workers = workers,
                selectedSector = selectedSector,
                truckPhase = truckPhase,
                onSelectSector = onSelectSector,
                modifier = modifier
            )
        }
        mode == GeoMapDisplayMode.TACTICAL_RADAR -> {
            MunicipalTacticalRadarCanvas(
                sectors = sectors,
                workers = workers,
                selectedSectorId = selectedSector?.id,
                truckPhase = truckPhase,
                onSelectSector = onSelectSector,
                modifier = modifier
            )
        }
        isGoogleMapsKeyValid -> {
            NativeGoogleMunicipalMap(
                sectors = sectors,
                workers = workers,
                selectedSector = selectedSector,
                centerLat = centerLat,
                centerLng = centerLng,
                truckPhase = truckPhase,
                hasLocationPermission = hasLocationPermission,
                onSelectSector = onSelectSector,
                modifier = modifier
            )
        }
        else -> {
            InteractiveOsmStreetWebViewMap(
                sectors = sectors,
                workers = workers,
                selectedSector = selectedSector,
                centerLat = centerLat,
                centerLng = centerLng,
                truckPhase = truckPhase,
                onSelectSector = onSelectSector,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun NativeGoogleMunicipalMap(
    sectors: List<MunicipalSectorEntity>,
    workers: List<MunicipalWorkerEntity>,
    selectedSector: MunicipalSectorEntity?,
    centerLat: Double,
    centerLng: Double,
    truckPhase: Float,
    hasLocationPermission: Boolean,
    onSelectSector: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val initialLatLng = selectedSector?.let { LatLng(it.lat, it.lng) } ?: LatLng(centerLat, centerLng)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(initialLatLng, 12.6f)
    }

    LaunchedEffect(selectedSector?.id, centerLat, centerLng) {
        val target = selectedSector?.let { LatLng(it.lat, it.lng) } ?: LatLng(centerLat, centerLng)
        cameraPositionState.animate(
            CameraUpdateFactory.newLatLngZoom(target, 13.0f),
            durationMs = 500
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

        workers.forEach { w ->
            val offsetLat = if (w.workStatus == "EN_RUTA") (truckPhase - 0.5f) * 0.0035 else 0.0
            val offsetLng = if (w.workStatus == "EN_RUTA") (0.5f - truckPhase) * 0.0035 else 0.0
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

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun InteractiveOsmStreetWebViewMap(
    sectors: List<MunicipalSectorEntity>,
    workers: List<MunicipalWorkerEntity>,
    selectedSector: MunicipalSectorEntity?,
    centerLat: Double,
    centerLng: Double,
    truckPhase: Float,
    onSelectSector: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var pageLoaded by remember { mutableStateOf(false) }

    val focusLat = selectedSector?.lat ?: centerLat
    val focusLng = selectedSector?.lng ?: centerLng

    val payloadJson = remember(sectors, workers, selectedSector?.id, focusLat, focusLng, truckPhase) {
        val secArr = JSONArray().apply {
            sectors.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("zoneCode", s.zoneCode)
                    put("name", s.name)
                    put("lat", s.lat)
                    put("lng", s.lng)
                    put("selected", s.id == selectedSector?.id)
                    put("critical", s.openFaultsCount >= 3)
                    put("wastePct", s.wasteProgressPct)
                    put("workers", "${s.activeWorkersNow}/${s.totalWorkers}")
                })
            }
        }
        val wrkArr = JSONArray().apply {
            workers.forEach { w ->
                val dLat = if (w.workStatus == "EN_RUTA") (truckPhase - 0.5f) * 0.003 else 0.0
                val dLng = if (w.workStatus == "EN_RUTA") (0.5f - truckPhase) * 0.003 else 0.0
                put(JSONObject().apply {
                    put("name", w.fullName)
                    put("role", w.roleType)
                    put("status", w.workStatus)
                    put("lat", w.lat + dLat)
                    put("lng", w.lng + dLng)
                })
            }
        }
        JSONObject().apply {
            put("focusLat", focusLat)
            put("focusLng", focusLng)
            put("sectors", secArr)
            put("workers", wrkArr)
        }.toString()
    }

    LaunchedEffect(payloadJson, pageLoaded) {
        if (pageLoaded) {
            webViewRef?.evaluateJavascript("window.updateNexusMap && window.updateNexusMap($payloadJson);", null)
        }
    }

    val htmlTemplate = remember {
        """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no"/>
          <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
          <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
          <style>
            html, body, #map { margin:0; padding:0; width:100%; height:100%; background:#0A1222; }
            .leaflet-control-attribution { font-size: 9px !important; background: rgba(11,15,25,0.75) !important; color:#94A3B8 !important; }
            .leaflet-control-attribution a { color:#0EA5E9 !important; }
          </style>
        </head>
        <body>
          <div id="map"></div>
          <script>
            var map = L.map('map', { zoomControl: true }).setView([$focusLat, $focusLng], 12);
            L.tileLayer('https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png', {
              maxZoom: 19,
              attribution: '&copy; OSM &copy; CARTO'
            }).addTo(map);
            var layerGroup = L.layerGroup().addTo(map);
            var lastFocusKey = '';

            window.updateNexusMap = function(data) {
              if (!data || !layerGroup) return;
              layerGroup.clearLayers();
              var routePts = [];
              (data.sectors || []).forEach(function(s) {
                routePts.push([s.lat, s.lng]);
                var col = s.selected ? '#0EA5E9' : (s.critical ? '#EF4444' : '#10B981');
                var marker = L.circleMarker([s.lat, s.lng], {
                  radius: s.selected ? 11 : 8,
                  color: '#0B0F19',
                  weight: 2,
                  fillColor: col,
                  fillOpacity: 0.92
                }).addTo(layerGroup);
                marker.bindPopup('<b>' + s.zoneCode + ' • ' + s.name + '</b><br/>Activos: ' + s.workers + ' | Aseo: ' + s.wastePct + '%');
                marker.on('click', function() {
                  if (window.NexusMapBridge && window.NexusMapBridge.selectSector) {
                    window.NexusMapBridge.selectSector(s.id);
                  }
                });
              });

              if (routePts.length >= 2) {
                L.polyline(routePts, { color: '#0EA5E9', weight: 2.5, dashArray: '6,6', opacity: 0.7 }).addTo(layerGroup);
              }

              (data.workers || []).forEach(function(w) {
                var wm = L.circleMarker([w.lat, w.lng], {
                  radius: 5,
                  color: '#FFFFFF',
                  weight: 1.5,
                  fillColor: '#F59E0B',
                  fillOpacity: 0.95
                }).addTo(layerGroup);
                wm.bindTooltip(w.name + ' (' + w.status + ')');
              });

              var focusKey = data.focusLat.toFixed(4) + ',' + data.focusLng.toFixed(4);
              if (focusKey !== lastFocusKey) {
                lastFocusKey = focusKey;
                map.setView([data.focusLat, data.focusLng], 12, { animate: true });
              }
            };
          </script>
        </body>
        </html>
        """.trimIndent()
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.cacheMode = WebSettings.LOAD_DEFAULT
                addJavascriptInterface(OsmMapJsBridge(onSelectSector), "NexusMapBridge")
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        pageLoaded = true
                        view?.evaluateJavascript("window.updateNexusMap && window.updateNexusMap($payloadJson);", null)
                    }
                }
                webViewRef = this
                loadDataWithBaseURL("https://openstreetmap.org", htmlTemplate, "text/html", "UTF-8", null)
            }
        }
    )
}

@Composable
fun MunicipalTacticalRadarCanvas(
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

        for (i in 0 until sectorCenters.size - 1) {
            drawLine(
                color = AccentCyan.copy(alpha = 0.35f),
                start = sectorCenters[i].second,
                end = sectorCenters[i + 1].second,
                strokeWidth = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
            )
        }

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
fun SectorMiniatureMapCard(
    sector: MunicipalSectorEntity,
    sectorWorkers: List<MunicipalWorkerEntity>,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val accent = when {
        isSelected -> AccentCyan
        sector.openFaultsCount >= 3 -> StatusDanger
        else -> AccentEmerald
    }
    Surface(
        color = if (isSelected) AccentCyan.copy(alpha = 0.14f) else NexusCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, accent.copy(alpha = 0.6f)),
        modifier = Modifier
            .width(172.dp)
            .clickable(onClick = onClick)
            .testTag("mini_sector_card_${sector.id}")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Miniature sectorized vector map canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF070C17))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    for (c in 1..4) {
                        drawLine(NexusBorder.copy(alpha = 0.6f), Offset(w * c / 5f, 0f), Offset(w * c / 5f, h), 1f)
                    }
                    for (r in 1..2) {
                        drawLine(NexusBorder.copy(alpha = 0.6f), Offset(0f, h * r / 3f), Offset(w, h * r / 3f), 1f)
                    }
                    // Sector boundary ring
                    drawCircle(accent.copy(alpha = 0.16f), radius = h * 0.36f, center = Offset(w * 0.5f, h * 0.5f))
                    drawCircle(accent, radius = 7f, center = Offset(w * 0.5f, h * 0.5f))
                    // Worker dots around sector center
                    sectorWorkers.take(5).forEachIndexed { i, _ ->
                        val ox = ((i % 3) - 1) * (w * 0.18f)
                        val oy = (if (i % 2 == 0) -1 else 1) * (h * 0.18f)
                        drawCircle(AccentAmber, radius = 3.5f, center = Offset(w * 0.5f + ox, h * 0.5f + oy))
                    }
                }
                Surface(
                    color = NexusBg.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                ) {
                    Text(
                        text = sector.zoneCode,
                        fontFamily = JetBrainsMono,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }

            Text(
                text = sector.name,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = NexusTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Pers: ${sector.activeWorkersNow}/${sector.totalWorkers}",
                    fontFamily = JetBrainsMono,
                    fontSize = 9.sp,
                    color = AccentCyan
                )
                Text(
                    text = "Aseo: ${sector.wasteProgressPct}%",
                    fontFamily = JetBrainsMono,
                    fontSize = 9.sp,
                    color = if (sector.wasteProgressPct >= 80) StatusSuccess else AccentAmber
                )
            }
            LinearProgressIndicator(
                progress = { (sector.wasteProgressPct / 100f).coerceIn(0f, 1f) },
                color = accent,
                trackColor = NexusCardElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
            )
            Text(
                text = "Obras ${sector.activeWorksCount} • Fallas ${sector.openFaultsCount} • Censo ${sector.householdsCensused}",
                fontSize = 9.sp,
                color = NexusTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
