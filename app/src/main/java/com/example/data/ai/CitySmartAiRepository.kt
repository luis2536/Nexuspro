package com.example.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.example.util.ensureDefaultFirebaseApp
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "CitySmartAiRepo"

enum class MunicipalAgentType(
    val title: String,
    val subtitle: String,
    val badge: String
) {
    MAYOR_STRATEGIST(
        title = "Consejero Ejecutivo del Alcalde",
        subtitle = "Toma de decisiones por sector, Índice de Salud Municipal y alarmas críticas",
        badge = "DESPACHO"
    ),
    LOPPM_LEGAL_FISCAL(
        title = "Auditor LOPPM • Hacienda y Contraloría",
        subtitle = "Evalúa Tributos, Situado, Ordenanzas, Sindicatura, Contraloría y CLPP",
        badge = "LEY LOPPM"
    ),
    LOGISTICS_DISPATCHER(
        title = "Coordinador Logístico Aseo, Obras & Almacén",
        subtitle = "Optimiza rutas compactadoras, horas-hombre, cuadrillas y stock bajo mínimo",
        badge = "LOGÍSTICA"
    ),
    COMMUNITY_AUDITOR(
        title = "Agente 1x10, Vivienda, Censo & Pautas",
        subtitle = "Prioriza familias censadas, fallas comunitarias y redacta decreto/pauta oficial",
        badge = "1x10 / PAUTA"
    ),
    TERRITORY_GEO_ANALYST(
        title = "Analista Territorial GPS por Estado y Municipio",
        subtitle = "Audita cobertura sectorizada, densidad de trabajadores GPS y brechas por parroquia",
        badge = "GEO / MAPA"
    ),
    GROWTH_SOCIAL_AGENT(
        title = "Estratega Campañas, Redes & WhatsApp Business",
        subtitle = "Redacta comunicados virales, pautas ciudadanas y agendas operativas de difusión",
        badge = "CAMPAÑAS"
    ),
    EMERGENCY_OPS_COMMANDER(
        title = "Comandante Sala Situacional & Contingencias",
        subtitle = "Plan inmediato ante fallas críticas, emergencias viales, lluvia o colapso de aseo",
        badge = "EMERGENCIA"
    )
}

data class AiActionRecommendation(
    val sector: String,
    val department: String,
    val priority: String,
    val actionTitle: String,
    val estimatedCostUsd: Double,
    val resourcePlan: String
)

data class StructuredMunicipalPlan(
    val executiveSummary: String,
    val criticalSector: String,
    val fiscalAlert: String,
    val loppmComplianceNote: String,
    val officialAnnouncement: String,
    val recommendations: List<AiActionRecommendation>
)

data class FieldPhotoDiagnosis(
    val category: String,
    val severity: String,
    val recommendedDepartment: String,
    val title: String,
    val technicalDiagnosis: String,
    val materialsNeeded: String
)

sealed interface MunicipalAiUiState {
    data object Idle : MunicipalAiUiState
    data class Loading(val agentTitle: String) : MunicipalAiUiState
    data class Streaming(val agentTitle: String, val text: String) : MunicipalAiUiState
    data class Success(
        val agentTitle: String,
        val text: String,
        val structuredPlan: StructuredMunicipalPlan? = null,
        val photoDiagnosis: FieldPhotoDiagnosis? = null
    ) : MunicipalAiUiState
    data class Error(val message: String) : MunicipalAiUiState
}

class CitySmartAiRepository(private val context: Context? = null) {

    fun ensureFirebaseAppReady(): Boolean {
        val ctx = context?.applicationContext ?: return FirebaseApp.getApps(context ?: return false).isNotEmpty()
        return ensureDefaultFirebaseApp(ctx) != null
    }

    private fun streamingModel() = run {
        if (!ensureFirebaseAppReady()) {
            throw IllegalStateException("FirebaseApp no pudo inicializarse en este dispositivo. Verifica google-services.json.")
        }
        Firebase.ai.generativeModel("gemini-3.8-flash")
    }

