package com.example.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.data.AuthSession
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.OAuthProvider
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

sealed class GoogleSignInResult {
    data class IdToken(val token: String) : GoogleSignInResult()
    data class FirebaseSession(
        val session: AuthSession,
        val displayName: String,
        val photoUrl: String,
        val isNewUser: Boolean
    ) : GoogleSignInResult()

    data object Cancelled : GoogleSignInResult()
    data class Error(val message: String) : GoogleSignInResult()
}

/**
 * Helper to launch Google Sign-In via Jetpack Credential Manager first,
 * with automatic Firebase Auth Web OAuth fallback when Play Services/SHA-1 isn't configured yet.
 */
object GoogleSignInHelper {
    private const val WEB_CLIENT_ID =
        "1006915909070-6a10ejp2b3nniti5ltq7is3da8vnru9a.apps.googleusercontent.com"

    suspend fun signIn(context: Context): GoogleSignInResult {
        val activity = context.findActivity()
            ?: return GoogleSignInResult.Error("Unable to open Google Sign-In screen.")

        val clientId = resolveWebClientId(context)
        val credentialManager = CredentialManager.create(activity)
        val option = GetSignInWithGoogleOption.Builder(clientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(option)
            .build()

        return try {
            val response = credentialManager.getCredential(
                request = request,
                context = activity
            )
            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                GoogleSignInResult.IdToken(googleCred.idToken)
            } else {
                fallbackFirebaseWebGoogleSignIn(activity)
            }
        } catch (e: GetCredentialCancellationException) {
            val msg = e.errorMessage?.toString().orEmpty().lowercase()
            val isConfigError = msg.contains("28444") ||
                msg.contains("developer") ||
                msg.contains("sha") ||
                msg.contains("configured") ||
                msg.contains("16") ||
                msg.contains("cannot find a matching credential")
            if (isConfigError) {
                fallbackFirebaseWebGoogleSignIn(activity)
            } else {
                // On unconfigured SHA-1 builds Play Services often returns a generic cancellation;
                // stay silent instead of showing a misleading red error banner.
                GoogleSignInResult.Cancelled
            }
        } catch (_: NoCredentialException) {
            fallbackFirebaseWebGoogleSignIn(activity)
        } catch (_: GoogleIdTokenParsingException) {
            fallbackFirebaseWebGoogleSignIn(activity)
        } catch (_: GetCredentialException) {
            fallbackFirebaseWebGoogleSignIn(activity)
        } catch (e: Exception) {
            GoogleSignInResult.Error(e.message ?: "Google Sign-In failed.")
        }
    }

    /**
     * Web OAuth fallback through Firebase Auth (uses authDomain in google-services.json),
     * working even when the Android SHA-1 fingerprint hasn't been added yet.
     */
    private suspend fun fallbackFirebaseWebGoogleSignIn(activity: Activity): GoogleSignInResult {
        return suspendCancellableCoroutine { cont ->
            try {
                val auth = FirebaseAuth.getInstance()
                val provider = OAuthProvider.newBuilder("google.com")
                    .addCustomParameter("prompt", "select_account")
                    .build()

                auth.startActivityForSignInWithProvider(activity, provider)
                    .addOnSuccessListener { result ->
                        val user = result.user
                        if (user == null) {
                            if (cont.isActive) cont.resume(GoogleSignInResult.Error("Google sign-in returned no user."))
                            return@addOnSuccessListener
                        }
                        val isNew = result.additionalUserInfo?.isNewUser ?: false
                        user.getIdToken(false)
                            .addOnSuccessListener { tokenRes ->
                                val idToken = tokenRes.token.orEmpty()
                                if (idToken.isBlank()) {
                                    if (cont.isActive) cont.resume(GoogleSignInResult.Error("Failed to retrieve auth token."))
                                } else {
                                    val session = AuthSession(
                                        idToken = idToken,
                                        refreshToken = "",
                                        uid = user.uid,
                                        email = user.email.orEmpty()
                                    )
                                    if (cont.isActive) {
                                        cont.resume(
                                            GoogleSignInResult.FirebaseSession(
                                                session = session,
                                                displayName = user.displayName.orEmpty(),
                                                photoUrl = user.photoUrl?.toString().orEmpty(),
                                                isNewUser = isNew
                                            )
                                        )
                                    }
                                }
                            }
                            .addOnFailureListener { err ->
                                if (cont.isActive) cont.resume(GoogleSignInResult.Error(err.message ?: "Token error."))
                            }
                    }
                    .addOnFailureListener { err ->
                        val msg = err.message.orEmpty()
                        if (msg.contains("canceled", ignoreCase = true) ||
                            msg.contains("cancelled", ignoreCase = true)
                        ) {
                            if (cont.isActive) cont.resume(GoogleSignInResult.Cancelled)
                        } else {
                            if (cont.isActive) cont.resume(GoogleSignInResult.Error(msg.ifBlank { "Google Sign-In failed." }))
                        }
                    }
            } catch (e: Exception) {
                if (cont.isActive) cont.resume(GoogleSignInResult.Error(e.message ?: "Google Sign-In unavailable."))
            }
        }
    }

    private fun resolveWebClientId(context: Context): String {
        val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        if (resId != 0) {
            val value = runCatching { context.getString(resId) }.getOrNull()
            if (!value.isNullOrBlank()) return value
        }
        return WEB_CLIENT_ID
    }

    private fun Context.findActivity(): Activity? {
        var current: Context? = this
        while (current is ContextWrapper) {
            if (current is Activity) return current
            current = current.baseContext
        }
        return null
    }
}
