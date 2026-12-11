package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val companyName: String = "",
    val roleLabel: String = "",
    val nicheCode: String = "RESTAURANT",
    val activeGovLevel: String = "ALCALDE",
    val activeStateId: String = "miranda",
    val activeMunicipalityId: String = "chacao",
    val exchangeRateBs: Double = 45.5,
    val proLicensed: Boolean = false,
    val licenseCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf<String, Any?>(
        "uid" to uid,
        "email" to email.take(180),
        "displayName" to displayName.ifBlank { "Usuario Nexus" }.take(120),
        "photoUrl" to photoUrl.take(500),
        "companyName" to companyName.ifBlank { "Nexus Ops Pro" }.take(120),
        "roleLabel" to roleLabel.ifBlank { "Vendedor / Cajero POS" }.take(80),
        "nicheCode" to nicheCode.ifBlank { "RESTAURANT" },
        "activeGovLevel" to activeGovLevel.ifBlank { "ALCALDE" },
        "activeStateId" to activeStateId.ifBlank { "miranda" }.take(64),
        "activeMunicipalityId" to activeMunicipalityId.ifBlank { "chacao" }.take(64),
        "exchangeRateBs" to exchangeRateBs.coerceIn(0.01, 1_000_000.0),
        "proLicensed" to proLicensed,
        "licenseCode" to licenseCode.take(32),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }

    fun toUpdateMap(): Map<String, Any> = mapOf<String, Any?>(
        "email" to email.take(180),
        "displayName" to displayName.ifBlank { "Usuario Nexus" }.take(120),
        "photoUrl" to photoUrl.take(500),
        "companyName" to companyName.ifBlank { "Nexus Ops Pro" }.take(120),
        "roleLabel" to roleLabel.ifBlank { "Vendedor / Cajero POS" }.take(80),
        "nicheCode" to nicheCode.ifBlank { "RESTAURANT" },
        "activeGovLevel" to activeGovLevel.ifBlank { "ALCALDE" },
        "activeStateId" to activeStateId.ifBlank { "miranda" }.take(64),
        "activeMunicipalityId" to activeMunicipalityId.ifBlank { "chacao" }.take(64),
        "exchangeRateBs" to exchangeRateBs.coerceIn(0.01, 1_000_000.0),
        "proLicensed" to proLicensed,
        "licenseCode" to licenseCode.take(32),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class SectorSyncDoc(
    @DocumentId val id: String = "",
    val zoneCode: String = "",
    val name: String = "",
    val lat: Double = 10.49,
    val lng: Double = -66.85,
    val supervisorName: String = "",
    val totalWorkers: Int = 0,
    val activeWorkersNow: Int = 0,
    val wasteStatus: String = "PENDIENTE",
    val wasteProgressPct: Int = 0,
    val householdsCensused: Int = 0,
    val activeWorksCount: Int = 0,
    val openFaultsCount: Int = 0,
    val latestReportTitle: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf<String, Any?>(
        "zoneCode" to zoneCode.ifBlank { "SEC" }.take(32),
        "name" to name.ifBlank { "Sector" }.take(120),
        "lat" to lat.coerceIn(-90.0, 90.0),
        "lng" to lng.coerceIn(-180.0, 180.0),
        "supervisorName" to supervisorName.ifBlank { "Supervisor" }.take(120),
        "totalWorkers" to totalWorkers.coerceIn(0, 100_000),
        "activeWorkersNow" to activeWorkersNow.coerceIn(0, 100_000),
        "wasteStatus" to (wasteStatus.takeIf { it in listOf("PENDIENTE", "EN_RUTA", "COMPLETADO") } ?: "PENDIENTE"),
        "wasteProgressPct" to wasteProgressPct.coerceIn(0, 100),
        "householdsCensused" to householdsCensused.coerceIn(0, 1_000_000),
        "activeWorksCount" to activeWorksCount.coerceIn(0, 10_000),
        "openFaultsCount" to openFaultsCount.coerceIn(0, 10_000),
        "latestReportTitle" to latestReportTitle.take(200),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }

    fun toUpdateMap(): Map<String, Any> = toCreateMap() - "createdAt"
}

@Keep
@IgnoreExtraProperties
data class TaskSyncDoc(
    @DocumentId val id: String = "",
    val category: String = "OBRA",
    val sectorId: String = "",
    val sectorName: String = "",
    val title: String = "",
    val description: String = "",
    val priority: String = "ALTA",
    val status: String = "REPORTADO",
    val progressPct: Int = 0,
    val budgetUsd: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf<String, Any?>(
        "category" to (category.takeIf { it in listOf("OBRA", "BASURA", "FALLA", "VIVIENDA_CENSO", "PAUTA") } ?: "OBRA"),
        "sectorId" to sectorId.ifBlank { "sec_01" }.take(128),
        "sectorName" to sectorName.ifBlank { "Sector" }.take(120),
        "title" to title.ifBlank { "Actividad" }.take(180),
        "description" to description.take(2000),
        "priority" to (priority.takeIf { it in listOf("CRITICA", "ALTA", "MEDIA") } ?: "ALTA"),
        "status" to (status.takeIf { it in listOf("REPORTADO", "EN_PROGRESO", "COMPLETADO") } ?: "REPORTADO"),
        "progressPct" to progressPct.coerceIn(0, 100),
        "budgetUsd" to budgetUsd.coerceIn(0.0, 100_000_000.0),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }

    fun toUpdateMap(): Map<String, Any> = toCreateMap() - "createdAt"
}

@Keep
@IgnoreExtraProperties
data class TransactionSyncDoc(
    @DocumentId val id: String = "",
    val ticketNumber: String = "",
    val nicheCode: String = "RESTAURANT",
    val customerName: String = "",
    val totalUsd: Double = 0.0,
    val totalBs: Double = 0.0,
    val exchangeRate: Double = 45.5,
    val paymentSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf<String, Any?>(
        "ticketNumber" to ticketNumber.ifBlank { "#NX-000" }.take(40),
        "nicheCode" to (nicheCode.takeIf { it in listOf("RESTAURANT", "WATER_PLANT", "RETAIL", "SERVICES") } ?: "RESTAURANT"),
        "customerName" to customerName.ifBlank { "Cliente General" }.take(120),
        "totalUsd" to totalUsd.coerceIn(0.0, 10_000_000.0),
        "totalBs" to totalBs.coerceIn(0.0, 100_000_000_000.0),
        "exchangeRate" to exchangeRate.coerceIn(0.01, 1_000_000.0),
        "paymentSummary" to paymentSummary.ifBlank { "Efectivo" }.take(500),
        "createdAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class CampaignSyncDoc(
    @DocumentId val id: String = "",
    val nicheCode: String = "RESTAURANT",
    val title: String = "",
    val message: String = "",
    val discountBadge: String = "PROMO",
    val targetNetwork: String = "WhatsApp",
    val activeCampaign: Boolean = true,
    val sharesCount: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf<String, Any?>(
        "nicheCode" to (nicheCode.takeIf { it in listOf("RESTAURANT", "WATER_PLANT", "RETAIL", "SERVICES") } ?: "RESTAURANT"),
        "title" to title.ifBlank { "Campaña" }.take(140),
        "message" to message.ifBlank { "Promoción activa" }.take(2000),
        "discountBadge" to discountBadge.ifBlank { "PROMO" }.take(40),
        "targetNetwork" to targetNetwork.ifBlank { "WhatsApp" }.take(60),
        "activeCampaign" to activeCampaign,
        "sharesCount" to sharesCount.coerceIn(0, 1_000_000),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }

    fun toUpdateMap(): Map<String, Any> = toCreateMap() - "createdAt"
}

@Keep
@IgnoreExtraProperties
data class AiSessionLogDoc(
    @DocumentId val id: String = "",
    val mode: String = "CHAT",
    val modelName: String = "gemini-3.8-flash",
    val prompt: String = "",
    val responsePreview: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf<String, Any?>(
        "mode" to (mode.takeIf { it in listOf("CHAT", "SEARCH", "MAPS", "IMAGE", "AUDIO") } ?: "CHAT"),
        "modelName" to modelName.ifBlank { "gemini-3.8-flash" }.take(80),
        "prompt" to prompt.ifBlank { "Consulta IA" }.take(4000),
        "responsePreview" to responsePreview.take(8000),
        "createdAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }
}
