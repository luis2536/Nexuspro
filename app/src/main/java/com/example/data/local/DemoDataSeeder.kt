package com.example.data.local

import com.example.data.model.BusinessNiche
import com.example.data.model.DeliveryStatus
import com.example.data.model.JsonCodec
import com.example.data.model.OperationMode
import com.example.data.model.RecipeIngredient
import com.example.data.model.UserRole
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object SecurityHash {
    private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val PBKDF2_ITERATIONS = 10_000
    private const val PBKDF2_KEY_BITS = 256
    private const val PBKDF2_PREFIX = "pbkdf2_v1:"
    private val secureRandom = SecureRandom()

    fun generateSalt(): String {
        val bytes = ByteArray(16)
        secureRandom.nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun hashPassword(password: String, salt: String): String {
        val spec = PBEKeySpec(
            password.toCharArray(),
            salt.toByteArray(Charsets.UTF_8),
            PBKDF2_ITERATIONS,
            PBKDF2_KEY_BITS
        )
        return try {
            val factory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM)
            val derived = factory.generateSecret(spec).encoded
            PBKDF2_PREFIX + derived.joinToString("") { "%02x".format(it) }
        } finally {
            spec.clearPassword()
        }
    }

    fun verifyPassword(password: String, salt: String, storedHash: String): Boolean {
        val expected = if (storedHash.startsWith(PBKDF2_PREFIX)) {
            hashPassword(password, salt)
        } else {
            legacySha256(password, salt)
        }
        return MessageDigest.isEqual(
            expected.toByteArray(Charsets.UTF_8),
            storedHash.toByteArray(Charsets.UTF_8)
        )
    }

    private fun legacySha256(password: String, salt: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest("$salt:$password".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

object DemoDataSeeder {

    fun defaultConfig(): AppConfigEntity = AppConfigEntity(
        id = 1,
        activeUserId = null,
        activeNicheCode = BusinessNiche.RESTAURANT.code,
        businessName = BusinessNiche.RESTAURANT.defaultBusinessName,
        businessAddress = "Av. Principal Las Mercedes, Local 4B",
        exchangeRateBs = 45.50,
        ownerPhone = "584125550199",
        webhookUrl = "",
        clientReceiptTemplate = "*NEXUS OPS PRO* 🧾\nHola {cliente}, gracias por tu compra!\nTicket: {ticket}\nTotal: {total} ({bs})\nTurno: {turno}\n¡Vuelve pronto!",
        shiftCloseTemplate = "*CIERRE DE TURNO OFICIAL* 📊\nTurno: {turno}\nVentas Brutas: {total} ({bs})\nEfectivo Neto a Entregar: {neto}\nGenerado desde Nexus Ops Pro (Local-First)",
        nextTicketSeq = 104
    )

    fun seedUsers(): List<UserAccountEntity> {
        val now = System.currentTimeMillis()
        val adminSalt = "9f4b8c1d7e2a6035c8d4e1f2a3b4c5d6"
        val mayorSalt = "7c1d9e4f2a6b8053d1e7f9a2b4c6d8e0"
        val cashSalt = "3a7e1f9b5c2d8046e1f3a5b7c9d2e4f6"
        val workerSalt = "5b2e8f1c9a4d7036f2a4b6c8d0e1f3a5"
        val clientSalt = "8d3a7c5e1f9b2046a3b5c7d9e1f2a4b6"
        return listOf(
            UserAccountEntity(
                id = "usr_demo_admin",
                fullName = "Carlos Mendoza",
                email = "admin@nexusops.pro",
                companyName = "Street Food Pro",
                role = UserRole.ADMIN.label,
                nicheCode = BusinessNiche.RESTAURANT.code,
                passwordHash = SecurityHash.hashPassword("1234", adminSalt),
                salt = adminSalt,
                createdAt = now - 86_400_000L,
                lastLoginAt = now - 1_200_000L
            ),
            UserAccountEntity(
                id = "usr_demo_mayor",
                fullName = "Alc. Ricardo Urdaneta",
                email = "alcalde@citysmart.gob.ve",
                companyName = "Alcaldía Smart Chacao",
                role = UserRole.MAYOR.label,
                nicheCode = BusinessNiche.SERVICES.code,
                passwordHash = SecurityHash.hashPassword("1234", mayorSalt),
                salt = mayorSalt,
                createdAt = now - 120_000_000L,
                lastLoginAt = now - 2_400_000L
            ),
            UserAccountEntity(
                id = "usr_demo_cashier",
                fullName = "Valentina Torres",
                email = "caja@nexusops.pro",
                companyName = "AguaPura Pro",
                role = UserRole.CASHIER.label,
                nicheCode = BusinessNiche.WATER_PLANT.code,
                passwordHash = SecurityHash.hashPassword("1234", cashSalt),
                salt = cashSalt,
                createdAt = now - 172_800_000L,
                lastLoginAt = now - 3_600_000L
            ),
            UserAccountEntity(
                id = "usr_demo_worker",
                fullName = "José Gregorio Morales",
                email = "campo@nexusops.pro",
                companyName = "Brigada Operativa",
                role = UserRole.WORKER.label,
                nicheCode = BusinessNiche.SERVICES.code,
                passwordHash = SecurityHash.hashPassword("1234", workerSalt),
                salt = workerSalt,
                createdAt = now - 190_000_000L,
                lastLoginAt = now - 5_400_000L
            ),
            UserAccountEntity(
                id = "usr_demo_client",
                fullName = "María Fernanda Rojas",
                email = "cliente@nexusops.pro",
                companyName = "Portal Cliente VIP",
                role = UserRole.CLIENT.label,
                nicheCode = BusinessNiche.RESTAURANT.code,
                passwordHash = SecurityHash.hashPassword("1234", clientSalt),
                salt = clientSalt,
                createdAt = now - 210_000_000L,
                lastLoginAt = now - 7_200_000L
            )
        )
    }

    fun seedInventory(): List<InventoryItemEntity> = listOf(
        // Perfil A: Restaurante / Comida Rápida
        InventoryItemEntity("inv_rest_pan", BusinessNiche.RESTAURANT.code, "INS-R01", "Pan Brioche Artesanal", "UNIDAD", 48.0, 12.0, 0.45),
        InventoryItemEntity("inv_rest_carne", BusinessNiche.RESTAURANT.code, "INS-R02", "Carne Smash Premium", "GRAMOS", 4200.0, 1000.0, 0.012),
        InventoryItemEntity("inv_rest_queso", BusinessNiche.RESTAURANT.code, "INS-R03", "Queso Cheddar Fundido", "GRAMOS", 1400.0, 400.0, 0.015),
        InventoryItemEntity("inv_rest_salsa", BusinessNiche.RESTAURANT.code, "INS-R04", "Salsa Especial Nexus", "ML", 950.0, 300.0, 0.008),
        InventoryItemEntity("inv_rest_papas", BusinessNiche.RESTAURANT.code, "INS-R05", "Papas Corte Belga", "GRAMOS", 3200.0, 800.0, 0.006),
        InventoryItemEntity("inv_rest_salchicha", BusinessNiche.RESTAURANT.code, "INS-R06", "Salchicha Alemana", "UNIDAD", 22.0, 10.0, 0.65),
        InventoryItemEntity("inv_rest_refresco", BusinessNiche.RESTAURANT.code, "INS-R07", "Refresco Lata 355ml", "UNIDAD", 14.0, 15.0, 0.60), // Critical low demo!
        InventoryItemEntity("inv_rest_tequeno", BusinessNiche.RESTAURANT.code, "INS-R08", "Tequeño Congelado", "UNIDAD", 72.0, 24.0, 0.25),

        // Perfil B: Planta Purificadora (AguaPura Pro)
        InventoryItemEntity("inv_wat_agua", BusinessNiche.WATER_PLANT.code, "INS-W01", "Agua Purificada Ozono", "LITROS", 1850.0, 300.0, 0.015),
        InventoryItemEntity("inv_wat_pet20", BusinessNiche.WATER_PLANT.code, "INS-W02", "Envase Botellón PET 20L", "UNIDAD", 28.0, 10.0, 4.20),
        InventoryItemEntity("inv_wat_poly20", BusinessNiche.WATER_PLANT.code, "INS-W03", "Envase Policarbonato 20L", "UNIDAD", 14.0, 6.0, 7.50),
        InventoryItemEntity("inv_wat_tapa", BusinessNiche.WATER_PLANT.code, "INS-W04", "Tapa Presión Grado Alim.", "UNIDAD", 140.0, 50.0, 0.08),
        InventoryItemEntity("inv_wat_sello", BusinessNiche.WATER_PLANT.code, "INS-W05", "Sello Térmico Seguridad", "UNIDAD", 42.0, 50.0, 0.05), // Critical low demo!
        InventoryItemEntity("inv_wat_bot500", BusinessNiche.WATER_PLANT.code, "INS-W06", "Botella PET 500ml", "UNIDAD", 360.0, 100.0, 0.10),

        // Perfil C: Retail / Ferretería
        InventoryItemEntity("inv_ret_taladro", BusinessNiche.RETAIL.code, "SKU-F01", "Taladro Percutor 650W", "UNIDAD", 7.0, 3.0, 29.00),
        InventoryItemEntity("inv_ret_cable", BusinessNiche.RETAIL.code, "SKU-F02", "Cable THW #12 (Metro)", "UNIDAD", 180.0, 40.0, 0.70),
        InventoryItemEntity("inv_ret_pintura", BusinessNiche.RETAIL.code, "SKU-F03", "Pintura Caucho Galón", "UNIDAD", 11.0, 4.0, 11.50),
        InventoryItemEntity("inv_ret_aceite", BusinessNiche.RETAIL.code, "SKU-F04", "Aceite Motor 20W50", "LITROS", 24.0, 8.0, 4.20),
        InventoryItemEntity("inv_ret_destorn", BusinessNiche.RETAIL.code, "SKU-F05", "Kit Destornilladores Pro", "UNIDAD", 4.0, 5.0, 6.20), // Critical low demo!
        InventoryItemEntity("inv_ret_harina", BusinessNiche.RETAIL.code, "SKU-M01", "Harina Precocida 1Kg", "GRAMOS", 28000.0, 5000.0, 0.00085),

        // Perfil D: Servicios Técnicos / Autolavado
        InventoryItemEntity("inv_srv_shampoo", BusinessNiche.SERVICES.code, "INS-S01", "Shampoo Ph Neutro Snow", "ML", 4500.0, 1000.0, 0.004),
        InventoryItemEntity("inv_srv_cera", BusinessNiche.SERVICES.code, "INS-S02", "Cera Cerámica Spray", "ML", 1800.0, 400.0, 0.01),
        InventoryItemEntity("inv_srv_filtro", BusinessNiche.SERVICES.code, "INS-S03", "Filtro Aceite Universal", "UNIDAD", 16.0, 5.0, 4.50),
        InventoryItemEntity("inv_srv_aceite", BusinessNiche.SERVICES.code, "INS-S04", "Aceite Sintético 5W30", "LITROS", 20.0, 8.0, 5.10),
        InventoryItemEntity("inv_srv_pasta", BusinessNiche.SERVICES.code, "INS-S05", "Pasta Térmica Kryonaut", "GRAMOS", 18.0, 10.0, 0.80),
        InventoryItemEntity("inv_srv_insumo", BusinessNiche.SERVICES.code, "INS-S06", "Kit Desinfección Clínica", "UNIDAD", 9.0, 10.0, 2.50) // Critical low demo!
    )

    fun seedProducts(): List<ProductEntity> = listOf(
        // Perfil A: Street Food Pro
        ProductEntity(
            id = "prod_r1",
            nicheCode = BusinessNiche.RESTAURANT.code,
            sku = "SF-001",
            name = "Doble Smash Burger",
            category = "Burgers",
            priceUsd = 8.50,
            unitLabel = "Combo",
            recipeJson = JsonCodec.encodeRecipe(listOf(
                RecipeIngredient("inv_rest_pan", "Pan Brioche Artesanal", 1.0, "UNIDAD"),
                RecipeIngredient("inv_rest_carne", "Carne Smash Premium", 180.0, "GRAMOS"),
                RecipeIngredient("inv_rest_queso", "Queso Cheddar Fundido", 40.0, "GRAMOS"),
                RecipeIngredient("inv_rest_salsa", "Salsa Especial Nexus", 30.0, "ML")
            )),
            requiresOperationsPipeline = true,
            isServiceOrder = false,
            promoBadge = "TOP VENTAS"
        ),
        ProductEntity(
            id = "prod_r2",
            nicheCode = BusinessNiche.RESTAURANT.code,
            sku = "SF-002",
            name = "Combo Perro + Lata",
            category = "Combos",
            priceUsd = 5.00,
            unitLabel = "Combo",
            recipeJson = JsonCodec.encodeRecipe(listOf(
                RecipeIngredient("inv_rest_pan", "Pan Brioche Artesanal", 1.0, "UNIDAD"),
                RecipeIngredient("inv_rest_salchicha", "Salchicha Alemana", 1.0, "UNIDAD"),
                RecipeIngredient("inv_rest_salsa", "Salsa Especial Nexus", 25.0, "ML"),
                RecipeIngredient("inv_rest_refresco", "Refresco Lata 355ml", 1.0, "UNIDAD")
            )),
            requiresOperationsPipeline = true,
            isServiceOrder = false
        ),
        ProductEntity(
            id = "prod_r3",
            nicheCode = BusinessNiche.RESTAURANT.code,
            sku = "SF-003",
            name = "Papas Trufadas Cheddar",
            category = "Acompañantes",
            priceUsd = 4.20,
            unitLabel = "Ración",
            recipeJson = JsonCodec.encodeRecipe(listOf(
                RecipeIngredient("inv_rest_papas", "Papas Corte Belga", 220.0, "GRAMOS"),
                RecipeIngredient("inv_rest_queso", "Queso Cheddar Fundido", 35.0, "GRAMOS"),
                RecipeIngredient("inv_rest_salsa", "Salsa Especial Nexus", 20.0, "ML")
            )),
            requiresOperationsPipeline = true,
            isServiceOrder = false
        ),
        ProductEntity(
            id = "prod_r4",
            nicheCode = BusinessNiche.RESTAURANT.code,
            sku = "SF-004",
            name = "Tequeños Artesanales x6",
            category = "Entradas",
            priceUsd = 4.50,
            unitLabel = "Caja x6",
            recipeJson = JsonCodec.encodeRecipe(listOf(
                RecipeIngredient("inv_rest_tequeno", "Tequeño Congelado", 6.0, "UNIDAD"),
                RecipeIngredient("inv_rest_salsa", "Salsa Especial Nexus", 30.0, "ML")
            )),
            requiresOperationsPipeline = true,
            isServiceOrder = false
        ),
        ProductEntity(
            id = "prod_r5",
            nicheCode = BusinessNiche.RESTAURANT.code,
            sku = "SF-005",
            name = "Refresco Lata 355ml",
            category = "Bebidas",
            priceUsd = 1.50,
            unitLabel = "Unidad",
            recipeJson = JsonCodec.encodeRecipe(listOf(
                RecipeIngredient("inv_rest_refresco", "Refresco Lata 355ml", 1.0, "UNIDAD")
            )),
            requiresOperationsPipeline = false,
            isServiceOrder = false
        ),

        // Perfil B: AguaPura Pro
        ProductEntity(
            id = "prod_w1",
            nicheCode = BusinessNiche.WATER_PLANT.code,
            sku = "AQ-001",
            name = "Recarga Botellón 20L",
            category = "Recargas",
            priceUsd = 1.50,
            unitLabel = "20 Litros",
            recipeJson = JsonCodec.encodeRecipe(listOf(
                RecipeIngredient("inv_wat_agua", "Agua Purificada Ozono", 20.0, "LITROS"),
                RecipeIngredient("inv_wat_tapa", "Tapa Presión Grado Alim.", 1.0, "UNIDAD"),
                RecipeIngredient("inv_wat_sello", "Sello Térmico Seguridad", 1.0, "UNIDAD")
            )),
            requiresOperationsPipeline = true,
            isServiceOrder = false,
            promoBadge = "2x1 RECARGA"
        ),
        ProductEntity(
            id = "prod_w2",
            nicheCode = BusinessNiche.WATER_PLANT.code,
            sku = "AQ-002",
            name = "Botellón PET Nuevo + Agua",
            category = "Envases",
            priceUsd = 11.50,
            unitLabel = "Envase + 20L",
            recipeJson = JsonCodec.encodeRecipe(listOf(
                RecipeIngredient("inv_wat_pet20", "Envase Botellón PET 20L", 1.0, "UNIDAD"),
                RecipeIngredient("inv_wat_agua", "Agua Purificada Ozono", 20.0, "LITROS"),
                RecipeIngredient("inv_wat_tapa", "Tapa Presión Grado Alim.", 1.0, "UNIDAD"),
                RecipeIngredient("inv_wat_sello", "Sello Térmico Seguridad", 1.0, "UNIDAD")
            )),
            requiresOperationsPipeline = true,
            isServiceOrder = false
        ),
        ProductEntity(
            id = "prod_w3",
            nicheCode = BusinessNiche.WATER_PLANT.code,
            sku = "AQ-003",
            name = "Botellón Policarbonato + Agua",
            category = "Envases",
            priceUsd = 17.50,
            unitLabel = "Envase + 20L",
            recipeJson = JsonCodec.encodeRecipe(listOf(
                RecipeIngredient("inv_wat_poly20", "Envase Policarbonato 20L", 1.0, "UNIDAD"),
                RecipeIngredient("inv_wat_agua", "Agua Purificada Ozono", 20.0, "LITROS"),
                RecipeIngredient("inv_wat_tapa", "Tapa Presión Grado Alim.", 1.0, "UNIDAD"),
                RecipeIngredient("inv_wat_sello", "Sello Térmico Seguridad", 1.0, "UNIDAD")
            )),
            requiresOperationsPipeline = true,
            isServiceOrder = false
        ),
        ProductEntity(
            id = "prod_w4",
            nicheCode = BusinessNiche.WATER_PLANT.code,
            sku = "AQ-004",
            name = "Pack 24 Botellas 500ml",
            category = "Empaquetado",
            priceUsd = 6.50,
            unitLabel = "Bulto x24",
            recipeJson = JsonCodec.encodeRecipe(listOf(
                RecipeIngredient("inv_wat_bot500", "Botella PET 500ml", 24.0, "UNIDAD"),
                RecipeIngredient("inv_wat_agua", "Agua Purificada Ozono", 12.0, "LITROS")
            )),
            requiresOperationsPipeline = true,
            isServiceOrder = false
        ),

        // Perfil C: Retail / Ferretería
        ProductEntity(
            id = "prod_f1",
            nicheCode = BusinessNiche.RETAIL.code,
            sku = "FER-101",
            name = "Taladro Percutor 650W",
            category = "Herramientas",
            priceUsd = 48.00,
            unitLabel = "Unidad",
            recipeJson = JsonCodec.encodeRecipe(listOf(
                RecipeIngredient("inv_ret_taladro", "Taladro Percutor 650W", 1.0, "UNIDAD")
            )),
            requiresOperationsPipeline = false,
            isServiceOrder = false
        ),
        ProductEntity(
            id = "prod_f2",
            nicheCode = BusinessNiche.RETAIL.code,
            sku = "FER-102",
            name = "Cable THW #12 (Metro)",
            category = "Electricidad",
            priceUsd = 1.20,
            unitLabel = "Metro",
            recipeJson = JsonCodec.encodeRecipe(listOf(
                RecipeIngredient("inv_ret_cable", "Cable THW #12 (Metro)", 1.0, "UNIDAD")
            )),
            requiresOperationsPipeline = false,
            isServiceOrder = false
        ),
        ProductEntity(
            id = "prod_f3",
            nicheCode = BusinessNiche.RETAIL.code,
            sku = "FER-103",
            name = "Pintura Caucho Galón",
            category = "Pinturas",
            priceUsd = 19.50,
            unitLabel = "Galón",
            recipeJson = JsonCodec.encodeRecipe(listOf(
                RecipeIngredient("inv_ret_pintura", "Pintura Caucho Galón", 1.0, "UNIDAD")
            )),
            requiresOperationsPipeline = false,
            isServiceOrder = false
        ),
        ProductEntity(
            id = "prod_f4",
            nicheCode = BusinessNiche.RETAIL.code,
            sku = "FER-104",
            name = "Aceite Motor 20W50 1L",
            category = "Automotriz",
            priceUsd = 7.50,
            unitLabel = "Litro",
            recipeJson = JsonCodec.encodeRecipe(listOf(
                RecipeIngredient("inv_ret_aceite", "Aceite Motor 20W50", 1.0, "LITROS")
            )),
            requiresOperationsPipeline = false,
            isServiceOrder = false
        ),
        ProductEntity(
            id = "prod_f5",
            nicheCode = BusinessNiche.RETAIL.code,
            sku = "MKT-201",
            name = "Harina Precocida 1Kg",
            category = "Minimarket",
            priceUsd = 1.35,
            unitLabel = "1000g",
            recipeJson = JsonCodec.encodeRecipe(listOf(
                RecipeIngredient("inv_ret_harina", "Harina Precocida 1Kg", 1000.0, "GRAMOS")
            )),
            requiresOperationsPipeline = false,
            isServiceOrder = false
        ),

        // Perfil D: Servicios Técnicos / Clínica / Autolavado
        ProductEntity(
            id = "prod_s1",
            nicheCode = BusinessNiche.SERVICES.code,
            sku = "SRV-301",
            name = "Lavado Full Detailing + Cera",
            category = "Autolavado",
            priceUsd = 15.00,
            unitLabel = "Servicio",
            recipeJson = JsonCodec.encodeRecipe(listOf(
                RecipeIngredient("inv_srv_shampoo", "Shampoo Ph Neutro Snow", 150.0, "ML"),
                RecipeIngredient("inv_srv_cera", "Cera Cerámica Spray", 60.0, "ML")
            )),
            requiresOperationsPipeline = true,
            isServiceOrder = true
        ),
        ProductEntity(
            id = "prod_s2",
            nicheCode = BusinessNiche.SERVICES.code,
            sku = "SRV-302",
            name = "Cambio Aceite 5W30 + Filtro",
            category = "Mecánica Rápida",
            priceUsd = 38.00,
            unitLabel = "4 Litros + Filtro",
            recipeJson = JsonCodec.encodeRecipe(listOf(
                RecipeIngredient("inv_srv_aceite", "Aceite Sintético 5W30", 4.0, "LITROS"),
                RecipeIngredient("inv_srv_filtro", "Filtro Aceite Universal", 1.0, "UNIDAD")
            )),
            requiresOperationsPipeline = true,
            isServiceOrder = true
        ),
        ProductEntity(
            id = "prod_s3",
            nicheCode = BusinessNiche.SERVICES.code,
            sku = "SRV-303",
            name = "Mantenimiento Laptop + Pasta",
            category = "Servicio Técnico",
            priceUsd = 25.00,
            unitLabel = "Orden Técnica",
            recipeJson = JsonCodec.encodeRecipe(listOf(
                RecipeIngredient("inv_srv_pasta", "Pasta Térmica Kryonaut", 1.5, "GRAMOS")
            )),
            requiresOperationsPipeline = true,
            isServiceOrder = true
        ),
        ProductEntity(
            id = "prod_s4",
            nicheCode = BusinessNiche.SERVICES.code,
            sku = "SRV-304",
            name = "Consulta & Limpieza Clínica",
            category = "Clínica",
            priceUsd = 35.00,
            unitLabel = "Turno Atención",
            recipeJson = JsonCodec.encodeRecipe(listOf(
                RecipeIngredient("inv_srv_insumo", "Kit Desinfección Clínica", 1.0, "UNIDAD")
            )),
            requiresOperationsPipeline = true,
            isServiceOrder = true
        )
    )

    fun seedCustomers(): List<CustomerEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            CustomerEntity(
                id = "cust_general",
                name = "Cliente General",
                phone = "",
                email = "",
                loyaltyPoints = 0,
                loyaltyTarget = 10,
                totalPurchases = 0,
                totalSpentUsd = 0.0,
                lastVisitAt = now,
                notes = "Consumidor de mostrador sin registro"
            ),
            CustomerEntity(
                id = "cust_1",
                name = "María Fernanda Rojas",
                phone = "584142889901",
                email = "mf.rojas@correo.com",
                loyaltyPoints = 9, // Ready for 9/10 gamification demo!
                loyaltyTarget = 10,
                totalPurchases = 19,
                totalSpentUsd = 148.50,
                lastVisitAt = now - 86_400_000L,
                notes = "Cliente VIP • A 1 compra de premio gratis"
            ),
            CustomerEntity(
                id = "cust_2",
                name = "Luis Alejandro Gómez",
                phone = "584129914420",
                email = "lgomez@corp.ve",
                loyaltyPoints = 6,
                loyaltyTarget = 10,
                totalPurchases = 6,
                totalSpentUsd = 64.00,
                lastVisitAt = now - 172_800_000L,
                notes = "Compra frecuente cada 3 días"
            ),
            CustomerEntity(
                id = "cust_3",
                name = "Inversiones Altamira C.A.",
                phone = "584241103344",
                email = "compras@altamira.com",
                loyaltyPoints = 10,
                loyaltyTarget = 10,
                totalPurchases = 20,
                totalSpentUsd = 310.00,
                lastVisitAt = now - 43_200_000L,
                notes = "¡Premio 10/10 disponible para canjear!"
            ),
            CustomerEntity(
                id = "cust_4",
                name = "Andrea Carolina Silva",
                phone = "584165521890",
                email = "andrea.silva@mail.com",
                loyaltyPoints = 3,
                loyaltyTarget = 10,
                totalPurchases = 3,
                totalSpentUsd = 27.50,
                lastVisitAt = now - 259_200_000L,
                notes = "Prefiere Pago Móvil + Delivery"
            )
        )
    }

    fun seedDemoOperations(): List<OperationOrderEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            OperationOrderEntity(
                id = "op_demo_1",
                ticketNumber = "#NX-101",
                shiftId = "DEMO-SEED",
                nicheCode = BusinessNiche.RESTAURANT.code,
                customerName = "María Fernanda Rojas",
                customerPhone = "584142889901",
                summary = "2x Doble Smash Burger, 1x Papas Trufadas",
                stage = 2,
                mode = OperationMode.DELIVERY.name,
                deliveryStatus = DeliveryStatus.EN_RUTA.name,
                driverName = "Motorizado #04 (J. Pérez)",
                lat = 10.4806,
                lng = -66.9036,
                addressLabel = "Torre Empresarial Chacao, Piso 4",
                createdAt = now - 900_000L,
                updatedAt = now - 300_000L
            ),
            OperationOrderEntity(
                id = "op_demo_2",
                ticketNumber = "#NX-102",
                shiftId = "DEMO-SEED",
                nicheCode = BusinessNiche.WATER_PLANT.code,
                customerName = "Inversiones Altamira C.A.",
                customerPhone = "584241103344",
                summary = "6x Recarga Botellón 20L",
                stage = 3,
                mode = OperationMode.PIPELINE.name,
                deliveryStatus = DeliveryStatus.ASIGNADO.name,
                driverName = "Ruta Norte (Camión #02)",
                lat = 10.4961,
                lng = -66.8510,
                addressLabel = "Av. San Juan Bosco, Altamira",
                createdAt = now - 1_500_000L,
                updatedAt = now - 200_000L
            ),
            OperationOrderEntity(
                id = "op_demo_3",
                ticketNumber = "#NX-103",
                shiftId = "DEMO-SEED",
                nicheCode = BusinessNiche.SERVICES.code,
                customerName = "Luis Alejandro Gómez",
                customerPhone = "584129914420",
                summary = "1x Lavado Full Detailing + Cera (Toyota Corolla)",
                stage = 2,
                mode = OperationMode.PIPELINE.name,
                deliveryStatus = DeliveryStatus.EN_LOCAL.name,
                driverName = "Bahía 2 • Técnico R. Díaz",
                lat = 10.4880,
                lng = -66.8790,
                addressLabel = "Sede Principal Bahía #2",
                createdAt = now - 600_000L,
                updatedAt = now - 120_000L
            )
        )
    }

    fun seedSocialCampaigns(): List<SocialCampaignEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            SocialCampaignEntity(
                id = "cmp_rest_1",
                nicheCode = BusinessNiche.RESTAURANT.code,
                title = "Combo Doble Smash + Papas",
                message = "¡Hoy en Street Food Pro! Pide tu Doble Smash Burger con queso fundido y delivery express pagando con Pago Móvil Banesco / BDV.",
                discountBadge = "15% OFF",
                targetNetwork = "Instagram & WhatsApp",
                linkedProductId = "prod_r1",
                isActive = true,
                sharesCount = 24,
                createdAt = now - 7_200_000L
            ),
            SocialCampaignEntity(
                id = "cmp_wat_1",
                nicheCode = BusinessNiche.WATER_PLANT.code,
                title = "Plan Hidratación Hogar x5 Botellones",
                message = "Recarga 5 botellones de 20L AguaPura Ozono con sello térmico de seguridad y recibe entrega priorizada en tu sector.",
                discountBadge = "ENVÍO GRATIS",
                targetNetwork = "TikTok & WhatsApp",
                linkedProductId = "prod_w1",
                isActive = true,
                sharesCount = 19,
                createdAt = now - 14_400_000L
            ),
            SocialCampaignEntity(
                id = "cmp_ret_1",
                nicheCode = BusinessNiche.RETAIL.code,
                title = "Ferretería Pro • Kit Taladro + Cableado",
                message = "Equipa tu proyecto con herramientas certificadas y despacho directo. Aceptamos Pago Móvil nacional, Zelle y Efectivo.",
                discountBadge = "NUEVO STOCK",
                targetNetwork = "Facebook & Telegram",
                linkedProductId = "prod_f1",
                isActive = true,
                sharesCount = 11,
                createdAt = now - 21_600_000L
            ),
            SocialCampaignEntity(
                id = "cmp_srv_1",
                nicheCode = BusinessNiche.SERVICES.code,
                title = "Full Detailing + Cera Cerámica",
                message = "Reserva tu turno en línea sin colas desde el Portal Cliente Nexus y acumula sellos para tu lavado gratis.",
                discountBadge = "VIP 10/10",
                targetNetwork = "Instagram & TikTok",
                linkedProductId = "prod_s1",
                isActive = true,
                sharesCount = 15,
                createdAt = now - 28_800_000L
            )
        )
    }
}
