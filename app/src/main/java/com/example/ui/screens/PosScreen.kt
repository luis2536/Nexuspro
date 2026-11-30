package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CustomerEntity
import com.example.data.local.InventoryItemEntity
import com.example.data.local.ProductEntity
import com.example.data.model.CartItem
import com.example.ui.components.ProductThumbnail
import com.example.ui.theme.AccentAmber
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

@Composable
fun PosScreen(
    products: List<ProductEntity>,
    inventory: List<InventoryItemEntity>,
    customers: List<CustomerEntity>,
    selectedCustomerId: String,
    cartItems: List<CartItem>,
    searchQuery: String,
    selectedCategory: String,
    exchangeRateBs: Double,
    accentColor: Color,
    onSearchChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onSelectCustomer: (String) -> Unit,
    onAddCustomer: (name: String, phone: String, email: String, notes: String) -> Unit,
    onAddToCart: (ProductEntity) -> Unit,
    onClearCart: () -> Unit,
    onOpenCheckout: () -> Unit,
    onUpdateProductThumbnail: (productId: String, uri: String) -> Unit = { _, _ -> },
    canEditThumbnails: Boolean = true,
    onOpenSocialHub: () -> Unit = {}
) {
    val context = LocalContext.current
    var showCustomerDialog by remember { mutableStateOf(false) }
    var showNewCustomerDialog by remember { mutableStateOf(false) }
    var photoTargetProductId by remember { mutableStateOf<String?>(null) }

    val thumbnailPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val pid = photoTargetProductId
        if (uri != null && pid != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onUpdateProductThumbnail(pid, uri.toString())
        }
        photoTargetProductId = null
    }

    val inventoryMap by remember(inventory) {
        derivedStateOf { inventory.associateBy { it.id } }
    }

    val categories by remember(products) {
        derivedStateOf { listOf("Todos") + products.map { it.category }.distinct() }
    }

    val filteredProducts by remember(products, searchQuery, selectedCategory) {
        derivedStateOf {
            products.filter { p ->
                val matchesCat = selectedCategory == "Todos" || p.category == selectedCategory
                val q = searchQuery.trim().lowercase(java.util.Locale.ROOT)
                val matchesSearch = q.isBlank() ||
                    p.name.lowercase(java.util.Locale.ROOT).contains(q) ||
                    p.sku.lowercase(java.util.Locale.ROOT).contains(q)
                matchesCat && matchesSearch
            }
        }
    }

    val selectedCustomer = customers.firstOrNull { it.id == selectedCustomerId }
        ?: customers.firstOrNull()

    val cartQtyMap by remember(cartItems) {
        derivedStateOf { cartItems.associate { it.productId to it.quantity } }
    }
    val cartTotalUsd = cartItems.sumOf { it.lineTotalUsd }
    val cartCount = cartItems.sumOf { it.quantity }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NexusBg)
    ) {
        // CRM Local Selector + Loyalty Progress Bar
        if (selectedCustomer != null) {
            Surface(
                color = NexusCard,
                border = BorderStroke(1.dp, NexusBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .clickable { showCustomerDialog = true }
                    .testTag("crm_customer_selector")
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
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Default.PersonSearch,
                                contentDescription = "Seleccionar cliente",
                                tint = accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = selectedCustomer.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NexusTextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (selectedCustomer.id == "cust_general") {
                                        "Toca para elegir o registrar cliente frecuente"
                                    } else {
                                        "${selectedCustomer.totalPurchases} compras • ${Formatters.usd(selectedCustomer.totalSpentUsd)} histórico"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NexusTextSecondary
                                )
                            }
                        }

                        IconButton(
                            onClick = { showNewCustomerDialog = true },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(Icons.Default.PersonAdd, "Nuevo cliente", tint = accentColor)
                        }
                    }

                    if (selectedCustomer.id != "cust_general") {
                        val pts = selectedCustomer.loyaltyPoints
                        val target = selectedCustomer.loyaltyTarget.coerceAtLeast(1)
                        val progress = (pts.toFloat() / target.toFloat()).coerceIn(0f, 1f)
                        val badgeText = when {
                            pts >= target -> "$pts/$target - ¡Premio disponible para canjear!"
                            pts == target - 1 -> "$pts/$target - ¡Próxima compra/carga gratis!"
                            else -> "$pts/$target puntos de fidelidad"
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Stars, null, tint = AccentAmber, modifier = Modifier.size(15.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                color = if (pts >= target - 1) AccentAmber else accentColor,
                                trackColor = NexusBorder,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Text(
                                text = badgeText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (pts >= target - 1) AccentAmber else NexusTextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Buscar producto o SKU...") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .testTag("pos_search_input")
        )

        // Category Chips + Social Promos Shortcut
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = false,
                    onClick = onOpenSocialHub,
                    leadingIcon = {
                        Icon(
                            Icons.Default.Campaign,
                            contentDescription = "Redes y Promos",
                            tint = AccentViolet,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text("Redes / Promos", fontSize = 12.sp, color = AccentViolet, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = AccentViolet.copy(alpha = 0.14f)
                    ),
                    modifier = Modifier.testTag("pos_social_hub_chip")
                )
            }
            items(categories) { cat ->
                val selected = cat == selectedCategory
                FilterChip(
                    selected = selected,
                    onClick = { onCategoryChange(cat) },
                    label = { Text(cat, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accentColor.copy(alpha = 0.22f),
                        selectedLabelColor = accentColor
                    )
                )
            }
        }

        // Product Grid
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filteredProducts, key = { it.id }) { product ->
                val maxStock = remember(product, inventoryMap) {
                    Formatters.maxCraftableUnits(product, inventoryMap)
                }
                val qtyInCart = cartQtyMap[product.id] ?: 0
                val lowStock = maxStock <= 5

                Surface(
                    color = if (qtyInCart > 0) NexusCardElevated else NexusCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = if (qtyInCart > 0) 1.5.dp else 1.dp,
                        color = if (qtyInCart > 0) accentColor else NexusBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = maxStock > 0) { onAddToCart(product) }
                        .testTag("pos_product_${product.sku}")
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(
                                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                                        listOf(
                                            accentColor.copy(alpha = if (qtyInCart > 0) 1f else 0.55f),
                                            accentColor.copy(alpha = 0.08f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = product.sku,
                                fontFamily = JetBrainsMono,
                                fontSize = 10.sp,
                                color = NexusTextSecondary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(NexusCardElevated)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                            if (qtyInCart > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(accentColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$qtyInCart",
                                        fontFamily = JetBrainsMono,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NexusBg
                                    )
                                }
                            } else {
                                Text(
                                    text = "Disp: $maxStock",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (maxStock == 0) StatusDanger else if (lowStock) AccentAmber else StatusSuccess
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box {
                                ProductThumbnail(
                                    product = product,
                                    accentColor = accentColor,
                                    size = 52.dp
                                )
                                if (canEditThumbnails) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(NexusBg.copy(alpha = 0.88f))
                                            .border(1.dp, accentColor, CircleShape)
                                            .clickable {
                                                photoTargetProductId = product.id
                                                thumbnailPickerLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            }
                                            .testTag("edit_thumb_${product.sku}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PhotoCamera,
                                            contentDescription = "Cambiar foto ${product.name}",
                                            tint = accentColor,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = product.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NexusTextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${product.category} • ${product.unitLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NexusTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = Formatters.usd(product.priceUsd),
                                    fontFamily = JetBrainsMono,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor
                                )
                                Text(
                                    text = Formatters.bs(product.priceUsd * exchangeRateBs),
                                    fontFamily = JetBrainsMono,
                                    fontSize = 11.sp,
                                    color = NexusTextSecondary
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(accentColor.copy(alpha = 0.18f))
                                    .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Agregar ${product.name}",
                                    tint = accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        }
                    }
                }
            }
        }

        // Persistent Cart Bottom Dock
        AnimatedVisibility(visible = cartItems.isNotEmpty()) {
            Surface(
                color = NexusCardElevated,
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(
                            onClick = onClearCart,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(Icons.Default.DeleteOutline, "Vaciar carrito", tint = StatusDanger)
                        }
                        Column {
                            Text(
                                text = "$cartCount ítems • ${Formatters.usd(cartTotalUsd)}",
                                fontFamily = JetBrainsMono,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = NexusTextPrimary
                            )
                            Text(
                                text = Formatters.bs(cartTotalUsd * exchangeRateBs),
                                fontFamily = JetBrainsMono,
                                fontSize = 12.sp,
                                color = NexusTextSecondary
                            )
                        }
                    }

                    Button(
                        onClick = onOpenCheckout,
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = NexusBg),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("open_checkout_button")
                    ) {
                        Icon(Icons.Default.ShoppingCartCheckout, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("COBRAR", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Customer Picker Dialog
    if (showCustomerDialog) {
        var custFilter by remember { mutableStateOf("") }
        val filteredCusts = customers.filter {
            custFilter.isBlank() || it.name.contains(custFilter, ignoreCase = true) || it.phone.contains(custFilter)
        }
        AlertDialog(
            onDismissRequest = { showCustomerDialog = false },
            containerColor = NexusCard,
            title = { Text("CRM Local de Clientes", color = NexusTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = custFilter,
                        onValueChange = { custFilter = it },
                        placeholder = { Text("Buscar por nombre o teléfono...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Column(
                        modifier = Modifier
                            .height(260.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        filteredCusts.forEach { c ->
                            val isSel = c.id == selectedCustomerId
                            Surface(
                                color = if (isSel) accentColor.copy(alpha = 0.16f) else NexusCardElevated,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (isSel) accentColor else NexusBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelectCustomer(c.id)
                                        showCustomerDialog = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(c.name, fontWeight = FontWeight.Bold, color = NexusTextPrimary, fontSize = 13.sp)
                                        Text(
                                            if (c.phone.isNotBlank()) c.phone else "Mostrador",
                                            fontSize = 11.sp,
                                            color = NexusTextSecondary
                                        )
                                    }
                                    if (c.id != "cust_general") {
                                        Text(
                                            "${c.loyaltyPoints}/${c.loyaltyTarget}",
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.Bold,
                                            color = AccentAmber,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showCustomerDialog = false
                    showNewCustomerDialog = true
                }) {
                    Text("+ Registrar Nuevo", color = accentColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomerDialog = false }) {
                    Text("Cerrar", color = NexusTextSecondary)
                }
            }
        )
    }

    // New Customer Registration Dialog
    if (showNewCustomerDialog) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("58412") }
        var email by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showNewCustomerDialog = false },
            containerColor = NexusCard,
            title = { Text("Registrar Cliente Frecuente", color = NexusTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre Completo *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("WhatsApp (Ej. 584125551234)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Correo (opcional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Frecuencia / Notas") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onAddCustomer(name, phone, email, notes)
                            showNewCustomerDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = NexusBg)
                ) {
                    Text("Guardar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewCustomerDialog = false }) {
                    Text("Cancelar", color = NexusTextSecondary)
                }
            }
        )
    }
}
