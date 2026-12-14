package com.example.data.local

import androidx.room.withTransaction
import com.example.data.model.BusinessNiche
import com.example.data.model.CartItem
import com.example.data.model.DeliveryStatus
import com.example.data.model.JsonCodec
import com.example.data.model.OperationMode
import com.example.data.model.PaymentEntry
import com.example.data.model.SaleLineItem
import com.example.data.model.ShiftType
import com.example.data.model.UserRole
import com.example.data.model.VenezuelaMunicipality
import com.example.data.model.VenezuelaState
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed interface AuthResult {
    data class Success(val user: UserAccountEntity) : AuthResult
    data class Error(val message: String) : AuthResult
}

class NexusRepository(private val db: NexusOpsDatabase) {

    private val configDao = db.appConfigDao()
    private val userDao = db.userAccountDao()
    private val shiftDao = db.shiftDao()
    private val inventoryDao = db.inventoryDao()
    private val productDao = db.productDao()
    private val customerDao = db.customerDao()
    private val transactionDao = db.transactionDao()
    private val supplyPurchaseDao = db.supplyPurchaseDao()
    private val operationOrderDao = db.operationOrderDao()
    private val municipalSectorDao = db.municipalSectorDao()
    private val municipalWorkerDao = db.municipalWorkerDao()
    private val municipalTaskDao = db.municipalTaskDao()
    private val municipalPayrollDao = db.municipalPayrollDao()
    private val municipalWarehouseDao = db.municipalWarehouseDao()
    private val municipalDepartmentDao = db.municipalDepartmentDao()
    private val municipalTreasuryDao = db.municipalTreasuryDao()
    private val municipalOrdinanceDao = db.municipalOrdinanceDao()
    private val municipalAlertDao = db.municipalAlertDao()
    private val socialCampaignDao = db.socialCampaignDao()

    val configFlow: Flow<AppConfigEntity?> = configDao.observeConfig()
    val usersFlow: Flow<List<UserAccountEntity>> = userDao.observeAll()
    val activeShiftFlow: Flow<ShiftEntity?> = shiftDao.observeActiveShift()
    val allShiftsFlow: Flow<List<ShiftEntity>> = shiftDao.observeAllShifts()
    val customersFlow: Flow<List<CustomerEntity>> = customerDao.observeAll()
    val allTransactionsFlow: Flow<List<TransactionEntity>> = transactionDao.observeAll()
    val allOperationsFlow: Flow<List<OperationOrderEntity>> = operationOrderDao.observeAll()
    val municipalSectorsFlow: Flow<List<MunicipalSectorEntity>> = municipalSectorDao.observeAll()
    val municipalWorkersFlow: Flow<List<MunicipalWorkerEntity>> = municipalWorkerDao.observeAll()
    val municipalTasksFlow: Flow<List<MunicipalTaskEntity>> = municipalTaskDao.observeAll()
    val municipalPayrollFlow: Flow<List<MunicipalPayrollEntity>> = municipalPayrollDao.observeAll()
    val municipalWarehouseFlow: Flow<List<MunicipalWarehouseEntity>> = municipalWarehouseDao.observeAll()
    val municipalDepartmentsFlow: Flow<List<MunicipalDepartmentEntity>> = municipalDepartmentDao.observeAll()
    val municipalTreasuryFlow: Flow<List<MunicipalTreasuryEntryEntity>> = municipalTreasuryDao.observeAll()
    val municipalOrdinancesFlow: Flow<List<MunicipalOrdinanceEntity>> = municipalOrdinanceDao.observeAll()
    val municipalAlertsFlow: Flow<List<MunicipalAlertEntity>> = municipalAlertDao.observeAll()
    val socialCampaignsFlow: Flow<List<SocialCampaignEntity>> = socialCampaignDao.observeAll()

    fun observeInventoryByNiche(nicheCode: String): Flow<List<InventoryItemEntity>> =
        inventoryDao.observeByNiche(nicheCode)

    fun observeProductsByNiche(nicheCode: String): Flow<List<ProductEntity>> =
        productDao.observeByNiche(nicheCode)

    fun observeTransactionsByShift(shiftId: String): Flow<List<TransactionEntity>> =
        transactionDao.observeByShift(shiftId)

    fun observePurchasesByShift(shiftId: String): Flow<List<SupplyPurchaseEntity>> =
        supplyPurchaseDao.observeByShift(shiftId)

    fun observeOperationsByNiche(nicheCode: String): Flow<List<OperationOrderEntity>> =
        operationOrderDao.observeByNiche(nicheCode)

    suspend fun ensureSeeded() {
        val existingConfig = configDao.getConfig()
        if (existingConfig == null) {
            seedAllDemoData()
        } else {
            if (userDao.getAllOnce().isEmpty()) {
                userDao.insertAll(DemoDataSeeder.seedUsers())
            }
            if (municipalSectorDao.getAllOnce().isEmpty()) {
                seedMunicipalDemoData()
            } else if (municipalDepartmentDao.getAllOnce().isEmpty()) {
                seedLoppmDataInternal()
            }
            if (socialCampaignDao.getAllOnce().isEmpty()) {
                socialCampaignDao.insertAll(DemoDataSeeder.seedSocialCampaigns())
            }
        }
    }

    suspend fun seedAllDemoData() {
        db.withTransaction {
            configDao.upsertConfig(DemoDataSeeder.defaultConfig())
            userDao.insertAll(DemoDataSeeder.seedUsers())
            inventoryDao.insertAll(DemoDataSeeder.seedInventory())
            productDao.insertAll(DemoDataSeeder.seedProducts())
            customerDao.insertAll(DemoDataSeeder.seedCustomers())
            operationOrderDao.insertAll(DemoDataSeeder.seedDemoOperations())
            socialCampaignDao.insertAll(DemoDataSeeder.seedSocialCampaigns())
            seedMunicipalDataInternal()
        }
    }

    private suspend fun seedMunicipalDemoData() {
        db.withTransaction {
            seedMunicipalDataInternal()
        }
    }

    private suspend fun seedMunicipalDataInternal() {
        municipalSectorDao.insertAll(CitySmartSeeder.seedSectors())
        municipalWorkerDao.insertAll(CitySmartSeeder.seedWorkers())
        municipalTaskDao.insertAll(CitySmartSeeder.seedTasks())
        municipalPayrollDao.insertAll(CitySmartSeeder.seedPayroll())
        municipalWarehouseDao.insertAll(CitySmartSeeder.seedWarehouse())
        seedLoppmDataInternal()
    }

    private suspend fun seedLoppmDataInternal() {
        municipalDepartmentDao.insertAll(LoppmSeeder.seedDepartments())
        municipalTreasuryDao.insertAll(LoppmSeeder.seedTreasuryEntries())
        municipalOrdinanceDao.insertAll(LoppmSeeder.seedOrdinances())
        municipalAlertDao.insertAll(LoppmSeeder.seedInitialAlerts())
    }

    suspend fun registerUser(
        fullName: String,
        email: String,
        companyName: String,
        role: UserRole,
        niche: BusinessNiche,
        password: String
    ): AuthResult {
        val cleanEmail = email.trim().lowercase(Locale.ROOT)
        val cleanName = fullName.trim()
        if (cleanName.length < 2) return AuthResult.Error("Ingresa tu nombre completo")
        if (!cleanEmail.contains("@") || cleanEmail.length < 5) {
            return AuthResult.Error("Ingresa un correo corporativo válido")
        }
        if (password.length < 4) {
            return AuthResult.Error("La contraseña/PIN debe tener al menos 4 caracteres")
        }
        if (userDao.getByEmail(cleanEmail) != null) {
            return AuthResult.Error("Ya existe una cuenta registrada con ese correo")
        }

        val now = System.currentTimeMillis()
        val salt = SecurityHash.generateSalt()
        val newUser = UserAccountEntity(
            id = "usr_${UUID.randomUUID().toString().take(8)}",
            fullName = cleanName,
            email = cleanEmail,
            companyName = companyName.trim().ifBlank { niche.defaultBusinessName },
            role = role.label,
            nicheCode = niche.code,
            passwordHash = SecurityHash.hashPassword(password, salt),
            salt = salt,
            createdAt = now,
            lastLoginAt = now
        )

        db.withTransaction {
            userDao.upsert(newUser)
            val cfg = configDao.getConfig() ?: DemoDataSeeder.defaultConfig()
            configDao.upsertConfig(
                cfg.copy(
                    activeUserId = newUser.id,
                    activeNicheCode = niche.code,
                    businessName = newUser.companyName
                )
            )
        }
        return AuthResult.Success(newUser)
    }

