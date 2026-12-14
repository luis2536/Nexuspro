package com.example.ui.screens.citysmart

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ViewSidebar
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ai.MunicipalAiUiState
import com.example.data.local.AppConfigEntity
import com.example.data.local.MunicipalAlertEntity
import com.example.data.local.MunicipalDepartmentEntity
import com.example.data.local.MunicipalOrdinanceEntity
import com.example.data.local.MunicipalPayrollEntity
import com.example.data.local.MunicipalSectorEntity
import com.example.data.local.MunicipalTaskEntity
import com.example.data.local.MunicipalTreasuryEntryEntity
import com.example.data.local.MunicipalWarehouseEntity
import com.example.data.local.MunicipalWorkerEntity
import com.example.ui.components.LicenseGateDialog
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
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
import com.example.ui.viewmodel.CitySmartTab
import com.example.ui.viewmodel.CitySmartViewModel
import com.example.util.MunicipalDecisionSummary
import com.example.util.MunicipalNotificationHelper
import java.util.Locale

@Composable
fun CitySmartScreen(
    uidKey: String = "default",
    onOpenAiStudio: () -> Unit = {},
    onExitCitySmart: () -> Unit,
    vm: CitySmartViewModel = viewModel(key = "city_smart_$uidKey")
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val selectedSubTab by vm.selectedSubTab.collectAsStateWithLifecycle()
    val isMultiWindowEnabled by vm.isMultiWindowEnabled.collectAsStateWithLifecycle()
    val secondaryPaneTab by vm.secondaryPaneTab.collectAsStateWithLifecycle()
    val isMayorMode by vm.isMayorMode.collectAsStateWithLifecycle()
    val selectedSectorId by vm.selectedSectorId.collectAsStateWithLifecycle()
    val autoWatchEnabled by vm.autoWatchEnabled.collectAsStateWithLifecycle()
    val config by vm.config.collectAsStateWithLifecycle()
    val sectors by vm.sectors.collectAsStateWithLifecycle()
    val workers by vm.workers.collectAsStateWithLifecycle()
    val tasks by vm.tasks.collectAsStateWithLifecycle()
    val payroll by vm.payrollRecords.collectAsStateWithLifecycle()
    val warehouse by vm.warehouseItems.collectAsStateWithLifecycle()
    val departments by vm.departments.collectAsStateWithLifecycle()
    val treasury by vm.treasuryEntries.collectAsStateWithLifecycle()
    val ordinances by vm.ordinances.collectAsStateWithLifecycle()
    val alerts by vm.alerts.collectAsStateWithLifecycle()
    val decisionSummary by vm.decisionSummary.collectAsStateWithLifecycle()
    val aiState by vm.aiState.collectAsStateWithLifecycle()
    val centralSyncStatus by vm.centralSyncStatus.collectAsStateWithLifecycle()
    val isSyncingCentral by vm.isSyncingCentral.collectAsStateWithLifecycle()
    val isFirebaseReady = remember { vm.isFirebaseAiReady() }

    val activeState = com.example.data.model.VenezuelaTerritoryData.findState(config.activeStateId)
    val activeMun = com.example.data.model.VenezuelaTerritoryData.findMunicipality(activeState.id, config.activeMunicipalityId)
    val activeTerritoryLabel = "${activeMun.name}, Edo. ${activeState.name}"

    var decisionsSubMode by remember { mutableIntStateOf(0) }
    var licenseDialogForFeature by remember { mutableStateOf<String?>(null) }
    val unackAlertsCount = alerts.count { !it.isAcknowledged }

    LaunchedEffect(Unit) {
        MunicipalNotificationHelper.ensureChannel(context)
        vm.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    BackHandler {
        if (selectedSubTab != CitySmartTab.MAP) {
            vm.selectSubTab(CitySmartTab.MAP)
        } else {
            onExitCitySmart()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 720.dp
        val showDualPane = isMultiWindowEnabled || isWideScreen

        Scaffold(
            containerColor = NexusBg,
            contentWindowInsets = WindowInsets(0.dp),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                CitySmartTopHeader(
                    config = config,
                    sectorsCount = sectors.size,
                    decisionSummary = decisionSummary,
                    unackAlertsCount = unackAlertsCount,
                    isMayorMode = isMayorMode,
                    isMultiWindowEnabled = showDualPane,
                    onExitCitySmart = onExitCitySmart,
                    onOpenAiStudio = onOpenAiStudio,
                    onToggleMayorMode = { vm.setMayorMode(!isMayorMode) },
                    onToggleMultiWindow = {
                        vm.setMultiWindowEnabled(!isMultiWindowEnabled)
                    },
                    onOpenAlarms = {
                        decisionsSubMode = 1
                        if (showDualPane && secondaryPaneTab == CitySmartTab.DECISIONS_AI) {
                            vm.selectSecondaryPaneTab(CitySmartTab.DECISIONS_AI)
                        } else {
                            vm.selectSubTab(CitySmartTab.DECISIONS_AI)
                        }
                    }
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(
                        containerColor = NexusCard,
                        contentColor = NexusTextPrimary,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        CitySmartTab.entries.forEach { tab ->
                            val selected = tab == selectedSubTab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { vm.selectSubTab(tab) },
                                icon = { Icon(tabIcon(tab), contentDescription = tab.label) },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontSize = 10.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = AccentCyan,
                                    selectedTextColor = AccentCyan,
                                    indicatorColor = AccentCyan.copy(alpha = 0.16f),
                                    unselectedIconColor = NexusTextSecondary,
                                    unselectedTextColor = NexusTextSecondary
                                ),
                                modifier = Modifier.testTag("city_tab_${tab.name}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(NexusBg)
            ) {
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = NexusCard,
                        contentColor = NexusTextPrimary
                    ) {
                        CitySmartTab.entries.forEach { tab ->
                            val selected = tab == selectedSubTab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectSubTab(tab) },
                                icon = { Icon(tabIcon(tab), contentDescription = tab.label) },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontSize = 10.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = AccentCyan,
                                    selectedTextColor = AccentCyan,
                                    indicatorColor = AccentCyan.copy(alpha = 0.16f),
                                    unselectedIconColor = NexusTextSecondary,
                                    unselectedTextColor = NexusTextSecondary
                                ),
                                modifier = Modifier.testTag("city_rail_${tab.name}")
                            )
                        }
                    }
                    VerticalDivider(color = NexusBorder)
                }

                if (showDualPane) {
                    val effectiveSecondaryTab = if (secondaryPaneTab == selectedSubTab) {
                        if (selectedSubTab == CitySmartTab.DECISIONS_AI) CitySmartTab.MAP else CitySmartTab.DECISIONS_AI
                    } else {
                        secondaryPaneTab
                    }

                    if (isWideScreen) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                CitySmartPaneContent(
                                    tab = selectedSubTab,
                                    decisionsSubMode = decisionsSubMode,
                                    onChangeDecisionsSubMode = { decisionsSubMode = it },
                                    vm = vm,
                                    selectedSectorId = selectedSectorId,
                                    isMayorMode = isMayorMode,
                                    autoWatchEnabled = autoWatchEnabled,
                                    config = config,
                                    sectors = sectors,
                                    workers = workers,
                                    tasks = tasks,
                                    payroll = payroll,
                                    warehouse = warehouse,
                                    departments = departments,
                                    treasury = treasury,
                                    ordinances = ordinances,
                                    alerts = alerts,
                                    decisionSummary = decisionSummary,
                                    aiState = aiState,
                                    activeTerritoryLabel = activeTerritoryLabel,
                                    isFirebaseReady = isFirebaseReady,
                                    centralSyncStatus = centralSyncStatus,
                                    isSyncingCentral = isSyncingCentral,
                                    onRequireProLicense = { feat -> licenseDialogForFeature = feat }
                                )
                            }
                            VerticalDivider(color = AccentCyan.copy(alpha = 0.45f), thickness = 1.5.dp)
                            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                SecondaryPaneSwitcher(
                                    primaryTab = selectedSubTab,
                                    activeSecondaryTab = effectiveSecondaryTab,
                                    onSelectSecondary = vm::selectSecondaryPaneTab
                                )
                                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                    CitySmartPaneContent(
                                        tab = effectiveSecondaryTab,
                                        decisionsSubMode = decisionsSubMode,
                                        onChangeDecisionsSubMode = { decisionsSubMode = it },
                                        vm = vm,
                                        selectedSectorId = selectedSectorId,
                                        isMayorMode = isMayorMode,
                                        autoWatchEnabled = autoWatchEnabled,
                                        config = config,
                                        sectors = sectors,
                                        workers = workers,
                                        tasks = tasks,
                                        payroll = payroll,
                                        warehouse = warehouse,
                                        departments = departments,
                                        treasury = treasury,
                                        ordinances = ordinances,
                                        alerts = alerts,
                                        decisionSummary = decisionSummary,
                                        aiState = aiState,
                                        activeTerritoryLabel = activeTerritoryLabel,
                                        isFirebaseReady = isFirebaseReady,
                                        centralSyncStatus = centralSyncStatus,
                                        isSyncingCentral = isSyncingCentral,
                                        onRequireProLicense = { feat -> licenseDialogForFeature = feat }
                                    )
                                }
                            }
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                CitySmartPaneContent(
                                    tab = selectedSubTab,
                                    decisionsSubMode = decisionsSubMode,
                                    onChangeDecisionsSubMode = { decisionsSubMode = it },
                                    vm = vm,
                                    selectedSectorId = selectedSectorId,
                                    isMayorMode = isMayorMode,
                                    autoWatchEnabled = autoWatchEnabled,
                                    config = config,
                                    sectors = sectors,
                                    workers = workers,
                                    tasks = tasks,
                                    payroll = payroll,
                                    warehouse = warehouse,
                                    departments = departments,
                                    treasury = treasury,
                                    ordinances = ordinances,
                                    alerts = alerts,
                                    decisionSummary = decisionSummary,
                                    aiState = aiState,
                                    activeTerritoryLabel = activeTerritoryLabel,
                                    isFirebaseReady = isFirebaseReady,
                                    centralSyncStatus = centralSyncStatus,
                                    isSyncingCentral = isSyncingCentral,
                                    onRequireProLicense = { feat -> licenseDialogForFeature = feat }
                                )
                            }
                            HorizontalDivider(color = AccentCyan.copy(alpha = 0.6f), thickness = 2.dp)
                            Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                SecondaryPaneSwitcher(
                                    primaryTab = selectedSubTab,
                                    activeSecondaryTab = effectiveSecondaryTab,
                                    onSelectSecondary = vm::selectSecondaryPaneTab
                                )
                                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                    CitySmartPaneContent(
                                        tab = effectiveSecondaryTab,
                                        decisionsSubMode = decisionsSubMode,
                                        onChangeDecisionsSubMode = { decisionsSubMode = it },
                                        vm = vm,
                                        selectedSectorId = selectedSectorId,
                                        isMayorMode = isMayorMode,
                                        autoWatchEnabled = autoWatchEnabled,
                                        config = config,
                                        sectors = sectors,
                                        workers = workers,
                                        tasks = tasks,
                                        payroll = payroll,
                                        warehouse = warehouse,
                                        departments = departments,
                                        treasury = treasury,
                                        ordinances = ordinances,
                                        alerts = alerts,
                                        decisionSummary = decisionSummary,
                                        aiState = aiState,
                                        activeTerritoryLabel = activeTerritoryLabel,
                                        isFirebaseReady = isFirebaseReady,
                                        centralSyncStatus = centralSyncStatus,
                                        isSyncingCentral = isSyncingCentral,
                                        onRequireProLicense = { feat -> licenseDialogForFeature = feat }
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize()) {
                        CitySmartPaneContent(
                            tab = selectedSubTab,
                            decisionsSubMode = decisionsSubMode,
                            onChangeDecisionsSubMode = { decisionsSubMode = it },
                            vm = vm,
                            selectedSectorId = selectedSectorId,
                            isMayorMode = isMayorMode,
                            autoWatchEnabled = autoWatchEnabled,
                            config = config,
                            sectors = sectors,
                            workers = workers,
                            tasks = tasks,
                            payroll = payroll,
                            warehouse = warehouse,
                            departments = departments,
                            treasury = treasury,
                            ordinances = ordinances,
                            alerts = alerts,
                            decisionSummary = decisionSummary,
                            aiState = aiState,
                            activeTerritoryLabel = activeTerritoryLabel,
                            isFirebaseReady = isFirebaseReady,
                            centralSyncStatus = centralSyncStatus,
                            isSyncingCentral = isSyncingCentral,
                            onRequireProLicense = { feat -> licenseDialogForFeature = feat }
                        )
                    }
                }
            }
        }

        licenseDialogForFeature?.let { feature ->
            LicenseGateDialog(
                featureName = feature,
                onActivate = vm::activateProLicense,
                onDismiss = { licenseDialogForFeature = null }
            )
        }
    }
}

