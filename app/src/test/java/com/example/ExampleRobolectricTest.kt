package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.DemoDataSeeder
import com.example.data.local.NexusOpsDatabase
import com.example.data.local.NexusRepository
import com.example.data.model.BusinessNiche
import com.example.data.model.CartItem
import com.example.data.model.JsonCodec
import com.example.data.model.PaymentEntry
import com.example.data.model.PaymentMethod
import com.example.data.model.ShiftType
import com.example.util.Formatters
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches Nexus Ops Pro`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Nexus Ops Pro", appName)
    }

    @Test
    fun `whatsapp uri builder uses safe wa me https scheme`() {
        val msg = Formatters.applyTemplate(
            template = "Hola {cliente}, ticket {ticket}, total {total} ({bs}), neto {neto}, turno {turno}",
            cliente = "María Rojas",
            ticket = "#NX-105",
            totalUsd = 10.0,
            totalBs = 455.0,
            turno = "Mañana",
            netoUsd = 110.0
        )
        val uri = Formatters.buildWhatsAppUri("+58 414-288-9901", msg)
        assertEquals("https", uri.scheme)
        assertEquals("wa.me", uri.host)
        assertEquals("/584142889901", uri.path)
        assertTrue(uri.getQueryParameter("text")!!.contains("#NX-105"))
    }

    @Test
    fun `room repository completes sale deducts recipe stock and exports json`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, NexusOpsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = NexusRepository(db)
        repo.ensureSeeded()

        val shift = repo.openShift(
            shiftType = ShiftType.MORNING,
            operatorName = "Carlos",
            initialCashUsd = 100.0,
            initialCashBs = 1000.0,
            exchangeRateBs = 45.5,
            niche = BusinessNiche.RESTAURANT
        )

        val cfg = DemoDataSeeder.defaultConfig()
        val products = repo.observeProductsByNiche(BusinessNiche.RESTAURANT.code).first()
        val burger = products.first { it.sku == "SF-001" }
        val customer = repo.customersFlow.first().first { it.id == "cust_1" }

        val cartItem = CartItem(
            productId = burger.id,
            sku = burger.sku,
            name = burger.name,
            category = burger.category,
            priceUsd = burger.priceUsd,
            quantity = 2,
            recipe = JsonCodec.decodeRecipe(burger.recipeJson),
            requiresOperationsPipeline = burger.requiresOperationsPipeline,
            isServiceOrder = burger.isServiceOrder
        )

        val tx = repo.completeSale(
            shift = shift,
            config = cfg,
            customer = customer,
            cartItems = listOf(cartItem),
            payments = listOf(
                PaymentEntry(
                    methodCode = PaymentMethod.CASH_USD.code,
                    methodLabel = PaymentMethod.CASH_USD.displayName,
                    amountUsd = 17.0,
                    amountBs = 17.0 * 45.5
                )
            ),
            discountUsd = 0.0,
            sendToDeliveryRoute = true,
            deliveryAddress = "Chacao",
            deliveryLat = 10.49,
            deliveryLng = -66.85,
            redeemLoyaltyReward = false
        )

        assertEquals(17.0, tx.totalUsd, 0.01)

        val inventory = repo.observeInventoryByNiche(BusinessNiche.RESTAURANT.code).first()
        val pan = inventory.first { it.id == "inv_rest_pan" }
        // Initial 48 - 2*1 = 46
        assertEquals(46.0, pan.currentStock, 0.01)

        val backupJson = repo.exportFullDatabaseJson()
        assertTrue(backupJson.contains("nexus_ops_pro_backup_v1"))
        val restoredCount = repo.importFullDatabaseJson(backupJson)
        assertTrue(restoredCount > 10)

        db.close()
    }

    @Test
    fun `saas user registration and login verifies pbkdf2 credentials`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, NexusOpsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = NexusRepository(db)
        repo.ensureSeeded()

        val regRes = repo.registerUser(
            fullName = "Ana María Pérez",
            email = "ana@nexus.ve",
            companyName = "AguaPura Valencia",
            role = com.example.data.model.UserRole.ADMIN,
            niche = BusinessNiche.WATER_PLANT,
            password = "nexus2026"
        )
        assertTrue(regRes is com.example.data.local.AuthResult.Success)
        val user = (regRes as com.example.data.local.AuthResult.Success).user
        assertTrue(user.passwordHash.startsWith("pbkdf2_v1:"))

        val badLogin = repo.loginUser("ana@nexus.ve", "wrong")
        assertTrue(badLogin is com.example.data.local.AuthResult.Error)

        val goodLogin = repo.loginUser("ana@nexus.ve", "nexus2026")
        assertTrue(goodLogin is com.example.data.local.AuthResult.Success)

        db.close()
    }

    @Test
    fun `webhook url validator enforces https externally and blocks metadata`() {
        val externalHttps = com.example.util.WebhookClient.validateWebhookUrl("https://api.nexusops.pro/hook")
        assertTrue(externalHttps.isValid)

        val localHttp = com.example.util.WebhookClient.validateWebhookUrl("http://192.168.1.50:8080/webhook")
        assertTrue(localHttp.isValid)

        val externalHttp = com.example.util.WebhookClient.validateWebhookUrl("http://example.com/webhook")
        assertTrue(!externalHttp.isValid)

        val metadataIp = com.example.util.WebhookClient.validateWebhookUrl("http://169.254.169.254/latest/meta-data/")
        assertTrue(!metadataIp.isValid)
    }

    @Test
    fun `geo tracking utils calculates realistic haversine distance eta and maps uri`() {
        val dist = com.example.util.GeoTrackingUtils.haversineDistanceKm(
            com.example.util.GeoTrackingUtils.STORE_ORIGIN_LAT,
            com.example.util.GeoTrackingUtils.STORE_ORIGIN_LNG,
            10.4961,
            -66.8510
        )
        assertTrue(dist in 2.5..4.5)
        val eta = com.example.util.GeoTrackingUtils.estimateEtaMinutes(dist)
        assertTrue(eta in 4..15)
        val mid = com.example.util.GeoTrackingUtils.interpolateCoordinate(10.0, -66.0, 10.2, -66.2, 0.5f)
        assertEquals(10.1, mid.first, 0.0001)
        assertEquals(-66.1, mid.second, 0.0001)

        val uri = com.example.util.GeoTrackingUtils.buildGoogleMapsDirectionsUri(10.4961, -66.8510, "Altamira")
        assertEquals("geo", uri.scheme)
    }

    @Test
    fun `city smart municipal sectors workers payroll and json roundtrip work`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, NexusOpsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = NexusRepository(db)
        repo.ensureSeeded()

        val sectors = repo.municipalSectorsFlow.first()
        val workers = repo.municipalWorkersFlow.first()
        val tasks = repo.municipalTasksFlow.first()
        val warehouse = repo.municipalWarehouseFlow.first()

        assertTrue(sectors.size >= 5)
        assertTrue(workers.size >= 7)
        assertTrue(tasks.size >= 6)
        assertTrue(warehouse.size >= 5)

        val sector = sectors.first()
        repo.upsertMunicipalSector(
            sector.copy(
                latestReportTitle = "Operativo Nocturno Verificado",
                wasteProgressPct = 95
            )
        )
        val updatedSector = repo.municipalSectorsFlow.first().first { it.id == sector.id }
        assertEquals("Operativo Nocturno Verificado", updatedSector.latestReportTitle)
        assertEquals(95, updatedSector.wasteProgressPct)

        val worker = workers.first()
        val expectedUsd = worker.hoursWorkedPeriod * worker.hourlyRateUsd
        repo.recordMunicipalPayroll(
            com.example.data.local.MunicipalPayrollEntity(
                id = "pay_test_1",
                workerId = worker.id,
                workerName = worker.fullName,
                roleType = worker.roleType,
                sectorName = worker.sectorName,
                periodLabel = "Test Quincena",
                hoursPaid = worker.hoursWorkedPeriod,
                amountUsd = expectedUsd,
                amountBs = expectedUsd * 45.5,
                exchangeRate = 45.5,
                paymentMethod = "Pago Móvil",
                referenceCode = "PM-999001",
                paidAt = System.currentTimeMillis()
            )
        )
        val payrollList = repo.municipalPayrollFlow.first()
        assertTrue(payrollList.any { it.referenceCode == "PM-999001" })

        val backupJson = repo.exportFullDatabaseJson()
        assertTrue(backupJson.contains("municipalSectors"))
        assertTrue(backupJson.contains("Operativo Nocturno Verificado"))
        val restored = repo.importFullDatabaseJson(backupJson)
        assertTrue(restored >= 20)

        db.close()
    }
}
