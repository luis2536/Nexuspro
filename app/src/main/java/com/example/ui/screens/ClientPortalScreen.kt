package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import com.example.data.local.AppConfigEntity
import com.example.data.local.CustomerEntity
import com.example.data.local.MunicipalSectorEntity
import com.example.data.local.ProductEntity
import com.example.data.local.SocialCampaignEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.CartItem
import com.example.data.model.PaymentEntry
import com.example.data.model.PaymentMethod
import com.example.data.model.VenezuelaBanksData
import com.example.ui.components.ProductThumbnail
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
import java.util.Locale

@Composable
fun ClientPortalScreen(
    config: AppConfigEntity,
    activeUser: UserAccountEntity,
    products: List<ProductEntity>,
    campaigns: List<SocialCampaignEntity>,
    customers: List<CustomerEntity>,
    sectors: List<MunicipalSectorEntity>,
    cartItems: List<CartItem>,
    lastCompletedTx: TransactionEntity?,
    accentColor: Color,
    snackbarHostState: SnackbarHostState,
    onLogout: () -> Unit,
    onAddToCart: (ProductEntity) -> Unit,
    onClearCart: () -> Unit,
    onSubmitOrder: (PaymentEntry, address: String, lat: Double, lng: Double) -> Unit,
    onDismissOrderReceipt: () -> Unit,
    onSubmitFaultReport: (category: String, sector: MunicipalSectorEntity, title: String, desc: String, photoUri: String) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Todos") }
    var showCheckoutDialog by remember { mutableStateOf(false) }
    var showFaultDialog by remember { mutableStateOf(false) }

    val activeCampaigns = remember(campaigns) { campaigns.filter { it.isActive } }
    val categories by remember(products) {
        derivedStateOf { listOf("Todos") + products.map { it.category }.distinct() }
    }
    val filteredProducts by remember(products, searchQuery, selectedCategory) {
        derivedStateOf {
            products.filter { p ->
                val matchesCat = selectedCategory == "Todos" || p.category == selectedCategory
                val q = searchQuery.trim().lowercase(Locale.ROOT)
                val matchesSearch = q.isBlank() || p.name.lowercase(Locale.ROOT).contains(q)
                matchesCat && matchesSearch
            }
        }
    }

    val clientCustomer = customers.firstOrNull {
        it.email.equals(activeUser.email, ignoreCase = true) ||
            it.name.equals(activeUser.fullName, ignoreCase = true)
    }

    val cartQtyMap by remember(cartItems) {
        derivedStateOf { cartItems.associate { it.productId to it.quantity } }
    }
    val cartTotalUsd = cartItems.sumOf { it.lineTotalUsd }
    val cartCount = cartItems.sumOf { it.quantity }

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
                                text = "${config.businessName} • PORTAL CLIENTE",
                                fontFamily = JetBrainsMono,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Hola, ${activeUser.fullName}",
                                style = MaterialTheme.typography.titleSmall,
                                color = NexusTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Tasa Hoy: ${String.format(Locale.US, "%.2f", config.exchangeRateBs)} Bs/$ • Solo lectura BD protegida",
                                fontFamily = JetBrainsMono,
                                fontSize = 10.sp,
                                color = NexusTextSecondary
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(
                                onClick = { showFaultDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.65f)),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("client_report_fault_button")
                            ) {
                                Icon(Icons.Default.ReportProblem, null, tint = AccentAmber, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reportar Falla", fontSize = 10.sp, color = AccentAmber, fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = onLogout, modifier = Modifier.testTag("client_logout_button")) {
                                Icon(Icons.AutoMirrored.Filled.Logout, "Salir", tint = StatusDanger)
                            }
                        }
                    }
                    HorizontalDivider(color = NexusBorder)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
        ) {
            // Loyalty Progress Banner
            if (clientCustomer != null) {
                val pts = clientCustomer.loyaltyPoints
                val target = clientCustomer.loyaltyTarget.coerceAtLeast(1)
                Surface(
                    color = NexusCard,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Stars, null, tint = AccentAmber, modifier = Modifier.size(18.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Tus Puntos de Fidelidad: $pts/$target", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentAmber)
                            LinearProgressIndicator(
                                progress = { (pts.toFloat() / target.toFloat()).coerceIn(0f, 1f) },
                                color = AccentAmber,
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

            // Active Social Media Promos Carousel
            if (activeCampaigns.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(activeCampaigns, key = { it.id }) { camp ->
                        Surface(
                            color = AccentViolet.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, AccentViolet.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .width(270.dp)
                                .clickable {
                                    products.firstOrNull { it.id == camp.linkedProductId }?.let { onAddToCart(it) }
                                }
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Campaign, null, tint = AccentAmber, modifier = Modifier.size(15.dp))
                                    Text(camp.discountBadge, fontFamily = JetBrainsMono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AccentAmber)
                                }
                                Text(camp.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = NexusTextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(camp.message, fontSize = 11.sp, color = NexusTextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            // Search + Categories
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar en el catálogo...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    FilterChip(
                        selected = cat == selectedCategory,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accentColor.copy(alpha = 0.22f),
                            selectedLabelColor = accentColor
                        )
                    )
                }
            }

            // Product Grid with Thumbnails
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredProducts, key = { it.id }) { product ->
                    val qty = cartQtyMap[product.id] ?: 0
                    Surface(
                        color = if (qty > 0) NexusCardElevated else NexusCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(if (qty > 0) 1.5.dp else 1.dp, if (qty > 0) accentColor else NexusBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAddToCart(product) }
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProductThumbnail(product = product, accentColor = accentColor, size = 48.dp)
                                if (qty > 0) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(accentColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("$qty", fontFamily = JetBrainsMono, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NexusBg)
                                    }
                                }
                            }
                            Text(product.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = NexusTextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(product.unitLabel, fontSize = 11.sp, color = NexusTextSecondary, maxLines = 1)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column {
                                    Text(Formatters.usd(product.priceUsd), fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = accentColor)
                                    Text(Formatters.bs(product.priceUsd * config.exchangeRateBs), fontFamily = JetBrainsMono, fontSize = 10.sp, color = NexusTextSecondary)
                                }
                                Surface(
                                    color = accentColor.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f))
                                ) {
                                    Icon(Icons.Default.Add, "Agregar", tint = accentColor, modifier = Modifier.padding(6.dp).size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Client Cart Dock
            AnimatedVisibility(visible = cartItems.isNotEmpty()) {
                Surface(
                    color = NexusCardElevated,
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IconButton(onClick = onClearCart) {
                                Icon(Icons.Default.DeleteOutline, "Vaciar", tint = StatusDanger)
                            }
                            Column {
                                Text("$cartCount ítems • ${Formatters.usd(cartTotalUsd)}", fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = NexusTextPrimary)
                                Text(Formatters.bs(cartTotalUsd * config.exchangeRateBs), fontFamily = JetBrainsMono, fontSize = 12.sp, color = NexusTextSecondary)
                            }
                        }
                        Button(
                            onClick = { showCheckoutDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = NexusBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("client_checkout_button")
                        ) {
                            Icon(Icons.Default.ShoppingCartCheckout, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("PEDIR", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Client Checkout Dialog with Merchant Pago Móvil + Bank Selector + Google Maps
    if (showCheckoutDialog && cartItems.isNotEmpty()) {
        val merchantBank = VenezuelaBanksData.findByCode(config.merchantBankCode)
        var selectedBank by remember { mutableStateOf(merchantBank) }
        var referenceCode by remember { mutableStateOf("") }
        var address by remember { mutableStateOf("Av. Principal / Sector Centro") }
        var selectedLat by remember { mutableStateOf(sectors.firstOrNull()?.lat ?: 10.4910) }
        var selectedLng by remember { mutableStateOf(sectors.firstOrNull()?.lng ?: -66.8535) }
        val totalUsd = cartItems.sumOf { it.lineTotalUsd }
        val totalBs = totalUsd * config.exchangeRateBs

        AlertDialog(
            onDismissRequest = { showCheckoutDialog = false },
            containerColor = NexusCard,
            title = { Text("Confirmar Pedido & Pago Móvil", color = NexusTextPrimary, fontSize = 16.sp) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = AccentEmerald.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.AccountBalance, null, tint = AccentEmerald, modifier = Modifier.size(16.dp))
                                Text("Datos Pago Móvil Comercio", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = AccentEmerald)
                            }
                            Text("Banco: ${merchantBank.displayLabel}", fontFamily = JetBrainsMono, fontSize = 11.sp, color = NexusTextPrimary)
                            Text("RIF/CI: ${config.merchantDocumentId} • Tlf: ${config.merchantPagoMovilPhone}", fontFamily = JetBrainsMono, fontSize = 11.sp, color = NexusTextPrimary)
                            Text("Total: ${Formatters.usd(totalUsd)} / ${Formatters.bs(totalBs)}", fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AccentAmber)
                        }
                    }

                    Text("Tu Banco Emisor (Venezuela):", fontSize = 11.sp, color = NexusTextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(VenezuelaBanksData.BANKS, key = { it.code }) { bank ->
                            FilterChip(
                                selected = selectedBank.code == bank.code,
                                onClick = { selectedBank = bank },
                                label = { Text(bank.displayLabel, fontSize = 10.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = referenceCode,
                        onValueChange = { referenceCode = it },
                        label = { Text("Referencia Pago Móvil (mín. 4 dígitos)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Dirección de Entrega") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = {
                            GeoTrackingUtils.launchExternalGoogleMaps(context, selectedLat, selectedLng, address)
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Map, null, tint = AccentCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Abrir Zona en Google Maps", fontSize = 11.sp, color = AccentCyan, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = VenezuelaBanksData.isValidReference(referenceCode),
                    onClick = {
                        val payment = PaymentEntry(
                            methodCode = PaymentMethod.PAGO_MOVIL.code,
                            methodLabel = "${PaymentMethod.PAGO_MOVIL.displayName} (${selectedBank.shortName})",
                            amountUsd = totalUsd,
                            amountBs = totalBs,
                            referenceCode = referenceCode.trim(),
                            bankCode = selectedBank.code
                        )
                        onSubmitOrder(payment, address, selectedLat, selectedLng)
                        showCheckoutDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = NexusBg)
                ) {
                    Text("Enviar Pedido", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCheckoutDialog = false }) {
                    Text("Cancelar", color = NexusTextSecondary)
                }
            }
        )
    }

    // Client Order Receipt Confirmation
    lastCompletedTx?.let { tx ->
        AlertDialog(
            onDismissRequest = onDismissOrderReceipt,
            containerColor = NexusCard,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.CheckCircle, null, tint = StatusSuccess)
                    Text("Pedido ${tx.ticketNumber} Confirmado", color = NexusTextPrimary, fontSize = 16.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Gracias ${tx.customerName}. Tu pedido fue enviado al módulo de despacho.", fontSize = 12.sp, color = NexusTextSecondary)
                    Text("Total: ${Formatters.usd(tx.totalUsd)} (${Formatters.bs(tx.totalBs)})", fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, color = accentColor)
                }
            },
            confirmButton = {
                Button(
                    onClick = onDismissOrderReceipt,
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = NexusBg)
                ) {
                    Text("Aceptar", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Citizen / Client Fault Report Dialog (Restricted - No DB access)
    if (showFaultDialog && sectors.isNotEmpty()) {
        var selectedSector by remember { mutableStateOf(sectors.first()) }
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
            title = { Text("Reportar Falla / Solicitud Ciudadana", color = NexusTextPrimary, fontSize = 16.sp) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Sector / Municipio:", fontSize = 11.sp, color = NexusTextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(sectors, key = { it.id }) { sec ->
                            FilterChip(
                                selected = selectedSector.id == sec.id,
                                onClick = { selectedSector = sec },
                                label = { Text("${sec.zoneCode} • ${sec.name.take(14)}", fontSize = 10.sp) }
                            )
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("FALLA", "BASURA", "OBRA")) { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat, fontSize = 10.sp) }
                            )
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título de la falla *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Descripción y referencia") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                photoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PhotoCamera, null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (photoUri.isBlank()) "Foto" else "Foto OK", fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                GeoTrackingUtils.launchExternalGoogleMaps(context, selectedSector.lat, selectedSector.lng, selectedSector.name)
                            },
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
