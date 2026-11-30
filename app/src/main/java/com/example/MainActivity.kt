package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Inventory
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppTab
import com.example.data.model.BusinessNiche
import com.example.ui.components.CheckoutMultipagoSheet
import com.example.ui.components.CloseShiftAuditDialog
import com.example.ui.components.ExchangeRateDialog
import com.example.ui.components.LicenseGateDialog
import com.example.ui.components.NicheSwitcherDialog
import com.example.ui.components.PostSaleReceiptDialog
import com.example.ui.components.SocialHubSection
import com.example.ui.components.TopOperationalHeader
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ClientPortalScreen
import com.example.ui.screens.ConnectionsScreen
import com.example.ui.screens.OperationsScreen
import com.example.ui.screens.PosScreen
import com.example.ui.screens.ReconciliationScreen
import com.example.ui.screens.ShiftOpeningScreen
import com.example.ui.screens.StockScreen
import com.example.ui.screens.WorkerFieldScreen
import com.example.ui.screens.citysmart.CitySmartScreen
import com.example.ui.theme.NexusBg
import com.example.ui.theme.NexusCard
import com.example.ui.theme.NexusOpsTheme
import com.example.ui.theme.NexusTextPrimary
import com.example.ui.theme.NexusTextSecondary
import com.example.ui.viewmodel.NexusViewModel
import com.example.util.configureAppCheck
import com.example.util.ensureDefaultFirebaseApp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // STEP 1: Guarantee default FirebaseApp & configure Firebase App Check before UI/ViewModels
        ensureDefaultFirebaseApp(this)
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(NexusCard.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(NexusCard.toArgb())
        )
        setContent {
            NexusOpsProApp()
        }
    }
}

