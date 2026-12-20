package com.example.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import java.security.MessageDigest
import com.example.data.AuthSession
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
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
 * Launches Google Sign-In via Credential Manager (GetSignInWithGoogleOption -> GetGoogleIdOption),
 * with Firebase Auth Web OAuth fallback and clear error messaging when SHA-1 is not yet added.
 */
object GoogleSignInHelper {
    private const val WEB_CLIENT_ID =
        "1006915909070-6a10ejp2b3nniti5ltq7is3da8vnru9a.apps.googleusercontent.com"

    const val DEBUG_SHA1 = "D8:9A:C5:D4:7F:06:15:2B:C7:50:B0:54:AA:40:0C:52:88:D3:1F:12"

    suspend fun signIn(context: Context): GoogleSignInResult {
        val activity = context.findActivity()
            ?: return GoogleSignInResult.Error("Google Sign-In স্ক্রিন খোলা যায়নি।")

        val clientId = resolveWebClientId(context)
        val credentialManager = CredentialManager.create(activity)

        // 1) Try native Sign in with Google dialog
        val signInWithGoogleReq = GetCredentialRequest.Builder()
            .addCredentialOption(GetSignInWithGoogleOption.Builder(clientId).build())
            .build()

        when (val first = tryCredentialRequest(credentialManager, activity, signInWithGoogleReq)) {
            is GoogleSignInResult.IdToken -> return first
            is GoogleSignInResult.Cancelled -> return GoogleSignInResult.Cancelled
            else -> Unit
        }

        // 2) Try Google One-Tap (GetGoogleIdOption)
        val oneTapOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(clientId)
            .build()
        val oneTapReq = GetCredentialRequest.Builder()
            .addCredentialOption(oneTapOption)
            .build()

        when (val second = tryCredentialRequest(credentialManager, activity, oneTapReq)) {
            is GoogleSignInResult.IdToken -> return second
            is GoogleSignInResult.Cancelled -> return GoogleSignInResult.Cancelled
            else -> Unit
        }

        // 3) Fallback to Firebase Auth Web OAuth provider
        return fallbackFirebaseWebGoogleSignIn(activity)
    }

    private suspend fun tryCredentialRequest(
        credentialManager: CredentialManager,
        activity: Activity,
        request: GetCredentialRequest
    ): GoogleSignInResult {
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
                GoogleSignInResult.Error("Unexpected credential type.")
            }
        } catch (e: GetCredentialCancellationException) {
            val msg = e.errorMessage?.toString().orEmpty().lowercase()
            val isConfigErr = msg.contains("28444") ||
                msg.contains("developer") ||
                msg.contains("sha") ||
                msg.contains("configured") ||
                msg.contains("certificate") ||
                msg.contains("not authorized") ||
                msg.contains("12500") ||
                msg.contains("12501")
            if (isConfigErr) {
                GoogleSignInResult.Error("config_error")
            } else {
                GoogleSignInResult.Cancelled
            }
        } catch (_: NoCredentialException) {
            GoogleSignInResult.Error("no_credential")
        } catch (_: GoogleIdTokenParsingException) {
            GoogleSignInResult.Error("parse_error")
        } catch (_: GetCredentialException) {
            GoogleSignInResult.Error("credential_error")
        } catch (e: Exception) {
            GoogleSignInResult.Error(e.message ?: "Google Sign-In failed.")
        }
    }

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
                            if (cont.isActive) {
                                cont.resume(GoogleSignInResult.Error("Google অ্যাকাউন্টের তথ্য পাওয়া যায়নি।"))
                            }
                            return@addOnSuccessListener
                        }
                        val isNew = result.additionalUserInfo?.isNewUser ?: false
                        user.getIdToken(false)
                            .addOnSuccessListener { tokenRes ->
                                val idToken = tokenRes.token.orEmpty()
                                if (idToken.isBlank()) {
                                    if (cont.isActive) {
                                        cont.resume(GoogleSignInResult.Error("লগইন টোকেন পাওয়া যায়নি।"))
                                    }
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
                                if (cont.isActive) {
                                    cont.resume(GoogleSignInResult.Error(formatFriendlyError(activity, err.message)))
                                }
                            }
                    }
                    .addOnFailureListener { err ->
                        val raw = err.message.orEmpty()
                        if (raw.contains("canceled", ignoreCase = true) ||
                            raw.contains("cancelled", ignoreCase = true)
                        ) {
                            if (cont.isActive) cont.resume(GoogleSignInResult.Cancelled)
                        } else {
                            if (cont.isActive) cont.resume(GoogleSignInResult.Error(formatFriendlyError(activity, raw)))
                        }
                    }
            } catch (e: Exception) {
                if (cont.isActive) {
                    cont.resume(GoogleSignInResult.Error(formatFriendlyError(activity, e.message)))
                }
            }
        }
    }

    private fun formatFriendlyError(context: Context, raw: String?): String {
        val msg = raw.orEmpty()
        val lower = msg.lowercase()
        return if (
            lower.contains("package certificate hash") ||
            lower.contains("cert") ||
            lower.contains("developer_error") ||
            lower.contains("28444") ||
            lower.contains("sha") ||
            lower.contains("unauthorized") ||
            lower.contains("not authorized") ||
            lower.contains("not configured") ||
            lower.contains("12500")
        ) {
            val sha1 = getInstalledApkSha1(context) ?: DEBUG_SHA1
            "Google Sign-In চালু করতে Firebase Console → Project Settings → Android App (${context.packageName})-এ এই SHA-1 যোগ করুন:\n$sha1\n(যোগ করার পর নতুন google-services.json দিন। এখন Email/Password দিয়ে লগইন করতে পারবেন।)"
        } else {
            msg.ifBlank { "Google Sign-In সম্পন্ন হয়নি। অনুগ্রহ করে Email/Password দিয়ে চেষ্টা করুন।" }
        }
    }

    @Suppress("DEPRECATION")
    private fun getInstalledApkSha1(context: Context): String? {
        return runCatching {
            val pm = context.packageManager
            val pkg = context.packageName
            val certBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = pm.getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES)
                val signingInfo = info.signingInfo ?: return null
                val sigs = if (signingInfo.hasMultipleSigners()) {
                    signingInfo.apkContentsSigners
                } else {
                    signingInfo.signingCertificateHistory
                }
                sigs?.firstOrNull()?.toByteArray()
            } else {
                val info = pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES)
                info.signatures?.firstOrNull()?.toByteArray()
            } ?: return null

            val digest = MessageDigest.getInstance("SHA-1").digest(certBytes)
            digest.joinToString(":") { "%02X".format(it) }
        }.getOrNull()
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