    private val structuredSchema = Schema.obj(
        properties = mapOf(
            "executiveSummary" to Schema.string(
                description = "Resumen ejecutivo cuantitativo para toma de decisiones del Alcalde en español"
            ),
            "criticalSector" to Schema.string(
                description = "Nombre del sector municipal que requiere intervención prioritaria"
            ),
            "fiscalAlert" to Schema.string(
                description = "Diagnóstico breve de Hacienda Pública, Situado y equilibrio fiscal LOPPM"
            ),
            "loppmComplianceNote" to Schema.string(
                description = "Observación legal conforme a la Ley Orgánica del Poder Público Municipal (LOPPM)"
            ),
            "officialAnnouncement" to Schema.string(
                description = "Comunicado o pauta oficial breve lista para publicar a la comunidad"
            ),
            "recommendations" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "sector" to Schema.string(description = "Sector objetivo"),
                        "department" to Schema.string(description = "Dirección o órgano LOPPM responsable"),
                        "priority" to Schema.enumeration(
                            values = listOf("CRITICA", "ALTA", "MEDIA"),
                            description = "Nivel de prioridad operativa"
                        ),
                        "actionTitle" to Schema.string(description = "Acción concreta de gobierno o campo"),
                        "estimatedCostUsd" to Schema.double(description = "Costo estimado de ejecución en USD"),
                        "resourcePlan" to Schema.string(description = "Cuadrilla, unidad o insumo de almacén recomendado")
                    )
                ),
                description = "Lista de 3 a 4 decisiones inmediatas priorizadas"
            )
        )
    )

    private fun structuredModel() = run {
        if (!ensureFirebaseAppReady()) {
            throw IllegalStateException("FirebaseApp no pudo inicializarse en este dispositivo.")
        }
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = structuredSchema
            }
        )
    }

    private val photoDiagnosisSchema = Schema.obj(
        properties = mapOf(
            "category" to Schema.enumeration(
                values = listOf("FALLA", "OBRA", "BASURA", "VIVIENDA_CENSO"),
                description = "Clasificación operativa municipal"
            ),
            "severity" to Schema.enumeration(
                values = listOf("CRITICA", "ALTA", "MEDIA"),
                description = "Nivel de urgencia"
            ),
            "recommendedDepartment" to Schema.string(
                description = "Dirección de la Alcaldía (LOPPM) que debe atenderla"
            ),
            "title" to Schema.string(
                description = "Título corto del hallazgo técnico"
            ),
            "technicalDiagnosis" to Schema.string(
                description = "Evaluación visual técnica del problema o inventario observado"
            ),
            "materialsNeeded" to Schema.string(
                description = "Materiales, equipos o personal sugerido desde el Almacén Municipal"
            )
        )
    )

    private fun photoDiagnosisModel() = run {
        if (!ensureFirebaseAppReady()) {
            throw IllegalStateException("FirebaseApp no pudo inicializarse en este dispositivo.")
        }
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = photoDiagnosisSchema
            }
        )
    }

    fun streamAgentBriefing(prompt: String): Flow<String> = flow {
        val model = streamingModel()
        val accumulated = StringBuilder()
        withTimeout(60_000L) {
            model.generateContentStream(prompt).collect { chunk ->
                val text = chunk.text.orEmpty()
                if (text.isNotEmpty()) {
                    accumulated.append(text)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            throw IllegalStateException("El modelo Gemini devolvió una respuesta vacía.")
        }
    }

    fun streamSocialPromoCopy(
        businessName: String,
        productName: String,
        offerDetails: String,
        network: String,
        exchangeRateBs: Double
    ): Flow<String> = streamAgentBriefing(
        """
        Eres un Director Creativo y Growth Marketer en Venezuela para '$businessName'.
        Redacta un copy persuasivo, corto y listo para publicar en $network sobre:
        - Producto / Servicio: $productName
        - Oferta / Promoción: $offerDetails
        - Referencia tasa Bs/$: $exchangeRateBs
        Incluye un título llamativo, 3 viñetas con beneficios, llamado a la acción por WhatsApp/Pago Móvil y 4 hashtags relevantes. En español neutro/venezolano profesional.
        """.trimIndent()
    )

    suspend fun generateStructuredPlan(contextSummary: String): StructuredMunicipalPlan {
        ensureFirebaseAppReady()
        try {
            val prompt = """
                Eres el cerebro estratégico City Smart para una Alcaldía en Venezuela bajo la Ley Orgánica del Poder Público Municipal (LOPPM).
                Analiza los indicadores financieros, sectores, direcciones, alarmas, personal, obras y almacén, y genera un Plan de Decisión Ejecutivo:
                $contextSummary
            """.trimIndent()

            val response = withTimeout(60_000L) {
                structuredModel().generateContent(prompt)
            }
            val rawJson = response.text
                ?: throw IllegalStateException("El modelo no generó respuesta JSON estructurada.")

            val root = JSONObject(rawJson)
            val recsArray = root.optJSONArray("recommendations")
            val recs = buildList {
                if (recsArray != null) {
                    for (i in 0 until recsArray.length()) {
                        val obj = recsArray.getJSONObject(i)
                        add(
                            AiActionRecommendation(
                                sector = obj.optString("sector", "General"),
                                department = obj.optString("department", "Despacho del Alcalde"),
                                priority = obj.optString("priority", "ALTA"),
                                actionTitle = obj.optString("actionTitle", ""),
                                estimatedCostUsd = obj.optDouble("estimatedCostUsd", 0.0),
                                resourcePlan = obj.optString("resourcePlan", "")
                            )
                        )
                    }
                }
            }
            return StructuredMunicipalPlan(
                executiveSummary = root.optString("executiveSummary", ""),
                criticalSector = root.optString("criticalSector", ""),
                fiscalAlert = root.optString("fiscalAlert", ""),
                loppmComplianceNote = root.optString("loppmComplianceNote", ""),
                officialAnnouncement = root.optString("officialAnnouncement", ""),
                recommendations = recs
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Structured plan generation timed out", e)
            throw e
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Structured plan generation failed", e)
            throw e
        }
    }

    suspend fun analyzeFieldPhoto(
        bitmap: Bitmap,
        sectorName: String,
        notes: String
    ): FieldPhotoDiagnosis {
        ensureFirebaseAppReady()
        try {
            val scaled = scaleBitmapIfNeeded(bitmap, maxDim = 1024)
            val response = withTimeout(60_000L) {
                photoDiagnosisModel().generateContent(
                    content {
                        image(scaled)
                        text(
                            """
                            Eres un inspector técnico municipal de City Smart en Venezuela.
                            Evalúa esta fotografía capturada en el sector '$sectorName'.
                            Nota del operador: ${notes.ifBlank { "Sin nota adicional" }}.
                            Identifica si corresponde a una falla urbana, obra vial/civil, acumulación de basura o inspección de vivienda/almacén, indica la Dirección LOPPM competente, severidad y materiales requeridos.
                            """.trimIndent()
                        )
                    }
                )
            }
            val rawJson = response.text
                ?: throw IllegalStateException("No se recibió diagnóstico visual de Gemini.")
            val root = JSONObject(rawJson)
            return FieldPhotoDiagnosis(
                category = root.optString("category", "FALLA"),
                severity = root.optString("severity", "ALTA"),
                recommendedDepartment = root.optString("recommendedDepartment", "Servicios Públicos"),
                title = root.optString("title", "Inspección Visual de Campo"),
                technicalDiagnosis = root.optString("technicalDiagnosis", ""),
                materialsNeeded = root.optString("materialsNeeded", "")
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Photo diagnosis timed out", e)
            throw e
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Photo diagnosis failed", e)
            throw e
        }
    }

    private fun scaleBitmapIfNeeded(src: Bitmap, maxDim: Int): Bitmap {
        val w = src.width
        val h = src.height
        if (w <= maxDim && h <= maxDim) return src
        val ratio = minOf(maxDim.toFloat() / w.toFloat(), maxDim.toFloat() / h.toFloat())
        val targetW = (w * ratio).toInt().coerceAtLeast(1)
        val targetH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, targetW, targetH, true)
    }
}
