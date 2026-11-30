package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppConfigDao {
    @Query("SELECT * FROM app_config WHERE id = 1 LIMIT 1")
    fun observeConfig(): Flow<AppConfigEntity?>

    @Query("SELECT * FROM app_config WHERE id = 1 LIMIT 1")
    suspend fun getConfig(): AppConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConfig(config: AppConfigEntity)
}

@Dao
interface UserAccountDao {
    @Query("SELECT * FROM user_accounts ORDER BY lastLoginAt DESC")
    fun observeAll(): Flow<List<UserAccountEntity>>

    @Query("SELECT * FROM user_accounts ORDER BY lastLoginAt DESC")
    suspend fun getAllOnce(): List<UserAccountEntity>

    @Query("SELECT * FROM user_accounts WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getByEmail(email: String): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(users: List<UserAccountEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: UserAccountEntity)

    @Query("DELETE FROM user_accounts")
    suspend fun clearAll()
}

@Dao
interface ShiftDao {
    @Query("SELECT * FROM shifts WHERE isActive = 1 LIMIT 1")
    fun observeActiveShift(): Flow<ShiftEntity?>

    @Query("SELECT * FROM shifts WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveShift(): ShiftEntity?

    @Query("SELECT * FROM shifts ORDER BY openedAt DESC")
    fun observeAllShifts(): Flow<List<ShiftEntity>>

    @Query("SELECT * FROM shifts")
    suspend fun getAllShiftsOnce(): List<ShiftEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShift(shift: ShiftEntity)

    @Update
    suspend fun updateShift(shift: ShiftEntity)

    @Query("DELETE FROM shifts")
    suspend fun clearAll()
}

@Dao
interface InventoryDao {
    @Query("SELECT * FROM inventory_items WHERE nicheCode = :nicheCode ORDER BY name ASC")
    fun observeByNiche(nicheCode: String): Flow<List<InventoryItemEntity>>

    @Query("SELECT * FROM inventory_items ORDER BY nicheCode ASC, name ASC")
    suspend fun getAllOnce(): List<InventoryItemEntity>