@Composable
fun NexusOpsProApp(vm: NexusViewModel = viewModel()) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val config by vm.config.collectAsStateWithLifecycle()
    val users by vm.users.collectAsStateWithLifecycle()
    val activeUser by vm.activeUser.collectAsStateWithLifecycle()
    val activeUserRole by vm.activeUserRole.collectAsStateWithLifecycle()
    val authError by vm.authError.collectAsStateWithLifecycle()
    val activeShift by vm.activeShift.collectAsStateWithLifecycle()
    val liveClock by vm.liveClockText.collectAsStateWithLifecycle()
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val isCitySmartOpen by vm.isCitySmartOpen.collectAsStateWithLifecycle()
    val products by vm.products.collectAsStateWithLifecycle()
    val inventory by vm.inventory.collectAsStateWithLifecycle()
    val customers by vm.customers.collectAsStateWithLifecycle()
    val selectedCustomerId by vm.selectedCustomerId.collectAsStateWithLifecycle()
    val cartItems by vm.cartItems.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by vm.selectedCategory.collectAsStateWithLifecycle()
    val operations by vm.operations.collectAsStateWithLifecycle()
    val operationMode by vm.operationMode.collectAsStateWithLifecycle()
    val shiftTransactions by vm.shiftTransactions.collectAsStateWithLifecycle()
    val shiftPurchases by vm.shiftPurchases.collectAsStateWithLifecycle()
    val financialSummary by vm.financialSummary.collectAsStateWithLifecycle()
    val lastCompletedTx by vm.lastCompletedTx.collectAsStateWithLifecycle()
    val webhookLogs by vm.webhookLogs.collectAsStateWithLifecycle()
    val socialCampaigns by vm.socialCampaigns.collectAsStateWithLifecycle()
    val socialAiState by vm.socialAiState.collectAsStateWithLifecycle()
    val municipalSectors by vm.municipalSectors.collectAsStateWithLifecycle()
    val municipalWorkers by vm.municipalWorkers.collectAsStateWithLifecycle()
    val municipalTasks by vm.municipalTasks.collectAsStateWithLifecycle()
    val centralSyncStatus by vm.centralSyncStatus.collectAsStateWithLifecycle()
    val isSyncingCentral by vm.isSyncingCentral.collectAsStateWithLifecycle()
    val facebookGraphResult by vm.facebookGraphResult.collectAsStateWithLifecycle()
    val isLoadingFacebook by vm.isLoadingFacebook.collectAsStateWithLifecycle()

    val currentNiche = BusinessNiche.fromCode(config.activeNicheCode)
    val accentColor = currentNiche.accentColor

    var showNicheSwitcher by remember { mutableStateOf(false) }
    var showRateEditor by remember { mutableStateOf(false) }
    var showCloseShiftDialog by remember { mutableStateOf(false) }
    var showCheckoutSheet by remember { mutableStateOf(false) }
    var showSocialHubDialog by remember { mutableStateOf(false) }
    var licenseDialogFeature by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        vm.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // SAF Launchers for CSV Export, JSON Export, and JSON Import
    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val csv = vm.buildExportCsv()
                if (csv != null) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(csv.toByteArray(Charsets.UTF_8))
                        }
                    }.onSuccess {
                        vm.emitMessage("Excel (.CSV) exportado exitosamente")
                    }.onFailure {
                        vm.emitMessage("Error guardando CSV: ${it.localizedMessage}")
                    }
                }
            }
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = vm.exportJsonBackup()
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                }.onSuccess {
                    vm.emitMessage("Respaldo JSON exportado")
                }.onFailure {
                    vm.emitMessage("Error exportando JSON: ${it.localizedMessage}")
                }
            }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }.onSuccess { raw ->
                    if (!raw.isNullOrBlank()) vm.importJsonBackup(raw)
                }.onFailure {
                    vm.emitMessage("Error leyendo archivo JSON")
                }
            }
        }
    }

    NexusOpsTheme(accentColor = accentColor) {
        if (activeUser == null) {
            AuthScreen(
                existingUsers = users,
                authError = authError,
                onClearError = vm::clearAuthError,
                onLogin = vm::loginUser,
                onRegister = vm::registerUser,
                onQuickLogin = vm::quickLoginUser
            )
        } else if (activeUserRole.isClientPortalOnly) {
            ClientPortalScreen(
                config = config,
                activeUser = activeUser!!,
                products = products,
                campaigns = socialCampaigns,
                customers = customers,
                sectors = municipalSectors,
                cartItems = cartItems,
                lastCompletedTx = lastCompletedTx,
                accentColor = accentColor,
                snackbarHostState = snackbarHostState,
                onLogout = vm::logoutUser,
                onAddToCart = vm::addToCart,
                onClearCart = vm::clearCart,
                onSubmitOrder = vm::submitClientPortalOrder,
                onDismissOrderReceipt = vm::dismissCompletedTxDialog,
                onSubmitFaultReport = vm::submitRestrictedFieldFaultReport
            )
        } else if (activeUserRole.isFieldOnly) {
            WorkerFieldScreen(
                activeUser = activeUser!!,
                liveClockText = liveClock,
                sectors = municipalSectors,
                workers = municipalWorkers,
                tasks = municipalTasks,
                snackbarHostState = snackbarHostState,
                onLogout = vm::logoutUser,
                onWorkerCheckIn = vm::updateWorkerSelfCheckIn,
                onUpdateTaskProgress = vm::updateWorkerTaskProgress,
                onSubmitFaultReport = vm::submitRestrictedFieldFaultReport,
                activeStateId = config.activeStateId,
                activeMunicipalityId = config.activeMunicipalityId,
                centralSyncStatus = centralSyncStatus,
                isSyncingCentral = isSyncingCentral,
                onSyncTerritory = vm::syncWorkerTerritory,
                onSyncCentralServer = { vm.pushTelemetryToCentralServer("WORKER_MANUAL_SYNC") },
                onNotify = vm::emitMessage
            )
        } else if (activeShift == null) {
            // Mandatory Shift Opening Gate (only for POS / Admin / Mayor roles)
            ShiftOpeningScreen(
                config = config,
                activeUser = activeUser,
                liveClockText = liveClock,
                onLogout = vm::logoutUser,
                onOpenShift = { shiftType, operator, cashUsd, cashBs, rate, niche ->
                    vm.openShift(shiftType, operator, cashUsd, cashBs, rate, niche)
                },
                onOpenCitySmartPilot = { vm.setCitySmartOpen(true) },
                showCitySmartButton = activeUserRole.canAccessCitySmartFull
            )
        } else if (isCitySmartOpen && activeUserRole.canAccessCitySmartFull) {
            CitySmartScreen(
                onExitCitySmart = { vm.setCitySmartOpen(false) }
            )
        } else {
            // Handle back navigation from secondary tabs back to POS
            if (selectedTab != AppTab.POS) {
                BackHandler {
                    vm.selectTab(AppTab.POS)
                }
            }

            Scaffold(
                containerColor = NexusBg,
                contentWindowInsets = WindowInsets(0.dp),
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopOperationalHeader(
                        config = config,
                        activeShift = activeShift,
                        liveClockText = liveClock,
                        niche = currentNiche,
                        onOpenNicheSwitcher = { showNicheSwitcher = true },
                        onOpenRateEditor = { showRateEditor = true },
                        onOpenCloseShift = { showCloseShiftDialog = true },
                        onOpenCitySmart = { vm.setCitySmartOpen(true) },
                        showCitySmartButton = activeUserRole.canAccessCitySmartFull
                    )
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = NexusCard,
                        contentColor = NexusTextPrimary,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = tab == selectedTab
                            val icon = when (tab) {
                                AppTab.POS -> if (selected) Icons.Filled.PointOfSale else Icons.Outlined.PointOfSale
                                AppTab.STOCK -> if (selected) Icons.Filled.Inventory else Icons.Outlined.Inventory
                                AppTab.OPERATIONS -> if (selected) Icons.Filled.LocalShipping else Icons.Outlined.LocalShipping
                                AppTab.RECONCILIATION -> if (selected) Icons.Filled.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
                                AppTab.CONNECTIONS -> if (selected) Icons.Filled.Hub else Icons.Outlined.Hub
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                icon = { Icon(icon, contentDescription = tab.label) },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = accentColor,
                                    selectedTextColor = accentColor,
                                    indicatorColor = accentColor.copy(alpha = 0.16f),
                                    unselectedIconColor = NexusTextSecondary,
                                    unselectedTextColor = NexusTextSecondary
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (selectedTab) {
                        AppTab.POS -> PosScreen(
                            products = products,
                            inventory = inventory,
                            customers = customers,
                            selectedCustomerId = selectedCustomerId,
                            cartItems = cartItems,
                            searchQuery = searchQuery,
                            selectedCategory = selectedCategory,
                            exchangeRateBs = config.exchangeRateBs,
                            accentColor = accentColor,
                            onSearchChange = vm::setSearchQuery,
                            onCategoryChange = vm::setSelectedCategory,
                            onSelectCustomer = vm::selectCustomer,
                            onAddCustomer = vm::addOrUpdateCustomer,
                            onAddToCart = vm::addToCart,
                            onClearCart = vm::clearCart,
                            onOpenCheckout = { showCheckoutSheet = true },
                            onUpdateProductThumbnail = vm::updateProductThumbnail,
                            canEditThumbnails = activeUserRole.canSellPos,
                            onOpenSocialHub = { showSocialHubDialog = true }
                        )

                        AppTab.STOCK -> StockScreen(
                            inventory = inventory,
                            products = products,
                            shiftPurchases = shiftPurchases,
                            accentColor = accentColor,
                            onRecordPurchase = vm::recordSupplyPurchase,
                            onAddNewInventoryItem = vm::addNewInventoryItem
                        )

                        AppTab.OPERATIONS -> OperationsScreen(
                            niche = currentNiche,
                            operations = operations,
                            operationMode = operationMode,
                            onModeChange = vm::setOperationMode,
                            onAdvanceStage = vm::advanceOperationStage,
                            onAdvanceDelivery = vm::advanceDeliveryStatus,
                            onUpdateGpsAndDriver = vm::updateOrderGpsAndDriver,
                            onNotify = vm::emitMessage
                        )

                        AppTab.RECONCILIATION -> ReconciliationScreen(
                            businessName = config.businessName,
                            activeShift = activeShift,
                            summary = financialSummary,
                            transactions = shiftTransactions,
                            accentColor = accentColor,
                            onExportCsv = {
                                val fileName = "Cuadre_${activeShift?.id ?: "Turno"}.csv"
                                exportCsvLauncher.launch(fileName)
                            },
                            onPrintReport = { isThermal ->
                                vm.printShiftAuditReport(context, isThermal)
                            }
                        )

                        AppTab.CONNECTIONS -> ConnectionsScreen(
                            config = config,
                            activeUser = activeUser,
                            currentNiche = currentNiche,
                            webhookLogs = webhookLogs,
                            onLogout = vm::logoutUser,
                            onSwitchNiche = vm::switchNiche,
                            onSaveConfig = vm::updateConfigSettings,
                            onForceSendShiftWhatsApp = { vm.sendCurrentShiftCloseWhatsApp(context) },
                            onTestWebhook = vm::testWebhook,
                            onExportJsonBackup = {
                                exportJsonLauncher.launch("NexusOpsPro_Backup.json")
                            },
                            onImportJsonBackup = {
                                importJsonLauncher.launch(arrayOf("application/json", "*/*"))
                            },
                            onResetDemo = vm::resetDemoData,
                            onWipeAll = vm::wipeAllData,
                            onOpenCitySmart = { vm.setCitySmartOpen(true) },
                            activeRole = activeUserRole,
                            socialCampaigns = socialCampaigns,
                            products = products,
                            socialAiState = socialAiState,
                            onSaveMerchantBanking = vm::saveMerchantBanking,
                            onSaveSocialHandles = vm::saveSocialHandles,
                            onUpsertSocialCampaign = vm::upsertSocialCampaign,
                            onToggleSocialCampaign = vm::toggleSocialCampaign,
                            onDeleteSocialCampaign = vm::deleteSocialCampaign,
                            onShareSocialCampaign = { campaign -> vm.shareSocialCampaign(context, campaign) },
                            onGenerateSocialAiCopy = vm::generateSocialCopyWithAi,
                            onClearSocialAiState = vm::clearSocialAiState,
                            onRequireProLicense = { feat -> licenseDialogFeature = feat },
                            facebookResult = facebookGraphResult,
                            isFetchingFacebook = isLoadingFacebook,
                            onFetchFacebookGraph = vm::queryFacebookGraphApi
                        )
                    }
                }
            }
        }

        // Modals & Sheets
        if (showNicheSwitcher) {
            NicheSwitcherDialog(
                currentNiche = currentNiche,
                onSelectNiche = vm::switchNiche,
                onDismiss = { showNicheSwitcher = false },
                showCitySmartOption = activeUserRole.canAccessCitySmartFull,
                onOpenCitySmart = { vm.setCitySmartOpen(true) }
            )
        }

        if (showRateEditor) {
            ExchangeRateDialog(
                currentRate = config.exchangeRateBs,
                accentColor = accentColor,
                onConfirm = vm::updateExchangeRate,
                onDismiss = { showRateEditor = false }
            )
        }

        if (showCloseShiftDialog && activeShift != null) {
            CloseShiftAuditDialog(
                shift = activeShift!!,
                summary = financialSummary,
                onSendWhatsApp = { vm.sendCurrentShiftCloseWhatsApp(context) },
                onPrintReport = { vm.printShiftAuditReport(context, isThermal80mm = false) },
                onConfirmClose = vm::closeShiftAndSync,
                onDismiss = { showCloseShiftDialog = false }
            )
        }

        if (showCheckoutSheet && cartItems.isNotEmpty()) {
            val activeCust = customers.firstOrNull { it.id == selectedCustomerId }
                ?: customers.first()
            CheckoutMultipagoSheet(
                cartItems = cartItems,
                customer = activeCust,
                exchangeRateBs = config.exchangeRateBs,
                accentColor = accentColor,
                onIncrement = { item ->
                    products.firstOrNull { it.id == item.productId }?.let { vm.addToCart(it) }
                },
                onDecrement = vm::decrementCartItem,
                onClearCart = vm::clearCart,
                onConfirmSale = { payments, discountUsd, delivery, addr, lat, lng, redeem ->
                    vm.completeSale(payments, discountUsd, delivery, addr, lat, lng, redeem)
                },
                onDismiss = { showCheckoutSheet = false },
                config = config
            )
        }

        if (showSocialHubDialog) {
            AlertDialog(
                onDismissRequest = { showSocialHubDialog = false },
                containerColor = NexusBg,
                title = { Text("Redes Sociales & Promos", color = NexusTextPrimary) },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        SocialHubSection(
                            config = config,
                            campaigns = socialCampaigns,
                            products = products,
                            socialAiState = socialAiState,
                            accentColor = accentColor,
                            onSaveHandles = vm::saveSocialHandles,
                            onCreateCampaign = vm::upsertSocialCampaign,
                            onToggleCampaign = vm::toggleSocialCampaign,
                            onDeleteCampaign = vm::deleteSocialCampaign,
                            onShareCampaign = { campaign -> vm.shareSocialCampaign(context, campaign) },
                            onGenerateAiCopy = vm::generateSocialCopyWithAi,
                            onClearAiState = vm::clearSocialAiState,
                            onRequireProLicense = { feat -> licenseDialogFeature = feat },
                            facebookResult = facebookGraphResult,
                            isFetchingFacebook = isLoadingFacebook,
                            onFetchFacebookGraph = vm::queryFacebookGraphApi
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showSocialHubDialog = false }) {
                        Text("Cerrar", color = accentColor, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        licenseDialogFeature?.let { feature ->
            LicenseGateDialog(
                featureName = feature,
                onActivate = vm::activateProLicense,
                onDismiss = { licenseDialogFeature = null }
            )
        }

        if (!activeUserRole.isClientPortalOnly) {
            lastCompletedTx?.let { completedTx ->
                PostSaleReceiptDialog(
                    transaction = completedTx,
                    accentColor = accentColor,
                    onSendWhatsApp = { vm.sendTransactionWhatsApp(context, completedTx) },
                    onPrintThermal = { vm.printThermalTransaction(context, completedTx) },
                    onDismiss = vm::dismissCompletedTxDialog
                )
            }
        }
    }
}
