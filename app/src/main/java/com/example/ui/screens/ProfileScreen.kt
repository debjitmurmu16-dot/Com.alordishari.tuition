package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.core.AppLanguage
import com.example.core.SUPPORTED_COUNTRY_CODES
import com.example.core.completePhoneCredentialAuth
import com.example.core.formatE164Phone
import com.example.core.getLinkedProvidersInfo
import com.example.core.linkGoogleAccountToCurrentUser
import com.example.core.startFirebasePhoneOtpVerification
import com.example.data.Enrollment
import com.example.data.MembershipCard
import com.example.data.MentorEnquiry
import com.example.data.PaymentRecord
import com.example.data.UserProfile
import com.example.ui.components.TuitionCentreLocationCard
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.MonoCodeFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.StatusBramhastraGreen
import com.example.ui.theme.StatusBramhastraGreenContainer
import com.example.ui.theme.StatusComingSoonOrange
import com.example.ui.theme.StatusComingSoonOrangeContainer
import com.example.ui.theme.StatusErrorRed
import com.google.firebase.Firebase
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    isAdmin: Boolean,
    enrollments: List<Enrollment>,
    payments: List<PaymentRecord>,
    membership: MembershipCard?,
    enquiries: List<MentorEnquiry>,
    language: AppLanguage,
    darkTheme: Boolean,
    onLanguageChange: (AppLanguage) -> Unit,
    onDarkThemeChange: (Boolean) -> Unit,
    onSaveProfile: (String, String?, String, String, String, String, String?, String?, String?, String?) -> Unit,
    onLinkedAccountUpdated: (email: String?, phone: String?, message: String) -> Unit,
    onRenewShaktiman: () -> Unit,
    onOpenMembershipCard: () -> Unit,
    onOpenTalkWithMentor: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val strings = remember(language) { stringsFor(language) }

    var showEditDialog by remember { mutableStateOf(false) }
    var showPhoneLinkDialog by remember { mutableStateOf(false) }
    var linkStatusMsg by remember { mutableStateOf<String?>(null) }
    var linkErrorMsg by remember { mutableStateOf<String?>(null) }
    var providerRefreshTick by remember { mutableStateOf(0) }

    val linkedProviders = remember(providerRefreshTick, profile?.email, profile?.phone) {
        getLinkedProvidersInfo(Firebase.auth.currentUser)
    }
    val paymentsById = remember(payments) { payments.associateBy { it.id } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("profile_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Student Identity Card
        item {
            LiquidGlassCard(darkSurface = true, goldAccent = true, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = GoldBright.copy(alpha = 0.2f),
                            modifier = Modifier.size(62.dp)
                        ) {
                            if (!profile?.photoUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = profile?.photoUri,
                                    contentDescription = "Student photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.clip(CircleShape)
                                )
                            } else {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = (profile?.fullName?.firstOrNull() ?: 'A').uppercase(),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = GoldBright
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile?.fullName?.ifBlank { "Alor Dishari Student" } ?: "Student",
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite
                            )
                            val contactLine = listOfNotNull(
                                profile?.email?.takeIf { it.isNotBlank() },
                                profile?.phone?.takeIf { it.isNotBlank() }
                            ).joinToString(" • ")
                            if (contactLine.isNotBlank()) {
                                Text(
                                    text = contactLine,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PureWhite.copy(alpha = 0.8f)
                                )
                            }
                            Text(
                                text = "Student ID: ${profile?.studentCode?.ifBlank { "Generating..." } ?: "—"}  •  ${profile?.studentClass ?: "Class X"}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoCodeFamily),
                                color = GoldBright
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusBadgePill(
                            text = if (isAdmin) "ADMIN / MENTOR" else (profile?.role ?: "STUDENT"),
                            bgColor = GoldBright,
                            textColor = NavyDeep
                        )
                        StatusBadgePill(
                            text = "Mode: ${profile?.learningMode ?: "ONLINE"}",
                            bgColor = RoyalBlue,
                            textColor = PureWhite
                        )
                        StatusBadgePill(
                            text = "Session ${profile?.academicSession ?: "2026-27"}",
                            bgColor = PureWhite.copy(alpha = 0.16f),
                            textColor = PureWhite
                        )
                    }

                    if (!profile?.parentPhone.isNullOrBlank() || !profile?.address.isNullOrBlank()) {
                        Text(
                            text = listOfNotNull(
                                profile?.parentPhone?.takeIf { it.isNotBlank() }?.let { "Guardian: $it" },
                                profile?.address?.takeIf { it.isNotBlank() }?.let { "Address: $it" }
                            ).joinToString("  •  "),
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.78f)
                        )
                    }

                    OutlinedButton(
                        onClick = { showEditDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_profile_button")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Edit Student Registration & Photo", color = PureWhite)
                    }
                }
            }
        }

        // 2. RBAC-Protected Admin & Teacher Console Entry
        if (isAdmin) {
            item {
                Button(
                    onClick = onOpenAdminDashboard,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldBright, contentColor = NavyDeep),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("open_admin_dashboard_button")
                ) {
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(strings.adminDashboard, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 3. Secure Account Linking (Google + Mobile OTP — Duplicate Account Prevention)
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Linked Sign-In Methods", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "Link both Google and Mobile OTP to one account so your courses and payments stay unified without duplicate accounts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Google provider row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Google Account", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = if (linkedProviders.hasGoogle) {
                                    linkedProviders.googleEmail ?: "Verified Google account linked"
                                } else {
                                    "Not linked yet"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (linkedProviders.hasGoogle) {
                            StatusBadgePill("LINKED ✓", StatusBramhastraGreenContainer, StatusBramhastraGreen)
                        } else {
                            OutlinedButton(
                                onClick = {
                                    linkErrorMsg = null
                                    linkStatusMsg = null
                                    linkGoogleAccountToCurrentUser(
                                        context = context,
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onLinked = { email ->
                                            providerRefreshTick++
                                            linkStatusMsg = "Google account linked successfully."
                                            onLinkedAccountUpdated(email, null, "Google account linked to your Alor Dishari profile.")
                                        },
                                        onError = { err -> linkErrorMsg = err }
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("link_google_button")
                            ) {
                                Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Link Google")
                            }
                        }
                    }

                    // Mobile OTP provider row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Mobile OTP", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = if (linkedProviders.hasPhone) {
                                    linkedProviders.phoneNumber ?: "Verified phone linked"
                                } else {
                                    "Not linked yet"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (linkedProviders.hasPhone) {
                            StatusBadgePill("LINKED ✓", StatusBramhastraGreenContainer, StatusBramhastraGreen)
                        } else {
                            OutlinedButton(
                                onClick = {
                                    linkErrorMsg = null
                                    linkStatusMsg = null
                                    showPhoneLinkDialog = true
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("link_phone_button")
                            ) {
                                Icon(Icons.Default.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Link Phone")
                            }
                        }
                    }

                    if (!linkStatusMsg.isNullOrBlank()) {
                        Text(linkStatusMsg!!, style = MaterialTheme.typography.bodySmall, color = StatusBramhastraGreen)
                    }
                    if (!linkErrorMsg.isNullOrBlank()) {
                        Text(linkErrorMsg!!, style = MaterialTheme.typography.bodySmall, color = StatusErrorRed)
                    }
                }
            }
        }

        // 4. Quick Links: Digital Membership Card & Talk With Mentor
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenMembershipCard,
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = GoldBright),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (membership?.status == "ACTIVE") "View Card" else "Card ₹5",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Button(
                    onClick = onOpenTalkWithMentor,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue, contentColor = PureWhite),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.SupportAgent, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Mentor (${enquiries.size})", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // 5. Settings: Bilingual Language Switch & Dark/Light Mode
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Appearance & Bilingual Settings", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Language / ভাষা", style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = language == lang,
                                    onClick = { onLanguageChange(lang) },
                                    label = { Text(lang.label) }
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.DarkMode, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Dark Theme", style = MaterialTheme.typography.bodyMedium)
                        }
                        Switch(
                            checked = darkTheme,
                            onCheckedChange = onDarkThemeChange,
                            modifier = Modifier.testTag("dark_theme_switch")
                        )
                    }
                }
            }
        }

        // 6. MY COURSES DASHBOARD (Only enrolled courses displayed with full dates & status)
        item {
            Text("${strings.myCoursesTitle} (${enrollments.size})", style = MaterialTheme.typography.titleLarge)
        }
        if (enrollments.isEmpty()) {
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "You haven't enrolled in any course yet. Explore SHAKTIMAN COURSE (₹5), BRAMHASTRA BATCH (₹999), and POWER BATCH Classes V–X from Home.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(enrollments, key = { it.id }) { enr ->
                MyCourseDashboardCard(
                    enrollment = enr,
                    matchingPayment = paymentsById[enr.paymentId],
                    onRenewShaktiman = if (enr.courseCategory == "SHAKTIMAN") onRenewShaktiman else null
                )
            }
        }

        // 7. Payment History & Digital Receipts
        item {
            Text("Payment History & Receipts (${payments.size})", style = MaterialTheme.typography.titleLarge)
        }
        if (payments.isEmpty()) {
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No UPI payment submissions yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(payments, key = { it.id }) { pay ->
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(pay.itemTitle, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            Text(
                                "₹${pay.amountInr}",
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoCodeFamily),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "UTR: ${pay.utrNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val (bg, fg) = when (pay.status) {
                                "VERIFIED" -> StatusBramhastraGreenContainer to StatusBramhastraGreen
                                "REJECTED" -> StatusErrorRed.copy(alpha = 0.14f) to StatusErrorRed
                                else -> StatusComingSoonOrangeContainer to StatusComingSoonOrange
                            }
                            StatusBadgePill(pay.status, bg, fg)
                        }
                        if (pay.receiptNumber.isNotBlank()) {
                            Text(
                                "Digital Receipt: ${pay.receiptNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusBramhastraGreen
                            )
                        }
                        if (pay.adminNote.isNotBlank()) {
                            Text(
                                "Admin Note: ${pay.adminNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 8. Contact Us & Tuition Centre Location (Jamtora, Kamalpur + Get Directions + Official Phones/WhatsApp)
        item(key = "profile_contact_location_header") {
            Text(
                text = if (language == AppLanguage.BN) "যোগাযোগ ও টিউশন সেন্টারের ঠিকানা" else "Contact Us & Centre Location",
                style = MaterialTheme.typography.titleLarge
            )
        }
        item(key = "profile_contact_location_card") {
            TuitionCentreLocationCard(
                showContactButtons = true
            )
        }

        // 9. Sign Out Button
        item {
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.Default.Logout, contentDescription = null, tint = StatusErrorRed)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.signOut, color = StatusErrorRed)
            }
        }
    }

    if (showEditDialog) {
        StudentRegistrationDialog(
            profile = profile,
            isFirstTimeRegistration = false,
            onDismiss = { showEditDialog = false },
            onSave = { name, email, phone, cls, session, mode, photo, parentPhone, parentEmail, address ->
                onSaveProfile(name, email, phone, cls, session, mode, photo, parentPhone, parentEmail, address)
                showEditDialog = false
            }
        )
    }

    if (showPhoneLinkDialog) {
        LinkPhoneOtpDialog(
            onDismiss = { showPhoneLinkDialog = false },
            onLinked = { linkedPhone ->
                showPhoneLinkDialog = false
                providerRefreshTick++
                linkStatusMsg = "Mobile number $linkedPhone verified and linked."
                onLinkedAccountUpdated(null, linkedPhone, "Mobile number linked to your Alor Dishari account.")
            }
        )
    }
}

