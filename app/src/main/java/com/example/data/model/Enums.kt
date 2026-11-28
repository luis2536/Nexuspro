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

enum class UserRole(val label: String) {
    ADMIN("Administrador SaaS"),
    SUPERVISOR("Supervisor Operativo"),
    CASHIER("Operador / Cajero POS");

    companion object {
        fun fromLabel(label: String): UserRole =
            entries.firstOrNull { it.label == label } ?: ADMIN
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
    PAGO_MOVIL("PAGO_MOVIL", "Pago Móvil / Transf.", requiresReference = true),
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
    OPERATIONS("Operaciones"),
    RECONCILIATION("Cuadre"),
    CONNECTIONS("Conexiones")
}
