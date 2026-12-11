package com.example.data.remote

import android.util.Log
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException
import org.json.JSONObject

enum class OperationType {
    CREATE,
    UPDATE,
    DELETE,
    LIST,
    GET,
    WRITE
}

object FirestoreErrorHandler {
    private const val TAG = "FirestoreError"

    fun handleFirestoreError(
        error: Throwable,
        operationType: OperationType,
        path: String?,
        auth: FirebaseAuth = FirebaseAuth.getInstance()
    ): String {
        val currentUser = auth.currentUser
        val errInfo = JSONObject().apply {
            put("error", error.message ?: error::class.java.simpleName)
            put("operationType", operationType.name)
            put("path", path ?: "")
            put("authInfo", JSONObject().apply {
                put("userId", currentUser?.uid ?: JSONObject.NULL)
                put("email", currentUser?.email ?: JSONObject.NULL)
                put("emailVerified", currentUser?.isEmailVerified ?: false)
                put("isAnonymous", currentUser?.isAnonymous ?: false)
            })
        }
        Log.e(TAG, "Firestore Error: ${errInfo.toString()}")

        return when (error) {
            is FirebaseFirestoreException -> when (error.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                    "Permiso denegado en Cloud Firestore. Inicia sesión con tu cuenta de Google."
                FirebaseFirestoreException.Code.UNAVAILABLE ->
                    "Servicio en la nube temporalmente no disponible. Los datos siguen en Room local."
                FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
                    "Tiempo de espera agotado al sincronizar con Cloud Firestore."
                FirebaseFirestoreException.Code.UNAUTHENTICATED ->
                    "Sesión expirada. Vuelve a iniciar sesión con Google."
                else -> "Error sincronizando con Cloud Firestore (${error.code.name})."
            }
            is FirebaseException -> "Error de conexión con Firebase. Tus datos locales están a salvo."
            else -> error.localizedMessage ?: "Error inesperado en sincronización en la nube."
        }
    }
}
