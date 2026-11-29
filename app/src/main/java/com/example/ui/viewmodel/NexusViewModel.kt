package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppConfigEntity
import com.example.data.local.AuthResult
import com.example.data.local.CustomerEntity
import com.example.data.local.DemoDataSeeder
import com.example.data.local.InventoryItemEntity
import com.example.data.local.NexusOpsDatabase
import com.example.data.local.NexusRepository
import com.example.data.local.OperationOrderEntity
import com.example.data.local.ProductEntity
import com.example.data.local.ShiftEntity
import com.example.data.local.SupplyPurchaseEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.AppTab
import com.example.data.model.BusinessNiche
import com.example.data.model.CartItem
import com.example.data.model.DeliveryStatus
import com.example.data.model.JsonCodec
import com.example.data.model.OperationMode
import com.example.data.model.PaymentEntry
import com.example.data.model.PaymentMethod
import com.example.data.model.ShiftType
import com.example.data.model.UserRole
import com.example.data.model.WebhookLogEntry
import com.example.util.Formatters
import com.example.util.ReportPrintHelper
import com.example.util.WebhookClient
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class ShiftFinancialSummary(
    val grossSalesUsd: Double = 0.0,
    val grossSalesBs: Double = 0.0,
    val supplyExpensesUsd: Double = 0.0,
    val initialCashUsd: Double = 0.0,
    val netCashToDeliverUsd: Double = 0.0,
    val estimatedGrossProfitUsd: Double = 0.0,
    val paymentBreakdown: Map<PaymentMethod, Double> = emptyMap(),
    val transactionCount: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class NexusViewModel(application: Application) : AndroidViewModel(application) {

    private val db = NexusOpsDatabase.getInstance(application)
    private val repository = NexusRepository(db)

    private val _selectedTab = MutableStateFlow(AppTab.POS)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _isCitySmartOpen = MutableStateFlow(false)
    val isCitySmartOpen: StateFlow<Boolean> = _isCitySmartOpen.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Todos")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _selectedCustomerId = MutableStateFlow("cust_general")
    val selectedCustomerId: StateFlow<String> = _selectedCustomerId.asStateFlow()

    private val _operationMode = MutableStateFlow(OperationMode.PIPELINE)
    val operationMode: StateFlow<OperationMode> = _operationMode.asStateFlow()

    private val _lastCompletedTx = MutableStateFlow<TransactionEntity?>(null)
    val lastCompletedTx: StateFlow<TransactionEntity?> = _lastCompletedTx.asStateFlow()

    private val _webhookLogs = MutableStateFlow<List<WebhookLogEntry>>(emptyList())
    val webhookLogs: StateFlow<List<WebhookLogEntry>> = _webhookLogs.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    val liveClockText: StateFlow<String> = flow {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        while (true) {
            emit(sdf.format(Date()))
            delay(1000L)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "--:--:--")

    val config: StateFlow<AppConfigEntity> = repository.configFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, DemoDataSeeder.defaultConfig())
        .let { _ ->
            MutableStateFlow(DemoDataSeeder.defaultConfig()).also { out ->
                viewModelScope.launch {
                    repository.configFlow.collect { cfg ->
                        if (cfg != null) {
                            out.value = cfg
                        }
                    }
                }
            }
        }

    val users: StateFlow<List<UserAccountEntity>> = repository.usersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeUser: StateFlow<UserAccountEntity?> = combine(config, users) { cfg, list ->
        cfg.activeUserId?.let { uid -> list.firstOrNull { it.id == uid } }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeShift: StateFlow<ShiftEntity?> = repository.activeShiftFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val customers: StateFlow<List<CustomerEntity>> = repository.customersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val products: StateFlow<List<ProductEntity>> = config
        .flatMapLatest { cfg -> repository.observeProductsByNiche(cfg.activeNicheCode) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inventory: StateFlow<List<InventoryItemEntity>> = config
        .flatMapLatest { cfg -> repository.observeInventoryByNiche(cfg.activeNicheCode) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val shiftTransactions: StateFlow<List<TransactionEntity>> = activeShift
        .flatMapLatest { shift ->
            if (shift == null) flowOf(emptyList()) else repository.observeTransactionsByShift(shift.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val shiftPurchases: StateFlow<List<SupplyPurchaseEntity>> = activeShift
        .flatMapLatest { shift ->
            if (shift == null) flowOf(emptyList()) else repository.observePurchasesByShift(shift.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val operations: StateFlow<List<OperationOrderEntity>> = config
        .flatMapLatest { cfg -> repository.observeOperationsByNiche(cfg.activeNicheCode) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val financialSummary: StateFlow<ShiftFinancialSummary> = combine(
        activeShift,
        shiftTransactions,
        shiftPurchases
    ) { shift, txs, purchases ->
        val grossUsd = txs.sumOf { it.totalUsd }
        val grossBs = txs.sumOf { it.totalBs }
        val expenses = purchases.sumOf { it.totalCostUsd }
        val breakdown = Formatters.calculatePaymentBreakdown(txs)
        val cashUsdSales = breakdown[PaymentMethod.CASH_USD] ?: 0.0
        val initUsd = shift?.initialCashUsd ?: 0.0
        val netCash = initUsd + cashUsdSales - expenses
        ShiftFinancialSummary(
            grossSalesUsd = grossUsd,
            grossSalesBs = grossBs,
            supplyExpensesUsd = expenses,
            initialCashUsd = initUsd,
            netCashToDeliverUsd = netCash,
            estimatedGrossProfitUsd = grossUsd - expenses,
            paymentBreakdown = breakdown,
            transactionCount = txs.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ShiftFinancialSummary())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun registerUser(
        fullName: String,
        email: String,
        companyName: String,
        role: UserRole,
        niche: BusinessNiche,
        password: String
    ) {
        viewModelScope.launch {
            _authError.value = null
            when (val res = repository.registerUser(fullName, email, companyName, role, niche, password)) {
                is AuthResult.Success -> {
                    _operationMode.value = niche.defaultOperationMode
                    _snackbarEvents.tryEmit("Bienvenido ${res.user.fullName} • Espacio ${res.user.companyName}")
                }
                is AuthResult.Error -> _authError.value = res.message
            }
        }
    }

    fun loginUser(email: String, password: String) {
        viewModelScope.launch {
            _authError.value = null
            when (val res = repository.loginUser(email, password)) {
                is AuthResult.Success -> {
                    val niche = BusinessNiche.fromCode(res.user.nicheCode)
                    _operationMode.value = niche.defaultOperationMode
                    _snackbarEvents.tryEmit("Sesión iniciada: ${res.user.fullName}")
                }
                is AuthResult.Error -> _authError.value = res.message
            }
        }
    }

    fun quickLoginUser(userId: String) {
        viewModelScope.launch {
            _authError.value = null
            when (val res = repository.quickLoginUser(userId)) {
                is AuthResult.Success -> {
                    val niche = BusinessNiche.fromCode(res.user.nicheCode)
                    _operationMode.value = niche.defaultOperationMode
                    _snackbarEvents.tryEmit("Acceso rápido: ${res.user.fullName} (${res.user.role})")
                }
                is AuthResult.Error -> _authError.value = res.message
            }
        }
    }

    fun logoutUser() {
        viewModelScope.launch {
            repository.logoutUser()
            _isCitySmartOpen.value = false
            _cartItems.value = emptyList()
            _snackbarEvents.tryEmit("Sesión cerrada • Vuelve a autenticarte")
        }
    }

    fun setCitySmartOpen(open: Boolean) {
        _isCitySmartOpen.value = open
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(cat: String) {
        _selectedCategory.value = cat
    }

    fun setOperationMode(mode: OperationMode) {
        _operationMode.value = mode
    }

    fun selectCustomer(customerId: String) {
        _selectedCustomerId.value = customerId
    }

    fun switchNiche(niche: BusinessNiche) {
        viewModelScope.launch {
            repository.switchBusinessNiche(niche)
            _cartItems.value = emptyList()
            _selectedCategory.value = "Todos"
            _operationMode.value = niche.defaultOperationMode
            _snackbarEvents.tryEmit("Perfil activo: ${niche.defaultBusinessName}")
        }
    }

    fun openShift(
        shiftType: ShiftType,
        operatorName: String,
        initialCashUsd: Double,
        initialCashBs: Double,
        exchangeRateBs: Double,
        niche: BusinessNiche
    ) {
        viewModelScope.launch {
            repository.openShift(shiftType, operatorName, initialCashUsd, initialCashBs, exchangeRateBs, niche)
            _operationMode.value = niche.defaultOperationMode
            _snackbarEvents.tryEmit("Turno ${shiftType.label} abierto • Operador: $operatorName")
        }
    }

    fun updateExchangeRate(newRateBs: Double) {
        viewModelScope.launch {
            repository.updateExchangeRate(newRateBs)
            _snackbarEvents.tryEmit("Tasa actualizada: ${String.format(Locale.US, "%.2f", newRateBs)} Bs/$")
        }
    }

    fun addToCart(product: ProductEntity) {
        val current = _cartItems.value.toMutableList()
        val idx = current.indexOfFirst { it.productId == product.id }
        if (idx >= 0) {
            val item = current[idx]
            current[idx] = item.copy(quantity = item.quantity + 1)
        } else {
            current.add(
                CartItem(
                    productId = product.id,
                    sku = product.sku,
                    name = product.name,
                    category = product.category,
                    priceUsd = product.priceUsd,
                    quantity = 1,
                    recipe = JsonCodec.decodeRecipe(product.recipeJson),
                    requiresOperationsPipeline = product.requiresOperationsPipeline,
                    isServiceOrder = product.isServiceOrder
                )
            )
        }
        _cartItems.value = current
    }

    fun decrementCartItem(productId: String) {
        val current = _cartItems.value.toMutableList()
        val idx = current.indexOfFirst { it.productId == productId }
        if (idx >= 0) {
            val item = current[idx]
            if (item.quantity <= 1) {
                current.removeAt(idx)
            } else {
                current[idx] = item.copy(quantity = item.quantity - 1)
            }
            _cartItems.value = current
        }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }

    fun addOrUpdateCustomer(name: String, phone: String, email: String, notes: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val c = CustomerEntity(
                id = "cust_${UUID.randomUUID().toString().take(8)}",
                name = name.trim(),
                phone = phone.trim(),
                email = email.trim(),
                loyaltyPoints = 0,
                loyaltyTarget = 10,
                totalPurchases = 0,
                totalSpentUsd = 0.0,
                lastVisitAt = System.currentTimeMillis(),
                notes = notes.trim()
            )
            repository.upsertCustomer(c)
            _selectedCustomerId.value = c.id
            _snackbarEvents.tryEmit("Cliente ${c.name} registrado en CRM local")
        }
    }

    fun completeSale(
        payments: List<PaymentEntry>,
        discountUsd: Double,
        sendToDeliveryRoute: Boolean,
        deliveryAddress: String,
        deliveryLat: Double,
        deliveryLng: Double,
        redeemLoyaltyReward: Boolean
    ) {
        val shift = activeShift.value ?: return
        val cfg = config.value
        val items = _cartItems.value
        if (items.isEmpty()) return
        val customer = customers.value.firstOrNull { it.id == _selectedCustomerId.value }
            ?: DemoDataSeeder.seedCustomers().first()

        viewModelScope.launch {
            val tx = repository.completeSale(
                shift = shift,
                config = cfg,
                customer = customer,
                cartItems = items,
                payments = payments,
                discountUsd = discountUsd,
                sendToDeliveryRoute = sendToDeliveryRoute,
                deliveryAddress = deliveryAddress,
                deliveryLat = deliveryLat,
                deliveryLng = deliveryLng,
                redeemLoyaltyReward = redeemLoyaltyReward
            )
            _cartItems.value = emptyList()
            _lastCompletedTx.value = tx
            _snackbarEvents.tryEmit("Venta ${tx.ticketNumber} registrada • Stock descontado")

            // Asynchronous non-blocking webhook dispatch if configured
            if (cfg.webhookUrl.isNotBlank()) {
                val res = WebhookClient.sendSaleWebhook(cfg.webhookUrl, cfg.businessName, tx)
                repository.markTransactionSynced(tx.id, res.success)
                prependWebhookLog("VENTA ${tx.ticketNumber}", cfg.webhookUrl, res.statusCode, res.success, res.message)
            }
        }
    }

    fun dismissCompletedTxDialog() {
        _lastCompletedTx.value = null
    }

    fun recordSupplyPurchase(
        item: InventoryItemEntity,
        quantityAdded: Double,
        totalCostUsd: Double,
        supplierName: String,
        notes: String
    ) {
        val shift = activeShift.value ?: return
        viewModelScope.launch {
            repository.recordSupplyPurchase(
                shiftId = shift.id,
                nicheCode = config.value.activeNicheCode,
                inventoryItem = item,
                quantityAdded = quantityAdded,
                totalCostUsd = totalCostUsd,
                supplierName = supplierName,
                notes = notes
            )
            _snackbarEvents.tryEmit("Abastecido +$quantityAdded ${item.unit} de ${item.name}")
        }
    }

    fun addNewInventoryItem(
        sku: String,
        name: String,
        unit: String,
        initialStock: Double,
        minThreshold: Double,
        unitCostUsd: Double
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.upsertInventoryItem(
                InventoryItemEntity(
                    id = "inv_${UUID.randomUUID().toString().take(8)}",
                    nicheCode = config.value.activeNicheCode,
                    sku = sku.ifBlank { "INS-NEW" }.uppercase(Locale.ROOT),
                    name = name.trim(),
                    unit = unit,
                    currentStock = initialStock,
                    minThreshold = minThreshold,
                    unitCostUsd = unitCostUsd
                )
            )
            _snackbarEvents.tryEmit("Insumo $name agregado al inventario")
        }
    }

    fun advanceOperationStage(order: OperationOrderEntity) {
        viewModelScope.launch {
            val nextStage = (order.stage + 1).coerceAtMost(4)
            repository.updateOperationOrder(order.copy(stage = nextStage))
        }
    }

    fun advanceDeliveryStatus(order: OperationOrderEntity) {
        viewModelScope.launch {
            val current = DeliveryStatus.fromName(order.deliveryStatus)
            val next = current.next()
            val updatedStage = when (next) {
                DeliveryStatus.EN_LOCAL -> 1
                DeliveryStatus.ASIGNADO -> 2
                DeliveryStatus.EN_RUTA -> 3
                DeliveryStatus.ENTREGADO -> 4
            }
            repository.updateOperationOrder(
                order.copy(
                    mode = OperationMode.DELIVERY.name,
                    deliveryStatus = next.name,
                    stage = updatedStage
                )
            )
        }
    }

    fun updateOrderGpsAndDriver(
        order: OperationOrderEntity,
        driverName: String,
        addressLabel: String,
        lat: Double,
        lng: Double
    ) {
        viewModelScope.launch {
            repository.updateOperationOrder(
                order.copy(
                    mode = OperationMode.DELIVERY.name,
                    driverName = driverName.ifBlank { order.driverName },
                    addressLabel = addressLabel.ifBlank { order.addressLabel },
                    lat = lat,
                    lng = lng,
                    deliveryStatus = if (order.deliveryStatus == DeliveryStatus.EN_LOCAL.name) {
                        DeliveryStatus.ASIGNADO.name
                    } else {
                        order.deliveryStatus
                    }
                )
            )
            _snackbarEvents.tryEmit("Coordenadas GPS asignadas a ${order.ticketNumber}")
        }
    }

    fun updateConfigSettings(
        businessName: String,
        businessAddress: String,
        ownerPhone: String,
        webhookUrl: String,
        clientTemplate: String,
        shiftTemplate: String
    ) {
        viewModelScope.launch {
            val current = config.value
            val trimmedWebhook = webhookUrl.trim()
            val webhookValidation = if (trimmedWebhook.isNotBlank()) {
                WebhookClient.validateWebhookUrl(trimmedWebhook)
            } else {
                null
            }
            val safeWebhookUrl = when {
                trimmedWebhook.isBlank() -> ""
                webhookValidation?.isValid == true -> webhookValidation.normalizedUrl
                else -> current.webhookUrl
            }
            repository.updateConfig(
                current.copy(
                    businessName = businessName.trim().ifBlank { current.businessName },
                    businessAddress = businessAddress.trim(),
                    ownerPhone = ownerPhone.trim(),
                    webhookUrl = safeWebhookUrl,
                    clientReceiptTemplate = clientTemplate,
                    shiftCloseTemplate = shiftTemplate
                )
            )
            if (webhookValidation != null && !webhookValidation.isValid) {
                _snackbarEvents.tryEmit("Configuración guardada • Webhook rechazado: ${webhookValidation.errorMessage}")
            } else {
                _snackbarEvents.tryEmit("Configuración y plantillas guardadas localmente")
            }
        }
    }

    fun testWebhook(url: String) {
        viewModelScope.launch {
            val res = WebhookClient.sendTestPing(url, config.value.businessName, activeShift.value?.id)
            prependWebhookLog("TEST PING", url, res.statusCode, res.success, res.message)
            _snackbarEvents.tryEmit(
                if (res.success) "Webhook OK (${res.statusCode})" else "Webhook: ${res.message}"
            )
        }
    }

    fun closeShiftAndSync() {
        val shift = activeShift.value ?: return
        val summary = financialSummary.value
        val cfg = config.value
        viewModelScope.launch {
            val closed = repository.closeActiveShift()
            if (closed != null && cfg.webhookUrl.isNotBlank()) {
                val res = WebhookClient.sendShiftCloseWebhook(
                    url = cfg.webhookUrl,
                    businessName = cfg.businessName,
                    shift = closed,
                    grossSalesUsd = summary.grossSalesUsd,
                    expensesUsd = summary.supplyExpensesUsd,
                    netCashUsd = summary.netCashToDeliverUsd,
                    txCount = summary.transactionCount
                )
                prependWebhookLog("CIERRE ${closed.id}", cfg.webhookUrl, res.statusCode, res.success, res.message)
            }
            _cartItems.value = emptyList()
            _snackbarEvents.tryEmit("Turno ${shift.shiftType} cerrado y auditado")
        }
    }

    fun sendCurrentShiftCloseWhatsApp(context: Context) {
        val shift = activeShift.value
        val cfg = config.value
        val summary = financialSummary.value
        val turnoName = shift?.let { "${it.shiftType} (${it.operatorName})" } ?: "Sin turno"
        val message = Formatters.applyTemplate(
            template = cfg.shiftCloseTemplate,
            cliente = cfg.businessName,
            ticket = shift?.id ?: "TURNO-ACTIVO",
            totalUsd = summary.grossSalesUsd,
            totalBs = summary.grossSalesBs,
            turno = turnoName,
            netoUsd = summary.netCashToDeliverUsd
        )
        val launched = Formatters.launchWhatsApp(context, cfg.ownerPhone, message)
        if (!launched) {
            _snackbarEvents.tryEmit("No se encontró navegador o WhatsApp en el dispositivo")
        }
    }

    fun sendTransactionWhatsApp(context: Context, tx: TransactionEntity) {
        val cfg = config.value
        val shift = activeShift.value
        val customer = customers.value.firstOrNull { it.id == tx.customerId }
        val phone = customer?.phone?.takeIf { it.isNotBlank() } ?: cfg.ownerPhone
        val turnoLabel = shift?.let { "${it.shiftType} - ${it.operatorName}" } ?: tx.shiftId
        val msg = Formatters.applyTemplate(
            template = cfg.clientReceiptTemplate,
            cliente = tx.customerName,
            ticket = tx.ticketNumber,
            totalUsd = tx.totalUsd,
            totalBs = tx.totalBs,
            turno = turnoLabel,
            netoUsd = tx.totalUsd
        )
        val launched = Formatters.launchWhatsApp(context, phone, msg)
        if (!launched) {
            _snackbarEvents.tryEmit("No se encontró navegador o WhatsApp para abrir wa.me")
        }
    }

    fun printThermalTransaction(context: Context, tx: TransactionEntity) {
        val cfg = config.value
        val html = ReportPrintHelper.buildThermalTicketHtml(cfg.businessName, cfg.businessAddress, tx)
        ReportPrintHelper.printHtml(context, "Ticket_${tx.ticketNumber}", html, isThermal80mm = true)
    }

    fun printShiftAuditReport(context: Context, isThermal80mm: Boolean) {
        val shift = activeShift.value ?: return
        val cfg = config.value
        val html = ReportPrintHelper.buildFormalShiftReportHtml(
            businessName = cfg.businessName,
            businessAddress = cfg.businessAddress,
            shift = shift,
            transactions = shiftTransactions.value,
            purchases = shiftPurchases.value,
            isThermal80mm = isThermal80mm
        )
        ReportPrintHelper.printHtml(
            context,
            if (isThermal80mm) "Cuadre_80mm_${shift.id}" else "Auditoria_Carta_${shift.id}",
            html,
            isThermal80mm = isThermal80mm
        )
    }

    suspend fun buildExportCsv(): String? {
        val shift = activeShift.value ?: return null
        return Formatters.buildShiftCsv(
            shift = shift,
            businessName = config.value.businessName,
            transactions = shiftTransactions.value,
            purchases = shiftPurchases.value
        )
    }

    suspend fun exportJsonBackup(): String = repository.exportFullDatabaseJson()

    fun importJsonBackup(rawJson: String) {
        viewModelScope.launch {
            runCatching {
                repository.importFullDatabaseJson(rawJson)
            }.onSuccess { count ->
                _cartItems.value = emptyList()
                _snackbarEvents.tryEmit("Respaldo JSON restaurado ($count registros)")
            }.onFailure { err ->
                _snackbarEvents.tryEmit("Error importando JSON: ${err.localizedMessage}")
            }
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            repository.resetDemoKeepingEverythingClean()
            _cartItems.value = emptyList()
            _selectedCustomerId.value = "cust_general"
            _snackbarEvents.tryEmit("Demo restablecida con catálogo, clientes e inventario inicial")
        }
    }

    fun wipeAllData() {
        viewModelScope.launch {
            repository.wipeAllDataCompletely()
            _cartItems.value = emptyList()
            _selectedCustomerId.value = "cust_general"
            _snackbarEvents.tryEmit("Base de datos local borrada por completo")
        }
    }

    fun emitMessage(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    private fun prependWebhookLog(
        eventType: String,
        url: String,
        statusCode: Int,
        success: Boolean,
        message: String
    ) {
        val entry = WebhookLogEntry(
            id = UUID.randomUUID().toString(),
            eventType = eventType,
            url = url,
            statusCode = statusCode,
            success = success,
            message = message,
            timestamp = System.currentTimeMillis()
        )
        _webhookLogs.value = listOf(entry) + _webhookLogs.value.take(19)
    }
}
