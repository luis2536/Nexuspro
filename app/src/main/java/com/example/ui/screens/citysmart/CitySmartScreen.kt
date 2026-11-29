package com.example.ui.screens.citysmart

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NexusBg
import com.example.ui.theme.NexusBorder
import com.example.ui.theme.NexusCard
import com.example.ui.theme.NexusTextPrimary
import com.example.ui.theme.NexusTextSecondary
import com.example.ui.viewmodel.CitySmartTab
import com.example.ui.viewmodel.CitySmartViewModel
import java.util.Locale

@Composable
fun CitySmartScreen(
    onExitCitySmart: () -> Unit,
    vm: CitySmartViewModel = viewModel()
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val selectedSubTab by vm.selectedSubTab.collectAsStateWithLifecycle()
    val isMayorMode by vm.isMayorMode.collectAsStateWithLifecycle()
    val selectedSectorId by vm.selectedSectorId.collectAsStateWithLifecycle()
    val config by vm.config.collectAsStateWithLifecycle()
    val sectors by vm.sectors.collectAsStateWithLifecycle()
    val workers by vm.workers.collectAsStateWithLifecycle()
    val tasks by vm.tasks.collectAsStateWithLifecycle()
    val payroll by vm.payrollRecords.collectAsStateWithLifecycle()
    val warehouse by vm.warehouseItems.collectAsStateWithLifecycle()
    val aiState by vm.aiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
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

    Scaffold(
        containerColor = NexusBg,
        contentWindowInsets = WindowInsets(0.dp),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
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
                            .padding(horizontal = 8.dp, vertical = 8.dp),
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
                                    text = "CITY SMART • ALCALDÍA",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AccentCyan,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Tasa ${String.format(Locale.US, "%.2f", config.exchangeRateBs)} Bs/$ • ${sectors.size} Sectores",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 10.sp,
                                    color = NexusTextSecondary
                                )
                            }
                        }

                        // Mayor vs Field Worker Mode Switcher
                        Surface(
                            onClick = { vm.setMayorMode(!isMayorMode) },
                            color = if (isMayorMode) AccentCyan.copy(alpha = 0.16f) else AccentAmber.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (isMayorMode) AccentCyan else AccentAmber),
                            modifier = Modifier.testTag("city_smart_persona_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (isMayorMode) Icons.Default.AccountBalance else Icons.Default.Engineering,
                                    contentDescription = "Cambiar vista Alcalde o Trabajador",
                                    tint = if (isMayorMode) AccentCyan else AccentAmber,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (isMayorMode) "Vista Alcalde" else "Vista Campo",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isMayorMode) AccentCyan else AccentAmber
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = NexusBorder)
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = NexusCard,
                contentColor = NexusTextPrimary,
                windowInsets = WindowInsets.navigationBars
            ) {
                CitySmartTab.entries.forEach { tab ->
                    val selected = tab == selectedSubTab
                    val icon = when (tab) {
                        CitySmartTab.MAP -> Icons.Default.Map
                        CitySmartTab.STAFF_PAYROLL -> Icons.Default.Groups
                        CitySmartTab.WORKS_WAREHOUSE -> Icons.Default.Engineering
                        CitySmartTab.STATS -> Icons.Default.BarChart
                        CitySmartTab.AI_AGENTS -> Icons.Default.Psychology
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = { vm.selectSubTab(tab) },
                        icon = { Icon(icon, contentDescription = tab.label) },
                        label = {
                            Text(
                                text = tab.label,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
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
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(NexusBg)
        ) {
            when (selectedSubTab) {
                CitySmartTab.MAP -> CitySmartMapTab(
                    sectors = sectors,
                    workers = workers,
                    selectedSectorId = selectedSectorId,
                    onSelectSector = vm::selectSector,
                    onUpdateSectorReportAndWaste = vm::updateSectorReportAndWaste,
                    onAddSector = vm::addMunicipalSector,
                    onSendSectorWhatsApp = { sec -> vm.sendSectorBriefingWhatsApp(context, sec) }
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

                CitySmartTab.STATS -> CitySmartStatsTab(
                    sectors = sectors,
                    workers = workers,
                    tasks = tasks,
                    payroll = payroll,
                    warehouse = warehouse,
                    exchangeRateBs = config.exchangeRateBs
                )

                CitySmartTab.AI_AGENTS -> CitySmartAiAgentsTab(
                    aiState = aiState,
                    sectors = sectors,
                    onRunAgent = vm::runAutonomousAgent,
                    onRunStructuredPlan = vm::runStructuredActionPlan,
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
    }
}
