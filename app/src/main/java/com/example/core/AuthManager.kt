package com.example.core

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Login
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyDeep
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

data class CountryCodeOption(
    val code: String,
    val flagLabel: String,
    val countryName: String
)

val SUPPORTED_COUNTRY_CODES = listOf(
    CountryCodeOption("+91", "IN +91", "India"),
    CountryCodeOption("+880", "BD +880", "Bangladesh"),
    CountryCodeOption("+977", "NP +977", "Nepal"),
    CountryCodeOption("+971", "AE +971", "UAE"),
    CountryCodeOption("+44", "UK +44", "United Kingdom"),
    CountryCodeOption("+1", "US +1", "USA / Canada")
)

data class LinkedProvidersInfo(
    val hasGoogle: Boolean,
    val hasPhone: Boolean,
    val googleEmail: String?,
    val phoneNumber: String?
)

fun getLinkedProvidersInfo(user: FirebaseUser?): LinkedProvidersInfo {
    if (user == null) return LinkedProvidersInfo(false, false, null, null)
    val providers = user.providerData
    val googleInfo = providers.firstOrNull { it.providerId == GoogleAuthProvider.PROVIDER_ID }
    val phoneInfo = providers.firstOrNull { it.providerId == PhoneAuthProvider.PROVIDER_ID }
    return LinkedProvidersInfo(
        hasGoogle = googleInfo != null,
        hasPhone = phoneInfo != null,
        googleEmail = googleInfo?.email ?: user.email,
        phoneNumber = phoneInfo?.phoneNumber ?: user.phoneNumber
    )
}

fun formatE164Phone(countryCode: String, rawNumber: String): String? {
    val digits = rawNumber.filter { it.isDigit() }
    if (countryCode == "+91" && digits.length != 10) return null
    if (digits.length !in 7..14) return null
    return "$countryCode$digits"
}

/**
 * Silent auto-sign-in attempt on startup using GetGoogleIdOption (single option per request).
 */
fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val activity = context as? Activity
            if (activity == null) {
                onUnauthenticated()
                return@launch
            }
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

/**
 * Interactive Google Sign-In using GetSignInWithGoogleOption (single option per request).
 * Lets the student explicitly choose which Google account on their device to authorize.
 */
fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val activity = context as? Activity
                ?: throw IllegalStateException("Google Sign-In requires an Activity context.")
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type received.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Sign-in failed. Please try again.")
        }
    }
}

/**
 * Securely links a chosen Google account to the currently signed-in Firebase user (e.g., Phone OTP user).
 * Requires verified Google OAuth token; rejects unverified merges when account already exists.
 */
fun linkGoogleAccountToCurrentUser(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onLinked: (email: String?) -> Unit,
    onError: (String) -> Unit,
    onCancelled: () -> Unit = {}
) {
    val currentUser = Firebase.auth.currentUser
    if (currentUser == null) {
        onError("Sign in first before linking an account.")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onError("Google Sign-In configuration missing.")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val activity = context as? Activity
                ?: throw IllegalStateException("Google linking requires an Activity context.")
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val authCred = GoogleAuthProvider.getCredential(token, null)
                val result = currentUser.linkWithCredential(authCred).await()
                result.user?.reload()?.await()
                onLinked(result.user?.email)
            } else {
                onError("Unexpected credential received.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google account linking cancelled: ${e.message}")
            onCancelled()
        } catch (_: FirebaseAuthUserCollisionException) {
            onError(
                "This Google account is already linked to another Alor Dishari student account. " +
                    "To protect your records, sign in directly with that Google account instead of merging unverified accounts."
            )
        } catch (e: Exception) {
            Log.e("Auth", "Failed to link Google account", e)
            onError(e.localizedMessage ?: "Could not link Google account.")
        }
    }
}

/**
 * Starts real Firebase Phone OTP verification with built-in reCAPTCHA / Play Integrity anti-abuse.
 * Never stores plaintext OTPs in Firestore.
 */
