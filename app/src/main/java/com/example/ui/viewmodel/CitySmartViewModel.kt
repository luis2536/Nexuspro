package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.CitySmartAiRepository
import com.example.data.ai.MunicipalAgentType
import com.example.data.ai.MunicipalAiUiState
import com.example.data.local.AppConfigEntity
import com.example.data.local.DemoDataSeeder
import com.example.data.local.MunicipalPayrollEntity
import com.example.data.local.MunicipalSectorEntity
import com.example.data.local.MunicipalTaskEntity
import com.example.data.local.MunicipalWarehouseEntity
import com.example.data.local.MunicipalWorkerEntity
import com.example.data.local.NexusOpsDatabase
import com.example.data.local.NexusRepository
import com.example.util.Formatters
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

private const val TAG = "CitySmartVM"

enum class CitySmartTab(val label: String) {
    MAP("Mapa"),
    STAFF_PAYROLL("Personal"),
    WORKS_WAREHOUSE("Obras/Almacén"),
    STATS("Gráficos"),
    AI_AGENTS("Agentes IA")
}

class CitySmartViewModel(application: Application) : AndroidViewModel(application) {

    private val db = NexusOpsDatabase.getInstance(application)
    private val repository = NexusRepository(db)
    private val aiRepository = CitySmartAiRepository()

    private val _selectedSubTab = MutableStateFlow(CitySmartTab.MAP)
    val selectedSubTab: StateFlow<CitySmartTab> = _selectedSubTab.asStateFlow()

    private val _isMayorMode = MutableStateFlow(true)
    val isMayorMode: StateFlow<Boolean> = _isMayorMode.asStateFlow()

    private val _selectedSectorId = MutableStateFlow<String?>(null)
    val selectedSectorId: StateFlow<String?> = _selectedSectorId.asStateFlow()

    private val _aiState = MutableStateFlow<MunicipalAiUiState>(MunicipalAiUiState.Idle)
    val aiState: StateFlow<MunicipalAiUiState> = _aiState.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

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

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectSubTab(tab: CitySmartTab) {
        _selectedSubTab.value = tab
    }

    fun setMayorMode(isMayor: Boolean) {
        _isMayorMode.value = isMayor
    }

    fun selectSector(sectorId: String?) {
        _selectedSectorId.value = sectorId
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

            // Keep sector counters & latest report synchronized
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
            repository.upsertMunicipalTask(
                task.copy(
                    status = nextStatus,
                    progressPct = progressPct.coerceIn(0, 100),
                    hoursLogged = (task.hoursLogged + additionalHours).coerceAtLeast(0.0),
                    photoUri = photoUri
                )
            )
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

    fun runAutonomousAgent(agentType: MunicipalAgentType, customQuestion: String = "") {
        viewModelScope.launch {
            _aiState.value = MunicipalAiUiState.Loading(agentType.title)
            val contextSummary = buildMunicipalContextSnapshot()
            val agentPrompt = when (agentType) {
                MunicipalAgentType.MAYOR_STRATEGIST -> """
                    Actúa como el Agente Estratega Jefe del Alcalde en Venezuela (sistema City Smart).
                    Con base en estos datos vivos del municipio:
                    $contextSummary
                    ${if (customQuestion.isNotBlank()) "Consulta directa del Alcalde: $customQuestion" else ""}
                    Entrega en español claro y ejecutivo:
                    1) Diagnóstico inmediato por sector (destaca el más crítico).
                    2) Supervisión de personal, horas trabajadas y estado de recolección de basura.
                    3) 3 decisiones operativas inmediatas para el despacho hoy.
                """.trimIndent()

                MunicipalAgentType.LOGISTICS_DISPATCHER -> """
                    Actúa como el Agente Logístico Autónomo de Aseo Urbano, Obras y Almacén Municipal.
                    Analiza los datos reales del municipio:
                    $contextSummary
                    ${if (customQuestion.isNotBlank()) "Requerimiento logístico: $customQuestion" else ""}
                    Entrega un plan concreto de:
                    1) Reasignación de camiones compactadores y rutas pendientes.
                    2) Despacho de materiales críticos desde Almacén Municipal hacia obras y fallas.
                    3) Balance de horas-hombre y eficiencia de cuadrillas.
                """.trimIndent()

                MunicipalAgentType.COMMUNITY_AUDITOR -> """
                    Actúa como el Agente Auditor de Fallas, Vivienda/Censo y Pautas Ciudadanas de la Alcaldía.
                    Analiza estos registros reales:
                    $contextSummary
                    ${if (customQuestion.isNotBlank()) "Instrucción adicional: $customQuestion" else ""}
                    Genera:
                    1) Ranking de fallas prioritarias y zonas de censo/vivienda por atender.
                    2) Borrador listo para publicar de una Pauta Oficial / Comunicado del Alcalde para redes y WhatsApp comunitario.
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
        viewModelScope.launch {
            val title = "Plan Estructurado IA (JSON Schema)"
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

    private fun buildMunicipalContextSnapshot(): String {
        val currentSectors = sectors.value
        val currentWorkers = workers.value
        val currentTasks = tasks.value
        val currentPayroll = payrollRecords.value
        val currentWarehouse = warehouseItems.value
        val rate = config.value.exchangeRateBs

        return buildString {
            appendLine("Tasa BCV: $rate Bs/USD")
            appendLine("Sectores (${currentSectors.size}):")
            currentSectors.forEach { s ->
                appendLine("- ${s.zoneCode} ${s.name}: Sup=${s.supervisorName}, Activos=${s.activeWorkersNow}/${s.totalWorkers} (${s.personnelBreakdown}), Aseo=${s.wasteStatus} ${s.wasteProgressPct}%, Obras=${s.activeWorksCount}, Fallas=${s.openFaultsCount}, Censo=${s.householdsCensused} familias, ÚltimoReporte='${s.latestReportTitle}'")
            }
            appendLine("Personal de Campo (${currentWorkers.size} perfiles registrados):")
            currentWorkers.forEach { w ->
                appendLine("- ${w.fullName} (${w.roleType}) en ${w.sectorName}, Vive: ${w.residenceAddress}, Estado=${w.workStatus}, HorasPendientes=${w.hoursWorkedPeriod}h")
            }
            appendLine("Obras, Basura, Fallas, Censo y Pautas (${currentTasks.size}):")
            currentTasks.forEach { t ->
                appendLine("- [${t.category}/${t.priority}] ${t.title} (${t.sectorName}): Estado=${t.status} ${t.progressPct}%, Horas=${t.hoursLogged}h, Presupuesto=$${t.budgetUsd}, Familias=${t.householdsAffected}")
            }
            appendLine("Nómina liquidada (${currentPayroll.size} pagos): Total=${Formatters.usd(currentPayroll.sumOf { it.amountUsd })}")
            appendLine("Almacén (${currentWarehouse.size} rubros, alertas bajo mínimo=${currentWarehouse.count { it.quantity <= it.minThreshold }}):")
            currentWarehouse.forEach { wh ->
                appendLine("- ${wh.sku} ${wh.name}: ${wh.quantity}/${wh.minThreshold} ${wh.unit} (${wh.warehouseZone})")
            }
        }
    }
}
