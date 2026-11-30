package com.example.data.model

data class VenezuelanBank(
    val code: String,
    val shortName: String,
    val fullName: String,
    val smsShortcode: String = "",
    val supportsPagoMovil: Boolean = true,
    val supportsTransfer: Boolean = true
) {
    val displayLabel: String get() = "$code • $shortName"
}

object VenezuelaBanksData {
    val BANKS: List<VenezuelanBank> = listOf(
        VenezuelanBank("0102", "BDV", "Banco de Venezuela", "2662"),
        VenezuelanBank("0134", "Banesco", "Banesco Banco Universal", "2846"),
        VenezuelanBank("0105", "Mercantil", "Banco Mercantil", "2402"),
        VenezuelanBank("0108", "Provincial", "BBVA Provincial", "2844"),
        VenezuelanBank("0172", "Bancamiga", "Bancamiga Banco Universal", "6442"),
        VenezuelanBank("0191", "BNC", "Banco Nacional de Crédito", "2620"),
        VenezuelanBank("0174", "Banplus", "Banplus Banco Universal", "7587"),
        VenezuelanBank("0115", "Exterior", "Banco Exterior", "2783"),
        VenezuelanBank("0163", "Tesoro", "Banco del Tesoro", "2383"),
        VenezuelanBank("0175", "Bicentenario", "Banco Bicentenario del Pueblo", "2423"),
        VenezuelanBank("0128", "Caroní", "Banco Caroní", "2276"),
        VenezuelanBank("0138", "Plaza", "Banco Plaza", "2752"),
        VenezuelanBank("0151", "BFC", "Banco Fondo Común", "2320")
    )

    fun findByCode(code: String): VenezuelanBank =
        BANKS.firstOrNull { it.code == code.trim() } ?: BANKS.first()

    fun isValidReference(reference: String): Boolean {
        val cleaned = reference.trim()
        return cleaned.length >= 4 && cleaned.all { it.isLetterOrDigit() || it == '-' }
    }

    fun buildPagoMovilShareText(
        bank: VenezuelanBank,
        documentId: String,
        phone: String,
        amountBs: Double,
        concept: String
    ): String = buildString {
        appendLine("DATOS PAGO MÓVIL VENEZUELA")
        appendLine("Banco: ${bank.code} - ${bank.fullName}")
        appendLine("Cédula / RIF: $documentId")
        appendLine("Teléfono: $phone")
        appendLine("Monto exacto: Bs. ${String.format(java.util.Locale.US, "%.2f", amountBs)}")
        if (concept.isNotBlank()) appendLine("Concepto: $concept")
    }.trim()
}
