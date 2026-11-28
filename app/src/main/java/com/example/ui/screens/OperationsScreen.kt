package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

@Composable
fun OperationsScreen(
    niche: BusinessNiche,
    operations: List<OperationOrderEntity>,
    operationMode: OperationMode,
    onModeChange: (OperationMode) -> Unit,
    onAdvanceStage: (OperationOrderEntity) -> Unit,
    onAdvanceDelivery: (OperationOrderEntity) -> Unit,
    onUpdateGpsAndDriver: (OperationOrderEntity, String, String, Double, Double) -> Unit
) {
    var gpsTarget by remember { mutableStateOf<OperationOrderEntity?>(null) }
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
                                text = if (mode == OperationMode.PIPELINE) "Pipeline 4 Pasos" else "Delivery / Ruta GPS",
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

                                // 4-Step Visual Progress Bar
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
            // DELIVERY / RUTA MODE: Tactical Interactive City Map Canvas + Order Controls
            Surface(
                color = NexusCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, NexusBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .height(190.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    TacticalDeliveryMapCanvas(
                        orders = operations,
                        accentColor = accent,
                        modifier = Modifier.fillMaxSize()
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(NexusBg.copy(alpha = 0.85f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegendDot(accent, "Local")
                        LegendDot(AccentAmber, "Motorizado")
                        LegendDot(AccentCyan, "Destino")
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            if (operations.isEmpty()) {
                EmptyOpsState("No hay pedidos en ruta activos")
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(operations, key = { it.id }) { op ->
                        val dStatus = DeliveryStatus.fromName(op.deliveryStatus)
                        Surface(
                            color = NexusCard,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, NexusBorder)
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
                                    "Unidad: ${op.driverName} • GPS: ${String.format("%.4f", op.lat)}, ${String.format("%.4f", op.lng)}",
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

    // GPS Coordinate Assignment Modal
    gpsTarget?.let { target ->
        var driver by remember(target.id) { mutableStateOf(target.driverName) }
        var address by remember(target.id) { mutableStateOf(target.addressLabel) }
        var latText by remember(target.id) { mutableStateOf(String.format("%.4f", target.lat)) }
        var lngText by remember(target.id) { mutableStateOf(String.format("%.4f", target.lng)) }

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
private fun TacticalDeliveryMapCanvas(
    orders: List<OperationOrderEntity>,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.background(Color(0xFF0E1525))) {
        val w = size.width
        val h = size.height
        val gridColor = Color(0xFF1E293B)

        // Draw tactical city street grid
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

        // Draw routes and destination pins
        orders.take(4).forEachIndexed { idx, op ->
            val destX = (w * (0.45f + (idx * 0.14f))).coerceAtMost(w * 0.9f)
            val destY = if (idx % 2 == 0) h * 0.30f else h * 0.76f
            val destPos = Offset(destX, destY)

            drawLine(
                color = AccentCyan.copy(alpha = 0.55f),
                start = storePos,
                end = destPos,
                strokeWidth = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
            )

            // Destination Pin
            drawCircle(color = AccentCyan, radius = 12f, center = destPos)
            drawCircle(color = NexusBg, radius = 5f, center = destPos)

            // Motorizado Pin midway if EN_RUTA or ASIGNADO
            val status = DeliveryStatus.fromName(op.deliveryStatus)
            val t = when (status) {
                DeliveryStatus.EN_LOCAL -> 0.1f
                DeliveryStatus.ASIGNADO -> 0.35f
                DeliveryStatus.EN_RUTA -> 0.65f
                DeliveryStatus.ENTREGADO -> 0.95f
            }
            val bikePos = Offset(
                storePos.x + (destPos.x - storePos.x) * t,
                storePos.y + (destPos.y - storePos.y) * t
            )
            drawCircle(color = AccentAmber, radius = 10f, center = bikePos)
        }

        // Local Comercial Pin
        drawCircle(color = accentColor.copy(alpha = 0.25f), radius = 26f, center = storePos)
        drawCircle(color = accentColor, radius = 14f, center = storePos)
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
