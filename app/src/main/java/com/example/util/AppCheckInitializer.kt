package com.example.util

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"

private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

/**
 * Guarantees a default FirebaseApp instance exists in this process even if
 * FirebaseInitProvider did not materialize or Google Services resources need explicit binding.
 */
fun ensureDefaultFirebaseApp(context: Context): FirebaseApp? {
    val appContext = context.applicationContext ?: context
    FirebaseApp.getApps(appContext).firstOrNull()?.let { return it }

    val fromDefault = runCatching { FirebaseApp.initializeApp(appContext) }.getOrNull()
    if (fromDefault != null) return fromDefault

    val res = appContext.resources
    val pkg = appContext.packageName
    fun resString(name: String): String {
        val id = res.getIdentifier(name, "string", pkg)
        return if (id != 0) runCatching { appContext.getString(id) }.getOrDefault("") else ""
    }

    val appId = resString("google_app_id")
    val apiKey = resString("google_api_key")
    val projectId = resString("project_id")
    val senderId = resString("gcm_defaultSenderId")
    val bucket = resString("google_storage_bucket")

    if (appId.isBlank() || apiKey.isBlank()) {
        Log.e(TAG, "Missing google_app_id or google_api_key resources; FirebaseApp cannot initialize.")
        return null
    }

    val optionsBuilder = FirebaseOptions.Builder()
        .setApplicationId(appId)
        .setApiKey(apiKey)
    if (projectId.isNotBlank()) optionsBuilder.setProjectId(projectId)
    if (senderId.isNotBlank()) optionsBuilder.setGcmSenderId(senderId)
    if (bucket.isNotBlank()) optionsBuilder.setStorageBucket(bucket)

    return runCatching {
        FirebaseApp.initializeApp(appContext, optionsBuilder.build())
    }.onFailure { e ->
        Log.e(TAG, "Fallback FirebaseApp.initializeApp(context, options) failed", e)
    }.getOrNull()
}

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        val app = ensureDefaultFirebaseApp(context)
        if (app == null) {
            Log.e(TAG, "Skipping AppCheck install because FirebaseApp is still null.")
            return
        }

        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)

            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = app.persistenceKey
                val prefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                // Synchronous commit() ensures the debug secret is persisted before
                // DebugAppCheckProviderFactory reads it.
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                Log.d(TAG, "App Check debug secret configured successfully.")
            } else {
                Log.w(TAG, "No debug token found in Intent extra.")
            }

            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            Log.d(TAG, "DebugAppCheckProviderFactory installed.")
        } else {
            val resId = context.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", context.packageName)
            if (resId != 0) {
                val siteKey = context.getString(resId)
                if (siteKey.isNotBlank()) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                    Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
                } else {
                    Log.e(TAG, "recaptcha_site_key resource string is blank.")
                }
            } else {
                Log.e(TAG, "recaptcha_site_key string resource not found in package.")
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}
