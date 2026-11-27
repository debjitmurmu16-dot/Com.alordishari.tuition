package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.AppConstants
import com.example.core.AppLanguage
import com.example.core.QrAndCardExport
import com.example.data.AppConfig
import com.example.data.MembershipCard
import com.example.data.MembershipVerification
import com.example.data.UserProfile
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.MonoCodeFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueLight
import com.example.ui.theme.StatusBramhastraGreen
import com.example.ui.theme.StatusBramhastraGreenContainer
import com.example.ui.theme.StatusComingSoonOrange
import com.example.ui.theme.StatusComingSoonOrangeContainer
import com.example.ui.theme.StatusErrorRed

@Composable
fun MembershipCardScreen(
    profile: UserProfile?,
    membership: MembershipCard?,
    appConfig: AppConfig,
    verificationResult: MembershipVerification?,
    verificationChecked: Boolean,
    language: AppLanguage,
    onBack: () -> Unit,
    onApplyMembership: (
        fullName: String,
        studentClass: String,
        academicSession: String,
        phone: String,
        photoUri: String?,
        utrNumber: String,
        screenshotRef: String?
    ) -> Unit,
    onVerifyToken: (String) -> Unit,
    onClearVerification: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val strings = remember(language) { stringsFor(language) }

    var fullName by remember(profile) { mutableStateOf(profile?.fullName ?: "") }
    var studentClass by remember(profile) { mutableStateOf(profile?.studentClass ?: "Class X") }
    var academicSession by remember(profile) { mutableStateOf(profile?.academicSession ?: "2026-27") }
    var phone by remember(profile) { mutableStateOf(profile?.phone ?: "") }
    var photoUri by remember(profile) { mutableStateOf(profile?.photoUri) }
    var showPaymentSheet by remember { mutableStateOf(false) }
    var verifyInput by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) photoUri = uri.toString()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("membership_card_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text("DIGITAL MEMBERSHIP CARD", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Separate ₹${appConfig.membershipFeeInr} Membership • Policy: ${appConfig.validityLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Active Official Digital Membership Card (ONLY rendered when status == ACTIVE!)
        if (membership != null && membership.status == "ACTIVE") {
            item {
                PremiumDigitalMembershipCardView(card = membership)
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                QrAndCardExport.exportMembershipCardPdf(context, membership)
                                    .onSuccess { file ->
                                        Toast.makeText(context, "PDF generated: ${file.name}", Toast.LENGTH_SHORT).show()
                                        QrAndCardExport.shareExportedFile(context, file, "application/pdf", "ALOR DISHARI Membership Card PDF")
                                    }
                                    .onFailure {
                                        Toast.makeText(context, "PDF export failed: ${it.localizedMessage}", Toast.LENGTH_SHORT).show()
                                    }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = GoldBright),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("download_membership_pdf_button")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.downloadPdf, style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = {
                                QrAndCardExport.exportMembershipCardImage(context, membership)
                                    .onSuccess { file ->
                                        Toast.makeText(context, "Image saved: ${file.name}", Toast.LENGTH_SHORT).show()
                                        QrAndCardExport.shareExportedFile(context, file, "image/png", "ALOR DISHARI Membership Card Image")
                                    }
                                    .onFailure {
                                        Toast.makeText(context, "Image save failed: ${it.localizedMessage}", Toast.LENGTH_SHORT).show()
                                    }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_membership_image_button")
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.saveImage, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    Button(
                        onClick = {
                            QrAndCardExport.exportMembershipCardImage(context, membership)
                                .onSuccess { file ->
                                    QrAndCardExport.shareExportedFile(context, file, "image/png", "Share ALOR DISHARI Membership Card")
                                }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldBright, contentColor = NavyDeep),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("share_membership_card_button")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.shareCard, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else if (membership != null && membership.status == "PENDING") {
            item {
                LiquidGlassCard(darkSurface = true, goldAccent = true, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusBadgePill("PENDING ADMIN APPROVAL", StatusComingSoonOrangeContainer, StatusComingSoonOrange)
                        Text(
                            text = "Membership Application Submitted",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )
                        Text(
                            text = "UTR: ${membership.utrNumber}  •  Applicant: ${membership.fullName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldBright
                        )
                        Text(
                            text = "Your official Digital Membership Card and Unique Membership ID will be generated ONLY after an authorised Teacher/Admin verifies your ₹${appConfig.membershipFeeInr} payment.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.86f)
                        )
                    }
                }
            }
        } else {
            // Application form (New or Rejected/Expired re-application)
            item {
                LiquidGlassCard(goldAccent = true, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadgePill("PREMIUM GOLD • ₹${appConfig.membershipFeeInr}", GoldBright, NavyDeep)
                            if (membership?.status in listOf("REJECTED", "EXPIRED")) {
                                StatusBadgePill(membership!!.status, StatusErrorRed.copy(alpha = 0.14f), StatusErrorRed)
                            }
                        }
                        Text(
                            text = "Apply for ALOR DISHARI Digital Membership Card",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Validity Policy: ${appConfig.validityLabel} (independently configured by Academy Admin, completely separate from SHAKTIMAN COURSE's 1-month validity).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (photoUri == null) "Add Student Photo (Optional)" else "Student Photo Selected ✓")
                        }

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Full Name *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = studentClass,
                            onValueChange = { studentClass = it },
                            label = { Text("Class (e.g. Class X) *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = academicSession,
                            onValueChange = { academicSession = it },
                            label = { Text("Academic Session (e.g. 2026-27) *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Registered Phone (Displayed Masked on Card) *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = { showPaymentSheet = true },
                            enabled = fullName.trim().isNotEmpty() && studentClass.trim().isNotEmpty() && phone.trim().length >= 6,
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = GoldBright),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("apply_membership_pay_button")
                        ) {
                            Icon(Icons.Default.Badge, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Proceed to Pay ₹${appConfig.membershipFeeInr} & Submit UTR", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Secure Non-PII QR Token Verification Section
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.QrCode2, contentDescription = null, tint = RoyalBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.verifyMembership, style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "Enter a Digital Card verification token (e.g. ADV-...) to confirm authenticity without exposing confidential student data.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = verifyInput,
                        onValueChange = {
                            verifyInput = it
                            onClearVerification()
                        },
                        label = { Text("QR Verification Token") },
                        placeholder = { Text("ADV-XXXXXXXXXXXXXX") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("verify_qr_token_input")
                    )
                    Button(
                        onClick = { onVerifyToken(verifyInput) },
                        enabled = verifyInput.trim().length >= 4,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("verify_qr_token_button")
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Verify Membership Record")
                    }

                    if (verificationChecked) {
                        if (verificationResult != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = StatusBramhastraGreenContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        "VERIFIED OFFICIAL MEMBER (${verificationResult.status})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = StatusBramhastraGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text("ID: ${verificationResult.membershipCode}", style = MaterialTheme.typography.bodySmall, color = NavyDeep)
                                    Text("Holder: ${verificationResult.holderName} • ${verificationResult.studentClass} (${verificationResult.academicSession})", style = MaterialTheme.typography.bodySmall, color = NavyDeep)
                                    Text(
                                        "Issued: ${AppConstants.formatIsoDateForDisplay(verificationResult.issueDateIso)} • Valid Till: ${AppConstants.formatIsoDateForDisplay(verificationResult.expiryDateIso)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NavyDeep
                                    )
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = StatusErrorRed.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "No verified membership record found for this token.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StatusErrorRed,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPaymentSheet) {
        ManualUpiPaymentSheet(
            title = "ALOR DISHARI Digital Membership Card",
            subtitle = "Pay ₹${appConfig.membershipFeeInr} via UPI and submit UTR. Card activates only after manual Teacher/Admin approval.",
            amountInr = appConfig.membershipFeeInr,
            onDismiss = { showPaymentSheet = false },
            onSubmitUtr = { utr, screenshot ->
                onApplyMembership(fullName, studentClass, academicSession, phone, photoUri, utr, screenshot)
            }
        )
    }
}

@Composable
fun PremiumDigitalMembershipCardView(card: MembershipCard) {
    val cardShape = RoundedCornerShape(26.dp)
    val qrMatrix = remember(card.verificationToken, card.membershipCode) {
        QrAndCardExport.generateQrMatrix(
            card.verificationToken.ifBlank { card.membershipCode.ifBlank { card.userId } }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        NavyDeep,
                        NavyPrimary,
                        RoyalBlue.copy(alpha = 0.92f),
                        Color(0xFF0A1D47)
                    )
                )
            )
            .border(
                BorderStroke(
                    1.6.dp,
                    Brush.linearGradient(listOf(GoldBright, GoldRoyal.copy(alpha = 0.45f), GoldBright))
                ),
                cardShape
            )
            .padding(20.dp)
            .testTag("premium_digital_membership_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Top Branding Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = CircleShape,
                        color = GoldBright.copy(alpha = 0.2f),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.app_icon_alor_dishari_1795744941911),
                            contentDescription = "Alor Dishari Emblem",
                            contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = AppConstants.ACADEMY_NAME,
                            style = MaterialTheme.typography.titleSmall,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = AppConstants.TAGLINE_EN,
                            style = MaterialTheme.typography.bodySmall,
                            fontStyle = FontStyle.Italic,
                            color = PureWhite.copy(alpha = 0.84f)
                        )
                    }
                }
                StatusBadgePill(card.status, GoldBright, NavyDeep)
            }

            HorizontalDivider(color = GoldBright.copy(alpha = 0.35f))

            // Middle: Student Info + Photo + Non-PII QR Matrix
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!card.photoUri.isNullOrBlank()) {
                            AsyncImage(
                                model = card.photoUri,
                                contentDescription = "Member Photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, GoldBright, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Column {
                            Text("MEMBER NAME", style = MaterialTheme.typography.labelSmall, color = RoyalBlueLight)
                            Text(card.fullName, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        }
                    }

                    Text("MEMBERSHIP ID", style = MaterialTheme.typography.labelSmall, color = RoyalBlueLight)
                    Text(
                        text = card.membershipCode,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoCodeFamily),
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "${card.studentClass}  •  Session ${card.academicSession}",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite
                    )
                    Text(
                        text = "Phone: ${card.phoneMasked}",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.82f)
                    )
                    Text(
                        text = "Issued: ${AppConstants.formatIsoDateForDisplay(card.issueDateIso)}  •  Valid: ${AppConstants.formatIsoDateForDisplay(card.expiryDateIso)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite.copy(alpha = 0.82f)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = PureWhite,
                        modifier = Modifier.size(104.dp)
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                        ) {
                            val grid = qrMatrix.size
                            val cellW = size.width / grid
                            val cellH = size.height / grid
                            for (r in 0 until grid) {
                                for (c in 0 until grid) {
                                    if (qrMatrix[r][c]) {
                                        drawRect(
                                            color = NavyPrimary,
                                            topLeft = Offset(c * cellW, r * cellH),
                                            size = Size(cellW + 0.5f, cellH + 0.5f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = card.verificationToken.take(12),
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBright
                    )
                }
            }

            HorizontalDivider(color = PureWhite.copy(alpha = 0.18f))

            // Footer: Mentor Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Mentor: ${AppConstants.MENTOR_NAME}",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldBright
                    )
                    Text(
                        text = "Official: ${AppConstants.OFFICIAL_PHONE_1} / ${AppConstants.OFFICIAL_PHONE_2}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite.copy(alpha = 0.78f)
                    )
                }
                Text(
                    text = card.validityPolicyLabel.ifBlank { "Official Member" },
                    style = MaterialTheme.typography.labelSmall,
                    color = RoyalBlueLight
                )
            }
        }
    }
}
