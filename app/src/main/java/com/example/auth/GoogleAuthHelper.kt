package com.example.auth

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "GoogleAuthHelper"

object GoogleAuthHelper {

    suspend fun attemptAutoSignIn(context: Context): FirebaseUser? {
        return try {
            val serverClientId = context.getString(R.string.default_web_client_id)
            val credentialManager = CredentialManager.create(context)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(serverClientId)
                .setAutoSelectEnabled(true)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(
                request = request,
                context = context
            )
            exchangeGoogleCredential(result)
        } catch (e: NoCredentialException) {
            Log.d(TAG, "No previously authorized Google account for silent sign-in")
            null
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Silent sign-in cancelled by user")
            null
        } catch (e: GetCredentialException) {
            Log.w(TAG, "Silent sign-in skipped: ${e.type} - ${e.message}")
            null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Silent sign-in error", e)
            null
        }
    }

    suspend fun signInWithGoogle(context: Context): Result<FirebaseUser> {
        return try {
            val serverClientId = context.getString(R.string.default_web_client_id)
            val credentialManager = CredentialManager.create(context)
            val googleOption = GetSignInWithGoogleOption.Builder(serverClientId).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleOption)
                .build()

            val result = credentialManager.getCredential(
                request = request,
                context = context
            )
            val user = exchangeGoogleCredential(result)
                ?: return Result.failure(IllegalStateException("No se pudo obtener el perfil de Firebase Auth"))
            Result.success(user)
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In cancelled by user")
            Result.failure(IllegalStateException("Inicio de sesión cancelado por el usuario."))
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google credentials available on device", e)
            Result.failure(
                IllegalStateException(
                    "No hay cuentas de Google disponibles en este dispositivo/emulador. Agrega una cuenta Google en Ajustes."
                )
            )
        } catch (e: GetCredentialException) {
            Log.e(TAG, "CredentialManager error: ${e.type} / ${e.message}", e)
            Result.failure(
                IllegalStateException(
                    e.localizedMessage ?: "Error de autenticación con Google (${e.type})."
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected Google Sign-In failure", e)
            Result.failure(e)
        }
    }

    private suspend fun exchangeGoogleCredential(result: GetCredentialResponse): FirebaseUser? {
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            return try {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
                val authResult = Firebase.auth.signInWithCredential(firebaseCred).await()
                authResult.user
            } catch (e: GoogleIdTokenParsingException) {
                Log.e(TAG, "Invalid Google ID Token response", e)
                throw IllegalStateException("Token de Google inválido.", e)
            }
        }
        throw IllegalStateException("Tipo de credencial inesperado: ${credential.type}")
    }

    suspend fun signOutGoogle(context: Context) {
        withContext(NonCancellable) {
            runCatching {
                CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
            }.onFailure {
                Log.w(TAG, "clearCredentialState failed cleanly", it)
            }
            Firebase.auth.signOut()
        }
    }
}