@Composable
private fun CitySmartTopHeader(
    config: AppConfigEntity,
    sectorsCount: Int,
    decisionSummary: MunicipalDecisionSummary,
    unackAlertsCount: Int,
    isMayorMode: Boolean,
    isMultiWindowEnabled: Boolean,
    onExitCitySmart: () -> Unit,
    onOpenAiStudio: () -> Unit,
    onToggleMayorMode: () -> Unit,
    onToggleMultiWindow: () -> Unit,
    onOpenAlarms: () -> Unit
) {
    Surface(
        color = NexusCard,
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(
                        onClick = onExitCitySmart,
                        modifier = Modifier.testTag("exit_city_smart_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver a Nexus Ops POS",
                            tint = NexusTextPrimary
                        )
                    }
                    Column {
                        Text(
                            text = "CITY SMART • ALCALDÍA LOPPM",
                            style = MaterialTheme.typography.titleSmall,
                            color = AccentCyan,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Salud ${decisionSummary.healthScore}/100 (${decisionSummary.healthGrade}) • $sectorsCount Sectores • ${String.format(Locale.US, "%.2f", config.exchangeRateBs)} Bs/$",
                            fontFamily = JetBrainsMono,
                            fontSize = 10.sp,
                            color = NexusTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    onClick = onToggleMayorMode,
                    color = if (isMayorMode) AccentCyan.copy(alpha = 0.16f) else AccentAmber.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (isMayorMode) AccentCyan else AccentAmber),
                    modifier = Modifier.testTag("city_smart_persona_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isMayorMode) Icons.Default.AccountBalance else Icons.Default.Engineering,
                            contentDescription = "Cambiar vista Alcalde o Campo",
                            tint = if (isMayorMode) AccentCyan else AccentAmber,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isMayorMode) "Alcalde" else "Campo",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isMayorMode) AccentCyan else AccentAmber
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onOpenAlarms,
                    color = if (unackAlertsCount > 0) StatusDanger.copy(alpha = 0.16f) else StatusSuccess.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (unackAlertsCount > 0) StatusDanger else StatusSuccess),
                    modifier = Modifier.testTag("city_smart_alarms_shortcut")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.NotificationsActive,
                            contentDescription = "Abrir Alarmas",
                            tint = if (unackAlertsCount > 0) StatusDanger else StatusSuccess,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Alarmas: $unackAlertsCount",
                            fontFamily = JetBrainsMono,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (unackAlertsCount > 0) StatusDanger else StatusSuccess
                        )
                    }
                }

                Surface(
                    onClick = onToggleMultiWindow,
                    color = if (isMultiWindowEnabled) AccentViolet.copy(alpha = 0.2f) else NexusCardElevated,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (isMultiWindowEnabled) AccentViolet else NexusBorder),
                    modifier = Modifier.testTag("city_smart_multi_window_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ViewSidebar,
                            contentDescription = "Activar Multi-Ventana",
                            tint = if (isMultiWindowEnabled) AccentViolet else NexusTextSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (isMultiWindowEnabled) "Multi-Vista ON" else "Multi-Vista",
                            fontFamily = JetBrainsMono,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isMultiWindowEnabled) AccentViolet else NexusTextPrimary
                        )
                    }
                }

                Surface(
                    onClick = onOpenAiStudio,
                    color = AccentViolet.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, AccentViolet.copy(alpha = 0.7f)),
                    modifier = Modifier.testTag("city_smart_ai_studio_shortcut")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = "Estudio IA",
                            tint = AccentViolet,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Estudio IA",
                            fontFamily = JetBrainsMono,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentViolet
                        )
                    }
                }

                Spacer(Modifier.weight(1f))
                Text(
                    text = decisionSummary.fiscal.fiscalHealthLabel,
                    fontFamily = JetBrainsMono,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentCyan
                )
            }
            HorizontalDivider(color = NexusBorder)
        }
    }
}

