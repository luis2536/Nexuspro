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
    val nextTicketSeq: Int = 101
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
    val isServiceOrder: Boolean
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
