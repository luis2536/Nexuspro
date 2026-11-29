package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AppConfigEntity::class,
        UserAccountEntity::class,
        ShiftEntity::class,
        InventoryItemEntity::class,
        ProductEntity::class,
        CustomerEntity::class,
        TransactionEntity::class,
        SupplyPurchaseEntity::class,
        OperationOrderEntity::class,
        MunicipalSectorEntity::class,
        MunicipalWorkerEntity::class,
        MunicipalTaskEntity::class,
        MunicipalPayrollEntity::class,
        MunicipalWarehouseEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class NexusOpsDatabase : RoomDatabase() {
    abstract fun appConfigDao(): AppConfigDao
    abstract fun userAccountDao(): UserAccountDao
    abstract fun shiftDao(): ShiftDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun productDao(): ProductDao
    abstract fun customerDao(): CustomerDao
    abstract fun transactionDao(): TransactionDao
    abstract fun supplyPurchaseDao(): SupplyPurchaseDao
    abstract fun operationOrderDao(): OperationOrderDao
    abstract fun municipalSectorDao(): MunicipalSectorDao
    abstract fun municipalWorkerDao(): MunicipalWorkerDao
    abstract fun municipalTaskDao(): MunicipalTaskDao
    abstract fun municipalPayrollDao(): MunicipalPayrollDao
    abstract fun municipalWarehouseDao(): MunicipalWarehouseDao

    companion object {
        @Volatile
        private var INSTANCE: NexusOpsDatabase? = null

        fun getInstance(context: Context): NexusOpsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NexusOpsDatabase::class.java,
                    "nexus_ops_pro_local.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