@Composable
private fun SecondaryPaneSwitcher(
    primaryTab: CitySmartTab,
    activeSecondaryTab: CitySmartTab,
    onSelectSecondary: (CitySmartTab) -> Unit
) {
    Surface(color = NexusCardElevated, modifier = Modifier.fillMaxWidth()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                Text(
                    text = "VENTANA 2:",
                    fontFamily = JetBrainsMono,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentViolet
                )
            }
            items(CitySmartTab.entries.filter { it != primaryTab }) { tab ->
                FilterChip(
                    selected = tab == activeSecondaryTab,
                    onClick = { onSelectSecondary(tab) },
                    label = { Text(tab.label, fontSize = 10.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AccentViolet.copy(alpha = 0.22f),
                        selectedLabelColor = AccentViolet
                    ),
                    modifier = Modifier.testTag("secondary_pane_tab_${tab.name}")
                )
            }
        }
    }
}

@Composable
private fun CitySmartPaneContent(
    tab: CitySmartTab,
    decisionsSubMode: Int,
    onChangeDecisionsSubMode: (Int) -> Unit,
    vm: CitySmartViewModel,
    selectedSectorId: String?,
    isMayorMode: Boolean,
    autoWatchEnabled: Boolean,
    config: AppConfigEntity,
    sectors: List<MunicipalSectorEntity>,
    workers: List<MunicipalWorkerEntity>,
    tasks: List<MunicipalTaskEntity>,
    payroll: List<MunicipalPayrollEntity>,
    warehouse: List<MunicipalWarehouseEntity>,
    departments: List<MunicipalDepartmentEntity>,
    treasury: List<MunicipalTreasuryEntryEntity>,
    ordinances: List<MunicipalOrdinanceEntity>,
    alerts: List<MunicipalAlertEntity>,
    decisionSummary: MunicipalDecisionSummary,
    aiState: MunicipalAiUiState,
    activeTerritoryLabel: String,
    isFirebaseReady: Boolean,
    centralSyncStatus: String,
    isSyncingCentral: Boolean,
    onRequireProLicense: (String) -> Unit
) {
    val context = LocalContext.current
    when (tab) {
        CitySmartTab.MAP -> CitySmartMapTab(
            sectors = sectors,
            workers = workers,
            selectedSectorId = selectedSectorId,
            onSelectSector = vm::selectSector,
            onUpdateSectorReportAndWaste = vm::updateSectorReportAndWaste,
            onAddSector = vm::addMunicipalSector,
            onSendSectorWhatsApp = { sec -> vm.sendSectorBriefingWhatsApp(context, sec) },
            activeGovLevel = config.activeGovLevel,
            activeStateId = config.activeStateId,
            activeMunicipalityId = config.activeMunicipalityId,
            isProLicensed = true,
            centralSyncStatus = centralSyncStatus,
            isSyncingCentral = isSyncingCentral,
            onSyncCentralServer = { vm.syncWithCentralServer("ADMIN_CITY_SMART") },
            onSelectTerritoryScope = vm::setGovernmentScope,
            onRequestProLicense = onRequireProLicense
        )

        CitySmartTab.LOPPM_DEPT -> CitySmartLoppmTab(
            departments = departments,
            treasuryEntries = treasury,
            ordinances = ordinances,
            sectors = sectors,
            fiscal = decisionSummary.fiscal,
            exchangeRateBs = config.exchangeRateBs,
            onUpdateDepartment = vm::updateDepartmentMetrics,
            onAddTreasuryEntry = vm::addTreasuryEntry,
            onAddOrdinance = vm::addOrdinanceOrControlDoc,
            onToggleOrdinanceStatus = vm::toggleOrdinanceStatus
        )

        CitySmartTab.STAFF_PAYROLL -> CitySmartStaffPayrollTab(
            sectors = sectors,
            workers = workers,
            payrollRecords = payroll,
            exchangeRateBs = config.exchangeRateBs,
            isMayorMode = isMayorMode,
            onWorkerCheckIn = vm::updateWorkerFieldCheckIn,
            onAddWorker = vm::addMunicipalWorker,
            onSettlePayroll = vm::settleWorkerPayroll
        )

        CitySmartTab.WORKS_WAREHOUSE -> CitySmartWorksWarehouseTab(
            sectors = sectors,
            tasks = tasks,
            warehouseItems = warehouse,
            onCreateTask = vm::createMunicipalTask,
            onUpdateTaskExecution = vm::updateTaskExecution,
            onAddWarehouseItem = vm::addOrAdjustWarehouseItem,
            onDispatchWarehouse = vm::dispatchWarehouseQuantity
        )

        CitySmartTab.DECISIONS_AI -> CitySmartDecisionsTab(
            subMode = decisionsSubMode,
            onChangeSubMode = onChangeDecisionsSubMode,
            decisionSummary = decisionSummary,
            sectors = sectors,
            tasks = tasks,
            alerts = alerts,
            autoWatchEnabled = autoWatchEnabled,
            aiState = aiState,
            activeTerritoryLabel = activeTerritoryLabel,
            isFirebaseReady = isFirebaseReady,
            onToggleAutoWatch = vm::setAutoWatchEnabled,
            onRunAutoAlarmAudit = { sendPush -> vm.runAutoAlarmAudit(context, sendPush) },
            onCreateManualAlarm = { sev, sec, title, msg ->
                vm.createManualAlarmAndPush(context, sev, sec, title, msg)
            },
            onAcknowledgeAlert = vm::acknowledgeAlert,
            onJumpToSectorOnMap = { secId ->
                vm.selectSector(secId)
                vm.selectSubTab(CitySmartTab.MAP)
            },
            onRunAgent = { agentType, customQ ->
                vm.runAutonomousAgent(agentType, customQ)
            },
            onRunStructuredPlan = {
                vm.runStructuredActionPlan()
            },
            onAnalyzeFieldPhoto = { uri, sec, notes ->
                vm.analyzeFieldPhotoUri(context, uri, sec, notes)
            },
            onExecuteRecommendation = vm::applyStructuredRecommendationToTasks,
            onCreateOrderFromPhoto = { cat, sec, title, desc, crew, prio, uri ->
                vm.createMunicipalTask(
                    category = cat,
                    sector = sec,
                    title = title,
                    description = desc,
                    assignedCrew = crew,
                    priority = prio,
                    hoursLogged = 1.0,
                    budgetUsd = 0.0,
                    householdsAffected = 50,
                    photoUri = uri
                )
            },
            onPublishAiPauta = { title, body, sector ->
                vm.createMunicipalTask(
                    category = "PAUTA",
                    sector = sector,
                    title = title,
                    description = body,
                    assignedCrew = "Despacho Alcaldía + IA",
                    priority = "ALTA",
                    hoursLogged = 1.0,
                    budgetUsd = 0.0,
                    householdsAffected = sector.householdsCensused,
                    photoUri = ""
                )
            }
        )
    }
}

private fun tabIcon(tab: CitySmartTab) = when (tab) {
    CitySmartTab.MAP -> Icons.Default.Map
    CitySmartTab.LOPPM_DEPT -> Icons.Default.Gavel
    CitySmartTab.STAFF_PAYROLL -> Icons.Default.Groups
    CitySmartTab.WORKS_WAREHOUSE -> Icons.Default.Engineering
    CitySmartTab.DECISIONS_AI -> Icons.Default.Psychology
}
