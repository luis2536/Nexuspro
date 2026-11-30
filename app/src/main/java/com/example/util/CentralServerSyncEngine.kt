package com.example.util

import com.example.data.local.MunicipalSectorEntity
import com.example.data.local.MunicipalTaskEntity
import com.example.data.local.MunicipalWorkerEntity
import com.example.data.model.GovernmentLevel
import com.example.data.model.VenezuelaMunicipality
import com.example.data.model.VenezuelaState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class CentralSyncResult(
    val success: Boolean,
    val statusCode: Int,
    val message: String,
    val syncedAtMillis: Long = System.currentTimeMillis(),
    val payloadBytes: Int = 0
)

object CentralServerSyncEngine {
    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .writeTimeout(8, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    fun buildCentralSyncPayload(
        nodeType: String,
        operatorName: String,
        businessName: String,
        govLevel: GovernmentLevel,
        state: VenezuelaState,
        municipality: VenezuelaMunicipality,
        sectors: List<MunicipalSectorEntity>,
        workers: List<MunicipalWorkerEntity>,
        tasks: List<MunicipalTaskEntity>
    ): String {
        val root = JSONObject()
        root.put("protocol", "nexus-central-sync-v1")
        root.put("nodeType", nodeType)
        root.put("operator", operatorName)
        root.put("organization", businessName)
        root.put("timestamp", System.currentTimeMillis())

        root.put("territory", JSONObject().apply {
            put("govLevel", govLevel.code)
            put("stateId", state.id)
            put("stateName", state.name)
            put("region", state.region)
            put("municipalityId", municipality.id)
            put("municipalityName", municipality.name)
            put("lat", municipality.lat)
            put("lng", municipality.lng)
        })

        root.put("summary", JSONObject().apply {
            put("sectorsCount", sectors.size)
            put("workersCount", workers.size)
            put("activeWorkersCount", workers.count { it.workStatus == "EN_CAMPO" || it.workStatus == "EN_RUTA" })
            put("openTasksCount", tasks.count { it.status != "COMPLETADO" })
            put("avgWasteProgressPct", if (sectors.isEmpty()) 0 else sectors.sumOf { it.wasteProgressPct } / sectors.size)
        })

        root.put("sectors", JSONArray().apply {
            sectors.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("zoneCode", s.zoneCode)
                    put("name", s.name)
                    put("lat", s.lat)
                    put("lng", s.lng)
                    put("wasteProgressPct", s.wasteProgressPct)
                    put("activeWorkersNow", s.activeWorkersNow)
                    put("openFaultsCount", s.openFaultsCount)
                    put("activeWorksCount", s.activeWorksCount)
                })
            }
        })

        root.put("workers", JSONArray().apply {
            workers.forEach { w ->
                put(JSONObject().apply {
                    put("id", w.id)
                    put("fullName", w.fullName)
                    put("roleType", w.roleType)
                    put("sectorId", w.sectorId)
                    put("workStatus", w.workStatus)
                    put("lat", w.lat)
                    put("lng", w.lng)
                    put("hoursWorkedPeriod", w.hoursWorkedPeriod)
                    put("lastCheckInAt", w.lastCheckInAt)
                    put("lastNote", w.lastNote)
                })
            }
        })

        root.put("tasks", JSONArray().apply {
            tasks.take(25).forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id)
                    put("category", t.category)
                    put("sectorId", t.sectorId)
                    put("title", t.title)
                    put("status", t.status)
                    put("progressPct", t.progressPct)
                    put("lat", t.lat)
                    put("lng", t.lng)
                })
            }
        })

        return root.toString()
    }

    suspend fun pushTelemetryToCentralServer(
        serverUrl: String,
        payloadJson: String
    ): CentralSyncResult = withContext(Dispatchers.IO) {
        val bytes = payloadJson.toByteArray(Charsets.UTF_8).size
        if (serverUrl.isBlank()) {
            return@withContext CentralSyncResult(
                success = false,
                statusCode = 0,
                message = "Guardado en Room local ($bytes B). Configura la URL del Servidor Central en Más → Webhook API para replicar en la nube.",
                payloadBytes = bytes
            )
        }

        val validation = WebhookClient.validateWebhookUrl(serverUrl)
        if (!validation.isValid) {
            return@withContext CentralSyncResult(
                success = false,
                statusCode = 0,
                message = validation.errorMessage,
                payloadBytes = bytes
            )
        }

        runCatching {
            val request = Request.Builder()
                .url(validation.normalizedUrl)
                .post(payloadJson.toRequestBody(jsonMediaType))
                .addHeader("Content-Type", "application/json")
                .addHeader("X-Nexus-Sync-Protocol", "central-telemetry-v1")
                .build()
            client.newCall(request).execute().use { response ->
                CentralSyncResult(
                    success = response.isSuccessful,
                    statusCode = response.code,
                    message = if (response.isSuccessful) {
                        "Sincronizado con Servidor Central (HTTP ${response.code} • $bytes B)"
                    } else {
                        "Servidor Central respondió HTTP ${response.code}"
                    },
                    payloadBytes = bytes
                )
            }
        }.getOrElse { ex ->
            CentralSyncResult(
                success = false,
                statusCode = -1,
                message = ex.localizedMessage ?: "Servidor Central inalcanzable; datos preservados localmente",
                payloadBytes = bytes
            )
        }
    }
}
