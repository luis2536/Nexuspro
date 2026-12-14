package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiActionRecommendation
import com.example.data.ai.CitySmartAiRepository
import com.example.data.ai.MunicipalAgentType
import com.example.data.ai.MunicipalAiUiState
import com.example.data.local.AppConfigEntity
import com.example.data.local.DemoDataSeeder
import com.example.data.local.MunicipalAlertEntity
import com.example.data.local.MunicipalDepartmentEntity
import com.example.data.local.MunicipalOrdinanceEntity
import com.example.data.local.MunicipalPayrollEntity
import com.example.data.local.MunicipalSectorEntity
import com.example.data.local.MunicipalTaskEntity
import com.example.data.local.MunicipalTreasuryEntryEntity
import com.example.data.local.MunicipalWarehouseEntity
import com.example.data.local.MunicipalWorkerEntity
import com.example.data.local.NexusOpsDatabase
import com.example.data.local.NexusRepository
import com.example.data.model.GovernmentLevel
import com.example.data.model.VenezuelaMunicipality
import com.example.data.model.VenezuelaState
import com.example.data.model.VenezuelaTerritoryData
import com.example.data.remote.FirestoreSyncRepository
import com.example.util.CentralServerSyncEngine
import com.example.util.Formatters
import com.example.util.MunicipalAnalyticsEngine
import com.example.util.MunicipalDecisionSummary
import com.example.util.MunicipalNotificationHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.UUID

private const val TAG = "CitySmartVM"

enum class CitySmartTab(val label: String) {
    MAP("Mapa"),
    LOPPM_DEPT("Ley"),
    STAFF_PAYROLL("Equipo"),
    WORKS_WAREHOUSE("Obras"),
    DECISIONS_AI("IA")
}

class CitySmartViewModel(application: Application) : AndroidViewModel(application) {

    private val db = NexusOpsDatabase.getInstance(application)
    private val repository = NexusRepository(db)
    private val aiRepository = CitySmartAiRepository(application)
    private val firestoreSync = FirestoreSyncRepository(application)
    private var activeAiJob: Job? = null

    private val _selectedSubTab = MutableStateFlow(CitySmartTab.MAP)
    val selectedSubTab: StateFlow<CitySmartTab> = _selectedSubTab.asStateFlow()

    private val _isMultiWindowEnabled = MutableStateFlow(false)
    val isMultiWindowEnabled: StateFlow<Boolean> = _isMultiWindowEnabled.asStateFlow()

    private val _secondaryPaneTab = MutableStateFlow(CitySmartTab.DECISIONS_AI)
    val secondaryPaneTab: StateFlow<CitySmartTab> = _secondaryPaneTab.asStateFlow()

    private val _isMayorMode = MutableStateFlow(true)
    val isMayorMode: StateFlow<Boolean> = _isMayorMode.asStateFlow()

    private val _selectedSectorId = MutableStateFlow<String?>(null)
    val selectedSectorId: StateFlow<String?> = _selectedSectorId.asStateFlow()

    private val _aiState = MutableStateFlow<MunicipalAiUiState>(MunicipalAiUiState.Idle)
    val aiState: StateFlow<MunicipalAiUiState> = _aiState.asStateFlow()

    private val _autoWatchEnabled = MutableStateFlow(true)
    val autoWatchEnabled: StateFlow<Boolean> = _autoWatchEnabled.asStateFlow()

    private val _centralSyncStatus = MutableStateFlow("Listo • Room local + Servidor Central")
    val centralSyncStatus: StateFlow<String> = _centralSyncStatus.asStateFlow()

