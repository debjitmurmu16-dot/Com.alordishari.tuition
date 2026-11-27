package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppConstants
import com.example.data.DefaultCatalog
import com.example.data.Enrollment
import com.example.data.PaymentRecord
import com.example.data.UserProfile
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
import com.example.ui.theme.StatusShaktimanGold
import com.example.ui.theme.StatusShaktimanGoldContainer

/**
 * Full Student Registration & Profile Edit Dialog.
 * Shown once after first authentication (profileCompleted == false) and reusable from Profile -> Edit.
 */
@Composable
fun StudentRegistrationDialog(
    profile: UserProfile?,
    isFirstTimeRegistration: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        fullName: String,
        email: String?,
        phone: String,
        studentClass: String,
        academicSession: String,
        learningMode: String,
        photoUri: String?,
        parentPhone: String?,
        parentEmail: String?,
        address: String?
    ) -> Unit
) {
    var fullName by remember(profile?.id) {
        mutableStateOf(
            profile?.fullName?.takeIf { it != "Alor Dishari Student" } ?: ""
        )
    }
    var email by remember(profile?.id) { mutableStateOf(profile?.email ?: "") }
    var phone by remember(profile?.id) { mutableStateOf(profile?.phone ?: "") }
    var studentClass by remember(profile?.id) { mutableStateOf(profile?.studentClass ?: "Class X") }
    var academicSession by remember(profile?.id) { mutableStateOf(profile?.academicSession ?: "2026-27") }
    var learningMode by remember(profile?.id) { mutableStateOf(profile?.learningMode ?: "ONLINE") }
    var photoUri by remember(profile?.id) { mutableStateOf(profile?.photoUri) }
    var parentPhone by remember(profile?.id) { mutableStateOf(profile?.parentPhone ?: "") }
    var parentEmail by remember(profile?.id) { mutableStateOf(profile?.parentEmail ?: "") }
    var address by remember(profile?.id) { mutableStateOf(profile?.address ?: "") }
    var formError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) photoUri = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = if (isFirstTimeRegistration) "Complete Student Registration" else "Edit Student Details",
                    style = MaterialTheme.typography.titleLarge
                )
                if (!profile?.studentCode.isNullOrBlank()) {
                    Text(
                        text = "Unique Student ID: ${profile?.studentCode}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoCodeFamily),
                        color = RoyalBlue
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_pick_photo_button")
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (photoUri == null) "Upload Profile Photo (Optional)" else "Profile Photo Selected ✓")
                }

                OutlinedTextField(
                    value = fullName,
                    onValueChange = {
                        fullName = it
                        formError = null
                    },
                    label = { Text("Full Name *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_full_name_input")
                )

                Text("Select Class *", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DefaultCatalog.classOptions.forEach { cls ->
                        FilterChip(
                            selected = studentClass == cls,
                            onClick = { studentClass = cls },
                            label = { Text(cls) }
                        )
                    }
                }

                Text("Academic Session *", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("2026-27", "2027-28").forEach { sess ->
                        FilterChip(
                            selected = academicSession == sess,
                            onClick = { academicSession = sess },
                            label = { Text(sess) }
                        )
                    }
                }

                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        phone = it
                        formError = null
                    },
                    label = { Text("Mobile Number *") },
                    placeholder = { Text("+91 9876543210") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_phone_input")
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address (If available)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = parentPhone,
                    onValueChange = { parentPhone = it },
                    label = { Text("Parent / Guardian Contact (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Address (Optional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Preferred Learning Mode", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ONLINE", "OFFLINE", "HYBRID").forEach { mode ->
                        FilterChip(
                            selected = learningMode == mode,
                            onClick = { learningMode = mode },
                            label = { Text(mode) }
                        )
                    }
                }

                OutlinedTextField(
                    value = parentEmail,
                    onValueChange = { parentEmail = it },
                    label = { Text("Parent Email (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (!formError.isNullOrBlank()) {
                    Text(
                        text = formError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusErrorRed
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedName = fullName.trim()
                    if (trimmedName.length < 2) {
                        formError = "Please enter your full name."
                        return@Button
                    }
                    onSave(
                        trimmedName,
                        email.trim().takeIf { it.isNotBlank() },
                        phone.trim(),
                        studentClass.ifBlank { "Class X" },
                        academicSession.ifBlank { "2026-27" },
                        learningMode,
                        photoUri,
                        parentPhone.trim().takeIf { it.isNotBlank() },
                        parentEmail.trim().takeIf { it.isNotBlank() },
                        address.trim().takeIf { it.isNotBlank() }
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = GoldBright),
                modifier = Modifier.testTag("reg_save_button")
            ) {
                Text(if (isFirstTimeRegistration) "Save & Continue" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isFirstTimeRegistration) "Later" else "Cancel")
            }
        }
    )
}

/**
 * Reusable My Courses Dashboard Card showing individual course identity, class, session,
 * payment status, enrolment/activation/expiry dates, and Shaktiman renewal CTA.
 */