    suspend fun loginUser(email: String, password: String): AuthResult {
        val cleanEmail = email.trim().lowercase(Locale.ROOT)
        if (cleanEmail.isBlank() || password.isBlank()) {
            return AuthResult.Error("Completa correo y contraseña")
        }
        val user = userDao.getByEmail(cleanEmail)
            ?: return AuthResult.Error("Usuario no encontrado en base local")
        if (!SecurityHash.verifyPassword(password, user.salt, user.passwordHash)) {
            return AuthResult.Error("Contraseña incorrecta")
        }
        val updated = user.copy(lastLoginAt = System.currentTimeMillis())
        db.withTransaction {
            userDao.upsert(updated)
            val cfg = configDao.getConfig() ?: DemoDataSeeder.defaultConfig()
            configDao.upsertConfig(
                cfg.copy(
                    activeUserId = updated.id,
                    activeNicheCode = updated.nicheCode,
                    businessName = updated.companyName
                )
            )
        }
        return AuthResult.Success(updated)
    }

    suspend fun quickLoginUser(userId: String): AuthResult {
        val user = userDao.getById(userId)
            ?: return AuthResult.Error("Cuenta no disponible")
        val updated = user.copy(lastLoginAt = System.currentTimeMillis())
        db.withTransaction {
            userDao.upsert(updated)
            val cfg = configDao.getConfig() ?: DemoDataSeeder.defaultConfig()
            configDao.upsertConfig(
                cfg.copy(
                    activeUserId = updated.id,
                    activeNicheCode = updated.nicheCode,
                    businessName = updated.companyName
                )
            )
        }
        return AuthResult.Success(updated)
    }

    suspend fun logoutUser() {
        val cfg = configDao.getConfig() ?: return
        configDao.upsertConfig(cfg.copy(activeUserId = null))
    }

    suspend fun upsertGoogleLinkedUser(
        uid: String,
        fullName: String,
        email: String,
        companyName: String,
        role: UserRole,
        niche: BusinessNiche
    ): UserAccountEntity {
        val cleanEmail = email.trim().lowercase(Locale.ROOT)
        val cleanName = fullName.trim().ifBlank { cleanEmail.substringBefore("@").ifBlank { "Usuario Google" } }
        val existing = userDao.getById(uid) ?: userDao.getByEmail(cleanEmail)
        val now = System.currentTimeMillis()
        val resolvedRole = existing?.role?.let { UserRole.fromLabel(it) } ?: role
        val resolvedNiche = existing?.nicheCode?.let { BusinessNiche.fromCode(it) } ?: niche
        val resolvedCompany = companyName.trim()
            .ifBlank { existing?.companyName.orEmpty() }
            .ifBlank { resolvedNiche.defaultBusinessName }

        val linkedUser = UserAccountEntity(
            id = uid,
            fullName = cleanName,
            email = cleanEmail,
            companyName = resolvedCompany,
            role = if (existing == null) role.label else resolvedRole.label,
            nicheCode = if (existing == null) niche.code else resolvedNiche.code,
            passwordHash = "google_oauth_linked",
            salt = "firebase_auth",
            createdAt = existing?.createdAt ?: now,
            lastLoginAt = now
        )

        db.withTransaction {
            userDao.upsert(linkedUser)
            val cfg = configDao.getConfig() ?: DemoDataSeeder.defaultConfig()
            configDao.upsertConfig(
                cfg.copy(
                    activeUserId = linkedUser.id,
                    activeNicheCode = linkedUser.nicheCode,
                    businessName = linkedUser.companyName
                )
            )
        }
        return linkedUser
    }

    suspend fun switchActiveUserRole(userId: String, newRole: UserRole): UserAccountEntity? {
        val current = userDao.getById(userId) ?: return null
        val updated = current.copy(role = newRole.label, lastLoginAt = System.currentTimeMillis())
        userDao.upsert(updated)
        return updated
    }

    suspend fun resetDemoKeepingEverythingClean() {
        db.withTransaction {
            val currentUserId = configDao.getConfig()?.activeUserId
            shiftDao.clearAll()
            transactionDao.clearAll()
            supplyPurchaseDao.clearAll()
            operationOrderDao.clearAll()
            productDao.clearAll()
            inventoryDao.clearAll()
            customerDao.clearAll()
            userDao.clearAll()
            municipalSectorDao.clearAll()
            municipalWorkerDao.clearAll()
            municipalTaskDao.clearAll()
            municipalPayrollDao.clearAll()
            municipalWarehouseDao.clearAll()
            municipalDepartmentDao.clearAll()
            municipalTreasuryDao.clearAll()
            municipalOrdinanceDao.clearAll()
            municipalAlertDao.clearAll()
            socialCampaignDao.clearAll()
            userDao.insertAll(DemoDataSeeder.seedUsers())
            configDao.upsertConfig(DemoDataSeeder.defaultConfig().copy(activeUserId = currentUserId))
            inventoryDao.insertAll(DemoDataSeeder.seedInventory())
            productDao.insertAll(DemoDataSeeder.seedProducts())
            customerDao.insertAll(DemoDataSeeder.seedCustomers())
            operationOrderDao.insertAll(DemoDataSeeder.seedDemoOperations())
            socialCampaignDao.insertAll(DemoDataSeeder.seedSocialCampaigns())
            seedMunicipalDataInternal()
        }
    }

    suspend fun wipeAllDataCompletely() {
        db.withTransaction {
            shiftDao.clearAll()
            transactionDao.clearAll()
            supplyPurchaseDao.clearAll()
            operationOrderDao.clearAll()
            productDao.clearAll()
            inventoryDao.clearAll()
            customerDao.clearAll()
            userDao.clearAll()
            municipalSectorDao.clearAll()
            municipalWorkerDao.clearAll()
            municipalTaskDao.clearAll()
            municipalPayrollDao.clearAll()
            municipalWarehouseDao.clearAll()
            municipalDepartmentDao.clearAll()
            municipalTreasuryDao.clearAll()
            municipalOrdinanceDao.clearAll()
            municipalAlertDao.clearAll()
            socialCampaignDao.clearAll()
            userDao.insertAll(DemoDataSeeder.seedUsers())
            configDao.upsertConfig(
                DemoDataSeeder.defaultConfig().copy(activeUserId = null, nextTicketSeq = 1)
            )
            customerDao.upsert(DemoDataSeeder.seedCustomers().first())
        }
    }

    suspend fun switchBusinessNiche(niche: BusinessNiche) {
        val current = configDao.getConfig() ?: DemoDataSeeder.defaultConfig()
        configDao.upsertConfig(
            current.copy(
                activeNicheCode = niche.code,
                businessName = niche.defaultBusinessName
            )
        )
        val activeShift = shiftDao.getActiveShift()
        if (activeShift != null) {
            shiftDao.updateShift(activeShift.copy(nicheCode = niche.code))
        }
    }

    suspend fun updateConfig(config: AppConfigEntity) {
        configDao.upsertConfig(config)
    }

    suspend fun updateExchangeRate(newRateBs: Double) {
        val current = configDao.getConfig() ?: return
        configDao.upsertConfig(current.copy(exchangeRateBs = newRateBs.coerceAtLeast(0.01)))
    }

