package com.example.util

import com.example.data.local.MunicipalAlertEntity
import com.example.data.local.MunicipalDepartmentEntity
import com.example.data.local.MunicipalPayrollEntity
import com.example.data.local.MunicipalSectorEntity
import com.example.data.local.MunicipalTaskEntity
import com.example.data.local.MunicipalTreasuryEntryEntity
import com.example.data.local.MunicipalWarehouseEntity
import com.example.data.local.MunicipalWorkerEntity
import kotlin.math.roundToInt

data class SectorRiskMetric(
    val sectorId: String,
    val zoneCode: String,
    val sectorName: String,
    val riskScore: Int,
    val riskLevel: String,
    val wasteGapPct: Int,
    val openFaults: Int,
    val staffingPct: Int,
    val recommendedAction: String
)

data class FiscalSummary(
    val ownTaxRevenueUsd: Double,
    val situadoRevenueUsd: Double,
    val totalIncomeUsd: Double,
    val totalExpensesUsd: Double,
    val committedBudgetUsd: Double,
    val netFiscalBalanceUsd: Double,
    val budgetExecutionPct: Int,
    val fiscalHealthLabel: String
)

data class MunicipalDecisionSummary(
    val healthScore: Int,
    val healthGrade: String,
    val wasteAveragePct: Int,
    val workforceActivePct: Int,
    val taskCompletionPct: Int,
    val deptKpiAveragePct: Int,
    val lowStockCount: Int,
    val criticalFaultsCount: Int,
    val pendingPayrollUsd: Double,
    val pendingPayrollBs: Double,
    val fiscal: FiscalSummary,
    val sectorRisks: List<SectorRiskMetric>,
    val topDecisionActions: List<String>
)

object MunicipalAnalyticsEngine {