@Composable
fun MyCourseDashboardCard(
    enrollment: Enrollment,
    matchingPayment: PaymentRecord?,
    onRenewShaktiman: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isShaktiman = enrollment.courseCategory == "SHAKTIMAN"
    val isBramhastra = enrollment.courseCategory == "BRAMHASTRA"
    val isPowerBatch = enrollment.courseCategory in listOf("POWER_BATCH", "POWER_BATCH_X", "MADHYAMIK", "CLASSES_V_IX")

    val shaktimanValidity = remember(enrollment) {
        if (isShaktiman) AppConstants.evaluateValidity(enrollment.status, enrollment.expiryDateIso) else null
    }

    val effectiveStatus = when {
        isShaktiman && shaktimanValidity != null -> when {
            enrollment.status == "PENDING_VERIFICATION" -> "PENDING"
            enrollment.status == "REJECTED" -> "REJECTED"
            shaktimanValidity.active -> "ACTIVE (${shaktimanValidity.daysRemaining}d left)"
            else -> "EXPIRED"
        }
        enrollment.status == "ACTIVE" -> "ACTIVE"
        enrollment.status == "REJECTED" -> "REJECTED"
        else -> "PENDING VERIFICATION"
    }

    val (statusBg, statusFg) = when {
        effectiveStatus.startsWith("ACTIVE") -> StatusBramhastraGreenContainer to StatusBramhastraGreen
        effectiveStatus == "REJECTED" -> StatusErrorRed.copy(alpha = 0.14f) to StatusErrorRed
        else -> StatusComingSoonOrangeContainer to StatusComingSoonOrange
    }

    val categoryLabel = when {
        isShaktiman -> "SHAKTIMAN • MASTER COURSE"
        isBramhastra -> "BRAMHASTRA • ONGOING BATCH"
        isPowerBatch -> "POWER BATCH"
        else -> enrollment.courseCategory
    }

    val enrolledDateDisplay = remember(enrollment.createdAt) {
        enrollment.createdAt?.toDate()?.time?.let { millis ->
            AppConstants.formatIsoDateForDisplay(AppConstants.todayIst(millis).toString())
        } ?: "—"
    }

    LiquidGlassCard(
        darkSurface = isShaktiman,
        goldAccent = isShaktiman,
        modifier = modifier
            .fillMaxWidth()
            .testTag("my_course_card_${enrollment.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadgePill(
                    text = categoryLabel,
                    bgColor = if (isShaktiman) StatusShaktimanGoldContainer else NavyPrimary.copy(alpha = 0.12f),
                    textColor = if (isShaktiman) NavyDeep else NavyPrimary
                )
                StatusBadgePill(effectiveStatus, statusBg, statusFg)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isShaktiman) Icons.Default.WorkspacePremium else Icons.Default.School,
                    contentDescription = null,
                    tint = if (isShaktiman) GoldBright else RoyalBlue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = enrollment.courseTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isShaktiman) PureWhite else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }

            val classAndSession = buildString {
                if (enrollment.classLevel.isNotBlank()) append(enrollment.classLevel)
                if (enrollment.session.isNotBlank()) {
                    if (isNotEmpty()) append("  •  ")
                    append("Session ${enrollment.session}")
                }
            }
            if (classAndSession.isNotBlank()) {
                Text(
                    text = classAndSession,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isShaktiman) GoldBright else RoyalBlue
                )
            }

            val paymentStatusText = matchingPayment?.status ?: when (enrollment.status) {
                "ACTIVE" -> "VERIFIED"
                "REJECTED" -> "REJECTED"
                else -> "PENDING"
            }
            Text(
                text = "Fee: ₹${enrollment.amountInr}  •  Payment: $paymentStatusText" +
                    (matchingPayment?.receiptNumber?.takeIf { it.isNotBlank() }?.let { "  •  Receipt: $it" } ?: ""),
                style = MaterialTheme.typography.bodySmall,
                color = if (isShaktiman) PureWhite.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Enrolled: $enrolledDateDisplay" +
                    (enrollment.activationDateIso.takeIf { it.isNotBlank() }?.let {
                        "  •  Activated: ${AppConstants.formatIsoDateForDisplay(it)}"
                    } ?: ""),
                style = MaterialTheme.typography.bodySmall,
                color = if (isShaktiman) PureWhite.copy(alpha = 0.82f) else MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (isShaktiman && enrollment.expiryDateIso.isNotBlank()) {
                Text(
                    text = "Expires: ${AppConstants.formatIsoDateForDisplay(enrollment.expiryDateIso)} (1 Calendar Month • IST)",
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldBright
                )
            } else if (!isShaktiman && enrollment.status == "ACTIVE") {
                Text(
                    text = "Validity: Full Academic Session (No 1-month cap)",
                    style = MaterialTheme.typography.labelSmall,
                    color = StatusBramhastraGreen
                )
            }

            if (isShaktiman && shaktimanValidity != null && (shaktimanValidity.expired || shaktimanValidity.expiringSoon) && onRenewShaktiman != null) {
                Button(
                    onClick = onRenewShaktiman,
                    colors = ButtonDefaults.buttonColors(containerColor = StatusShaktimanGold, contentColor = NavyDeep),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Text("Renew SHAKTIMAN COURSE — ₹5", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
