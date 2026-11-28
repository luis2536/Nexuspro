package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.InventoryItemEntity
import com.example.data.local.ProductEntity
import com.example.data.local.SupplyPurchaseEntity
import com.example.data.model.InventoryUnit
import com.example.data.model.JsonCodec
import com.example.ui.theme.AccentAmber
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

@Composable
fun StockScreen(
    inventory: List<InventoryItemEntity>,
    products: List<ProductEntity>,
    shiftPurchases: List<SupplyPurchaseEntity>,
    accentColor: Color,
    onRecordPurchase: (InventoryItemEntity, Double, Double, String, String) -> Unit,
    onAddNewInventoryItem: (sku: String, name: String, unit: String, stock: Double, minThreshold: Double, unitCost: Double) -> Unit
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    var purchaseTarget by remember { mutableStateOf<InventoryItemEntity?>(null) }
    var showNewItemDialog by remember { mutableStateOf(false) }

    val criticalItems = inventory.filter { it.currentStock <= it.minThreshold }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NexusBg)
    ) {
        // Critical Stock Alert Banner
        if (criticalItems.isNotEmpty()) {
            Surface(
                color = StatusDanger.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Warning, null, tint = StatusDanger)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${criticalItems.size} Insumo(s) en Nivel Crítico",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = StatusDanger
                        )
                        Text(
                            text = criticalItems.joinToString(", ") { it.name },
                            fontSize = 11.sp,
                            color = NexusTextPrimary
                        )
                    }
                    TextButton(onClick = { purchaseTarget = criticalItems.first() }) {
                        Text("Reponer", color = StatusDanger, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Sub-tabs: Insumos | Escandallo / Recetas | Compras Turno
        TabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = NexusCard,
            contentColor = accentColor,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedSubTab]),
                    color = accentColor
                )
            }
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                text = { Text("Insumos (${inventory.size})", fontSize = 12.sp) }
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                text = { Text("Escandallo (${products.size})", fontSize = 12.sp) }
            )
            Tab(
                selected = selectedSubTab == 2,
                onClick = { selectedSubTab = 2 },
                text = { Text("Compras (${shiftPurchases.size})", fontSize = 12.sp) }
            )
        }

        when (selectedSubTab) {
            0 -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { purchaseTarget = inventory.firstOrNull() },
                        enabled = inventory.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = NexusBg),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("stock_abastecer_button")
                    ) {
                        Icon(Icons.Default.AddShoppingCart, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Abastecer / Compra", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { showNewItemDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Nuevo Insumo", fontSize = 12.sp)
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(inventory, key = { it.id }) { item ->
                        val isCritical = item.currentStock <= item.minThreshold
                        val ratio = if (item.minThreshold > 0) {
                            (item.currentStock / (item.minThreshold * 3.0)).toFloat().coerceIn(0.05f, 1f)
                        } else 1f

                        Surface(
                            color = NexusCard,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isCritical) StatusDanger.copy(alpha = 0.65f) else NexusBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { purchaseTarget = item }
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(
                                            Icons.Default.Inventory2,
                                            null,
                                            tint = if (isCritical) StatusDanger else accentColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(item.name, fontWeight = FontWeight.Bold, color = NexusTextPrimary, fontSize = 14.sp)
                                            Text(
                                                "${item.sku} • Costo ref: ${Formatters.usd(item.unitCostUsd)}/${item.unit}",
                                                fontFamily = JetBrainsMono,
                                                fontSize = 11.sp,
                                                color = NexusTextSecondary
                                            )
                                        }
                                    }

                                    Surface(
                                        color = if (isCritical) StatusDanger.copy(alpha = 0.18f) else accentColor.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = item.unit,
                                            fontFamily = JetBrainsMono,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isCritical) StatusDanger else accentColor,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Stock: ${Formatters.qty(item.currentStock, item.unit)}",
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (isCritical) StatusDanger else StatusSuccess
                                    )
                                    Text(
                                        text = "Mínimo alerta: ${Formatters.qty(item.minThreshold, item.unit)}",
                                        fontFamily = JetBrainsMono,
                                        fontSize = 11.sp,
                                        color = NexusTextSecondary
                                    )
                                }

                                LinearProgressIndicator(
                                    progress = { ratio },
                                    color = if (isCritical) StatusDanger else accentColor,
                                    trackColor = NexusBorder,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(products, key = { it.id }) { prod ->
                        val recipe = remember(prod.recipeJson) { JsonCodec.decodeRecipe(prod.recipeJson) }
                        Surface(
                            color = NexusCard,
                            shape = RoundedCornerShape(12.dp),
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
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.RestaurantMenu, null, tint = accentColor, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(prod.name, fontWeight = FontWeight.Bold, color = NexusTextPrimary, fontSize = 14.sp)
                                    }
                                    Text(
                                        Formatters.usd(prod.priceUsd),
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor
                                    )
                                }
                                Text(
                                    "Descuento automático por venta:",
                                    fontSize = 11.sp,
                                    color = NexusTextSecondary
                                )
                                recipe.forEach { ing ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(NexusCardElevated)
                                            .padding(horizontal = 8.dp, vertical = 5.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(ing.inventoryItemName, fontSize = 12.sp, color = NexusTextPrimary)
                                        Text(
                                            "-${Formatters.qty(ing.quantityRequired, ing.unit)}",
                                            fontFamily = JetBrainsMono,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AccentAmber
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                if (shiftPurchases.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.AddShoppingCart, null, tint = NexusTextSecondary, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Sin compras registradas en este turno", color = NexusTextSecondary)
                        Text("Usa 'Abastecer / Compra' para ingresar insumos y descontar el gasto del cuadre.", fontSize = 12.sp, color = NexusTextSecondary)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(shiftPurchases, key = { it.id }) { p ->
                            Surface(
                                color = NexusCard,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, NexusBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(p.inventoryItemName, fontWeight = FontWeight.Bold, color = NexusTextPrimary)
                                        Text("+${Formatters.qty(p.quantityAdded, p.unit)} • ${p.supplierName}", fontSize = 12.sp, color = StatusSuccess)
                                        Text(Formatters.dateTime(p.createdAt), fontSize = 11.sp, color = NexusTextSecondary)
                                    }
                                    Text(
                                        "-${Formatters.usd(p.totalCostUsd)}",
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold,
                                        color = StatusDanger
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Quick Purchase / Restock Dialog
    purchaseTarget?.let { initialItem ->
        var selectedItem by remember(initialItem.id) { mutableStateOf(initialItem) }
        var qtyText by remember { mutableStateOf("10") }
        var costText by remember { mutableStateOf("15.00") }
        var supplierText by remember { mutableStateOf("Distribuidora Central") }
        var notesText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { purchaseTarget = null },
            containerColor = NexusCard,
            title = { Text("Ingreso de Compra / Abastecimiento", color = NexusTextPrimary) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Insumo seleccionado: ${selectedItem.name} (${selectedItem.unit})", fontWeight = FontWeight.Bold, color = accentColor, fontSize = 13.sp)
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it },
                        label = { Text("Cantidad ingresada (${selectedItem.unit})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = costText,
                        onValueChange = { costText = it },
                        label = { Text("Costo Total Pagado (USD)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = supplierText,
                        onValueChange = { supplierText = it },
                        label = { Text("Proveedor") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        label = { Text("Factura / Nota") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val qty = qtyText.replace(",", ".").toDoubleOrNull() ?: 0.0
                        val cost = costText.replace(",", ".").toDoubleOrNull() ?: 0.0
                        if (qty > 0) {
                            onRecordPurchase(selectedItem, qty, cost, supplierText, notesText)
                            purchaseTarget = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = NexusBg)
                ) {
                    Text("Registrar Abastecimiento", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { purchaseTarget = null }) {
                    Text("Cancelar", color = NexusTextSecondary)
                }
            }
        )
    }

    // Add New Inventory Item Dialog
    if (showNewItemDialog) {
        var sku by remember { mutableStateOf("INS-099") }
        var name by remember { mutableStateOf("") }
        var selectedUnit by remember { mutableStateOf(InventoryUnit.UNIDAD) }
        var stockText by remember { mutableStateOf("50") }
        var minText by remember { mutableStateOf("10") }
        var costText by remember { mutableStateOf("1.00") }

        AlertDialog(
            onDismissRequest = { showNewItemDialog = false },
            containerColor = NexusCard,
            title = { Text("Nuevo Insumo de Inventario", color = NexusTextPrimary) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = sku, onValueChange = { sku = it }, label = { Text("SKU / Código") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre del Insumo *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("Unidad de Medida", fontSize = 12.sp, color = NexusTextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        InventoryUnit.entries.forEach { u ->
                            FilterChip(
                                selected = u == selectedUnit,
                                onClick = { selectedUnit = u },
                                label = { Text(u.label, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = accentColor.copy(alpha = 0.2f), selectedLabelColor = accentColor)
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = stockText, onValueChange = { stockText = it }, label = { Text("Stock Inicial") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = minText, onValueChange = { minText = it }, label = { Text("Alerta Mín.") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = costText, onValueChange = { costText = it }, label = { Text("Costo Unitario (USD)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onAddNewInventoryItem(
                                sku,
                                name,
                                selectedUnit.label,
                                stockText.replace(",", ".").toDoubleOrNull() ?: 0.0,
                                minText.replace(",", ".").toDoubleOrNull() ?: 5.0,
                                costText.replace(",", ".").toDoubleOrNull() ?: 0.0
                            )
                            showNewItemDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = NexusBg)
                ) {
                    Text("Crear Insumo", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewItemDialog = false }) {
                    Text("Cancelar", color = NexusTextSecondary)
                }
            }
        )
    }
}
