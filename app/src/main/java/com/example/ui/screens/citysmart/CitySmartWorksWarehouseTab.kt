package com.example.ui.screens.citysmart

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warehouse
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.MunicipalSectorEntity
import com.example.data.local.MunicipalTaskEntity
import com.example.data.local.MunicipalWarehouseEntity
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NexusBg
import com.example.ui.theme.NexusBorder
import com.example.ui.theme.NexusCard
import com.example.ui.theme.NexusTextPrimary
import com.example.ui.theme.NexusTextSecondary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess
import com.example.util.CalendarAndSocialApis
import com.example.util.Formatters
import java.util.Locale

@Composable
fun CitySmartWorksWarehouseTab(
    sectors: List<MunicipalSectorEntity>,
    tasks: List<MunicipalTaskEntity>,
    warehouseItems: List<MunicipalWarehouseEntity>,
    onCreateTask: (
        category: String,
        sector: MunicipalSectorEntity,
        title: String,
        description: String,
        assignedCrew: String,
        priority: String,
        hoursLogged: Double,
        budgetUsd: Double,
        householdsAffected: Int,
        photoUri: String
    ) -> Unit,
    onUpdateTaskExecution: (
        task: MunicipalTaskEntity,
        nextStatus: String,
        progressPct: Int,
        additionalHours: Double,
        photoUri: String
    ) -> Unit,
    onAddWarehouseItem: (
        sku: String,
        name: String,
        category: String,
        unit: String,
        quantity: Double,
        minThreshold: Double,
        unitValueUsd: Double,
        warehouseZone: String,
        photoUri: String,
        auditNote: String
    ) -> Unit,
    onDispatchWarehouse: (MunicipalWarehouseEntity, Double, String) -> Unit
) {
    val context = LocalContext.current
    // 0 = Obras, Basura, Fallas, Censo & Pautas | 1 = Almacén Municipal
    var boardMode by remember { mutableIntStateOf(0) }
    var categoryFilter by remember { mutableStateOf("TODAS") }
    var showNewTaskDialog by remember { mutableStateOf(false) }
    var showNewWarehouseDialog by remember { mutableStateOf(false) }
    var taskForPhotoAttach by remember { mutableStateOf<MunicipalTaskEntity?>(null) }

    val taskPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val target = taskForPhotoAttach
        if (uri != null && target != null) {
            onUpdateTaskExecution(target, target.status, target.progressPct, 0.0, uri.toString())
        }
        taskForPhotoAttach = null
    }

    val filteredTasks = remember(tasks, categoryFilter) {
        if (categoryFilter == "TODAS") tasks else tasks.filter { it.category == categoryFilter }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NexusBg)
    ) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            SegmentedButton(
                selected = boardMode == 0,
                onClick = { boardMode = 0 },
                shape = SegmentedButtonDefaults.itemShape(0, 2),
                icon = { Icon(Icons.Default.Build, null, modifier = Modifier.size(16.dp)) },
                label = { Text("Obras, Fallas & Pautas", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("city_board_tasks_tab")
            )
            SegmentedButton(
                selected = boardMode == 1,
                onClick = { boardMode = 1 },
                shape = SegmentedButtonDefaults.itemShape(1, 2),
                icon = { Icon(Icons.Default.Warehouse, null, modifier = Modifier.size(16.dp)) },
                label = { Text("Almacén Municipal (${warehouseItems.size})", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("city_board_warehouse_tab")
            )
        }

        if (boardMode == 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Registro Logístico y Pautas (${filteredTasks.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = NexusTextPrimary
                )
                Button(
                    onClick = { showNewTaskDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = NexusBg),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("new_municipal_task_button")
                ) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Nuevo Registro", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val cats = listOf(
                    "TODAS" to "Todas",
                    "BASURA" to "Basura",
                    "OBRA" to "Obras",
                    "FALLA" to "Fallas",
                    "VIVIENDA_CENSO" to "Vivienda/Censo",
                    "PAUTA" to "Pautas/Anuncios"
                )
                items(cats) { (code, label) ->
                    FilterChip(
                        selected = categoryFilter == code,
                        onClick = { categoryFilter = code },
                        label = { Text(label, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentCyan.copy(alpha = 0.22f),
                            selectedLabelColor = AccentCyan
                        )
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredTasks, key = { it.id }) { task ->
                    val catColor = when (task.category) {
                        "BASURA" -> AccentEmerald
                        "OBRA" -> AccentCyan
                        "FALLA" -> StatusDanger
                        "VIVIENDA_CENSO" -> AccentAmber
                        else -> AccentViolet
                    }
                    val catIcon = when (task.category) {
                        "BASURA" -> Icons.Default.DeleteSweep
                        "OBRA" -> Icons.Default.Build
                        "FALLA" -> Icons.Default.ReportProblem
                        "VIVIENDA_CENSO" -> Icons.Default.Home
                        else -> Icons.Default.Campaign
                    }
                    Surface(
                        color = NexusCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, catColor.copy(alpha = 0.45f))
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
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(catIcon, contentDescription = task.category, tint = catColor, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "${task.category} • ${task.priority}",
                                        fontFamily = JetBrainsMono,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = catColor
                                    )
                                }
                                Text(
                                    text = "${task.status} • ${task.progressPct}%",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (task.status == "COMPLETADO") StatusSuccess else AccentAmber
                                )
                            }

                            Text(task.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = NexusTextPrimary)
                            Text("${task.sectorName} • Sup: ${task.assignedSupervisor}", fontSize = 11.sp, color = AccentCyan)
                            if (task.description.isNotBlank()) {
                                Text(task.description, fontSize = 12.sp, color = NexusTextSecondary)
                            }

                            if (task.photoUri.isNotBlank()) {
                                AsyncImage(
                                    model = task.photoUri,
                                    contentDescription = "Evidencia fotográfica de ${task.title}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            }

                            LinearProgressIndicator(
                                progress = { task.progressPct / 100f },
                                color = catColor,
                                trackColor = NexusBorder,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Horas: ${String.format(Locale.US, "%.1f", task.hoursLogged)}h • Presup: ${Formatters.usd(task.budgetUsd)}",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 10.sp,
                                    color = NexusTextSecondary
                                )
                                Text(
                                    text = "${task.householdsAffected} fam.",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 10.sp,
                                    color = AccentEmerald
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        taskForPhotoAttach = task
                                        taskPhotoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.AddPhotoAlternate, null, modifier = Modifier.size(14.dp), tint = AccentAmber)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Foto", fontSize = 10.sp, color = AccentAmber)
                                }

                                OutlinedButton(
                                    onClick = {
                                        val nextPct = (task.progressPct + 20).coerceAtMost(100)
                                        val nextSt = if (nextPct >= 100) "COMPLETADO" else "EN_EJECUCION"
                                        onUpdateTaskExecution(task, nextSt, nextPct, 2.0, task.photoUri)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Schedule, null, modifier = Modifier.size(14.dp), tint = AccentCyan)
                                    Spacer(Modifier.width(4.dp))
                                    Text("+2h / +20%", fontSize = 10.sp, color = AccentCyan)
                                }

                                OutlinedButton(
                                    onClick = {
                                        CalendarAndSocialApis.scheduleCalendarEvent(
                                            context = context,
                                            title = "[${task.category}] ${task.title}",
                                            description = "${task.description}\nCuadrilla: ${task.assignedCrew} • Presupuesto: ${Formatters.usd(task.budgetUsd)}",
                                            location = task.sectorName
                                        )
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                    modifier = Modifier.weight(0.85f)
                                ) {
                                    Icon(Icons.Default.CalendarMonth, null, modifier = Modifier.size(14.dp), tint = AccentViolet)
                                    Spacer(Modifier.width(3.dp))
                                    Text("Agendar", fontSize = 10.sp, color = AccentViolet)
                                }

                                if (task.status != "COMPLETADO") {
                                    Button(
                                        onClick = {
                                            onUpdateTaskExecution(task, "COMPLETADO", 100, 1.0, task.photoUri)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess, contentColor = NexusBg),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        modifier = Modifier.weight(0.95f)
                                    ) {
                                        Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Cerrar", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // ALMACÉN MUNICIPAL
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val lowCount = warehouseItems.count { it.quantity <= it.minThreshold }
                Text(
                    text = "Almacén Municipal • $lowCount alertas de stock",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (lowCount > 0) AccentAmber else AccentEmerald
                )
                Button(
                    onClick = { showNewWarehouseDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald, contentColor = NexusBg),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("add_warehouse_item_button")
                ) {
                    Icon(Icons.Default.Inventory2, null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Ingreso Almacén", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(warehouseItems, key = { it.id }) { item ->
                    val isLow = item.quantity <= item.minThreshold
                    Surface(
                        color = NexusCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (isLow) StatusDanger.copy(alpha = 0.7f) else NexusBorder)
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${item.sku} • ${item.category}", fontFamily = JetBrainsMono, fontSize = 10.sp, color = AccentCyan)
                                    Text(item.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = NexusTextPrimary)
                                }
                                Text(
                                    text = "${String.format(Locale.US, "%.0f", item.quantity)} ${item.unit}",
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (isLow) StatusDanger else StatusSuccess
                                )
                            }

                            if (item.photoUri.isNotBlank()) {
                                AsyncImage(
                                    model = item.photoUri,
                                    contentDescription = "Imagen de ${item.name}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            }

                            Text(
                                text = "${item.warehouseZone} • Mín: ${item.minThreshold.toInt()} • Valor: ${Formatters.usd(item.unitValueUsd)}/u",
                                fontSize = 11.sp,
                                color = NexusTextSecondary
                            )
                            if (item.lastAuditNote.isNotBlank()) {
                                Text(item.lastAuditNote, fontSize = 11.sp, color = if (isLow) AccentAmber else NexusTextSecondary)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onDispatchWarehouse(item, -5.0, "Despacho de -5 ${item.unit} a cuadrilla") },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("-5 Despachar", fontSize = 11.sp, color = AccentAmber)
                                }
                                Button(
                                    onClick = { onDispatchWarehouse(item, 10.0, "Ingreso de +10 ${item.unit} verificado") },
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald, contentColor = NexusBg),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("+10 Reponer", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog: Create New Task / Work / Fault / Census / Pauta (with Photo Picker)
    if (showNewTaskDialog && sectors.isNotEmpty()) {
        var cat by remember { mutableStateOf("FALLA") }
        var selectedSector by remember { mutableStateOf(sectors.first()) }
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var crew by remember { mutableStateOf("Cuadrilla Municipal") }
        var priority by remember { mutableStateOf("ALTA") }
        var hoursText by remember { mutableStateOf("4") }
        var budgetText by remember { mutableStateOf("250") }
        var famText by remember { mutableStateOf("80") }
        var pickedPhotoUri by remember { mutableStateOf("") }

        val dialogPhotoPicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) pickedPhotoUri = uri.toString()
        }

        AlertDialog(
            onDismissRequest = { showNewTaskDialog = false },
            containerColor = NexusCard,
            title = { Text("Nuevo Registro / Pauta Municipal", color = NexusTextPrimary) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Tipo de Módulo", fontSize = 11.sp, color = NexusTextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("FALLA", "OBRA", "BASURA", "VIVIENDA_CENSO", "PAUTA")) { c ->
                            FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c, fontSize = 10.sp) })
                        }
                    }
                    Text("Sector", fontSize = 11.sp, color = NexusTextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(sectors, key = { it.id }) { s ->
                            FilterChip(selected = selectedSector.id == s.id, onClick = { selectedSector = s }, label = { Text(s.zoneCode, fontSize = 10.sp) })
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Descripción / Detalle") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = crew, onValueChange = { crew = it }, label = { Text("Cuadrilla / Responsable") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("CRITICA", "ALTA", "MEDIA").forEach { p ->
                            FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p, fontSize = 10.sp) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = hoursText, onValueChange = { hoursText = it }, label = { Text("Horas") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = budgetText, onValueChange = { budgetText = it }, label = { Text("Presup $") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = famText, onValueChange = { famText = it }, label = { Text("Familias") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedButton(
                        onClick = {
                            dialogPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, null, tint = AccentAmber, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (pickedPhotoUri.isBlank()) "Adjuntar Imagen (Galería)" else "Imagen Adjunta ✓ (Cambiar)", fontSize = 11.sp, color = AccentAmber)
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank(),
                    onClick = {
                        onCreateTask(
                            cat,
                            selectedSector,
                            title,
                            desc,
                            crew,
                            priority,
                            hoursText.replace(",", ".").toDoubleOrNull() ?: 0.0,
                            budgetText.replace(",", ".").toDoubleOrNull() ?: 0.0,
                            famText.toIntOrNull() ?: 0,
                            pickedPhotoUri
                        )
                        showNewTaskDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = NexusBg)
                ) {
                    Text("Guardar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewTaskDialog = false }) {
                    Text("Cancelar", color = NexusTextSecondary)
                }
            }
        )
    }

    // Dialog: Add New Warehouse Item (with Photo Picker)
    if (showNewWarehouseDialog) {
        var sku by remember { mutableStateOf("ALM-099") }
        var name by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Vialidad/Asfalto") }
        var unit by remember { mutableStateOf("UNIDAD") }
        var qtyText by remember { mutableStateOf("20") }
        var minText by remember { mutableStateOf("10") }
        var valText by remember { mutableStateOf("15.00") }
        var zone by remember { mutableStateOf("Almacén Central") }
        var note by remember { mutableStateOf("") }
        var photoUri by remember { mutableStateOf("") }

        val whPhotoPicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) photoUri = uri.toString()
        }

        AlertDialog(
            onDismissRequest = { showNewWarehouseDialog = false },
            containerColor = NexusCard,
            title = { Text("Ingreso al Almacén Municipal", color = NexusTextPrimary) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = sku, onValueChange = { sku = it }, label = { Text("SKU") }, singleLine = true, modifier = Modifier.weight(0.4f))
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre Insumo *") }, singleLine = true, modifier = Modifier.weight(0.6f))
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Vialidad/Asfalto", "Alumbrado LED", "Vivienda/Cemento", "Flota Aseo", "Dotación/EPP")) { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c, fontSize = 10.sp) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = qtyText, onValueChange = { qtyText = it }, label = { Text("Cantidad") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = minText, onValueChange = { minText = it }, label = { Text("Mínimo") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unidad") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = valText, onValueChange = { valText = it }, label = { Text("Costo $") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(0.45f))
                        OutlinedTextField(value = zone, onValueChange = { zone = it }, label = { Text("Ubicación Galpón") }, singleLine = true, modifier = Modifier.weight(0.55f))
                    }
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Nota de Recepción") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedButton(
                        onClick = {
                            whPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, null, tint = AccentEmerald, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (photoUri.isBlank()) "Insertar Foto de Almacén" else "Foto Seleccionada ✓", fontSize = 11.sp, color = AccentEmerald)
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = name.isNotBlank(),
                    onClick = {
                        onAddWarehouseItem(
                            sku,
                            name,
                            category,
                            unit,
                            qtyText.replace(",", ".").toDoubleOrNull() ?: 0.0,
                            minText.replace(",", ".").toDoubleOrNull() ?: 5.0,
                            valText.replace(",", ".").toDoubleOrNull() ?: 0.0,
                            zone,
                            photoUri,
                            note
                        )
                        showNewWarehouseDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald, contentColor = NexusBg)
                ) {
                    Text("Registrar en Almacén", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewWarehouseDialog = false }) {
                    Text("Cancelar", color = NexusTextSecondary)
                }
            }
        )
    }
}