    suspend fun openShift(
        shiftType: ShiftType,
        operatorName: String,
        initialCashUsd: Double,
        initialCashBs: Double,
        exchangeRateBs: Double,
        niche: BusinessNiche
    ): ShiftEntity {
        val stamp = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())
        val shift = ShiftEntity(
            id = "TRN-$stamp-${UUID.randomUUID().toString().take(4).uppercase(Locale.ROOT)}",
            shiftType = shiftType.label,
            operatorName = operatorName.trim().ifBlank { "Operador Principal" },
            nicheCode = niche.code,
            initialCashUsd = initialCashUsd,
            initialCashBs = initialCashBs,
            exchangeRateAtOpen = exchangeRateBs,
            openedAt = System.currentTimeMillis(),
            closedAt = null,
            isActive = true
        )
        db.withTransaction {
            val existing = shiftDao.getActiveShift()
            if (existing != null) {
                shiftDao.updateShift(existing.copy(isActive = false, closedAt = System.currentTimeMillis()))
            }
            shiftDao.insertShift(shift)
            val cfg = configDao.getConfig() ?: DemoDataSeeder.defaultConfig()
            configDao.upsertConfig(
                cfg.copy(
                    activeNicheCode = niche.code,
                    businessName = if (cfg.businessName.isBlank()) niche.defaultBusinessName else cfg.businessName,
                    exchangeRateBs = exchangeRateBs
                )
            )
        }
        return shift
    }

    suspend fun closeActiveShift(): ShiftEntity? {
        val active = shiftDao.getActiveShift() ?: return null
        val closed = active.copy(isActive = false, closedAt = System.currentTimeMillis())
        shiftDao.updateShift(closed)
        return closed
    }

    suspend fun completeSale(
        shift: ShiftEntity,
        config: AppConfigEntity,
        customer: CustomerEntity,
        cartItems: List<CartItem>,
        payments: List<PaymentEntry>,
        discountUsd: Double,
        sendToDeliveryRoute: Boolean,
        deliveryAddress: String,
        deliveryLat: Double,
        deliveryLng: Double,
        redeemLoyaltyReward: Boolean
    ): TransactionEntity {
        return db.withTransaction {
            val latestCfg = configDao.getConfig() ?: config
            val ticketNum = "#NX-${latestCfg.nextTicketSeq}"
            val subtotal = cartItems.sumOf { it.lineTotalUsd }
            val totalUsd = (subtotal - discountUsd).coerceAtLeast(0.0)
            val totalBs = totalUsd * latestCfg.exchangeRateBs
            val now = System.currentTimeMillis()

            val saleLines = cartItems.map {
                SaleLineItem(
                    productId = it.productId,
                    sku = it.sku,
                    productName = it.name,
                    quantity = it.quantity,
                    unitPriceUsd = it.priceUsd,
                    lineTotalUsd = it.lineTotalUsd
                )
            }

            val tx = TransactionEntity(
                id = UUID.randomUUID().toString(),
                ticketNumber = ticketNum,
                shiftId = shift.id,
                nicheCode = latestCfg.activeNicheCode,
                customerId = customer.id,
                customerName = customer.name,
                itemsJson = JsonCodec.encodeSaleItems(saleLines),
                subtotalUsd = subtotal,
                discountUsd = discountUsd,
                totalUsd = totalUsd,
                totalBs = totalBs,
                exchangeRate = latestCfg.exchangeRateBs,
                paymentsJson = JsonCodec.encodePayments(payments),
                createdAt = now,
                webhookSynced = false
            )
            transactionDao.insert(tx)

            cartItems.forEach { cartItem ->
                cartItem.recipe.forEach { ing ->
                    inventoryDao.deductStock(ing.inventoryItemId, ing.quantityRequired * cartItem.quantity)
                }
            }

            if (customer.id != "cust_general") {
                val updatedPoints = if (redeemLoyaltyReward) {
                    1
                } else {
                    (customer.loyaltyPoints + 1).coerceAtMost(customer.loyaltyTarget)
                }
                customerDao.upsert(
                    customer.copy(
                        loyaltyPoints = updatedPoints,
                        totalPurchases = customer.totalPurchases + 1,
                        totalSpentUsd = customer.totalSpentUsd + totalUsd,
                        lastVisitAt = now
                    )
                )
            }

            val needsOps = sendToDeliveryRoute || cartItems.any { it.requiresOperationsPipeline || it.isServiceOrder }
            if (needsOps) {
                val niche = BusinessNiche.fromCode(latestCfg.activeNicheCode)
                val mode = if (sendToDeliveryRoute) OperationMode.DELIVERY else niche.defaultOperationMode
                val summary = cartItems.joinToString(", ") { "${it.quantity}x ${it.name}" }
                operationOrderDao.upsert(
                    OperationOrderEntity(
                        id = UUID.randomUUID().toString(),
                        ticketNumber = ticketNum,
                        shiftId = shift.id,
                        nicheCode = latestCfg.activeNicheCode,
                        customerName = customer.name,
                        customerPhone = customer.phone,
                        summary = summary,
                        stage = 1,
                        mode = mode.name,
                        deliveryStatus = if (sendToDeliveryRoute) DeliveryStatus.ASIGNADO.name else DeliveryStatus.EN_LOCAL.name,
                        driverName = if (sendToDeliveryRoute) "Motorizado #01 (Turno)" else "Estación Principal",
                        lat = deliveryLat,
                        lng = deliveryLng,
                        addressLabel = deliveryAddress.ifBlank { "Retiro en Local / Área Operativa" },
                        createdAt = now,
                        updatedAt = now
                    )
                )
            }

            configDao.upsertConfig(latestCfg.copy(nextTicketSeq = latestCfg.nextTicketSeq + 1))
            tx
        }
    }

    suspend fun markTransactionSynced(transactionId: String, synced: Boolean) {
        transactionDao.markSynced(transactionId, synced)
    }

    suspend fun upsertCustomer(customer: CustomerEntity) {
        customerDao.upsert(customer)
    }

    suspend fun recordSupplyPurchase(
        shiftId: String,
        nicheCode: String,
        inventoryItem: InventoryItemEntity,
        quantityAdded: Double,
        totalCostUsd: Double,
        supplierName: String,
        notes: String
    ) {
        db.withTransaction {
            inventoryDao.addStock(inventoryItem.id, quantityAdded)
            if (quantityAdded > 0 && totalCostUsd > 0) {
                val newUnitCost = totalCostUsd / quantityAdded
                val latest = inventoryDao.getById(inventoryItem.id)
                if (latest != null) {
                    inventoryDao.upsert(latest.copy(unitCostUsd = newUnitCost))
                }
            }
            supplyPurchaseDao.insert(
                SupplyPurchaseEntity(
                    id = UUID.randomUUID().toString(),
                    shiftId = shiftId,
                    nicheCode = nicheCode,
                    inventoryItemId = inventoryItem.id,
                    inventoryItemName = inventoryItem.name,
                    quantityAdded = quantityAdded,
                    unit = inventoryItem.unit,
                    totalCostUsd = totalCostUsd,
                    supplierName = supplierName.ifBlank { "Proveedor Local" },
                    notes = notes,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun upsertInventoryItem(item: InventoryItemEntity) {
        inventoryDao.upsert(item)
    }

    suspend fun updateOperationOrder(order: OperationOrderEntity) {
        operationOrderDao.upsert(order.copy(updatedAt = System.currentTimeMillis()))
    }

    // --- City Smart Municipal Governance CRUD ---

    suspend fun upsertMunicipalSector(sector: MunicipalSectorEntity) {
        municipalSectorDao.upsert(sector)
    }

    suspend fun upsertMunicipalWorker(worker: MunicipalWorkerEntity) {
        municipalWorkerDao.upsert(worker)
    }

    suspend fun upsertMunicipalTask(task: MunicipalTaskEntity) {
        municipalTaskDao.upsert(task.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun recordMunicipalPayroll(record: MunicipalPayrollEntity) {
        municipalPayrollDao.insert(record)
    }

    suspend fun upsertMunicipalWarehouseItem(item: MunicipalWarehouseEntity) {
        municipalWarehouseDao.upsert(item.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun upsertMunicipalDepartment(department: MunicipalDepartmentEntity) {
        municipalDepartmentDao.upsert(department.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun upsertMunicipalTreasuryEntry(entry: MunicipalTreasuryEntryEntity) {
        municipalTreasuryDao.upsert(entry)
    }

    suspend fun upsertMunicipalOrdinance(ordinance: MunicipalOrdinanceEntity) {
        municipalOrdinanceDao.upsert(ordinance.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun upsertMunicipalAlert(alert: MunicipalAlertEntity) {
        municipalAlertDao.upsert(alert)
    }

    suspend fun insertMunicipalAlerts(alerts: List<MunicipalAlertEntity>) {
        if (alerts.isNotEmpty()) municipalAlertDao.insertAll(alerts)
    }

    suspend fun acknowledgeMunicipalAlert(alertId: String, ack: Boolean = true) {
        municipalAlertDao.setAcknowledged(alertId, ack)
    }

    // --- Pro License, Product Thumbnails, Social Campaigns, Client & Worker Restricted Flows, Territory ---

    suspend fun activateLicense(rawCode: String): Boolean {
        val clean = rawCode.trim()
        if (clean != "25813887") return false
        val cfg = configDao.getConfig() ?: DemoDataSeeder.defaultConfig()
        configDao.upsertConfig(cfg.copy(isProLicensed = true, licenseCode = clean))
        return true
    }

    suspend fun updateProductThumbnail(productId: String, uri: String) {
        productDao.updateThumbnail(productId, uri)
    }

    suspend fun upsertSocialCampaign(campaign: SocialCampaignEntity) {
        socialCampaignDao.upsert(campaign)
    }

    suspend fun deleteSocialCampaign(campaignId: String) {
        socialCampaignDao.deleteById(campaignId)
    }

    suspend fun incrementCampaignShares(campaign: SocialCampaignEntity) {
        socialCampaignDao.upsert(campaign.copy(sharesCount = campaign.sharesCount + 1))
    }

    suspend fun submitClientPortalOrder(
        clientUser: UserAccountEntity,
        cartItems: List<CartItem>,
        payment: PaymentEntry,
        deliveryAddress: String,
        deliveryLat: Double,
        deliveryLng: Double
    ): TransactionEntity {
        return db.withTransaction {
            val latestCfg = configDao.getConfig() ?: DemoDataSeeder.defaultConfig()
            val activeShift = shiftDao.getActiveShift()
            val shiftId = activeShift?.id ?: "CLIENT-PORTAL"
            val ticketNum = "#NX-${latestCfg.nextTicketSeq}"
            val totalUsd = cartItems.sumOf { it.lineTotalUsd }.coerceAtLeast(0.0)
            val totalBs = totalUsd * latestCfg.exchangeRateBs
            val now = System.currentTimeMillis()

            val existingCustomer = customerDao.getAllOnce().firstOrNull {
                it.email.equals(clientUser.email, ignoreCase = true) ||
                    it.name.equals(clientUser.fullName, ignoreCase = true)
            } ?: CustomerEntity(
                id = "cust_${clientUser.id}",
                name = clientUser.fullName,
                phone = latestCfg.whatsappHandle,
                email = clientUser.email,
                loyaltyPoints = 1,
                loyaltyTarget = 10,
                totalPurchases = 0,
                totalSpentUsd = 0.0,
                lastVisitAt = now,
                notes = "Cliente Portal Auto-Atención"
            )

            val saleLines = cartItems.map {
                SaleLineItem(
                    productId = it.productId,
                    sku = it.sku,
                    productName = it.name,
                    quantity = it.quantity,
                    unitPriceUsd = it.priceUsd,
                    lineTotalUsd = it.lineTotalUsd
                )
            }

            val tx = TransactionEntity(
                id = UUID.randomUUID().toString(),
                ticketNumber = ticketNum,
                shiftId = shiftId,
                nicheCode = latestCfg.activeNicheCode,
                customerId = existingCustomer.id,
                customerName = existingCustomer.name,
                itemsJson = JsonCodec.encodeSaleItems(saleLines),
                subtotalUsd = totalUsd,
                discountUsd = 0.0,
                totalUsd = totalUsd,
                totalBs = totalBs,
                exchangeRate = latestCfg.exchangeRateBs,
                paymentsJson = JsonCodec.encodePayments(listOf(payment)),
                createdAt = now,
                webhookSynced = false
            )
            transactionDao.insert(tx)

            cartItems.forEach { cartItem ->
                cartItem.recipe.forEach { ing ->
                    inventoryDao.deductStock(ing.inventoryItemId, ing.quantityRequired * cartItem.quantity)
                }
            }

            customerDao.upsert(
                existingCustomer.copy(
                    loyaltyPoints = (existingCustomer.loyaltyPoints + 1).coerceAtMost(existingCustomer.loyaltyTarget),
                    totalPurchases = existingCustomer.totalPurchases + 1,
                    totalSpentUsd = existingCustomer.totalSpentUsd + totalUsd,
                    lastVisitAt = now
                )
            )

            val summary = cartItems.joinToString(", ") { "${it.quantity}x ${it.name}" }
            operationOrderDao.upsert(
                OperationOrderEntity(
                    id = UUID.randomUUID().toString(),
                    ticketNumber = ticketNum,
                    shiftId = shiftId,
                    nicheCode = latestCfg.activeNicheCode,
                    customerName = existingCustomer.name,
                    customerPhone = existingCustomer.phone,
                    summary = "Portal Cliente • $summary",
                    stage = 1,
                    mode = OperationMode.DELIVERY.name,
                    deliveryStatus = DeliveryStatus.ASIGNADO.name,
                    driverName = "Despacho Digital",
                    lat = deliveryLat,
                    lng = deliveryLng,
                    addressLabel = deliveryAddress.ifBlank { "Retiro / Delivery Portal Cliente" },
                    createdAt = now,
                    updatedAt = now
                )
            )

            configDao.upsertConfig(latestCfg.copy(nextTicketSeq = latestCfg.nextTicketSeq + 1))
            tx
        }
    }

    suspend fun submitRestrictedFieldFaultReport(
        reporterName: String,
        reporterRole: String,
        sector: MunicipalSectorEntity,
        category: String,
        title: String,
        description: String,
        photoUri: String
    ) {
        val now = System.currentTimeMillis()
        db.withTransaction {
            val task = MunicipalTaskEntity(
                id = "tsk_${UUID.randomUUID().toString().take(8)}",
                category = category,
                sectorId = sector.id,
                sectorName = sector.name,
                title = title.trim(),
                description = "${description.trim()}\n[Reportado por $reporterRole: $reporterName]",
                assignedSupervisor = sector.supervisorName,
                assignedCrew = "Por asignar • Reporte $reporterRole",
                priority = "ALTA",
                status = "REPORTADO",
                progressPct = 10,
                hoursLogged = 0.0,
                budgetUsd = 0.0,
                householdsAffected = 25,
                lat = sector.lat,
                lng = sector.lng,
                photoUri = photoUri,
                createdAt = now,
                updatedAt = now
            )
            municipalTaskDao.upsert(task)

            if (category == "FALLA") {
                municipalSectorDao.upsert(sector.copy(openFaultsCount = sector.openFaultsCount + 1))
                municipalAlertDao.upsert(
                    MunicipalAlertEntity(
                        id = "alr_${UUID.randomUUID().toString().take(8)}",
                        severity = "ALTA",
                        category = "COMUNIDAD",
                        sectorName = sector.name,
                        departmentName = "Atención Ciudadana / Campo",
                        title = title.trim(),
                        message = "$reporterName ($reporterRole): ${description.trim().ifBlank { title.trim() }}",
                        isAcknowledged = false,
                        createdAt = now
                    )
                )
            }
        }
    }

    suspend fun syncTerritoryJurisdictionSectors(
        govLevel: String,
        state: VenezuelaState,
        municipality: VenezuelaMunicipality
    ): MunicipalSectorEntity {
        val now = System.currentTimeMillis()
        val prefix = "VZ-${state.id.take(3).uppercase(Locale.ROOT)}-${municipality.id.take(3).uppercase(Locale.ROOT)}"
        val primaryId = "sec_vz_${state.id}_${municipality.id}"

        val subZones = listOf(
            Triple(
                primaryId,
                "$prefix-01",
                Triple("${municipality.name} • Casco Central (${state.name})", 0.0 to 0.0, 82)
            ),
            Triple(
                "${primaryId}_norte",
                "$prefix-02",
                Triple("${municipality.name} • Eje Norte Comercial", 0.011 to 0.009, 74)
            ),
            Triple(
                "${primaryId}_sur",
                "$prefix-03",
                Triple("${municipality.name} • Parroquia Sur Comunal", -0.012 to -0.008, 54)
            ),
            Triple(
                "${primaryId}_ind",
                "$prefix-04",
                Triple("${municipality.name} • Corredor Industrial & Vial", 0.006 to -0.014, 91)
            )
        )

        val sectorEntities = subZones.mapIndexed { idx, (secId, zoneCode, info) ->
            val (secName, offsets, wastePct) = info
            MunicipalSectorEntity(
                id = secId,
                zoneCode = zoneCode,
                name = secName,
                lat = municipality.lat + offsets.first,
                lng = municipality.lng + offsets.second,
                supervisorName = when (idx) {
                    0 -> "Coord. ${municipality.name}"
                    1 -> "Ing. Sector Norte"
                    2 -> "Sup. Comuna Sur"
                    else -> "Jefe Vialidad ${state.name.take(8)}"
                },
                supervisorPhone = "58412555019$idx",
                personnelBreakdown = when (idx) {
                    0 -> "10 Aseo • 6 Obras • 4 Inspectores • 3 Censo"
                    1 -> "8 Aseo • 4 Obras • 2 Fiscales Tributos"
                    2 -> "6 Aseo • 5 Obras • 4 Promotores 1x10"
                    else -> "5 Aseo • 7 Obras Viales • 2 Maquinaria"
                },
                residenceAreasSummary = "Parroquias de ${municipality.name}, ${state.name} (${state.region})",
                totalWorkers = 18 - (idx * 2),
                activeWorkersNow = 16 - (idx * 2),
                wasteSchedule = "Ruta ${zoneCode} • 06:00 AM",
                wasteStatus = if (wastePct >= 85) "COMPLETADO" else "EN_RUTA",
                wasteProgressPct = wastePct,
                householdsCensused = 1200 - (idx * 180),
                housingUnitsImproved = 64 - (idx * 9),
                activeWorksCount = 3 - (idx % 2),
                openFaultsCount = if (idx == 2) 3 else 1,
                latestReportTitle = "Jurisdicción Activa: $govLevel • ${secName.substringAfter("•").trim()}",
                latestReportBody = "Monitoreo GPS en vivo sincronizado para ${municipality.name}, Edo. ${state.name}.",
                latestReportBy = "Centro Territorial City Smart",
                latestReportUpdatedAt = now
            )
        }

        val syncedWorkers = listOf(
            MunicipalWorkerEntity(
                id = "wrk_vz_${state.id}_${municipality.id}_1",
                fullName = "Cap. Rafael Herrera",
                cedula = "V-15.420.118",
                phone = "584145550101",
                roleType = "Obras Públicas",
                sectorId = sectorEntities[0].id,
                sectorName = sectorEntities[0].name,
                residenceAddress = "Centro ${municipality.name}",
                workStatus = "EN_CAMPO",
                hoursWorkedPeriod = 14.0,
                hourlyRateUsd = 3.5,
                lat = sectorEntities[0].lat + 0.0014,
                lng = sectorEntities[0].lng - 0.0011,
                lastCheckInAt = now,
                lastNote = "Inspección activa en ${municipality.name}"
            ),
            MunicipalWorkerEntity(
                id = "wrk_vz_${state.id}_${municipality.id}_2",
                fullName = "Oper. Luisiana Gómez",
                cedula = "V-19.832.404",
                phone = "584125550102",
                roleType = "Aseo Urbano",
                sectorId = sectorEntities[1].id,
                sectorName = sectorEntities[1].name,
                residenceAddress = "Sector Norte ${municipality.name}",
                workStatus = "EN_RUTA",
                hoursWorkedPeriod = 12.0,
                hourlyRateUsd = 3.0,
                lat = sectorEntities[1].lat - 0.0010,
                lng = sectorEntities[1].lng + 0.0012,
                lastCheckInAt = now,
                lastNote = "Compactadora ruta comercial"
            ),
            MunicipalWorkerEntity(
                id = "wrk_vz_${state.id}_${municipality.id}_3",
                fullName = "Téc. Javier Morales",
                cedula = "V-21.114.902",
                phone = "584245550103",
                roleType = "Inspector 1x10",
                sectorId = sectorEntities[2].id,
                sectorName = sectorEntities[2].name,
                residenceAddress = "Parroquia Sur ${municipality.name}",
                workStatus = "EN_CAMPO",
                hoursWorkedPeriod = 10.5,
                hourlyRateUsd = 3.25,
                lat = sectorEntities[2].lat + 0.0009,
                lng = sectorEntities[2].lng + 0.0015,
                lastCheckInAt = now,
                lastNote = "Levantamiento censo y alumbrado"
            )
        )

        db.withTransaction {
            val cfg = configDao.getConfig() ?: DemoDataSeeder.defaultConfig()
            configDao.upsertConfig(
                cfg.copy(
                    activeGovLevel = govLevel,
                    activeStateId = state.id,
                    activeMunicipalityId = municipality.id
                )
            )
            sectorEntities.forEach { municipalSectorDao.upsert(it) }
            syncedWorkers.forEach { municipalWorkerDao.upsert(it) }
        }
        return sectorEntities.first()
    }

    suspend fun exportFullDatabaseJson(): String {
        val cfg = configDao.getConfig() ?: DemoDataSeeder.defaultConfig()
        val users = userDao.getAllOnce()
        val shifts = shiftDao.getAllShiftsOnce()
        val inventory = inventoryDao.getAllOnce()
        val products = productDao.getAllOnce()
        val customers = customerDao.getAllOnce()
        val transactions = transactionDao.getAllOnce()
        val purchases = supplyPurchaseDao.getAllOnce()
        val ops = operationOrderDao.getAllOnce()
        val sectors = municipalSectorDao.getAllOnce()
        val workers = municipalWorkerDao.getAllOnce()
        val tasks = municipalTaskDao.getAllOnce()
        val payroll = municipalPayrollDao.getAllOnce()
        val warehouse = municipalWarehouseDao.getAllOnce()
        val departments = municipalDepartmentDao.getAllOnce()
        val treasury = municipalTreasuryDao.getAllOnce()
        val ordinances = municipalOrdinanceDao.getAllOnce()
        val alerts = municipalAlertDao.getAllOnce()
        val campaigns = socialCampaignDao.getAllOnce()

        val root = JSONObject()
        root.put("schema", "nexus_ops_pro_backup_v1")
        root.put("exportedAt", System.currentTimeMillis())

        root.put("config", JSONObject().apply {
            put("activeUserId", cfg.activeUserId ?: JSONObject.NULL)
            put("activeNicheCode", cfg.activeNicheCode)
            put("businessName", cfg.businessName)
            put("businessAddress", cfg.businessAddress)
            put("exchangeRateBs", cfg.exchangeRateBs)
            put("ownerPhone", cfg.ownerPhone)
            put("webhookUrl", cfg.webhookUrl)
            put("clientReceiptTemplate", cfg.clientReceiptTemplate)
            put("shiftCloseTemplate", cfg.shiftCloseTemplate)
            put("nextTicketSeq", cfg.nextTicketSeq)
            put("isProLicensed", cfg.isProLicensed)
            put("licenseCode", cfg.licenseCode)
            put("merchantBankCode", cfg.merchantBankCode)
            put("merchantBankName", cfg.merchantBankName)
            put("merchantPagoMovilPhone", cfg.merchantPagoMovilPhone)
            put("merchantDocumentId", cfg.merchantDocumentId)
            put("whatsappHandle", cfg.whatsappHandle)
            put("instagramHandle", cfg.instagramHandle)
            put("tiktokHandle", cfg.tiktokHandle)
            put("facebookPage", cfg.facebookPage)
            put("telegramChannel", cfg.telegramChannel)
            put("activeGovLevel", cfg.activeGovLevel)
            put("activeStateId", cfg.activeStateId)
            put("activeMunicipalityId", cfg.activeMunicipalityId)
        })

        root.put("users", JSONArray().apply {
            users.forEach { u ->
                put(JSONObject().apply {
                    put("id", u.id)
                    put("fullName", u.fullName)
                    put("email", u.email)
                    put("companyName", u.companyName)
                    put("role", u.role)
                    put("nicheCode", u.nicheCode)
                    put("passwordHash", u.passwordHash)
                    put("salt", u.salt)
                    put("createdAt", u.createdAt)
                    put("lastLoginAt", u.lastLoginAt)
                })
            }
        })

        root.put("shifts", JSONArray().apply {
            shifts.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("shiftType", s.shiftType)
                    put("operatorName", s.operatorName)
                    put("nicheCode", s.nicheCode)
                    put("initialCashUsd", s.initialCashUsd)
                    put("initialCashBs", s.initialCashBs)
                    put("exchangeRateAtOpen", s.exchangeRateAtOpen)
                    put("openedAt", s.openedAt)
                    put("closedAt", s.closedAt ?: JSONObject.NULL)
                    put("isActive", s.isActive)
                })
            }
        })

        root.put("inventory", JSONArray().apply {
            inventory.forEach { i ->
                put(JSONObject().apply {
                    put("id", i.id)
                    put("nicheCode", i.nicheCode)
                    put("sku", i.sku)
                    put("name", i.name)
                    put("unit", i.unit)
                    put("currentStock", i.currentStock)
                    put("minThreshold", i.minThreshold)
                    put("unitCostUsd", i.unitCostUsd)
                })
            }
        })

        root.put("products", JSONArray().apply {
            products.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("nicheCode", p.nicheCode)
                    put("sku", p.sku)
                    put("name", p.name)
                    put("category", p.category)
                    put("priceUsd", p.priceUsd)
                    put("unitLabel", p.unitLabel)
                    put("recipeJson", p.recipeJson)
                    put("requiresOperationsPipeline", p.requiresOperationsPipeline)
                    put("isServiceOrder", p.isServiceOrder)
                    put("thumbnailUri", p.thumbnailUri)
                    put("promoBadge", p.promoBadge)
                })
            }
        })

        root.put("customers", JSONArray().apply {
            customers.forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id)
                    put("name", c.name)
                    put("phone", c.phone)
                    put("email", c.email)
                    put("loyaltyPoints", c.loyaltyPoints)
                    put("loyaltyTarget", c.loyaltyTarget)
                    put("totalPurchases", c.totalPurchases)
                    put("totalSpentUsd", c.totalSpentUsd)
                    put("lastVisitAt", c.lastVisitAt)
                    put("notes", c.notes)
                })
            }
        })

        root.put("transactions", JSONArray().apply {
            transactions.forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id)
                    put("ticketNumber", t.ticketNumber)
                    put("shiftId", t.shiftId)
                    put("nicheCode", t.nicheCode)
                    put("customerId", t.customerId)
                    put("customerName", t.customerName)
                    put("itemsJson", t.itemsJson)
                    put("subtotalUsd", t.subtotalUsd)
                    put("discountUsd", t.discountUsd)
                    put("totalUsd", t.totalUsd)
                    put("totalBs", t.totalBs)
                    put("exchangeRate", t.exchangeRate)
                    put("paymentsJson", t.paymentsJson)
                    put("createdAt", t.createdAt)
                    put("webhookSynced", t.webhookSynced)
                })
            }
        })

        root.put("purchases", JSONArray().apply {
            purchases.forEach { sp ->
                put(JSONObject().apply {
                    put("id", sp.id)
                    put("shiftId", sp.shiftId)
                    put("nicheCode", sp.nicheCode)
                    put("inventoryItemId", sp.inventoryItemId)
                    put("inventoryItemName", sp.inventoryItemName)
                    put("quantityAdded", sp.quantityAdded)
                    put("unit", sp.unit)
                    put("totalCostUsd", sp.totalCostUsd)
                    put("supplierName", sp.supplierName)
                    put("notes", sp.notes)
                    put("createdAt", sp.createdAt)
                })
            }
        })

        root.put("operations", JSONArray().apply {
            ops.forEach { op ->
                put(JSONObject().apply {
                    put("id", op.id)
                    put("ticketNumber", op.ticketNumber)
                    put("shiftId", op.shiftId)
                    put("nicheCode", op.nicheCode)
                    put("customerName", op.customerName)
                    put("customerPhone", op.customerPhone)
                    put("summary", op.summary)
                    put("stage", op.stage)
                    put("mode", op.mode)
                    put("deliveryStatus", op.deliveryStatus)
                    put("driverName", op.driverName)
                    put("lat", op.lat)
                    put("lng", op.lng)
                    put("addressLabel", op.addressLabel)
                    put("createdAt", op.createdAt)
                    put("updatedAt", op.updatedAt)
                })
            }
        })

        root.put("municipalSectors", JSONArray().apply {
            sectors.forEach { sec ->
                put(JSONObject().apply {
                    put("id", sec.id)
                    put("zoneCode", sec.zoneCode)
                    put("name", sec.name)
                    put("lat", sec.lat)
                    put("lng", sec.lng)
                    put("supervisorName", sec.supervisorName)
                    put("supervisorPhone", sec.supervisorPhone)
                    put("personnelBreakdown", sec.personnelBreakdown)
                    put("residenceAreasSummary", sec.residenceAreasSummary)
                    put("totalWorkers", sec.totalWorkers)
                    put("activeWorkersNow", sec.activeWorkersNow)
                    put("wasteSchedule", sec.wasteSchedule)
                    put("wasteStatus", sec.wasteStatus)
                    put("wasteProgressPct", sec.wasteProgressPct)
                    put("householdsCensused", sec.householdsCensused)
                    put("housingUnitsImproved", sec.housingUnitsImproved)
                    put("activeWorksCount", sec.activeWorksCount)
                    put("openFaultsCount", sec.openFaultsCount)
                    put("latestReportTitle", sec.latestReportTitle)
                    put("latestReportBody", sec.latestReportBody)
                    put("latestReportBy", sec.latestReportBy)
                    put("latestReportUpdatedAt", sec.latestReportUpdatedAt)
                })
            }
        })

        root.put("municipalWorkers", JSONArray().apply {
            workers.forEach { w ->
                put(JSONObject().apply {
                    put("id", w.id)
                    put("fullName", w.fullName)
                    put("cedula", w.cedula)
                    put("phone", w.phone)
                    put("roleType", w.roleType)
                    put("sectorId", w.sectorId)
                    put("sectorName", w.sectorName)
                    put("residenceAddress", w.residenceAddress)
                    put("workStatus", w.workStatus)
                    put("hoursWorkedPeriod", w.hoursWorkedPeriod)
                    put("hourlyRateUsd", w.hourlyRateUsd)
                    put("lat", w.lat)
                    put("lng", w.lng)
                    put("lastCheckInAt", w.lastCheckInAt)
                    put("lastNote", w.lastNote)
                })
            }
        })

        root.put("municipalTasks", JSONArray().apply {
            tasks.forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id)
                    put("category", t.category)
                    put("sectorId", t.sectorId)
                    put("sectorName", t.sectorName)
                    put("title", t.title)
                    put("description", t.description)
                    put("assignedSupervisor", t.assignedSupervisor)
                    put("assignedCrew", t.assignedCrew)
                    put("priority", t.priority)
                    put("status", t.status)
                    put("progressPct", t.progressPct)
                    put("hoursLogged", t.hoursLogged)
                    put("budgetUsd", t.budgetUsd)
                    put("householdsAffected", t.householdsAffected)
                    put("lat", t.lat)
                    put("lng", t.lng)
                    put("photoUri", t.photoUri)
                    put("createdAt", t.createdAt)
                    put("updatedAt", t.updatedAt)
                })
            }
        })

        root.put("municipalPayroll", JSONArray().apply {
            payroll.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("workerId", p.workerId)
                    put("workerName", p.workerName)
                    put("roleType", p.roleType)
                    put("sectorName", p.sectorName)
                    put("periodLabel", p.periodLabel)
                    put("hoursPaid", p.hoursPaid)
                    put("amountUsd", p.amountUsd)
                    put("amountBs", p.amountBs)
                    put("exchangeRate", p.exchangeRate)
                    put("paymentMethod", p.paymentMethod)
                    put("referenceCode", p.referenceCode)
                    put("paidAt", p.paidAt)
                })
            }
        })

        root.put("municipalWarehouse", JSONArray().apply {
            warehouse.forEach { wh ->
                put(JSONObject().apply {
                    put("id", wh.id)
                    put("sku", wh.sku)
                    put("name", wh.name)
                    put("category", wh.category)
                    put("unit", wh.unit)
                    put("quantity", wh.quantity)
                    put("minThreshold", wh.minThreshold)
                    put("unitValueUsd", wh.unitValueUsd)
                    put("warehouseZone", wh.warehouseZone)
                    put("photoUri", wh.photoUri)
                    put("lastAuditNote", wh.lastAuditNote)
                    put("updatedAt", wh.updatedAt)
                })
            }
        })

        root.put("municipalDepartments", JSONArray().apply {
            departments.forEach { d ->
                put(JSONObject().apply {
                    put("id", d.id)
                    put("code", d.code)
                    put("name", d.name)
                    put("loppmBranch", d.loppmBranch)
                    put("legalBasis", d.legalBasis)
                    put("headName", d.headName)
                    put("headTitle", d.headTitle)
                    put("staffCount", d.staffCount)
                    put("allocatedBudgetUsd", d.allocatedBudgetUsd)
                    put("executedBudgetUsd", d.executedBudgetUsd)
                    put("kpiScorePct", d.kpiScorePct)
                    put("operationalStatus", d.operationalStatus)
                    put("maneuverProtocol", d.maneuverProtocol)
                    put("updatedAt", d.updatedAt)
                })
            }
        })

        root.put("municipalTreasury", JSONArray().apply {
            treasury.forEach { tr ->
                put(JSONObject().apply {
                    put("id", tr.id)
                    put("entryType", tr.entryType)
                    put("taxCategory", tr.taxCategory)
                    put("departmentCode", tr.departmentCode)
                    put("sectorName", tr.sectorName)
                    put("description", tr.description)
                    put("amountUsd", tr.amountUsd)
                    put("amountBs", tr.amountBs)
                    put("exchangeRate", tr.exchangeRate)
                    put("status", tr.status)
                    put("legalRef", tr.legalRef)
                    put("createdAt", tr.createdAt)
                })
            }
        })

        root.put("municipalOrdinances", JSONArray().apply {
            ordinances.forEach { ord ->
                put(JSONObject().apply {
                    put("id", ord.id)
                    put("docType", ord.docType)
                    put("codeNumber", ord.codeNumber)
                    put("title", ord.title)
                    put("issuingOrgan", ord.issuingOrgan)
                    put("sectorScope", ord.sectorScope)
                    put("status", ord.status)
                    put("summary", ord.summary)
                    put("updatedAt", ord.updatedAt)
                })
            }
        })

        root.put("municipalAlerts", JSONArray().apply {
            alerts.forEach { al ->
                put(JSONObject().apply {
                    put("id", al.id)
                    put("severity", al.severity)
                    put("category", al.category)
                    put("sectorName", al.sectorName)
                    put("departmentName", al.departmentName)
                    put("title", al.title)
                    put("message", al.message)
                    put("isAcknowledged", al.isAcknowledged)
                    put("createdAt", al.createdAt)
                })
            }
        })

        root.put("socialCampaigns", JSONArray().apply {
            campaigns.forEach { cmp ->
                put(JSONObject().apply {
                    put("id", cmp.id)
                    put("nicheCode", cmp.nicheCode)
                    put("title", cmp.title)
                    put("message", cmp.message)
                    put("discountBadge", cmp.discountBadge)
                    put("targetNetwork", cmp.targetNetwork)
                    put("linkedProductId", cmp.linkedProductId)
                    put("isActive", cmp.isActive)
                    put("sharesCount", cmp.sharesCount)
                    put("createdAt", cmp.createdAt)
                })
            }
        })

        return root.toString(2)
    }

    suspend fun importFullDatabaseJson(rawJson: String): Int {
        val root = JSONObject(rawJson)
        require(root.optString("schema") == "nexus_ops_pro_backup_v1") {
            "Formato de respaldo JSON inválido"
        }

        var importedCount = 0
        db.withTransaction {
            shiftDao.clearAll()
            transactionDao.clearAll()
            supplyPurchaseDao.clearAll()
            operationOrderDao.clearAll()
            productDao.clearAll()
            inventoryDao.clearAll()
            customerDao.clearAll()
            userDao.clearAll()
            municipalSectorDao.clearAll()
            municipalWorkerDao.clearAll()
            municipalTaskDao.clearAll()
            municipalPayrollDao.clearAll()
            municipalWarehouseDao.clearAll()
            municipalDepartmentDao.clearAll()
            municipalTreasuryDao.clearAll()
            municipalOrdinanceDao.clearAll()
            municipalAlertDao.clearAll()
            socialCampaignDao.clearAll()

            root.optJSONObject("config")?.let { c ->
                configDao.upsertConfig(
                    AppConfigEntity(
                        id = 1,
                        activeUserId = if (c.isNull("activeUserId")) null else c.optString("activeUserId"),
                        activeNicheCode = c.optString("activeNicheCode", BusinessNiche.RESTAURANT.code),
                        businessName = c.optString("businessName", "Nexus Ops Pro"),
                        businessAddress = c.optString("businessAddress", ""),
                        exchangeRateBs = c.optDouble("exchangeRateBs", 45.5),
                        ownerPhone = c.optString("ownerPhone", ""),
                        webhookUrl = c.optString("webhookUrl", ""),
                        clientReceiptTemplate = c.optString("clientReceiptTemplate", ""),
                        shiftCloseTemplate = c.optString("shiftCloseTemplate", ""),
                        nextTicketSeq = c.optInt("nextTicketSeq", 101),
                        isProLicensed = c.optBoolean("isProLicensed", false),
                        licenseCode = c.optString("licenseCode", ""),
                        merchantBankCode = c.optString("merchantBankCode", "0134"),
                        merchantBankName = c.optString("merchantBankName", "Banesco"),
                        merchantPagoMovilPhone = c.optString("merchantPagoMovilPhone", "04125550199"),
                        merchantDocumentId = c.optString("merchantDocumentId", "J-50123456-7"),
                        whatsappHandle = c.optString("whatsappHandle", "584125550199"),
                        instagramHandle = c.optString("instagramHandle", "@nexusops.pro"),
                        tiktokHandle = c.optString("tiktokHandle", "@nexusops.pro"),
                        facebookPage = c.optString("facebookPage", "NexusOpsProVE"),
                        telegramChannel = c.optString("telegramChannel", "@nexusops_ve"),
                        activeGovLevel = c.optString("activeGovLevel", "ALCALDE"),
                        activeStateId = c.optString("activeStateId", "miranda"),
                        activeMunicipalityId = c.optString("activeMunicipalityId", "chacao")
                    )
                )
            }

            val usersArr = root.optJSONArray("users")
            if (usersArr != null) {
                val list = mutableListOf<UserAccountEntity>()
                for (i in 0 until usersArr.length()) {
                    val o = usersArr.getJSONObject(i)
                    list.add(
                        UserAccountEntity(
                            id = o.getString("id"),
                            fullName = o.getString("fullName"),
                            email = o.getString("email"),
                            companyName = o.optString("companyName", "Nexus Ops Pro"),
                            role = o.optString("role", UserRole.ADMIN.label),
                            nicheCode = o.optString("nicheCode", BusinessNiche.RESTAURANT.code),
                            passwordHash = o.getString("passwordHash"),
                            salt = o.getString("salt"),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                            lastLoginAt = o.optLong("lastLoginAt", System.currentTimeMillis())
                        )
                    )
                }
                userDao.insertAll(list)
                importedCount += list.size
            } else {
                userDao.insertAll(DemoDataSeeder.seedUsers())
            }

            root.optJSONArray("shifts")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    shiftDao.insertShift(
                        ShiftEntity(
                            id = o.getString("id"),
                            shiftType = o.getString("shiftType"),
                            operatorName = o.getString("operatorName"),
                            nicheCode = o.getString("nicheCode"),
                            initialCashUsd = o.getDouble("initialCashUsd"),
                            initialCashBs = o.getDouble("initialCashBs"),
                            exchangeRateAtOpen = o.getDouble("exchangeRateAtOpen"),
                            openedAt = o.getLong("openedAt"),
                            closedAt = if (o.isNull("closedAt")) null else o.getLong("closedAt"),
                            isActive = o.getBoolean("isActive")
                        )
                    )
                    importedCount++
                }
            }

            root.optJSONArray("inventory")?.let { arr ->
                val list = mutableListOf<InventoryItemEntity>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        InventoryItemEntity(
                            id = o.getString("id"),
                            nicheCode = o.getString("nicheCode"),
                            sku = o.getString("sku"),
                            name = o.getString("name"),
                            unit = o.getString("unit"),
                            currentStock = o.getDouble("currentStock"),
                            minThreshold = o.getDouble("minThreshold"),
                            unitCostUsd = o.getDouble("unitCostUsd")
                        )
                    )
                }
                inventoryDao.insertAll(list)
                importedCount += list.size
            }

            root.optJSONArray("products")?.let { arr ->
                val list = mutableListOf<ProductEntity>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        ProductEntity(
                            id = o.getString("id"),
                            nicheCode = o.getString("nicheCode"),
                            sku = o.getString("sku"),
                            name = o.getString("name"),
                            category = o.getString("category"),
                            priceUsd = o.getDouble("priceUsd"),
                            unitLabel = o.getString("unitLabel"),
                            recipeJson = o.getString("recipeJson"),
                            requiresOperationsPipeline = o.getBoolean("requiresOperationsPipeline"),
                            isServiceOrder = o.getBoolean("isServiceOrder"),
                            thumbnailUri = o.optString("thumbnailUri", ""),
                            promoBadge = o.optString("promoBadge", "")
                        )
                    )
                }
                productDao.insertAll(list)
                importedCount += list.size
            }

            root.optJSONArray("customers")?.let { arr ->
                val list = mutableListOf<CustomerEntity>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        CustomerEntity(
                            id = o.getString("id"),
                            name = o.getString("name"),
                            phone = o.optString("phone", ""),
                            email = o.optString("email", ""),
                            loyaltyPoints = o.optInt("loyaltyPoints", 0),
                            loyaltyTarget = o.optInt("loyaltyTarget", 10),
                            totalPurchases = o.optInt("totalPurchases", 0),
                            totalSpentUsd = o.optDouble("totalSpentUsd", 0.0),
                            lastVisitAt = o.optLong("lastVisitAt", System.currentTimeMillis()),
                            notes = o.optString("notes", "")
                        )
                    )
                }
                customerDao.insertAll(list)
                importedCount += list.size
            }

            root.optJSONArray("transactions")?.let { arr ->
                val list = mutableListOf<TransactionEntity>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        TransactionEntity(
                            id = o.getString("id"),
                            ticketNumber = o.getString("ticketNumber"),
                            shiftId = o.getString("shiftId"),
                            nicheCode = o.getString("nicheCode"),
                            customerId = o.getString("customerId"),
                            customerName = o.getString("customerName"),
                            itemsJson = o.getString("itemsJson"),
                            subtotalUsd = o.getDouble("subtotalUsd"),
                            discountUsd = o.getDouble("discountUsd"),
                            totalUsd = o.getDouble("totalUsd"),
                            totalBs = o.getDouble("totalBs"),
                            exchangeRate = o.getDouble("exchangeRate"),
                            paymentsJson = o.getString("paymentsJson"),
                            createdAt = o.getLong("createdAt"),
                            webhookSynced = o.optBoolean("webhookSynced", false)
                        )
                    )
                }
                transactionDao.insertAll(list)
                importedCount += list.size
            }

            root.optJSONArray("purchases")?.let { arr ->
                val list = mutableListOf<SupplyPurchaseEntity>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        SupplyPurchaseEntity(
                            id = o.getString("id"),
                            shiftId = o.getString("shiftId"),
                            nicheCode = o.getString("nicheCode"),
                            inventoryItemId = o.getString("inventoryItemId"),
                            inventoryItemName = o.getString("inventoryItemName"),
                            quantityAdded = o.getDouble("quantityAdded"),
                            unit = o.getString("unit"),
                            totalCostUsd = o.getDouble("totalCostUsd"),
                            supplierName = o.getString("supplierName"),
                            notes = o.optString("notes", ""),
                            createdAt = o.getLong("createdAt")
                        )
                    )
                }
                supplyPurchaseDao.insertAll(list)
                importedCount += list.size
            }

            root.optJSONArray("operations")?.let { arr ->
                val list = mutableListOf<OperationOrderEntity>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        OperationOrderEntity(
                            id = o.getString("id"),
                            ticketNumber = o.getString("ticketNumber"),
                            shiftId = o.getString("shiftId"),
                            nicheCode = o.getString("nicheCode"),
                            customerName = o.getString("customerName"),
                            customerPhone = o.optString("customerPhone", ""),
                            summary = o.getString("summary"),
                            stage = o.getInt("stage"),
                            mode = o.getString("mode"),
                            deliveryStatus = o.getString("deliveryStatus"),
                            driverName = o.getString("driverName"),
                            lat = o.getDouble("lat"),
                            lng = o.getDouble("lng"),
                            addressLabel = o.getString("addressLabel"),
                            createdAt = o.getLong("createdAt"),
                            updatedAt = o.getLong("updatedAt")
                        )
                    )
                }
                operationOrderDao.insertAll(list)
                importedCount += list.size
            }

            root.optJSONArray("municipalSectors")?.let { arr ->
                val list = mutableListOf<MunicipalSectorEntity>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        MunicipalSectorEntity(
                            id = o.getString("id"),
                            zoneCode = o.getString("zoneCode"),
                            name = o.getString("name"),
                            lat = o.getDouble("lat"),
                            lng = o.getDouble("lng"),
                            supervisorName = o.getString("supervisorName"),
                            supervisorPhone = o.optString("supervisorPhone", ""),
                            personnelBreakdown = o.optString("personnelBreakdown", ""),
                            residenceAreasSummary = o.optString("residenceAreasSummary", ""),
                            totalWorkers = o.optInt("totalWorkers", 0),
                            activeWorkersNow = o.optInt("activeWorkersNow", 0),
                            wasteSchedule = o.optString("wasteSchedule", ""),
                            wasteStatus = o.optString("wasteStatus", "PENDIENTE"),
                            wasteProgressPct = o.optInt("wasteProgressPct", 0),
                            householdsCensused = o.optInt("householdsCensused", 0),
                            housingUnitsImproved = o.optInt("housingUnitsImproved", 0),
                            activeWorksCount = o.optInt("activeWorksCount", 0),
                            openFaultsCount = o.optInt("openFaultsCount", 0),
                            latestReportTitle = o.optString("latestReportTitle", ""),
                            latestReportBody = o.optString("latestReportBody", ""),
                            latestReportBy = o.optString("latestReportBy", ""),
                            latestReportUpdatedAt = o.optLong("latestReportUpdatedAt", System.currentTimeMillis())
                        )
                    )
                }
                municipalSectorDao.insertAll(list)
                importedCount += list.size
            }

            root.optJSONArray("municipalWorkers")?.let { arr ->
                val list = mutableListOf<MunicipalWorkerEntity>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        MunicipalWorkerEntity(
                            id = o.getString("id"),
                            fullName = o.getString("fullName"),
                            cedula = o.optString("cedula", ""),
                            phone = o.optString("phone", ""),
                            roleType = o.getString("roleType"),
                            sectorId = o.getString("sectorId"),
                            sectorName = o.getString("sectorName"),
                            residenceAddress = o.optString("residenceAddress", ""),
                            workStatus = o.optString("workStatus", "EN_CAMPO"),
                            hoursWorkedPeriod = o.optDouble("hoursWorkedPeriod", 0.0),
                            hourlyRateUsd = o.optDouble("hourlyRateUsd", 3.0),
                            lat = o.getDouble("lat"),
                            lng = o.getDouble("lng"),
                            lastCheckInAt = o.optLong("lastCheckInAt", System.currentTimeMillis()),
                            lastNote = o.optString("lastNote", "")
                        )
                    )
                }
                municipalWorkerDao.insertAll(list)
                importedCount += list.size
            }

            root.optJSONArray("municipalTasks")?.let { arr ->
                val list = mutableListOf<MunicipalTaskEntity>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        MunicipalTaskEntity(
                            id = o.getString("id"),
                            category = o.getString("category"),
                            sectorId = o.getString("sectorId"),
                            sectorName = o.getString("sectorName"),
                            title = o.getString("title"),
                            description = o.optString("description", ""),
                            assignedSupervisor = o.optString("assignedSupervisor", ""),
                            assignedCrew = o.optString("assignedCrew", ""),
                            priority = o.optString("priority", "MEDIA"),
                            status = o.optString("status", "REPORTADO"),
                            progressPct = o.optInt("progressPct", 0),
                            hoursLogged = o.optDouble("hoursLogged", 0.0),
                            budgetUsd = o.optDouble("budgetUsd", 0.0),
                            householdsAffected = o.optInt("householdsAffected", 0),
                            lat = o.getDouble("lat"),
                            lng = o.getDouble("lng"),
                            photoUri = o.optString("photoUri", ""),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                            updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
                municipalTaskDao.insertAll(list)
                importedCount += list.size
            }

            root.optJSONArray("municipalPayroll")?.let { arr ->
                val list = mutableListOf<MunicipalPayrollEntity>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        MunicipalPayrollEntity(
                            id = o.getString("id"),
                            workerId = o.getString("workerId"),
                            workerName = o.getString("workerName"),
                            roleType = o.optString("roleType", ""),
                            sectorName = o.optString("sectorName", ""),
                            periodLabel = o.optString("periodLabel", "Quincena"),
                            hoursPaid = o.optDouble("hoursPaid", 0.0),
                            amountUsd = o.optDouble("amountUsd", 0.0),
                            amountBs = o.optDouble("amountBs", 0.0),
                            exchangeRate = o.optDouble("exchangeRate", 45.5),
                            paymentMethod = o.optString("paymentMethod", "Pago Móvil"),
                            referenceCode = o.optString("referenceCode", ""),
                            paidAt = o.optLong("paidAt", System.currentTimeMillis())
                        )
                    )
                }
                municipalPayrollDao.insertAll(list)
                importedCount += list.size
            }

            root.optJSONArray("municipalWarehouse")?.let { arr ->
                val list = mutableListOf<MunicipalWarehouseEntity>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        MunicipalWarehouseEntity(
                            id = o.getString("id"),
                            sku = o.getString("sku"),
                            name = o.getString("name"),
                            category = o.getString("category"),
                            unit = o.getString("unit"),
                            quantity = o.optDouble("quantity", 0.0),
                            minThreshold = o.optDouble("minThreshold", 0.0),
                            unitValueUsd = o.optDouble("unitValueUsd", 0.0),
                            warehouseZone = o.optString("warehouseZone", ""),
                            photoUri = o.optString("photoUri", ""),
                            lastAuditNote = o.optString("lastAuditNote", ""),
                            updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
                municipalWarehouseDao.insertAll(list)
                importedCount += list.size
            }

            root.optJSONArray("municipalDepartments")?.let { arr ->
                val list = mutableListOf<MunicipalDepartmentEntity>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        MunicipalDepartmentEntity(
                            id = o.getString("id"),
                            code = o.getString("code"),
                            name = o.getString("name"),
                            loppmBranch = o.optString("loppmBranch", "DIRECCION"),
                            legalBasis = o.optString("legalBasis", ""),
                            headName = o.optString("headName", ""),
                            headTitle = o.optString("headTitle", ""),
                            staffCount = o.optInt("staffCount", 0),
                            allocatedBudgetUsd = o.optDouble("allocatedBudgetUsd", 0.0),
                            executedBudgetUsd = o.optDouble("executedBudgetUsd", 0.0),
                            kpiScorePct = o.optInt("kpiScorePct", 0),
                            operationalStatus = o.optString("operationalStatus", "ACTIVO"),
                            maneuverProtocol = o.optString("maneuverProtocol", ""),
                            updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
                municipalDepartmentDao.insertAll(list)
                importedCount += list.size
            }

            root.optJSONArray("municipalTreasury")?.let { arr ->
                val list = mutableListOf<MunicipalTreasuryEntryEntity>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        MunicipalTreasuryEntryEntity(
                            id = o.getString("id"),
                            entryType = o.getString("entryType"),
                            taxCategory = o.getString("taxCategory"),
                            departmentCode = o.optString("departmentCode", ""),
                            sectorName = o.optString("sectorName", ""),
                            description = o.optString("description", ""),
                            amountUsd = o.optDouble("amountUsd", 0.0),
                            amountBs = o.optDouble("amountBs", 0.0),
                            exchangeRate = o.optDouble("exchangeRate", 45.5),
                            status = o.optString("status", "RECAUDADO"),
                            legalRef = o.optString("legalRef", ""),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
                municipalTreasuryDao.insertAll(list)
                importedCount += list.size
            }

            root.optJSONArray("municipalOrdinances")?.let { arr ->
                val list = mutableListOf<MunicipalOrdinanceEntity>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        MunicipalOrdinanceEntity(
                            id = o.getString("id"),
                            docType = o.getString("docType"),
                            codeNumber = o.getString("codeNumber"),
                            title = o.getString("title"),
                            issuingOrgan = o.optString("issuingOrgan", ""),
                            sectorScope = o.optString("sectorScope", ""),
                            status = o.optString("status", "VIGENTE"),
                            summary = o.optString("summary", ""),
                            updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
                municipalOrdinanceDao.insertAll(list)
                importedCount += list.size
            }

            root.optJSONArray("municipalAlerts")?.let { arr ->
                val list = mutableListOf<MunicipalAlertEntity>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        MunicipalAlertEntity(
                            id = o.getString("id"),
                            severity = o.optString("severity", "ALTA"),
                            category = o.optString("category", "OPERACION"),
                            sectorName = o.optString("sectorName", ""),
                            departmentName = o.optString("departmentName", ""),
                            title = o.optString("title", ""),
                            message = o.optString("message", ""),
                            isAcknowledged = o.optBoolean("isAcknowledged", false),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
                municipalAlertDao.insertAll(list)
                importedCount += list.size
            }

            root.optJSONArray("socialCampaigns")?.let { arr ->
                val list = mutableListOf<SocialCampaignEntity>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        SocialCampaignEntity(
                            id = o.getString("id"),
                            nicheCode = o.optString("nicheCode", BusinessNiche.RESTAURANT.code),
                            title = o.getString("title"),
                            message = o.optString("message", ""),
                            discountBadge = o.optString("discountBadge", "PROMO"),
                            targetNetwork = o.optString("targetNetwork", "Instagram & WhatsApp"),
                            linkedProductId = o.optString("linkedProductId", ""),
                            isActive = o.optBoolean("isActive", true),
                            sharesCount = o.optInt("sharesCount", 0),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
                socialCampaignDao.insertAll(list)
                importedCount += list.size
            }
        }
        return importedCount
    }
}