@Composable
private fun LinkPhoneOtpDialog(
    onDismiss: () -> Unit,
    onLinked: (phoneE164: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedCountry by remember { mutableStateOf(SUPPORTED_COUNTRY_CODES.first()) }
    var phoneDigits by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var isBusy by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Link Verified Mobile Number") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Verify OTP ownership to securely link your mobile number to this account without creating a duplicate profile.",
                    style = MaterialTheme.typography.bodySmall
                )
                if (verificationId == null) {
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
                                label = { Text(opt.flagLabel) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = phoneDigits,
                        onValueChange = {
                            phoneDigits = it.filter { ch -> ch.isDigit() }.take(14)
                            errorMsg = null
                        },
                        label = { Text("Mobile Number (${selectedCountry.code})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    OutlinedTextField(
                        value = otpCode,
                        onValueChange = {
                            otpCode = it.filter { ch -> ch.isDigit() }.take(6)
                            errorMsg = null
                        },
                        label = { Text("Enter 6-Digit OTP") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (!errorMsg.isNullOrBlank()) {
                    Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = StatusErrorRed)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isBusy,
                onClick = {
                    val activity = context as? Activity ?: return@Button
                    if (verificationId == null) {
                        val e164 = formatE164Phone(selectedCountry.code, phoneDigits)
                        if (e164 == null) {
                            errorMsg = "Enter a valid mobile number."
                            return@Button
                        }
                        isBusy = true
                        errorMsg = null
                        startFirebasePhoneOtpVerification(
                            activity = activity,
                            e164PhoneNumber = e164,
                            onCodeSent = { verId, _ ->
                                isBusy = false
                                verificationId = verId
                            },
                            onAutoVerifiedCredential = { cred ->
                                scope.launch {
                                    completePhoneCredentialAuth(cred, linkToExistingUser = true)
                                        .onSuccess {
                                            isBusy = false
                                            onLinked(e164)
                                        }
                                        .onFailure {
                                            isBusy = false
                                            errorMsg = it.localizedMessage
                                        }
                                }
                            },
                            onError = { err ->
                                isBusy = false
                                errorMsg = err
                            }
                        )
                    } else {
                        if (otpCode.length != 6) {
                            errorMsg = "Enter the 6-digit OTP code."
                            return@Button
                        }
                        val e164 = formatE164Phone(selectedCountry.code, phoneDigits) ?: ""
                        isBusy = true
                        val cred = PhoneAuthProvider.getCredential(verificationId!!, otpCode)
                        scope.launch {
                            completePhoneCredentialAuth(cred, linkToExistingUser = true)
                                .onSuccess {
                                    isBusy = false
                                    onLinked(e164)
                                }
                                .onFailure {
                                    isBusy = false
                                    errorMsg = it.localizedMessage
                                }
                        }
                    }
                }
            ) {
                Text(if (verificationId == null) "Send OTP" else "Verify & Link")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
