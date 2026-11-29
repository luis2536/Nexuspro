package com.example.data.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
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
        title = "Agente Estratega del Alcalde",
        subtitle = "Resumen ejecutivo por sector, supervisión, fallas y alertas críticas",
        badge = "DESPACHO"
    ),
    LOGISTICS_DISPATCHER(
        title = "Agente Logístico Aseo & Obras",
        subtitle = "Optimización de camiones recolectores, cuadrillas y horas-hombre",
        badge = "LOGÍSTICA"
    ),
    COMMUNITY_AUDITOR(
        title = "Agente Auditor de Fallas & Pauta",
        subtitle = "Prioriza censo/vivienda y redacta pauta oficial para ciudadanos",
        badge = "PAUTAS IA"
    )
}

data class AiActionRecommendation(
    val sector: String,
    val priority: String,
    val actionTitle: String,
    val resourcePlan: String
)

data class StructuredMunicipalPlan(
    val executiveSummary: String,
    val criticalSector: String,
    val officialAnnouncement: String,
    val recommendations: List<AiActionRecommendation>
)

sealed interface MunicipalAiUiState {
    data object Idle : MunicipalAiUiState
    data class Loading(val agentTitle: String) : MunicipalAiUiState
    data class Streaming(val agentTitle: String, val text: String) : MunicipalAiUiState
    data class Success(
        val agentTitle: String,
        val text: String,
        val structuredPlan: StructuredMunicipalPlan? = null
    ) : MunicipalAiUiState
    data class Error(val message: String) : MunicipalAiUiState
}

class CitySmartAiRepository {

    private val streamingModel by lazy {
        Firebase.ai.generativeModel("gemini-3.8-flash")
    }

    private val structuredSchema = Schema.obj(
        properties = mapOf(
            "executiveSummary" to Schema.string(
                description = "Resumen situacional breve para el Alcalde en español"
            ),
            "criticalSector" to Schema.string(
                description = "Nombre del sector municipal que requiere atención inmediata"
            ),
            "officialAnnouncement" to Schema.string(
                description = "Comunicado o pauta oficial breve listo para publicar a la comunidad"
            ),
            "recommendations" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "sector" to Schema.string(description = "Sector objetivo"),
                        "priority" to Schema.enumeration(
                            values = listOf("CRITICA", "ALTA", "MEDIA"),
                            description = "Nivel de prioridad operativa"
                        ),
                        "actionTitle" to Schema.string(description = "Acción concreta de campo"),
                        "resourcePlan" to Schema.string(description = "Cuadrilla, unidad o insumo de almacén recomendado")
                    )
                ),
                description = "Lista de 3 a 4 acciones inmediatas priorizadas"
            )
        )
    )

    private val structuredModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = structuredSchema
            }
        )
    }

    fun streamAgentBriefing(prompt: String): Flow<String> = flow {
        val accumulated = StringBuilder()
        withTimeout(60_000L) {
            streamingModel.generateContentStream(prompt).collect { chunk ->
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

    suspend fun generateStructuredPlan(contextSummary: String): StructuredMunicipalPlan {
        try {
            val prompt = """
                Eres el núcleo de inteligencia operativa City Smart para una Alcaldía en Venezuela.
                Analiza los datos reales del municipio y genera un plan de acción inmediato, claro y accionable:
                $contextSummary
            """.trimIndent()

            val response = withTimeout(60_000L) {
                structuredModel.generateContent(prompt)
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
                                priority = obj.optString("priority", "ALTA"),
                                actionTitle = obj.optString("actionTitle", ""),
                                resourcePlan = obj.optString("resourcePlan", "")
                            )
                        )
                    }
                }
            }
            return StructuredMunicipalPlan(
                executiveSummary = root.optString("executiveSummary", ""),
                criticalSector = root.optString("criticalSector", ""),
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
}
