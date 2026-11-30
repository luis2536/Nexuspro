package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberGlow
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentCyanGlow
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentEmeraldGlow
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.AccentVioletGlow

enum class BusinessNiche(
    val code: String,
    val profileTitle: String,
    val defaultBusinessName: String,
    val subtitle: String,
    val accentColor: Color,
    val secondaryGlow: Color,
    val defaultOperationMode: OperationMode,
    val pipelineStages: List<String>
) {
    RESTAURANT(
        code = "RESTAURANT",
        profileTitle = "Perfil A • Comida Rápida",
        defaultBusinessName = "Street Food Pro",
        subtitle = "Combos, escandallo por gramos y despacho rápido",
        accentColor = AccentEmerald,
        secondaryGlow = AccentEmeraldGlow,
        defaultOperationMode = OperationMode.DELIVERY,
        pipelineStages = listOf("Recepción", "Cocina / Prep", "Control Calidad", "Listo / Entregado")
    ),
    WATER_PLANT(
        code = "WATER_PLANT",
        profileTitle = "Perfil B • Planta Purificadora",
        defaultBusinessName = "AguaPura Pro",
        subtitle = "Recargas, envases y pipeline de 4 pasos",
        accentColor = AccentCyan,
        secondaryGlow = AccentCyanGlow,
        defaultOperationMode = OperationMode.PIPELINE,
        pipelineStages = listOf("Inspección", "Sanitizado", "Llenado", "Sello Térmico")
    ),
    RETAIL(
        code = "RETAIL",
        profileTitle = "Perfil C • Retail / Ferretería",
        defaultBusinessName = "Nexus Market & Ferretería",
        subtitle = "Venta por unidad/peso, SKU y control de lote",
        accentColor = AccentAmber,
        secondaryGlow = AccentAmberGlow,
        defaultOperationMode = OperationMode.DELIVERY,
        pipelineStages = listOf("Recepción", "Picking / Alistado", "Verificación SKU", "Despachado")
    ),
    SERVICES(
        code = "SERVICES",
        profileTitle = "Perfil D • Servicios / Autolavado",
        defaultBusinessName = "Nexus Tech & AutoCare",
        subtitle = "Turnos de atención y órdenes de servicio",
        accentColor = AccentViolet,
        secondaryGlow = AccentVioletGlow,
        defaultOperationMode = OperationMode.PIPELINE,
        pipelineStages = listOf("Recepción", "En Proceso", "Control Calidad", "Listo / Entregado")
    );

    companion object {
        fun fromCode(code: String): BusinessNiche =
            entries.firstOrNull { it.code == code } ?: RESTAURANT
    }
}

