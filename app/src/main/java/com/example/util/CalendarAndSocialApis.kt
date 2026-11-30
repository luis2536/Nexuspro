package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class FacebookGraphResult(
    val success: Boolean,
    val title: String,
    val summary: String,
    val rawDetails: String = ""
)

object CalendarAndSocialApis {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .followRedirects(false)
        .build()

    /**
     * Launches Android / Google Calendar event composer via CalendarContract.
     * Requires zero dangerous runtime permissions.
     */
    fun scheduleCalendarEvent(
        context: Context,
        title: String,
        description: String,
        location: String,
        startMillis: Long = System.currentTimeMillis() + 3_600_000L,
        durationMinutes: Int = 60
    ): Boolean {
        val safeEnd = startMillis + (durationMinutes.coerceAtLeast(15) * 60_000L)
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, title.ifBlank { "Operativo Nexus Ops / City Smart" })
            putExtra(CalendarContract.Events.DESCRIPTION, description)
            putExtra(CalendarContract.Events.EVENT_LOCATION, location)
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startMillis)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, safeEnd)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    /**
     * Launches WhatsApp Business first if installed (com.whatsapp.w4b),
     * then standard WhatsApp (com.whatsapp), then https://wa.me web universal link.
     */
    fun launchWhatsAppBusinessOrPersonal(
        context: Context,
        phoneDigitsRaw: String,
        message: String
    ): Boolean {
        val uri = Formatters.buildWhatsAppUri(phoneDigitsRaw, message)
        val packages = listOf("com.whatsapp.w4b", "com.whatsapp")
        for (pkg in packages) {
            val installed = runCatching {
                context.packageManager.getPackageInfo(pkg, 0)
                true
            }.getOrDefault(false)
            if (installed) {
                val targeted = Intent(Intent.ACTION_VIEW, uri).apply {
                    setPackage(pkg)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (runCatching { context.startActivity(targeted); true }.getOrDefault(false)) {
                    return true
                }
            }
        }
        return Formatters.launchWhatsApp(context, phoneDigitsRaw, message)
    }

    /**
     * Opens real Facebook Search for market intelligence, competitors, or community monitoring.
     */
    fun launchFacebookSearch(context: Context, query: String): Boolean {
        val encoded = Uri.encode(query.trim().ifBlank { "Comercio Venezuela" })
        val uri = Uri.parse("https://www.facebook.com/search/top?q=$encoded")
        return runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, uri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
            true
        }.getOrDefault(false)
    }

    /**
     * Queries Meta Graph API v21.0 for public page insights, fan count, and recent posts
     * using a user-provided Access Token (never hardcoded).
     */
    suspend fun fetchFacebookGraphPageData(
        pageIdOrHandle: String,
        accessToken: String
    ): FacebookGraphResult = withContext(Dispatchers.IO) {
        val cleanTarget = pageIdOrHandle.trim().removePrefix("@")
            .substringAfter("facebook.com/")
            .trim('/')
        val cleanToken = accessToken.trim()

        if (cleanTarget.isBlank()) {
            return@withContext FacebookGraphResult(
                success = false,
                title = "Página requerida",
                summary = "Ingresa el ID, @usuario o nombre de página de Facebook a consultar."
            )
        }
        if (cleanToken.isBlank()) {
            return@withContext FacebookGraphResult(
                success = false,
                title = "Token Graph API requerido",
                summary = "Para lectura directa JSON vía Meta Graph API ingresa tu Token de Acceso o usa el Buscador Web directo."
            )
        }

        val url = "https://graph.facebook.com/v21.0/$cleanTarget"
            .toHttpUrl()
            .newBuilder()
            .addQueryParameter("fields", "id,name,category,fan_count,followers_count,about,link,posts.limit(3){message,created_time}")
            .addQueryParameter("access_token", cleanToken)
            .build()

        runCatching {
            val request = Request.Builder()
                .url(url)
                .get()
                .addHeader("Accept", "application/json")
                .build()

            httpClient.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val errMsg = runCatching {
                        JSONObject(bodyStr).optJSONObject("error")?.optString("message")
                    }.getOrNull() ?: "HTTP ${response.code} ${response.message}"
                    return@use FacebookGraphResult(
                        success = false,
                        title = "Error Meta Graph API",
                        summary = errMsg,
                        rawDetails = bodyStr
                    )
                }

                val json = JSONObject(bodyStr)
                val name = json.optString("name", cleanTarget)
                val category = json.optString("category", "Página Pública")
                val followers = json.optInt("followers_count", json.optInt("fan_count", -1))
                val about = json.optString("about", "")
                val postsArr = json.optJSONObject("posts")?.optJSONArray("data")
                val postsSummary = buildString {
                    if (followers >= 0) appendLine("Seguidores: $followers")
                    if (category.isNotBlank()) appendLine("Categoría: $category")
                    if (about.isNotBlank()) appendLine("Bio: ${about.take(140)}")
                    if (postsArr != null && postsArr.length() > 0) {
                        appendLine("Últimas publicaciones:")
                        for (i in 0 until postsArr.length()) {
                            val p = postsArr.optJSONObject(i)
                            val msg = p?.optString("message", "").orEmpty().take(90)
                            if (msg.isNotBlank()) appendLine("• $msg")
                        }
                    }
                }.trim()

                FacebookGraphResult(
                    success = true,
                    title = name,
                    summary = postsSummary.ifBlank { "Conexión Graph API verificada (ID: ${json.optString("id")})" },
                    rawDetails = bodyStr
                )
            }
        }.getOrElse { ex ->
            FacebookGraphResult(
                success = false,
                title = "Error de conexión",
                summary = ex.localizedMessage ?: "No se pudo conectar con graph.facebook.com"
            )
        }
    }
}