    private val _isSyncingCentral = MutableStateFlow(false)
    val isSyncingCentral: StateFlow<Boolean> = _isSyncingCentral.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 10)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    fun isFirebaseAiReady(): Boolean = aiRepository.ensureFirebaseAppReady()

    val config: StateFlow<AppConfigEntity> = repository.configFlow
        .map { it ?: DemoDataSeeder.defaultConfig() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DemoDataSeeder.defaultConfig())

    val sectors: StateFlow<List<MunicipalSectorEntity>> = repository.municipalSectorsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workers: StateFlow<List<MunicipalWorkerEntity>> = repository.municipalWorkersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<MunicipalTaskEntity>> = repository.municipalTasksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val payrollRecords: StateFlow<List<MunicipalPayrollEntity>> = repository.municipalPayrollFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val warehouseItems: StateFlow<List<MunicipalWarehouseEntity>> = repository.municipalWarehouseFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val departments: StateFlow<List<MunicipalDepartmentEntity>> = repository.municipalDepartmentsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val treasuryEntries: StateFlow<List<MunicipalTreasuryEntryEntity>> = repository.municipalTreasuryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ordinances: StateFlow<List<MunicipalOrdinanceEntity>> = repository.municipalOrdinancesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val alerts: StateFlow<List<MunicipalAlertEntity>> = repository.municipalAlertsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val decisionSummary: StateFlow<MunicipalDecisionSummary> = combine(
        sectors,
        workers,
        tasks,
        payrollRecords,
        warehouseItems,
        departments,
        treasuryEntries,
        config
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        val secList = arr[0] as List<MunicipalSectorEntity>
        @Suppress("UNCHECKED_CAST")
        val wrkList = arr[1] as List<MunicipalWorkerEntity>
        @Suppress("UNCHECKED_CAST")
        val tskList = arr[2] as List<MunicipalTaskEntity>
        @Suppress("UNCHECKED_CAST")
        val payList = arr[3] as List<MunicipalPayrollEntity>
        @Suppress("UNCHECKED_CAST")
        val whList = arr[4] as List<MunicipalWarehouseEntity>
        @Suppress("UNCHECKED_CAST")
        val deptList = arr[5] as List<MunicipalDepartmentEntity>
        @Suppress("UNCHECKED_CAST")
        val trsList = arr[6] as List<MunicipalTreasuryEntryEntity>
        val cfg = arr[7] as AppConfigEntity
        MunicipalAnalyticsEngine.computeDecisionSummary(
            sectors = secList,
            workers = wrkList,
            tasks = tskList,
            payroll = payList,
            warehouse = whList,
            departments = deptList,
            treasury = trsList,
            exchangeRateBs = cfg.exchangeRateBs
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        MunicipalAnalyticsEngine.computeDecisionSummary(
            emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), 45.5
        )
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectSubTab(tab: CitySmartTab) {
        _selectedSubTab.value = tab
    }

    fun setMultiWindowEnabled(enabled: Boolean) {
        _isMultiWindowEnabled.value = enabled
        if (enabled && _secondaryPaneTab.value == _selectedSubTab.value) {
            _secondaryPaneTab.value = if (_selectedSubTab.value == CitySmartTab.DECISIONS_AI) {
                CitySmartTab.MAP
            } else {
                CitySmartTab.DECISIONS_AI
            }
        }
    }

    fun selectSecondaryPaneTab(tab: CitySmartTab) {
        _secondaryPaneTab.value = tab
    }

    fun setMayorMode(isMayor: Boolean) {
        _isMayorMode.value = isMayor
    }

    fun setAutoWatchEnabled(enabled: Boolean) {
        _autoWatchEnabled.value = enabled
    }

    fun selectSector(sectorId: String?) {
        _selectedSectorId.value = sectorId
    }

    fun activateProLicense(code: String, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val ok = repository.activateLicense(code)
            if (ok) {
                _snackbarEvents.tryEmit("Licencia Nexus Pro activada • Despacho Multi-Nivel desbloqueado")
            } else {
                _snackbarEvents.tryEmit("Código de licencia inválido")
            }
            onResult(ok)
        }
    }

    fun setGovernmentScope(
        level: GovernmentLevel,
        state: VenezuelaState,
        municipality: VenezuelaMunicipality
    ) {
        viewModelScope.launch {
            val sector = repository.syncTerritoryJurisdictionSectors(level.code, state, municipality)
            _selectedSectorId.value = sector.id
            _snackbarEvents.tryEmit("Territorio validado: ${level.label} • ${municipality.name}, ${state.name} (4 subsectores)")
            syncCentralServerInternal("ADMIN_TERRITORY_SYNC")
        }
    }

    fun syncWithCentralServer(nodeType: String = "ADMIN_CITY_SMART") {
        viewModelScope.launch {
            syncCentralServerInternal(nodeType)
        }
    }

    private suspend fun syncCentralServerInternal(nodeType: String) {
        _isSyncingCentral.value = true
        val cfg = config.value
        val state = VenezuelaTerritoryData.findState(cfg.activeStateId)
        val municipality = VenezuelaTerritoryData.findMunicipality(state.id, cfg.activeMunicipalityId)
        val govLevel = GovernmentLevel.fromCode(cfg.activeGovLevel)
        val payload = CentralServerSyncEngine.buildCentralSyncPayload(
            nodeType = nodeType,
            operatorName = govLevel.label,
            businessName = cfg.businessName,
            govLevel = govLevel,
            state = state,
            municipality = municipality,
            sectors = sectors.value,
            workers = workers.value,
            tasks = tasks.value
        )
        val res = CentralServerSyncEngine.pushTelemetryToCentralServer(cfg.webhookUrl, payload)
        val cloudSuffix = if (firestoreSync.currentUidOrNull() != null) {
            val count = firestoreSync.syncWorkspaceSnapshot(
                sectors = sectors.value,
                tasks = tasks.value,
                campaigns = emptyList()
            ).getOrNull()
            if (count != null) " • Cloud Firestore ($count docs)" else ""
        } else {
            ""
        }
        val combinedMsg = "${res.message}$cloudSuffix"
        _centralSyncStatus.value = combinedMsg
        _isSyncingCentral.value = false
        _snackbarEvents.tryEmit(combinedMsg)
    }

    fun updateSectorReportAndWaste(
        sector: MunicipalSectorEntity,
        reportTitle: String,
        reportBody: String,
        authorName: String,
        wasteStatus: String,
        wasteProgressPct: Int
    ) {
        viewModelScope.launch {
            val updated = sector.copy(
                latestReportTitle = reportTitle.trim().ifBlank { sector.latestReportTitle },
                latestReportBody = reportBody.trim().ifBlank { sector.latestReportBody },
                latestReportBy = authorName.trim().ifBlank { sector.supervisorName },
                latestReportUpdatedAt = System.currentTimeMillis(),
                wasteStatus = wasteStatus,
                wasteProgressPct = wasteProgressPct.coerceIn(0, 100)
            )
            repository.upsertMunicipalSector(updated)
            if (firestoreSync.currentUidOrNull() != null) {
                firestoreSync.syncSector(updated)
            }
            _snackbarEvents.tryEmit("Reporte y aseo de ${sector.name} actualizados")
        }
    }

    fun addMunicipalSector(
        zoneCode: String,
        name: String,
        supervisorName: String,
        supervisorPhone: String,
        personnelBreakdown: String,
        residenceAreasSummary: String,
        totalWorkers: Int,
        householdsCensused: Int,
        lat: Double,
        lng: Double
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val newSector = MunicipalSectorEntity(
                id = "sec_${UUID.randomUUID().toString().take(8)}",
                zoneCode = zoneCode.trim().ifBlank { "SEC-NEW" }.uppercase(Locale.ROOT),
                name = name.trim(),
                lat = lat,
                lng = lng,
                supervisorName = supervisorName.trim().ifBlank { "Supervisor Asignado" },
                supervisorPhone = supervisorPhone.trim(),
                personnelBreakdown = personnelBreakdown.trim().ifBlank { "Cuadrilla Mixta Municipal" },
                residenceAreasSummary = residenceAreasSummary.trim().ifBlank { "Personal local del sector" },
                totalWorkers = totalWorkers.coerceAtLeast(1),
                activeWorkersNow = totalWorkers.coerceAtLeast(1),
                wasteSchedule = "Diario 06:00 AM",
                wasteStatus = "PENDIENTE",
                wasteProgressPct = 0,
                householdsCensused = householdsCensused.coerceAtLeast(0),
                housingUnitsImproved = 0,
                activeWorksCount = 0,
                openFaultsCount = 0,
                latestReportTitle = "Sector incorporado a City Smart",
                latestReportBody = "Zona registrada para monitoreo GPS, censo y despacho municipal.",
                latestReportBy = supervisorName.trim().ifBlank { "Despacho Alcaldía" },
                latestReportUpdatedAt = now
            )
            repository.upsertMunicipalSector(newSector)
            if (firestoreSync.currentUidOrNull() != null) {
                firestoreSync.syncSector(newSector)
            }
            _selectedSectorId.value = newSector.id
            _snackbarEvents.tryEmit("Sector ${newSector.name} agregado al mapa municipal")
        }
    }

    fun updateWorkerFieldCheckIn(
        worker: MunicipalWorkerEntity,
        newStatus: String,
        additionalHours: Double,
        newLat: Double,
        newLng: Double,
        note: String
    ) {
        viewModelScope.launch {
            val updated = worker.copy(
                workStatus = newStatus,
                hoursWorkedPeriod = (worker.hoursWorkedPeriod + additionalHours).coerceAtLeast(0.0),
                lat = newLat,
                lng = newLng,
                lastCheckInAt = System.currentTimeMillis(),
                lastNote = note.trim().ifBlank { worker.lastNote }
            )
            repository.upsertMunicipalWorker(updated)
            _snackbarEvents.tryEmit("Estado de ${worker.fullName}: $newStatus (+${String.format(Locale.US, "%.1f", additionalHours)}h)")
        }
    }

    fun addMunicipalWorker(
        fullName: String,
        cedula: String,
        phone: String,
        roleType: String,
        sector: MunicipalSectorEntity,
        residenceAddress: String,
        hourlyRateUsd: Double
    ) {
        if (fullName.isBlank()) return
        viewModelScope.launch {
            val worker = MunicipalWorkerEntity(
                id = "wrk_${UUID.randomUUID().toString().take(8)}",
                fullName = fullName.trim(),
                cedula = cedula.trim().ifBlank { "V-00.000.000" },
                phone = phone.trim(),
                roleType = roleType,
                sectorId = sector.id,
                sectorName = sector.name,
                residenceAddress = residenceAddress.trim().ifBlank { "Sector ${sector.name}" },
                workStatus = "EN_CAMPO",
                hoursWorkedPeriod = 8.0,
                hourlyRateUsd = hourlyRateUsd.coerceAtLeast(1.0),
                lat = sector.lat + 0.0008,
                lng = sector.lng - 0.0006,
                lastCheckInAt = System.currentTimeMillis(),
                lastNote = "Alta operativa en ${sector.name}"
            )
            repository.upsertMunicipalWorker(worker)
            repository.upsertMunicipalSector(
                sector.copy(
                    totalWorkers = sector.totalWorkers + 1,
                    activeWorkersNow = sector.activeWorkersNow + 1
                )
            )
            _snackbarEvents.tryEmit("Trabajador ${worker.fullName} asignado a ${sector.name}")
        }
    }

    fun settleWorkerPayroll(
        worker: MunicipalWorkerEntity,
        paymentMethod: String,
        referenceCode: String
    ) {
        val hours = worker.hoursWorkedPeriod
        if (hours <= 0.0) {
            _snackbarEvents.tryEmit("${worker.fullName} no tiene horas pendientes por liquidar")
            return
        }
        viewModelScope.launch {
            val rate = config.value.exchangeRateBs
            val amountUsd = hours * worker.hourlyRateUsd
            val amountBs = amountUsd * rate
            val record = MunicipalPayrollEntity(
                id = "pay_${UUID.randomUUID().toString().take(8)}",
                workerId = worker.id,
                workerName = worker.fullName,
                roleType = worker.roleType,
                sectorName = worker.sectorName,
                periodLabel = "Liquidación Turno/Quincena",
                hoursPaid = hours,
                amountUsd = amountUsd,
                amountBs = amountBs,
                exchangeRate = rate,
                paymentMethod = paymentMethod,
                referenceCode = referenceCode.trim().ifBlank { "NOM-${System.currentTimeMillis().toString().takeLast(6)}" },
                paidAt = System.currentTimeMillis()
            )
            repository.recordMunicipalPayroll(record)
            repository.upsertMunicipalWorker(
                worker.copy(
                    hoursWorkedPeriod = 0.0,
                    lastNote = "Nómina liquidada (${Formatters.usd(amountUsd)}) • Ref ${record.referenceCode}"
                )
            )
            _snackbarEvents.tryEmit("Nómina pagada a ${worker.fullName}: ${Formatters.usd(amountUsd)}")
        }
    }

    fun createMunicipalTask(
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
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val task = MunicipalTaskEntity(
                id = "tsk_${UUID.randomUUID().toString().take(8)}",
                category = category,
                sectorId = sector.id,
                sectorName = sector.name,
                title = title.trim(),
                description = description.trim(),
                assignedSupervisor = sector.supervisorName,
                assignedCrew = assignedCrew.trim().ifBlank { "Cuadrilla ${sector.zoneCode}" },
                priority = priority,
                status = if (category == "PAUTA") "COMPLETADO" else "REPORTADO",
                progressPct = if (category == "PAUTA") 100 else 15,
                hoursLogged = hoursLogged.coerceAtLeast(0.0),
                budgetUsd = budgetUsd.coerceAtLeast(0.0),
                householdsAffected = householdsAffected.coerceAtLeast(0),
                lat = sector.lat + 0.0005,
                lng = sector.lng + 0.0005,
                photoUri = photoUri,
                createdAt = now,
                updatedAt = now
            )
            repository.upsertMunicipalTask(task)

            val updatedSector = when (category) {
                "FALLA" -> sector.copy(openFaultsCount = sector.openFaultsCount + 1)
                "OBRA" -> sector.copy(activeWorksCount = sector.activeWorksCount + 1)
                "VIVIENDA_CENSO" -> sector.copy(
                    householdsCensused = sector.householdsCensused + householdsAffected.coerceAtLeast(1)
                )
                "PAUTA" -> sector.copy(
                    latestReportTitle = task.title,
                    latestReportBody = task.description.ifBlank { task.title },
                    latestReportBy = "Despacho Alcaldía",
                    latestReportUpdatedAt = now
                )
                else -> sector
            }
            repository.upsertMunicipalSector(updatedSector)
            if (firestoreSync.currentUidOrNull() != null) {
                firestoreSync.syncTask(task)
                firestoreSync.syncSector(updatedSector)
            }
            _snackbarEvents.tryEmit("Registro $category guardado en ${sector.name}")
        }
    }

    fun updateTaskExecution(
        task: MunicipalTaskEntity,
        nextStatus: String,
        progressPct: Int,
        additionalHours: Double,
        photoUri: String = task.photoUri
    ) {
        viewModelScope.launch {
            val updated = task.copy(
                status = nextStatus,
                progressPct = progressPct.coerceIn(0, 100),
                hoursLogged = (task.hoursLogged + additionalHours).coerceAtLeast(0.0),
                photoUri = photoUri
            )
            repository.upsertMunicipalTask(updated)
            if (firestoreSync.currentUidOrNull() != null) {
                firestoreSync.syncTask(updated)
            }
            _snackbarEvents.tryEmit("${task.title}: $progressPct% ($nextStatus)")
        }
    }

    fun addOrAdjustWarehouseItem(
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
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.upsertMunicipalWarehouseItem(
                MunicipalWarehouseEntity(
                    id = "wh_${UUID.randomUUID().toString().take(8)}",
                    sku = sku.trim().ifBlank { "ALM-NEW" }.uppercase(Locale.ROOT),
                    name = name.trim(),
                    category = category,
                    unit = unit.trim().ifBlank { "UNIDAD" }.uppercase(Locale.ROOT),
                    quantity = quantity.coerceAtLeast(0.0),
                    minThreshold = minThreshold.coerceAtLeast(1.0),
                    unitValueUsd = unitValueUsd.coerceAtLeast(0.0),
                    warehouseZone = warehouseZone.trim().ifBlank { "Almacén Central" },
                    photoUri = photoUri,
                    lastAuditNote = auditNote.trim(),
                    updatedAt = System.currentTimeMillis()
                )
            )
            _snackbarEvents.tryEmit("Insumo $name registrado en Almacén Municipal")
        }
    }

    fun dispatchWarehouseQuantity(item: MunicipalWarehouseEntity, delta: Double, note: String) {
        viewModelScope.launch {
            val nextQty = (item.quantity + delta).coerceAtLeast(0.0)
            repository.upsertMunicipalWarehouseItem(
                item.copy(
                    quantity = nextQty,
                    lastAuditNote = note.trim().ifBlank { item.lastAuditNote }
                )
            )
            _snackbarEvents.tryEmit("Stock ${item.name}: $nextQty ${item.unit}")
        }
    }

    // --- LOPPM Departments, Hacienda, Ordinances & Alarms ---

    fun updateDepartmentMetrics(
        dept: MunicipalDepartmentEntity,
        kpiScorePct: Int,
        additionalExecutedUsd: Double,
        operationalStatus: String
    ) {
        viewModelScope.launch {
            val updated = dept.copy(
                kpiScorePct = kpiScorePct.coerceIn(0, 100),
                executedBudgetUsd = (dept.executedBudgetUsd + additionalExecutedUsd).coerceAtLeast(0.0),
                operationalStatus = operationalStatus
            )
            repository.upsertMunicipalDepartment(updated)
            _snackbarEvents.tryEmit("${dept.code} actualizado • KPI ${updated.kpiScorePct}%")
        }
    }

    fun addTreasuryEntry(
        entryType: String,
        taxCategory: String,
        departmentCode: String,
        sectorName: String,
        description: String,
        amountUsd: Double,
        status: String,
        legalRef: String
    ) {
        if (description.isBlank() || amountUsd <= 0.0) return
        viewModelScope.launch {
            val rate = config.value.exchangeRateBs
            val entry = MunicipalTreasuryEntryEntity(
                id = "trs_${UUID.randomUUID().toString().take(8)}",
                entryType = entryType,
                taxCategory = taxCategory.ifBlank { "Tributos Municipales" },
                departmentCode = departmentCode.ifBlank { "DIR-01" },
                sectorName = sectorName.ifBlank { "Todo el Municipio" },
                description = description.trim(),
                amountUsd = amountUsd,
                amountBs = amountUsd * rate,
                exchangeRate = rate,
                status = status,
                legalRef = legalRef.ifBlank { "Título V LOPPM" },
                createdAt = System.currentTimeMillis()
            )
            repository.upsertMunicipalTreasuryEntry(entry)
            _snackbarEvents.tryEmit("Hacienda LOPPM: ${Formatters.usd(amountUsd)} registrado")
        }
    }

    fun addOrdinanceOrControlDoc(
        docType: String,
        codeNumber: String,
        title: String,
        issuingOrgan: String,
        sectorScope: String,
        summary: String
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val doc = MunicipalOrdinanceEntity(
                id = "ord_${UUID.randomUUID().toString().take(8)}",
                docType = docType,
                codeNumber = codeNumber.trim().ifBlank { "GAC-${System.currentTimeMillis().toString().takeLast(4)}" },
                title = title.trim(),
                issuingOrgan = issuingOrgan.ifBlank { "Despacho del Alcalde" },
                sectorScope = sectorScope.ifBlank { "Todo el Municipio" },
                status = if (docType == "AUDITORIA_CONTRALORIA") "EN_AUDITORIA" else "VIGENTE",
                summary = summary.trim().ifBlank { title.trim() },
                updatedAt = System.currentTimeMillis()
            )
            repository.upsertMunicipalOrdinance(doc)
            _snackbarEvents.tryEmit("Instrumento ${doc.codeNumber} publicado")
        }
    }

    fun toggleOrdinanceStatus(doc: MunicipalOrdinanceEntity) {
        viewModelScope.launch {
            val next = when (doc.status) {
                "EN_AUDITORIA" -> "APROBADA"
                "EN_DISCUSION" -> "VIGENTE"
                "APROBADA" -> "VIGENTE"
                else -> "APROBADA"
            }
            repository.upsertMunicipalOrdinance(doc.copy(status = next))
            _snackbarEvents.tryEmit("${doc.codeNumber}: $next")
        }
    }

    fun runAutoAlarmAudit(context: Context, sendSystemPush: Boolean = true) {
        viewModelScope.launch {
            val detected = MunicipalAnalyticsEngine.evaluateAutoAlerts(
                sectors = sectors.value,
                workers = workers.value,
                tasks = tasks.value,
                warehouse = warehouseItems.value,
                departments = departments.value,
                existingAlerts = alerts.value
            )
            if (detected.isNotEmpty()) {
                repository.insertMunicipalAlerts(detected)
            }
            val activeAlerts = (alerts.value + detected).filter { !it.isAcknowledged }
            val topAlert = activeAlerts.firstOrNull()
            if (sendSystemPush && topAlert != null) {
                val pushed = MunicipalNotificationHelper.sendAlarmNotification(
                    context = context,
                    notificationId = topAlert.id.hashCode(),
                    title = "${topAlert.severity}: ${topAlert.title}",
                    body = "${topAlert.sectorName} — ${topAlert.message}"
                )
                _snackbarEvents.tryEmit(
                    if (pushed) {
                        "Auditoría completada: ${activeAlerts.size} alarmas activas (Notificación enviada)"
                    } else {
                        "Auditoría completada: ${activeAlerts.size} alarmas activas en tablero"
                    }
                )
            } else {
                _snackbarEvents.tryEmit("Auditoría completada: ${detected.size} nuevas alertas detectadas")
            }
        }
    }

    fun createManualAlarmAndPush(
        context: Context,
        severity: String,
        sectorName: String,
        title: String,
        message: String
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val alert = MunicipalAlertEntity(
                id = "alr_${UUID.randomUUID().toString().take(8)}",
                severity = severity,
                category = "DESPACHO",
                sectorName = sectorName.ifBlank { "Todo el Municipio" },
                departmentName = "Despacho del Alcalde",
                title = title.trim(),
                message = message.trim().ifBlank { title.trim() },
                isAcknowledged = false,
                createdAt = System.currentTimeMillis()
            )
            repository.upsertMunicipalAlert(alert)
            MunicipalNotificationHelper.sendAlarmNotification(
                context = context,
                notificationId = alert.id.hashCode(),
                title = "${alert.severity}: ${alert.title}",
                body = "${alert.sectorName} — ${alert.message}"
            )
            _snackbarEvents.tryEmit("Alarma emitida: ${alert.title}")
        }
    }

    fun acknowledgeAlert(alertId: String) {
        viewModelScope.launch {
            repository.acknowledgeMunicipalAlert(alertId, true)
            _snackbarEvents.tryEmit("Alarma atendida y archivada")
        }
    }

    fun sendSectorBriefingWhatsApp(context: Context, sector: MunicipalSectorEntity) {
        val msg = buildString {
            appendLine("*CITY SMART • REPORTE SECTORIAL*")
            appendLine("Sector: ${sector.zoneCode} - ${sector.name}")
            appendLine("Supervisor: ${sector.supervisorName}")
            appendLine("Personal Activo: ${sector.activeWorkersNow}/${sector.totalWorkers} (${sector.personnelBreakdown})")
            appendLine("Aseo Urbano: ${sector.wasteStatus} (${sector.wasteProgressPct}%)")
            appendLine("Obras Activas: ${sector.activeWorksCount} | Fallas Abiertas: ${sector.openFaultsCount}")
            appendLine("Censo Familias: ${sector.householdsCensused} | Viviendas Mejoradas: ${sector.housingUnitsImproved}")
            appendLine("Último Reporte: ${sector.latestReportTitle} — ${sector.latestReportBody}")
        }
        val launched = Formatters.launchWhatsApp(context, sector.supervisorPhone, msg)
        if (!launched) {
            _snackbarEvents.tryEmit("No se encontró WhatsApp o navegador en el dispositivo")
        }
    }

    // --- Firebase AI Logic Autonomous Agents & Multimodal ---

    fun runAutonomousAgent(agentType: MunicipalAgentType, customQuestion: String = "") {
        activeAiJob?.cancel()
        activeAiJob = viewModelScope.launch {
            _aiState.value = MunicipalAiUiState.Loading(agentType.title)
            val contextSummary = buildMunicipalContextSnapshot()
            val agentPrompt = when (agentType) {
                MunicipalAgentType.MAYOR_STRATEGIST -> """
                    Actúa como el Consejero Ejecutivo y Estratega Jefe del Alcalde en Venezuela (City Smart).
                    Con base en estos datos vivos del municipio y su Índice de Salud Municipal:
                    $contextSummary
                    ${if (customQuestion.isNotBlank()) "Consulta directa del Alcalde: $customQuestion" else ""}
                    Entrega en español ejecutivo para toma de decisiones:
                    1) Diagnóstico de Salud Municipal y sector de mayor riesgo.
                    2) Estado de personal en campo, horas trabajadas y recolección de basura.
                    3) 3 decisiones ejecutivas inmediatas con impacto directo.
                """.trimIndent()

                MunicipalAgentType.LOPPM_LEGAL_FISCAL -> """
                    Actúa como Auditor Experto en la Ley Orgánica del Poder Público Municipal (LOPPM) de Venezuela.
                    Analiza las direcciones, Hacienda Pública, Situado Constitucional, Concejo, Contraloría, Sindicatura y CLPP:
                    $contextSummary
                    ${if (customQuestion.isNotBlank()) "Consulta LOPPM: $customQuestion" else ""}
                    Entrega:
                    1) Cumplimiento de competencias municipales (Art. 56 LOPPM) y control fiscal (Contraloría/Sindicatura).
                    2) Balance entre recaudación propia (Hacienda) y Situado vs gasto ejecutado/comprometido.
                    3) Alertas legales, ordenanzas o decretos sugeridos para proteger la gestión.
                """.trimIndent()

                MunicipalAgentType.LOGISTICS_DISPATCHER -> """
                    Actúa como el Coordinador Logístico Autónomo de Aseo Urbano, Obras y Almacén Municipal.
                    Analiza los datos reales del municipio:
                    $contextSummary
                    ${if (customQuestion.isNotBlank()) "Requerimiento logístico: $customQuestion" else ""}
                    Entrega un plan concreto de:
                    1) Reasignación de camiones compactadores y rutas pendientes.
                    2) Despacho o reposición de materiales críticos desde Almacén Municipal.
                    3) Balance de horas-hombre y eficiencia de cuadrillas.
                """.trimIndent()

                MunicipalAgentType.COMMUNITY_AUDITOR -> """
                    Actúa como el Agente 1x10 de Atención Ciudadana, Censo, Vivienda y Pautas de la Alcaldía.
                    Analiza estos registros reales:
                    $contextSummary
                    ${if (customQuestion.isNotBlank()) "Instrucción adicional: $customQuestion" else ""}
                    Genera:
                    1) Ranking de fallas prioritarias y zonas de censo/vivienda por atender.
                    2) Borrador listo para publicar de una Pauta Oficial / Comunicado del Alcalde para redes y WhatsApp.
                """.trimIndent()

                MunicipalAgentType.TERRITORY_GEO_ANALYST -> """
                    Actúa como Analista Geoespacial y Territorial de Venezuela para City Smart.
                    Analiza la jurisdicción activa (Estado/Municipio/Sectores), coordenadas GPS de cuadrillas y estadísticas sectorizadas:
                    $contextSummary
                    ${if (customQuestion.isNotBlank()) "Consulta geográfica: $customQuestion" else ""}
                    Entrega:
                    1) Mapa de calor textual de brechas de aseo, obras y fallas por cada subsector.
                    2) Reubicación GPS sugerida de supervisores y trabajadores para cubrir 100% del municipio.
                """.trimIndent()

                MunicipalAgentType.GROWTH_SOCIAL_AGENT -> """
                    Actúa como Director de Comunicación Digital, WhatsApp Business, Facebook e Instagram de la gestión.
                    Contexto actual:
                    $contextSummary
                    ${if (customQuestion.isNotBlank()) "Campaña solicitada: $customQuestion" else ""}
                    Entrega:
                    1) Copy listo para WhatsApp Business y Facebook anunciando logros, rutas de aseo y obras.
                    2) Cronograma de 3 acciones para agendar en Google Calendar esta semana.
                """.trimIndent()

                MunicipalAgentType.EMERGENCY_OPS_COMMANDER -> """
                    Actúa como Comandante de Sala Situacional y Contingencias Municipales.
                    Contexto en vivo:
                    $contextSummary
                    ${if (customQuestion.isNotBlank()) "Incidente reportado: $customQuestion" else ""}
                    Entrega protocolo de respuesta inmediata:
                    1) Primeros 60 minutos por sector crítico y personal de guardia disponible.
                    2) Insumos de Almacén Municipal a movilizar y orden de despacho directo.
                """.trimIndent()
            }

            try {
                var finalOutput = ""
                aiRepository.streamAgentBriefing(agentPrompt).collect { partial ->
                    finalOutput = partial
                    _aiState.value = MunicipalAiUiState.Streaming(agentType.title, partial)
                }
                _aiState.value = MunicipalAiUiState.Success(agentType.title, finalOutput)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Agent streaming timed out", e)
                _aiState.value = MunicipalAiUiState.Error(
                    "El agente IA superó el límite de 60 segundos. Verifica tu conexión e intenta de nuevo."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Agent streaming failed", e)
                _aiState.value = MunicipalAiUiState.Error(
                    e.localizedMessage ?: "Error al ejecutar el agente Gemini."
                )
            }
        }
    }

    fun runStructuredActionPlan() {
        activeAiJob?.cancel()
        activeAiJob = viewModelScope.launch {
            val title = "Plan de Decisión LOPPM (JSON Schema)"
            _aiState.value = MunicipalAiUiState.Loading(title)
            try {
                val plan = aiRepository.generateStructuredPlan(buildMunicipalContextSnapshot())
                _aiState.value = MunicipalAiUiState.Success(
                    agentTitle = title,
                    text = plan.executiveSummary,
                    structuredPlan = plan
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Structured plan timed out", e)
                _aiState.value = MunicipalAiUiState.Error(
                    "La generación del plan estructurado expiró tras 60s."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Structured plan failed", e)
                _aiState.value = MunicipalAiUiState.Error(
                    e.localizedMessage ?: "Error generando plan estructurado con Firebase AI Logic."
                )
            }
        }
    }

    fun analyzeFieldPhotoUri(
        context: Context,
        photoUri: Uri,
        sector: MunicipalSectorEntity,
        notes: String
    ) {
        activeAiJob?.cancel()
        activeAiJob = viewModelScope.launch {
            val title = "Inspección Visual IA (${sector.zoneCode})"
            _aiState.value = MunicipalAiUiState.Loading(title)
            try {
                val bitmap = withContext(Dispatchers.IO) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        val source = ImageDecoder.createSource(context.contentResolver, photoUri)
                        ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                            decoder.isMutableRequired = false
                        }
                    } else {
                        @Suppress("DEPRECATION")
                        MediaStore.Images.Media.getBitmap(context.contentResolver, photoUri)
                    }
                }
                val diagnosis = aiRepository.analyzeFieldPhoto(bitmap, sector.name, notes)
                _aiState.value = MunicipalAiUiState.Success(
                    agentTitle = title,
                    text = diagnosis.technicalDiagnosis,
                    photoDiagnosis = diagnosis
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Photo diagnosis timed out", e)
                _aiState.value = MunicipalAiUiState.Error("El análisis visual superó 60s.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Photo diagnosis failed", e)
                _aiState.value = MunicipalAiUiState.Error(
                    e.localizedMessage ?: "No se pudo analizar la fotografía con Gemini."
                )
            }
        }
    }

    fun applyStructuredRecommendationToTasks(
        rec: AiActionRecommendation,
        fallbackSector: MunicipalSectorEntity
    ) {
        val targetSector = sectors.value.firstOrNull {
            it.name.contains(rec.sector, ignoreCase = true) || it.zoneCode.equals(rec.sector, ignoreCase = true)
        } ?: fallbackSector
        createMunicipalTask(
            category = if (rec.priority == "CRITICA") "FALLA" else "OBRA",
            sector = targetSector,
            title = rec.actionTitle,
            description = "Decisión IA • ${rec.department}: ${rec.resourcePlan}",
            assignedCrew = rec.department,
            priority = rec.priority,
            hoursLogged = 2.0,
            budgetUsd = rec.estimatedCostUsd,
            householdsAffected = 120,
            photoUri = ""
        )
    }

    private fun buildMunicipalContextSnapshot(): String {
        val currentSectors = sectors.value
        val currentWorkers = workers.value
        val currentTasks = tasks.value
        val currentPayroll = payrollRecords.value
        val currentWarehouse = warehouseItems.value
        val currentDepts = departments.value
        val currentAlerts = alerts.value.filter { !it.isAcknowledged }
        val summary = decisionSummary.value
        val cfg = config.value
        val rate = cfg.exchangeRateBs
        val activeState = VenezuelaTerritoryData.findState(cfg.activeStateId)
        val activeMun = VenezuelaTerritoryData.findMunicipality(activeState.id, cfg.activeMunicipalityId)
        val activeGov = GovernmentLevel.fromCode(cfg.activeGovLevel)

        return buildString {
            appendLine("Jurisdicción Activa: ${activeGov.label} | Estado: ${activeState.name} (${activeState.region}) | Municipio: ${activeMun.name} (${activeMun.lat}, ${activeMun.lng})")
            appendLine("Tasa BCV: $rate Bs/USD | Índice Salud Municipal: ${summary.healthScore}/100 (${summary.healthGrade})")
            appendLine("Hacienda LOPPM: Ingresos Propios=$${summary.fiscal.ownTaxRevenueUsd}, Situado=$${summary.fiscal.situadoRevenueUsd}, Egresos=$${summary.fiscal.totalExpensesUsd}, Balance Neto=$${summary.fiscal.netFiscalBalanceUsd} (${summary.fiscal.fiscalHealthLabel})")
            appendLine("Alarmas Activas (${currentAlerts.size}):")
            currentAlerts.take(5).forEach { al ->
                appendLine("- [${al.severity}] ${al.title} (${al.sectorName}): ${al.message}")
            }
            appendLine("Órganos y Direcciones LOPPM (${currentDepts.size}):")
            currentDepts.forEach { d ->
                appendLine("- ${d.code} ${d.name} [${d.loppmBranch}]: Resp=${d.headName}, Pers=${d.staffCount}, Presup=$${d.executedBudgetUsd}/$${d.allocatedBudgetUsd}, KPI=${d.kpiScorePct}%")
            }
            appendLine("Sectores (${currentSectors.size}):")
            currentSectors.forEach { s ->
                appendLine("- ${s.zoneCode} ${s.name}: Sup=${s.supervisorName}, Activos=${s.activeWorkersNow}/${s.totalWorkers}, Aseo=${s.wasteStatus} ${s.wasteProgressPct}%, Obras=${s.activeWorksCount}, Fallas=${s.openFaultsCount}, Censo=${s.householdsCensused} fam.")
            }
            appendLine("Personal de Campo (${currentWorkers.size}):")
            currentWorkers.forEach { w ->
                appendLine("- ${w.fullName} (${w.roleType}) en ${w.sectorName}, Vive: ${w.residenceAddress}, Estado=${w.workStatus}, HorasPendientes=${w.hoursWorkedPeriod}h")
            }
            appendLine("Obras, Basura, Fallas, Censo y Pautas (${currentTasks.size}):")
            currentTasks.forEach { t ->
                appendLine("- [${t.category}/${t.priority}] ${t.title} (${t.sectorName}): ${t.status} ${t.progressPct}%, Presup=$${t.budgetUsd}")
            }
            appendLine("Nómina liquidada (${currentPayroll.size} pagos): ${Formatters.usd(currentPayroll.sumOf { it.amountUsd })} | Pendiente: ${Formatters.usd(summary.pendingPayrollUsd)}")
            appendLine("Almacén (${currentWarehouse.size} rubros, alertas bajo mínimo=${summary.lowStockCount}):")
            currentWarehouse.forEach { wh ->
                appendLine("- ${wh.sku} ${wh.name}: ${wh.quantity}/${wh.minThreshold} ${wh.unit}")
            }
        }
    }
}