enum class UserRole(
    val label: String,
    val badge: String,
    val description: String,
    val canManageDatabase: Boolean,
    val canSellPos: Boolean,
    val canAccessCitySmartFull: Boolean,
    val isFieldOnly: Boolean,
    val isClientPortalOnly: Boolean
) {
    ADMIN(
        label = "Presidente / Admin SaaS",
        badge = "CONTROL TOTAL",
        description = "Control total de empresas, BD, City Smart Nacional, banca y redes",
        canManageDatabase = true,
        canSellPos = true,
        canAccessCitySmartFull = true,
        isFieldOnly = false,
        isClientPortalOnly = false
    ),
    MAYOR(
        label = "Alcalde / Gobernador",
        badge = "GOBIERNO",
        description = "Dirección total LOPPM, Hacienda, mapas, nómina y agentes IA",
        canManageDatabase = true,
        canSellPos = true,
        canAccessCitySmartFull = true,
        isFieldOnly = false,
        isClientPortalOnly = false
    ),
    CASHIER(
        label = "Vendedor / Cajero POS",
        badge = "VENTAS",
        description = "POS multipago, stock operativo, rutas y campañas en redes",
        canManageDatabase = false,
        canSellPos = true,
        canAccessCitySmartFull = false,
        isFieldOnly = false,
        isClientPortalOnly = false
    ),
    WORKER(
        label = "Trabajador / Campo",
        badge = "CAMPO",
        description = "Solo reportar fallas, check-in GPS, horas y avance (sin acceso a BD)",
        canManageDatabase = false,
        canSellPos = false,
        canAccessCitySmartFull = false,
        isFieldOnly = true,
        isClientPortalOnly = false
    ),
    CLIENT(
        label = "Cliente / Público",
        badge = "PORTAL CLIENTE",
        description = "Ver promos, catálogo, comprar y reportar fallas (sin acceso a BD)",
        canManageDatabase = false,
        canSellPos = false,
        canAccessCitySmartFull = false,
        isFieldOnly = false,
        isClientPortalOnly = true
    );

    companion object {
        fun fromLabel(label: String): UserRole {
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) || it.name.equals(label, ignoreCase = true) }?.let {
                return it
            }
            return when {
                label.contains("Admin", ignoreCase = true) || label.contains("Presidente", ignoreCase = true) -> ADMIN
                label.contains("Alcalde", ignoreCase = true) || label.contains("Gobernador", ignoreCase = true) || label.contains("Supervisor", ignoreCase = true) -> MAYOR
                label.contains("Trabajador", ignoreCase = true) || label.contains("Campo", ignoreCase = true) -> WORKER
                label.contains("Cliente", ignoreCase = true) -> CLIENT
                else -> CASHIER
            }
        }
    }
}

enum class ShiftType(val label: String) {
    MORNING("Mañana"),
    AFTERNOON("Tarde"),
    NIGHT("Nocturno");

    companion object {
        fun fromLabel(label: String): ShiftType =
            entries.firstOrNull { it.label == label } ?: MORNING
    }
}

enum class InventoryUnit(val label: String, val shortLabel: String) {
    UNIDAD("UNIDAD", "und"),
    GRAMOS("GRAMOS", "g"),
    LITROS("LITROS", "L"),
    ML("ML", "ml");

    companion object {
        fun fromLabel(label: String): InventoryUnit =
            entries.firstOrNull { it.label == label } ?: UNIDAD
    }
}

enum class PaymentMethod(
    val code: String,
    val displayName: String,
    val requiresReference: Boolean = false,
    val requiresBatch: Boolean = false
) {
    CASH_USD("CASH_USD", "Efectivo USD ($)"),
    CASH_BS("CASH_BS", "Efectivo Bs"),
    PAGO_MOVIL("PAGO_MOVIL", "Pago Móvil / Banco", requiresReference = true),
    POS_CARD("POS_CARD", "Punto de Venta / Tarjeta", requiresBatch = true),
    DIGITAL_CRYPTO("DIGITAL_CRYPTO", "Digital / Zelle / Cripto / Stripe", requiresReference = true);

    companion object {
        fun fromCode(code: String): PaymentMethod =
            entries.firstOrNull { it.code == code } ?: CASH_USD
    }
}

enum class OperationMode(val label: String) {
    PIPELINE("Pipeline"),
    DELIVERY("Delivery / Ruta")
}

enum class DeliveryStatus(val label: String, val stepIndex: Int) {
    EN_LOCAL("En Local", 0),
    ASIGNADO("Motorizado Asignado", 1),
    EN_RUTA("En Ruta", 2),
    ENTREGADO("Entregado", 3);

    fun next(): DeliveryStatus = when (this) {
        EN_LOCAL -> ASIGNADO
        ASIGNADO -> EN_RUTA
        EN_RUTA -> ENTREGADO
        ENTREGADO -> ENTREGADO
    }

    companion object {
        fun fromName(name: String): DeliveryStatus =
            entries.firstOrNull { it.name == name } ?: EN_LOCAL
    }
}

enum class AppTab(val label: String) {
    POS("POS"),
    STOCK("Stock"),
    OPERATIONS("Ruta"),
    RECONCILIATION("Cuadre"),
    CONNECTIONS("Más")
}