    @Query("SELECT * FROM inventory_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): InventoryItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<InventoryItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: InventoryItemEntity)

    @Query("UPDATE inventory_items SET currentStock = MAX(0.0, currentStock - :delta) WHERE id = :id")
    suspend fun deductStock(id: String, delta: Double)

    @Query("UPDATE inventory_items SET currentStock = currentStock + :delta WHERE id = :id")
    suspend fun addStock(id: String, delta: Double)

    @Query("DELETE FROM inventory_items")
    suspend fun clearAll()
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE nicheCode = :nicheCode ORDER BY category ASC, name ASC")
    fun observeByNiche(nicheCode: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products")
    suspend fun getAllOnce(): List<ProductEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(product: ProductEntity)

    @Query("UPDATE products SET thumbnailUri = :uri WHERE id = :productId")
    suspend fun updateThumbnail(productId: String, uri: String)

    @Query("DELETE FROM products")
    suspend fun clearAll()
}

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun observeAll(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers")
    suspend fun getAllOnce(): List<CustomerEntity>

    @Query("SELECT * FROM customers WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CustomerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(customers: List<CustomerEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(customer: CustomerEntity)

    @Query("DELETE FROM customers")
    suspend fun clearAll()
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE shiftId = :shiftId ORDER BY createdAt DESC")
    fun observeByShift(shiftId: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions")
    suspend fun getAllOnce(): List<TransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<TransactionEntity>)

    @Query("UPDATE transactions SET webhookSynced = :synced WHERE id = :id")
    suspend fun markSynced(id: String, synced: Boolean)

    @Query("DELETE FROM transactions")
    suspend fun clearAll()
}

@Dao
interface SupplyPurchaseDao {
    @Query("SELECT * FROM supply_purchases WHERE shiftId = :shiftId ORDER BY createdAt DESC")
    fun observeByShift(shiftId: String): Flow<List<SupplyPurchaseEntity>>

    @Query("SELECT * FROM supply_purchases")
    suspend fun getAllOnce(): List<SupplyPurchaseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(purchase: SupplyPurchaseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(purchases: List<SupplyPurchaseEntity>)

    @Query("DELETE FROM supply_purchases")
    suspend fun clearAll()
}

@Dao
interface OperationOrderDao {
    @Query("SELECT * FROM operation_orders WHERE nicheCode = :nicheCode ORDER BY updatedAt DESC")
    fun observeByNiche(nicheCode: String): Flow<List<OperationOrderEntity>>

    @Query("SELECT * FROM operation_orders ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<OperationOrderEntity>>

    @Query("SELECT * FROM operation_orders")
    suspend fun getAllOnce(): List<OperationOrderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(order: OperationOrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(orders: List<OperationOrderEntity>)

    @Query("DELETE FROM operation_orders")
    suspend fun clearAll()
}

@Dao
interface MunicipalSectorDao {
    @Query("SELECT * FROM municipal_sectors ORDER BY zoneCode ASC")
    fun observeAll(): Flow<List<MunicipalSectorEntity>>

    @Query("SELECT * FROM municipal_sectors ORDER BY zoneCode ASC")
    suspend fun getAllOnce(): List<MunicipalSectorEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(sector: MunicipalSectorEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sectors: List<MunicipalSectorEntity>)

    @Query("DELETE FROM municipal_sectors")
    suspend fun clearAll()
}

@Dao
interface MunicipalWorkerDao {
    @Query("SELECT * FROM municipal_workers ORDER BY sectorName ASC, fullName ASC")
    fun observeAll(): Flow<List<MunicipalWorkerEntity>>

    @Query("SELECT * FROM municipal_workers ORDER BY sectorName ASC, fullName ASC")
    suspend fun getAllOnce(): List<MunicipalWorkerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(worker: MunicipalWorkerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(workers: List<MunicipalWorkerEntity>)

    @Query("DELETE FROM municipal_workers")
    suspend fun clearAll()
}

@Dao
interface MunicipalTaskDao {
    @Query("SELECT * FROM municipal_tasks ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<MunicipalTaskEntity>>

    @Query("SELECT * FROM municipal_tasks ORDER BY updatedAt DESC")
    suspend fun getAllOnce(): List<MunicipalTaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(task: MunicipalTaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tasks: List<MunicipalTaskEntity>)

    @Query("DELETE FROM municipal_tasks")
    suspend fun clearAll()
}

@Dao
interface MunicipalPayrollDao {
    @Query("SELECT * FROM municipal_payroll ORDER BY paidAt DESC")
    fun observeAll(): Flow<List<MunicipalPayrollEntity>>

    @Query("SELECT * FROM municipal_payroll ORDER BY paidAt DESC")
    suspend fun getAllOnce(): List<MunicipalPayrollEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: MunicipalPayrollEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<MunicipalPayrollEntity>)

    @Query("DELETE FROM municipal_payroll")
    suspend fun clearAll()
}

@Dao
interface MunicipalWarehouseDao {
    @Query("SELECT * FROM municipal_warehouse ORDER BY category ASC, name ASC")
    fun observeAll(): Flow<List<MunicipalWarehouseEntity>>

    @Query("SELECT * FROM municipal_warehouse ORDER BY category ASC, name ASC")
    suspend fun getAllOnce(): List<MunicipalWarehouseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: MunicipalWarehouseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MunicipalWarehouseEntity>)

    @Query("DELETE FROM municipal_warehouse")
    suspend fun clearAll()
}

@Dao
interface MunicipalDepartmentDao {
    @Query("SELECT * FROM municipal_departments ORDER BY code ASC")
    fun observeAll(): Flow<List<MunicipalDepartmentEntity>>

    @Query("SELECT * FROM municipal_departments ORDER BY code ASC")
    suspend fun getAllOnce(): List<MunicipalDepartmentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(department: MunicipalDepartmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(departments: List<MunicipalDepartmentEntity>)

    @Query("DELETE FROM municipal_departments")
    suspend fun clearAll()
}

@Dao
interface MunicipalTreasuryDao {
    @Query("SELECT * FROM municipal_treasury ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<MunicipalTreasuryEntryEntity>>

    @Query("SELECT * FROM municipal_treasury ORDER BY createdAt DESC")
    suspend fun getAllOnce(): List<MunicipalTreasuryEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: MunicipalTreasuryEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<MunicipalTreasuryEntryEntity>)

    @Query("DELETE FROM municipal_treasury")
    suspend fun clearAll()
}

@Dao
interface MunicipalOrdinanceDao {
    @Query("SELECT * FROM municipal_ordinances ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<MunicipalOrdinanceEntity>>

    @Query("SELECT * FROM municipal_ordinances ORDER BY updatedAt DESC")
    suspend fun getAllOnce(): List<MunicipalOrdinanceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(ordinance: MunicipalOrdinanceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(ordinances: List<MunicipalOrdinanceEntity>)

    @Query("DELETE FROM municipal_ordinances")
    suspend fun clearAll()
}

@Dao
interface MunicipalAlertDao {
    @Query("SELECT * FROM municipal_alerts ORDER BY isAcknowledged ASC, createdAt DESC")
    fun observeAll(): Flow<List<MunicipalAlertEntity>>

    @Query("SELECT * FROM municipal_alerts ORDER BY createdAt DESC")
    suspend fun getAllOnce(): List<MunicipalAlertEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(alert: MunicipalAlertEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(alerts: List<MunicipalAlertEntity>)

    @Query("UPDATE municipal_alerts SET isAcknowledged = :ack WHERE id = :id")
    suspend fun setAcknowledged(id: String, ack: Boolean)

    @Query("DELETE FROM municipal_alerts")
    suspend fun clearAll()
}

@Dao
interface SocialCampaignDao {
    @Query("SELECT * FROM social_campaigns ORDER BY isActive DESC, createdAt DESC")
    fun observeAll(): Flow<List<SocialCampaignEntity>>

    @Query("SELECT * FROM social_campaigns ORDER BY createdAt DESC")
    suspend fun getAllOnce(): List<SocialCampaignEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(campaign: SocialCampaignEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(campaigns: List<SocialCampaignEntity>)

    @Query("DELETE FROM social_campaigns WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM social_campaigns")
    suspend fun clearAll()
}