    fun computeDecisionSummary(
        sectors: List<MunicipalSectorEntity>,
        workers: List<MunicipalWorkerEntity>,
        tasks: List<MunicipalTaskEntity>,
        payroll: List<MunicipalPayrollEntity>,
        warehouse: List<MunicipalWarehouseEntity>,
        departments: List<MunicipalDepartmentEntity>,
        treasury: List<MunicipalTreasuryEntryEntity>,
        exchangeRateBs: Double
    ): MunicipalDecisionSummary {
        val wasteAvg = if (sectors.isEmpty()) 0 else sectors.sumOf { it.wasteProgressPct } / sectors.size

        val totalNominalWorkers = sectors.sumOf { it.totalWorkers }.coerceAtLeast(1)
        val totalActiveWorkers = sectors.sumOf { it.activeWorkersNow }
        val workforceActivePct = ((totalActiveWorkers.toDouble() / totalNominalWorkers) * 100.0)
            .roundToInt()
            .coerceIn(0, 100)

        val taskAvgProgress = if (tasks.isEmpty()) 100 else tasks.sumOf { it.progressPct } / tasks.size
        val deptAvgKpi = if (departments.isEmpty()) 100 else departments.sumOf { it.kpiScorePct } / departments.size
        val lowStockCount = warehouse.count { it.quantity <= it.minThreshold }
        val criticalFaultsCount = tasks.count { it.category == "FALLA" && it.status != "COMPLETADO" && it.priority == "CRITICA" }

        val pendingPayrollUsd = workers.sumOf { it.hoursWorkedPeriod * it.hourlyRateUsd }
        val pendingPayrollBs = pendingPayrollUsd * exchangeRateBs

        // Hacienda Pública LOPPM Balance
        val ownTaxRevenue = treasury
            .filter { it.entryType == "INGRESO_TRIBUTARIO" || it.entryType == "MULTA_TASA" }
            .sumOf { it.amountUsd }
        val situadoRevenue = treasury
            .filter { it.entryType == "SITUADO_CONSTITUCIONAL" }
            .sumOf { it.amountUsd }
        val totalIncome = ownTaxRevenue + situadoRevenue
        val treasuryExpenses = treasury
            .filter { it.entryType.startsWith("EGRESO") && it.status == "EJECUTADO" }
            .sumOf { it.amountUsd } + payroll.sumOf { it.amountUsd }
        val committed = treasury
            .filter { it.entryType.startsWith("EGRESO") && it.status == "COMPROMETIDO" }
            .sumOf { it.amountUsd } + pendingPayrollUsd

        val totalAllocatedDepts = departments.sumOf { it.allocatedBudgetUsd }.coerceAtLeast(1.0)
        val totalExecutedDepts = departments.sumOf { it.executedBudgetUsd }
        val executionPct = ((totalExecutedDepts / totalAllocatedDepts) * 100.0).roundToInt().coerceIn(0, 150)
        val netBalance = totalIncome - (treasuryExpenses + committed)
        val fiscalHealth = when {
            netBalance >= 10_000.0 && executionPct <= 95 -> "SUPERÁVIT LOPPM"
            netBalance >= 0.0 -> "EQUILIBRIO FISCAL"
            else -> "DÉFICIT / AJUSTE"
        }

        // Risk Scoring per Sector (0..100, higher = more urgent)
        val sectorRisks = sectors.map { sec ->
            val wasteGap = (100 - sec.wasteProgressPct).coerceIn(0, 100)
            val staffingPct = if (sec.totalWorkers > 0) {
                ((sec.activeWorkersNow.toDouble() / sec.totalWorkers) * 100.0).roundToInt().coerceIn(0, 100)
            } else 100
            val staffingGap = (100 - staffingPct).coerceIn(0, 100)
            val faultPenalty = (sec.openFaultsCount * 14).coerceAtMost(45)
            val riskScore = ((wasteGap * 0.42) + faultPenalty + (staffingGap * 0.25))
                .roundToInt()
                .coerceIn(0, 100)
            val riskLevel = when {
                riskScore >= 60 -> "CRÍTICO"
                riskScore >= 35 -> "ALTO"
                else -> "ESTABLE"
            }
            val recommendation = when {
                sec.openFaultsCount >= 3 -> "Desplegar cuadrilla de emergencia y reasignar materiales de almacén a ${sec.zoneCode}."
                sec.wasteProgressPct < 50 -> "Reforzar ruta de aseo urbano con unidad de apoyo y doble turno en ${sec.zoneCode}."
                staffingPct < 75 -> "Auditar asistencia GPS y cubrir bajas operativas con personal de reserva."
                else -> "Mantener supervisión preventiva y publicar balance ciudadano."
            }
            SectorRiskMetric(
                sectorId = sec.id,
                zoneCode = sec.zoneCode,
                sectorName = sec.name,
                riskScore = riskScore,
                riskLevel = riskLevel,
                wasteGapPct = wasteGap,
                openFaults = sec.openFaultsCount,
                staffingPct = staffingPct,
                recommendedAction = recommendation
            )
        }.sortedByDescending { it.riskScore }

        // Overall Municipal Health Score (0..100)
        val warehouseHealth = (100 - (lowStockCount * 12)).coerceIn(20, 100)
        val faultHealth = (100 - (criticalFaultsCount * 15)).coerceIn(20, 100)
        val fiscalScore = if (netBalance >= 0) 92 else 54

        val healthScore = (
            wasteAvg * 0.22 +
                workforceActivePct * 0.18 +
                taskAvgProgress * 0.18 +
                deptAvgKpi * 0.18 +
                warehouseHealth * 0.12 +
                faultHealth * 0.06 +
                fiscalScore * 0.06
            ).roundToInt().coerceIn(0, 100)

        val healthGrade = when {
            healthScore >= 85 -> "ÓPTIMO"
            healthScore >= 70 -> "ESTABLE"
            healthScore >= 50 -> "ALERTA"
            else -> "CRÍTICO"
        }

        val topActions = buildList {
            sectorRisks.firstOrNull()?.let { top ->
                add("1. Prioridad Sectorial (${top.zoneCode} • Riesgo ${top.riskScore}/100): ${top.recommendedAction}")
            }
            if (lowStockCount > 0) {
                add("2. Almacén Municipal: Reponer $lowStockCount rubros bajo umbral mínimo antes de paralizar cuadrillas.")
            }
            if (pendingPayrollUsd > 0) {
                add("3. Nómina y Tesorería: Provisionar ${Formatters.usd(pendingPayrollUsd)} (${Formatters.bs(pendingPayrollBs)}) para liquidar horas acumuladas.")
            }
            val laggingDept = departments.minByOrNull { it.kpiScorePct }
            if (laggingDept != null && laggingDept.kpiScorePct < 80) {
                add("4. Control LOPPM (${laggingDept.code}): Elevar desempeño de ${laggingDept.name} (${laggingDept.kpiScorePct}%).")
            }
        }

        return MunicipalDecisionSummary(
            healthScore = healthScore,
            healthGrade = healthGrade,
            wasteAveragePct = wasteAvg,
            workforceActivePct = workforceActivePct,
            taskCompletionPct = taskAvgProgress,
            deptKpiAveragePct = deptAvgKpi,
            lowStockCount = lowStockCount,
            criticalFaultsCount = criticalFaultsCount,
            pendingPayrollUsd = pendingPayrollUsd,
            pendingPayrollBs = pendingPayrollBs,
            fiscal = FiscalSummary(
                ownTaxRevenueUsd = ownTaxRevenue,
                situadoRevenueUsd = situadoRevenue,
                totalIncomeUsd = totalIncome,
                totalExpensesUsd = treasuryExpenses,
                committedBudgetUsd = committed,
                netFiscalBalanceUsd = netBalance,
                budgetExecutionPct = executionPct,
                fiscalHealthLabel = fiscalHealth
            ),
            sectorRisks = sectorRisks,
            topDecisionActions = topActions
        )
    }

