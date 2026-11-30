package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_config")
data class AppConfigEntity(
    @PrimaryKey val id: Int = 1,
    val activeUserId: String? = null,
    val activeNicheCode: String,
    val businessName: String,
    val businessAddress: String,
    val exchangeRateBs: Double,
    val ownerPhone: String,
    val webhookUrl: String,
    val clientReceiptTemplate: String,
    val shiftCloseTemplate: String,
    val nextTicketSeq: Int = 101,
    val isProLicensed: Boolean = false,
    val licenseCode: String = "",
    val merchantBankCode: String = "0134",
    val merchantBankName: String = "Banesco",
    val merchantPagoMovilPhone: String = "04125550199",
    val merchantDocumentId: String = "J-50123456-7",
    val whatsappHandle: String = "584125550199",
    val instagramHandle: String = "@nexusops.pro",
    val tiktokHandle: String = "@nexusops.pro",
    val facebookPage: String = "NexusOpsProVE",
    val telegramChannel: String = "@nexusops_ve",
    val activeGovLevel: String = "ALCALDE",
    val activeStateId: String = "miranda",
    val activeMunicipalityId: String = "chacao"
)

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val email: String,
    val companyName: String,
    val role: String,
    val nicheCode: String,
    val passwordHash: String,
    val salt: String,
    val createdAt: Long,
    val lastLoginAt: Long
)

@Entity(tableName = "shifts")
data class ShiftEntity(
    @PrimaryKey val id: String,
    val shiftType: String,
    val operatorName: String,
    val nicheCode: String,
    val initialCashUsd: Double,
    val initialCashBs: Double,
    val exchangeRateAtOpen: Double,
    val openedAt: Long,
    val closedAt: Long? = null,
    val isActive: Boolean = true
)

@Entity(tableName = "inventory_items")
data class InventoryItemEntity(
    @PrimaryKey val id: String,
    val nicheCode: String,
    val sku: String,
    val name: String,
    val unit: String,
    val currentStock: Double,
    val minThreshold: Double,
    val unitCostUsd: Double
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val nicheCode: String,
    val sku: String,
    val name: String,
    val category: String,
    val priceUsd: Double,
    val unitLabel: String,
    val recipeJson: String,
    val requiresOperationsPipeline: Boolean,
    val isServiceOrder: Boolean,
    val thumbnailUri: String = "",
    val promoBadge: String = ""
)

@Entity(tableName = "social_campaigns")
data class SocialCampaignEntity(
    @PrimaryKey val id: String,
    val nicheCode: String,
    val title: String,
    val message: String,
    val discountBadge: String,
    val targetNetwork: String,
    val linkedProductId: String = "",
    val isActive: Boolean = true,
    val sharesCount: Int = 0,
    val createdAt: Long
)

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String,
    val email: String,
    val loyaltyPoints: Int,
    val loyaltyTarget: Int = 10,
    val totalPurchases: Int,
    val totalSpentUsd: Double,
    val lastVisitAt: Long,
    val notes: String = ""
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val ticketNumber: String,
    val shiftId: String,
    val nicheCode: String,
    val customerId: String,
    val customerName: String,
    val itemsJson: String,
    val subtotalUsd: Double,
    val discountUsd: Double,
    val totalUsd: Double,
    val totalBs: Double,
    val exchangeRate: Double,
    val paymentsJson: String,
    val createdAt: Long,
    val webhookSynced: Boolean = false
)

@Entity(tableName = "supply_purchases")
data class SupplyPurchaseEntity(
    @PrimaryKey val id: String,
    val shiftId: String,
    val nicheCode: String,
    val inventoryItemId: String,
    val inventoryItemName: String,
    val quantityAdded: Double,
    val unit: String,
    val totalCostUsd: Double,
    val supplierName: String,
    val notes: String,
    val createdAt: Long
)

@Entity(tableName = "operation_orders")
data class OperationOrderEntity(
    @PrimaryKey val id: String,
    val ticketNumber: String,
    val shiftId: String,
    val nicheCode: String,
    val customerName: String,
    val customerPhone: String,
    val summary: String,
    val stage: Int,
    val mode: String,
    val deliveryStatus: String,
    val driverName: String,
    val lat: Double,
    val lng: Double,
    val addressLabel: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "municipal_sectors")
