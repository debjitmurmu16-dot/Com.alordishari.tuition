package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppConstants
import com.example.core.AppLanguage
import com.example.core.GoogleSignInButton
import com.example.core.SUPPORTED_COUNTRY_CODES
import com.example.core.completePhoneCredentialAuth
import com.example.core.formatE164Phone
import com.example.core.startFirebasePhoneOtpVerification
import com.example.data.Course
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.MonoCodeFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueLight
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    language: AppLanguage,
    pendingCourse: Course? = null,
    onLanguageChange: (AppLanguage) -> Unit,
    onBack: (() -> Unit)? = null,
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = remember(language) { stringsFor(language) }

    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    var selectedCountry by remember { mutableStateOf(SUPPORTED_COUNTRY_CODES.first()) }
    var phoneInput by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var resendCooldownSec by remember { mutableIntStateOf(0) }
    var isOtpSending by remember { mutableStateOf(false) }
    var isOtpVerifying by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(resendCooldownSec) {
        if (resendCooldownSec > 0) {
            delay(1000L)
            resendCooldownSec -= 1
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = PureWhite,
        unfocusedTextColor = PureWhite,
        focusedBorderColor = GoldBright,
        unfocusedBorderColor = PureWhite.copy(alpha = 0.35f),
        focusedLabelColor = GoldBright,
        unfocusedLabelColor = PureWhite.copy(alpha = 0.72f),
        cursorColor = GoldBright
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeep)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_academy_1795744944622),
            contentDescription = "Alor Dishari Academy Banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            NavyDeep.copy(alpha = 0.55f),
                            NavyPrimary.copy(alpha = 0.92f),
                            NavyDeep
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Back button (when returning to public homepage) + Language toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("auth_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Homepage",
                            tint = PureWhite
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(48.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = language == lang,
                            onClick = { onLanguageChange(lang) },
                            label = { Text(lang.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldBright,
                                selectedLabelColor = NavyDeep,
                                containerColor = NavyPrimary.copy(alpha = 0.7f),
                                labelColor = PureWhite
                            ),
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .testTag("auth_lang_${lang.code.lowercase()}")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Academy Crest
            Surface(
                shape = CircleShape,
                color = NavyPrimary,
                shadowElevation = 10.dp,
                modifier = Modifier.size(76.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_icon_alor_dishari_1795744941911),
                    contentDescription = AppConstants.ACADEMY_NAME,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = AppConstants.ACADEMY_NAME,
                style = MaterialTheme.typography.headlineSmall,
                color = GoldBright,
                textAlign = TextAlign.Center
            )
            Text(
                text = strings.tagline,
                style = MaterialTheme.typography.bodyMedium,
                color = PureWhite.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )

            // Pending checkout context banner (e.g., Shaktiman Course ₹5 Buy Now)
            if (pendingCourse != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = GoldBright.copy(alpha = 0.18f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingBag,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sign in to continue checkout",
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldBright,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${pendingCourse.title} • ₹${pendingCourse.priceInr} (${pendingCourse.session})",
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Main Auth Card: Method A (Mobile OTP) + Method B (Continue with Google)
            LiquidGlassCard(
                darkSurface = true,
                goldAccent = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.BN) {
                            "লগইন বা রেজিস্ট্রেশন করুন"
                        } else {
                            "Student Login & Registration"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite
                    )

                    // METHOD B: CONTINUE WITH GOOGLE (Prominent Primary OAuth)
                    GoogleSignInButton(
                        label = strings.continueWithGoogle,
                        onAuthSuccess = {
                            errorMessage = null
                            onAuthSuccess()
                        },
                        onAuthError = { msg -> errorMessage = msg }
                    )

                    Text(
                        text = "Choose any Google account on your device. Only your chosen account's basic profile & email are used — never Gmail, Drive, or passwords.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.72f)
                    )

                    // Divider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = PureWhite.copy(alpha = 0.22f)
                        )
                        Text(
                            text = "  OR  ",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldBright
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = PureWhite.copy(alpha = 0.22f)
                        )
                    }

                    // METHOD A: MOBILE NUMBER + OTP (Firebase Phone Auth)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PhoneAndroid,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.mobileOtpLogin,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                    }

                    if (verificationId == null) {
                        // Country Code Selector (Default India +91)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SUPPORTED_COUNTRY_CODES.forEach { opt ->
                                FilterChip(
                                    selected = selectedCountry.code == opt.code,
                                    onClick = { selectedCountry = opt },
                                    label = { Text(opt.flagLabel) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RoyalBlue,
                                        selectedLabelColor = PureWhite,
                                        containerColor = NavyDeep.copy(alpha = 0.7f),
                                        labelColor = PureWhite.copy(alpha = 0.85f)
                                    ),
                                    modifier = Modifier.testTag("country_code_${opt.code.removePrefix("+")}")
                                )
                            }
                        }

                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = { input ->
                                phoneInput = input.filter { it.isDigit() }.take(14)
                                errorMessage = null
                            },
                            label = { Text("Mobile Number (${selectedCountry.countryName} ${selectedCountry.code})") },
                            placeholder = { Text("10-digit mobile number") },
                            prefix = { Text("${selectedCountry.code} ", color = GoldBright) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("otp_phone_input")
                        )

                        Button(
                            onClick = {
                                val e164 = formatE164Phone(selectedCountry.code, phoneInput)
                                val activity = context as? Activity
                                if (e164 == null) {
                                    errorMessage = if (selectedCountry.code == "+91") {
                                        "Please enter a valid 10-digit Indian mobile number."
                                    } else {
                                        "Please enter a valid mobile number (7–14 digits)."
                                    }
                                    return@Button
                                }
                                if (activity == null) {
                                    errorMessage = "Unable to launch OTP verification from this context."
                                    return@Button
                                }
                                errorMessage = null
                                statusMessage = null
                                isOtpSending = true
                                startFirebasePhoneOtpVerification(
                                    activity = activity,
                                    e164PhoneNumber = e164,
                                    resendToken = null,
                                    onCodeSent = { verId, token ->
                                        isOtpSending = false
                                        verificationId = verId
                                        resendToken = token
                                        resendCooldownSec = 60
                                        statusMessage = "6-digit OTP sent to $e164 via Firebase SMS."
                                    },
                                    onAutoVerifiedCredential = { cred ->
                                        scope.launch {
                                            isOtpSending = false
                                            isOtpVerifying = true
                                            completePhoneCredentialAuth(cred, linkToExistingUser = false)
                                                .onSuccess {
                                                    isOtpVerifying = false
                                                    onAuthSuccess()
                                                }
                                                .onFailure { err ->
                                                    isOtpVerifying = false
                                                    errorMessage = err.localizedMessage
                                                }
                                        }
                                    },
                                    onError = { msg ->
                                        isOtpSending = false
                                        errorMessage = msg
                                    }
                                )
                            },
                            enabled = !isOtpSending && !isOtpVerifying,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalBlue,
                                contentColor = PureWhite
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("send_otp_button")
                        ) {
                            if (isOtpSending) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = PureWhite,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Send OTP", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        // OTP Verification Screen
                        val formattedPhone = "${selectedCountry.code}$phoneInput"
                        Text(
                            text = "Enter the 6-digit OTP sent to $formattedPhone",
                            style = MaterialTheme.typography.bodySmall,
                            color = RoyalBlueLight
                        )

                        OutlinedTextField(
                            value = otpCode,
                            onValueChange = { input ->
                                otpCode = input.filter { it.isDigit() }.take(6)
                                errorMessage = null
                            },
                            label = { Text("6-Digit OTP Code") },
                            placeholder = { Text("••••••") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoCodeFamily),
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("otp_code_input")
                        )

                        Button(
                            onClick = {
                                val verId = verificationId ?: return@Button
                                if (otpCode.length != 6) {
                                    errorMessage = "Please enter the complete 6-digit OTP code."
                                    return@Button
                                }
                                isOtpVerifying = true
                                errorMessage = null
                                val cred = PhoneAuthProvider.getCredential(verId, otpCode)
                                scope.launch {
                                    completePhoneCredentialAuth(cred, linkToExistingUser = false)
                                        .onSuccess {
                                            isOtpVerifying = false
                                            onAuthSuccess()
                                        }
                                        .onFailure { err ->
                                            isOtpVerifying = false
                                            errorMessage = err.localizedMessage
                                        }
                                }
                            },
                            enabled = !isOtpVerifying,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldBright,
                                contentColor = NavyDeep
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("verify_otp_button")
                        ) {
                            if (isOtpVerifying) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = NavyDeep,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Verify OTP & Sign In", fontWeight = FontWeight.Bold)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    verificationId = null
                                    otpCode = ""
                                    errorMessage = null
                                }
                            ) {
                                Text("Change Number", color = PureWhite.copy(alpha = 0.8f))
                            }
                            OutlinedButton(
                                onClick = {
                                    val e164 = formatE164Phone(selectedCountry.code, phoneInput) ?: return@OutlinedButton
                                    val activity = context as? Activity ?: return@OutlinedButton
                                    isOtpSending = true
                                    errorMessage = null
                                    startFirebasePhoneOtpVerification(
                                        activity = activity,
                                        e164PhoneNumber = e164,
                                        resendToken = resendToken,
                                        onCodeSent = { verId, token ->
                                            isOtpSending = false
                                            verificationId = verId
                                            resendToken = token
                                            resendCooldownSec = 60
                                            statusMessage = "New OTP sent to $e164."
                                        },
                                        onAutoVerifiedCredential = { cred ->
                                            scope.launch {
                                                isOtpSending = false
                                                completePhoneCredentialAuth(cred, linkToExistingUser = false)
                                                    .onSuccess { onAuthSuccess() }
                                                    .onFailure { errorMessage = it.localizedMessage }
                                            }
                                        },
                                        onError = { msg ->
                                            isOtpSending = false
                                            errorMessage = msg
                                        }
                                    )
                                },
                                enabled = resendCooldownSec == 0 && !isOtpSending,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("resend_otp_button")
                            ) {
                                Text(
                                    text = if (resendCooldownSec > 0) "Resend in ${resendCooldownSec}s" else "Resend OTP",
                                    color = GoldBright,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Protected by Firebase Authentication & reCAPTCHA anti-abuse. Link Mobile + Google anytime in Profile.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.72f)
                        )
                    }

                    if (!statusMessage.isNullOrBlank()) {
                        Surface(
                            color = Color(0xFF065F46).copy(alpha = 0.85f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = statusMessage.orEmpty(),
                                color = PureWhite,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Surface(
                            color = Color(0xFF7F1D1D).copy(alpha = 0.88f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                color = PureWhite,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Mentor: ${AppConstants.MENTOR_NAME} (${AppConstants.MENTOR_QUALIFICATION})  •  ${AppConstants.CENTRE_LOCATION}\nDesk: ${AppConstants.OFFICIAL_PHONE_1} | ${AppConstants.OFFICIAL_PHONE_2}",
                style = MaterialTheme.typography.bodySmall,
                color = PureWhite.copy(alpha = 0.72f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