fun startFirebasePhoneOtpVerification(
    activity: Activity,
    e164PhoneNumber: String,
    resendToken: PhoneAuthProvider.ForceResendingToken? = null,
    onCodeSent: (verificationId: String, token: PhoneAuthProvider.ForceResendingToken) -> Unit,
    onAutoVerifiedCredential: (PhoneAuthCredential) -> Unit,
    onError: (String) -> Unit
) {
    val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            onAutoVerifiedCredential(credential)
        }

        override fun onVerificationFailed(e: FirebaseException) {
            Log.w("Auth", "Phone OTP verification failed", e)
            val msg = when {
                (e as? FirebaseAuthException)?.errorCode == "ERROR_OPERATION_NOT_ALLOWED" ||
                    e.message?.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) == true ->
                    "Phone OTP sign-in is not yet enabled in Firebase Console (Authentication → Sign-in method → Phone). Please use Continue with Google or ask Admin to enable Phone Auth."
                e.message?.contains("BILLING_NOT_ENABLED", ignoreCase = true) == true ->
                    "Firebase Phone SMS requires billing/test numbers in Firebase Console. You can continue instantly with Google Sign-In."
                e.message?.contains("TOO_MANY_REQUESTS", ignoreCase = true) == true ->
                    "Too many OTP attempts. Please wait a few minutes before retrying."
                else -> e.localizedMessage ?: "Unable to send OTP right now. Please try again or use Continue with Google."
            }
            onError(msg)
        }

        override fun onCodeSent(
            verificationId: String,
            token: PhoneAuthProvider.ForceResendingToken
        ) {
            onCodeSent(verificationId, token)
        }
    }

    val builder = PhoneAuthOptions.newBuilder(Firebase.auth)
        .setPhoneNumber(e164PhoneNumber)
        .setTimeout(60L, TimeUnit.SECONDS)
        .setActivity(activity)
        .setCallbacks(callbacks)

    if (resendToken != null) {
        builder.setForceResendingToken(resendToken)
    }

    PhoneAuthProvider.verifyPhoneNumber(builder.build())
}

/**
 * Completes Phone OTP sign-in or links a verified phone credential to an existing signed-in user.
 */
suspend fun completePhoneCredentialAuth(
    credential: PhoneAuthCredential,
    linkToExistingUser: Boolean
): Result<FirebaseUser> {
    return try {
        val user = if (linkToExistingUser) {
            val current = Firebase.auth.currentUser
                ?: return Result.failure(IllegalStateException("Sign in first before linking a phone number."))
            val linked = current.linkWithCredential(credential).await()
            linked.user?.reload()?.await()
            linked.user ?: current
        } else {
            val result = Firebase.auth.signInWithCredential(credential).await()
            result.user ?: return Result.failure(IllegalStateException("Authentication returned no user."))
        }
        Result.success(user)
    } catch (_: FirebaseAuthUserCollisionException) {
        Result.failure(
            IllegalStateException(
                "This mobile number is already registered with another account. Sign in with that mobile number directly to protect your records."
            )
        )
    } catch (e: Exception) {
        Log.e("Auth", "Phone OTP credential verification failed", e)
        val friendly = if (e.message?.contains("INVALID_VERIFICATION_CODE", ignoreCase = true) == true) {
            "Invalid 6-digit OTP code. Please check the SMS and try again."
        } else if (e.message?.contains("SESSION_EXPIRED", ignoreCase = true) == true) {
            "OTP expired. Please request a new OTP."
        } else {
            e.localizedMessage ?: "OTP verification failed. Please try again."
        }
        Result.failure(IllegalStateException(friendly, e))
    }
}

@Composable
fun GoogleSignInButton(
    label: String,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }
    var isLoading by remember { mutableStateOf(false) }

    Button(
        onClick = {
            val cm = credentialManager
            if (cm == null) {
                onAuthError("Google Sign-In services are unavailable on this device. Try Mobile OTP or update Google Play Services.")
                return@Button
            }
            isLoading = true
            onGoogleSignInClicked(
                context = context,
                credentialManager = cm,
                onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    isLoading = false
                    onAuthError(msg)
                },
                scope = scope,
                onAuthCancelled = {
                    isLoading = false
                }
            )
        },
        enabled = !isLoading,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = GoldBright,
            contentColor = NavyDeep
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("google_sign_in_button")
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = NavyDeep,
                strokeWidth = 2.5.dp
            )
        } else {
            Icon(
                imageVector = Icons.Default.Login,
                contentDescription = label,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

fun signOut(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