    fun evaluateAutoAlerts(
        sectors: List<MunicipalSectorEntity>,
        workers: List<MunicipalWorkerEntity>,
        tasks: List<MunicipalTaskEntity>,
        warehouse: List<MunicipalWarehouseEntity>,
        departments: List<MunicipalDepartmentEntity>,
        existingAlerts: List<MunicipalAlertEntity>
    ): List<MunicipalAlertEntity> {
        val now = System.currentTimeMillis()
        val activeIds = existingAlerts.map { it.id }.toSet()
        val newAlerts = mutableListOf<MunicipalAlertEntity>()

        sectors.forEach { sec ->
            if (sec.openFaultsCount >= 3 || sec.wasteProgressPct < 40) {
                val id = "auto_sec_${sec.id}"
                if (id !in activeIds) {
                    newAlerts.add(
                        MunicipalAlertEntity(
                            id = id,
                            severity = "CRITICA",
                            category = if (sec.openFaultsCount >= 3) "FALLA" else "ASEO",
                            sectorName = sec.name,
                            departmentName = "Dirección de Servicios Públicos",
                            title = "Alerta Operativa en ${sec.zoneCode}",
                            message = "${sec.openFaultsCount} fallas abiertas y aseo al ${sec.wasteProgressPct}%. Sup: ${sec.supervisorName}.",
                            isAcknowledged = false,
                            createdAt = now
                        )
                    )
                }
            }
        }

        warehouse.forEach { item ->
            if (item.quantity <= item.minThreshold) {
                val id = "auto_wh_${item.id}"
                if (id !in activeIds) {
                    newAlerts.add(
                        MunicipalAlertEntity(
                            id = id,
                            severity = "ALTA",
                            category = "ALMACEN",
                            sectorName = item.warehouseZone,
                            departmentName = "Dirección de Bienes y Almacén",
                            title = "Stock Crítico: ${item.name}",
                            message = "Quedan ${item.quantity.toInt()} ${item.unit} (mínimo ${item.minThreshold.toInt()}). Emitir orden de compra.",
                            isAcknowledged = false,
                            createdAt = now
                        )
                    )
                }
            }
        }

        workers.filter { it.hoursWorkedPeriod >= 48.0 }.forEach { worker ->
            val id = "auto_wrk_${worker.id}"
            if (id !in activeIds) {
                newAlerts.add(
                    MunicipalAlertEntity(
                        id = id,
                        severity = "MEDIA",
                        category = "NOMINA",
                        sectorName = worker.sectorName,
                        departmentName = "Talento Humano / RRHH",
                        title = "Sobretiempo / Nómina por Liquidar",
                        message = "${worker.fullName} acumula ${worker.hoursWorkedPeriod.toInt()}h sin liquidar (${Formatters.usd(worker.hoursWorkedPeriod * worker.hourlyRateUsd)}).",
                        isAcknowledged = false,
                        createdAt = now
                    )
                )
            }
        }

        tasks.filter { it.priority == "CRITICA" && it.status != "COMPLETADO" && it.progressPct < 50 }.forEach { task ->
            val id = "auto_tsk_${task.id}"
            if (id !in activeIds) {
                newAlerts.add(
                    MunicipalAlertEntity(
                        id = id,
                        severity = "CRITICA",
                        category = task.category,
                        sectorName = task.sectorName,
                        departmentName = "Despacho / Control 1x10",
                        title = "Retraso Crítico: ${task.title}",
                        message = "Avance ${task.progressPct}% afectando a ${task.householdsAffected} familias.",
                        isAcknowledged = false,
                        createdAt = now
                    )
                )
            }
        }

        departments.filter { it.kpiScorePct < 70 }.forEach { dept ->
            val id = "auto_dept_${dept.id}"
            if (id !in activeIds) {
                newAlerts.add(
                    MunicipalAlertEntity(
                        id = id,
                        severity = "ALTA",
                        category = "LOPPM_CONTROL",
                        sectorName = "Sede Alcaldía",
                        departmentName = dept.name,
                        title = "Desempeño Bajo Meta (${dept.code})",
                        message = "${dept.name} registra KPI de ${dept.kpiScorePct}%. Contraloría recomienda revisión operativa.",
                        isAcknowledged = false,
                        createdAt = now
                    )
                )
            }
        }

        return newAlerts
    }
}