data class MunicipalSectorEntity(
    @PrimaryKey val id: String,
    val zoneCode: String,
    val name: String,
    val lat: Double,
    val lng: Double,
    val supervisorName: String,
    val supervisorPhone: String,
    val personnelBreakdown: String,
    val residenceAreasSummary: String,
    val totalWorkers: Int,
    val activeWorkersNow: Int,
    val wasteSchedule: String,
    val wasteStatus: String,
    val wasteProgressPct: Int,
    val householdsCensused: Int,
    val housingUnitsImproved: Int,
    val activeWorksCount: Int,
    val openFaultsCount: Int,
    val latestReportTitle: String,
    val latestReportBody: String,
    val latestReportBy: String,
    val latestReportUpdatedAt: Long
)

@Entity(tableName = "municipal_workers")
data class MunicipalWorkerEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val cedula: String,
    val phone: String,
    val roleType: String,
    val sectorId: String,
    val sectorName: String,
    val residenceAddress: String,
    val workStatus: String,
    val hoursWorkedPeriod: Double,
    val hourlyRateUsd: Double,
    val lat: Double,
    val lng: Double,
    val lastCheckInAt: Long,
    val lastNote: String
)

@Entity(tableName = "municipal_tasks")
data class MunicipalTaskEntity(
    @PrimaryKey val id: String,
    val category: String,
    val sectorId: String,
    val sectorName: String,
    val title: String,
    val description: String,
    val assignedSupervisor: String,
    val assignedCrew: String,
    val priority: String,
    val status: String,
    val progressPct: Int,
    val hoursLogged: Double,
    val budgetUsd: Double,
    val householdsAffected: Int,
    val lat: Double,
    val lng: Double,
    val photoUri: String = "",
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "municipal_payroll")
data class MunicipalPayrollEntity(
    @PrimaryKey val id: String,
    val workerId: String,
    val workerName: String,
    val roleType: String,
    val sectorName: String,
    val periodLabel: String,
    val hoursPaid: Double,
    val amountUsd: Double,
    val amountBs: Double,
    val exchangeRate: Double,
    val paymentMethod: String,
    val referenceCode: String,
    val paidAt: Long
)

@Entity(tableName = "municipal_warehouse")
data class MunicipalWarehouseEntity(
    @PrimaryKey val id: String,
    val sku: String,
    val name: String,
    val category: String,
    val unit: String,
    val quantity: Double,
    val minThreshold: Double,
    val unitValueUsd: Double,
    val warehouseZone: String,
    val photoUri: String = "",
    val lastAuditNote: String = "",
    val updatedAt: Long
)

@Entity(tableName = "municipal_departments")
data class MunicipalDepartmentEntity(
    @PrimaryKey val id: String,
    val code: String,
    val name: String,
    val loppmBranch: String,
    val legalBasis: String,
    val headName: String,
    val headTitle: String,
    val staffCount: Int,
    val allocatedBudgetUsd: Double,
    val executedBudgetUsd: Double,
    val kpiScorePct: Int,
    val operationalStatus: String,
    val maneuverProtocol: String,
    val updatedAt: Long
)

@Entity(tableName = "municipal_treasury")
data class MunicipalTreasuryEntryEntity(
    @PrimaryKey val id: String,
    val entryType: String,
    val taxCategory: String,
    val departmentCode: String,
    val sectorName: String,
    val description: String,
    val amountUsd: Double,
    val amountBs: Double,
    val exchangeRate: Double,
    val status: String,
    val legalRef: String,
    val createdAt: Long
)

@Entity(tableName = "municipal_ordinances")
data class MunicipalOrdinanceEntity(
    @PrimaryKey val id: String,
    val docType: String,
    val codeNumber: String,
    val title: String,
    val issuingOrgan: String,
    val sectorScope: String,
    val status: String,
    val summary: String,
    val updatedAt: Long
)

@Entity(tableName = "municipal_alerts")
data class MunicipalAlertEntity(
    @PrimaryKey val id: String,
    val severity: String,
    val category: String,
    val sectorName: String,
    val departmentName: String,
    val title: String,
    val message: String,
    val isAcknowledged: Boolean = false,
    val createdAt: Long
)
