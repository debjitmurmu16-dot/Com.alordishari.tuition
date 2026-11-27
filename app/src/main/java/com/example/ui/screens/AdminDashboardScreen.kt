package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import com.example.data.AppConfig
import com.example.data.Course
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
import com.example.viewmodel.AdminDashboardData

@Composable
fun AdminDashboardScreen(
    adminData: AdminDashboardData,
    courses: List<Course>,
    appConfig: AppConfig,
    onBack: () -> Unit,
    onVerifyPayment: (PaymentRecord, String) -> Unit,
    onRejectPayment: (PaymentRecord, String) -> Unit,
    onRenewShaktiman: (Enrollment) -> Unit,
    onRespondMentor: (enquiryId: String, status: String, response: String, channel: String) -> Unit,
    onUpdateMembershipPolicy: (days: Long, label: String) -> Unit,
    onUpdateCoursePrice: (Course, Long) -> Unit,
    onPublishNotice: (title: String, message: String, category: String) -> Unit,
    onMarkAttendance: (UserProfile, status: String, mode: String) -> Unit
) {
    BackHandler(onBack = onBack)

    val tabs = listOf("Payments", "Batches", "Shaktiman", "Memberships", "Mentor", "Manage")
    var selectedTab by remember { mutableStateOf("Payments") }
    var searchQuery by remember { mutableStateOf("") }

    // Policy & notice states
    var policyDaysText by remember(appConfig) { mutableStateOf(appConfig.validityDays.toString()) }
    var policyLabelText by remember(appConfig) { mutableStateOf(appConfig.validityLabel) }
    var noticeTitle by remember { mutableStateOf("") }
    var noticeMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_dashboard_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = GoldBright)
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text("Admin & Teacher Console", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Authorised RBAC Panel • Manual Payment & Membership Verification",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Summary KPI Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val pendingPayments = adminData.payments.count { it.status == "PENDING" }
            val activeMembers = adminData.memberships.count { it.status == "ACTIVE" }
            val activeShaktiman = adminData.enrollments.count {
                it.courseCategory == "SHAKTIMAN" && AppConstants.evaluateValidity(it.status, it.expiryDateIso).active
            }
            AdminKpiChip("Pending Pay", "$pendingPayments", Modifier.weight(1f))
            AdminKpiChip("Shaktiman", "$activeShaktiman", Modifier.weight(1f))
            AdminKpiChip("Members", "$activeMembers", Modifier.weight(1f))
            AdminKpiChip("Students", "${adminData.users.size}", Modifier.weight(1f))
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tabs) { tab ->
                FilterChip(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    label = { Text(tab) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                "Payments" -> {
                    if (adminData.payments.isEmpty()) {
                        item { EmptyAdminCard("No payment records submitted yet.") }
                    } else {
                        items(adminData.payments, key = { it.id }) { pay ->
                            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${pay.studentName} (${pay.studentClass})", style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "₹${pay.amountInr}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoCodeFamily),
                                            color = RoyalBlue,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text("${pay.serviceType} • ${pay.itemTitle}", style = MaterialTheme.typography.bodySmall)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("UTR: ${pay.utrNumber}", style = MaterialTheme.typography.labelSmall)
                                        StatusBadgePill(
                                            pay.status,
                                            when (pay.status) {
                                                "VERIFIED" -> StatusBramhastraGreenContainer
                                                "REJECTED" -> StatusErrorRed.copy(alpha = 0.14f)
                                                else -> StatusComingSoonOrangeContainer
                                            },
                                            when (pay.status) {
                                                "VERIFIED" -> StatusBramhastraGreen
                                                "REJECTED" -> StatusErrorRed
                                                else -> StatusComingSoonOrange
                                            }
                                        )
                                    }
                                    if (pay.receiptNumber.isNotBlank()) {
                                        Text("Receipt: ${pay.receiptNumber}", style = MaterialTheme.typography.labelSmall, color = StatusBramhastraGreen)
                                    }
                                    if (pay.status == "PENDING") {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = { onVerifyPayment(pay, "Verified manually via UPI statement") },
                                                colors = ButtonDefaults.buttonColors(containerColor = StatusBramhastraGreen, contentColor = PureWhite),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("admin_verify_payment_${pay.id}")
                                            ) {
                                                Text("Verify & Activate")
                                            }
                                            OutlinedButton(
                                                onClick = { onRejectPayment(pay, "UTR not matched in bank statement") },
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Reject", color = StatusErrorRed)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "Batches" -> {
                    val grouped = courses.filter { it.category != "CLASS_XI_XII" }
                    items(grouped, key = { "admin_batch_${it.courseCode}" }) { course ->
                        val courseKey = course.id.ifBlank { course.courseCode }
                        val enrolled = adminData.enrollments.filter {
                            it.courseId == courseKey || it.courseTitle.equals(course.title, ignoreCase = true)
                        }
                        val activeCount = enrolled.count { it.status == "ACTIVE" }
                        val pendingCount = enrolled.count { it.status == "PENDING_VERIFICATION" }
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(course.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            "${course.classLevel} • Session ${course.session} • Fee ₹${course.priceInr}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RoyalBlue
                                        )
                                    }
                                    StatusBadgePill(
                                        "$activeCount Active / $pendingCount Pending",
                                        StatusBramhastraGreenContainer,
                                        StatusBramhastraGreen
                                    )
                                }
                                if (enrolled.isEmpty()) {
                                    Text(
                                        "No students enrolled in this batch yet.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    enrolled.take(10).forEach { enr ->
                                        Text(
                                            "• ${enr.studentName} — ${enr.status} (₹${enr.amountInr})",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                "Shaktiman" -> {
                    val shaktimanList = adminData.enrollments.filter { it.courseCategory == "SHAKTIMAN" }
                    if (shaktimanList.isEmpty()) {
                        item { EmptyAdminCard("No SHAKTIMAN COURSE enrolments yet.") }
                    } else {
                        items(shaktimanList, key = { it.id }) { enr ->
                            val validity = AppConstants.evaluateValidity(enr.status, enr.expiryDateIso)
                            LiquidGlassCard(goldAccent = true, modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(enr.studentName, style = MaterialTheme.typography.titleSmall)
                                        StatusBadgePill(
                                            when {
                                                validity.active -> "ACTIVE (${validity.daysRemaining}d left)"
                                                enr.status == "PENDING_VERIFICATION" -> "PENDING"
                                                else -> "EXPIRED"
                                            },
                                            if (validity.active) StatusBramhastraGreenContainer else StatusComingSoonOrangeContainer,
                                            if (validity.active) StatusBramhastraGreen else StatusComingSoonOrange
                                        )
                                    }
                                    Text(
                                        "Activation: ${AppConstants.formatIsoDateForDisplay(enr.activationDateIso)}  •  Expiry: ${AppConstants.formatIsoDateForDisplay(enr.expiryDateIso)}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        "Renewals: ${enr.renewalCount}  •  Amount: ₹${enr.amountInr}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Button(
                                        onClick = { onRenewShaktiman(enr) },
                                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = GoldBright),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Activate / Renew +1 Calendar Month (IST)")
                                    }
                                }
                            }
                        }
                    }
                }

                "Memberships" -> {
                    item {
                        LiquidGlassCard(goldAccent = true, modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Configure Separate Membership Validity Policy", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Independent from Shaktiman's 1-month policy. Applies to newly approved ₹5 Digital Membership Cards.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = policyDaysText,
                                    onValueChange = { policyDaysText = it.filter { c -> c.isDigit() } },
                                    label = { Text("Validity Days (e.g. 365)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = policyLabelText,
                                    onValueChange = { policyLabelText = it },
                                    label = { Text("Policy Label (e.g. 1 Academic Year)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        val days = policyDaysText.toLongOrNull() ?: 365L
                                        onUpdateMembershipPolicy(days, policyLabelText)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = GoldBright),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Save Membership Validity Policy")
                                }
                            }
                        }
                    }

                    if (adminData.memberships.isEmpty()) {
                        item { EmptyAdminCard("No Digital Membership Card applications yet.") }
                    } else {
                        items(adminData.memberships, key = { it.id }) { mem ->
                            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${mem.fullName} (${mem.studentClass})", style = MaterialTheme.typography.titleSmall)
                                        StatusBadgePill(
                                            mem.status,
                                            if (mem.status == "ACTIVE") StatusBramhastraGreenContainer else StatusComingSoonOrangeContainer,
                                            if (mem.status == "ACTIVE") StatusBramhastraGreen else StatusComingSoonOrange
                                        )
                                    }
                                    Text("UTR: ${mem.utrNumber}  •  Phone: ${mem.phoneMasked}", style = MaterialTheme.typography.bodySmall)
                                    if (mem.membershipCode.isNotBlank()) {
                                        Text(
                                            "ID: ${mem.membershipCode}  •  QR Token: ${mem.verificationToken}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RoyalBlue
                                        )
                                        Text(
                                            "Issued: ${AppConstants.formatIsoDateForDisplay(mem.issueDateIso)}  •  Expires: ${AppConstants.formatIsoDateForDisplay(mem.expiryDateIso)}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    } else {
                                        Text(
                                            "Approve the matching ₹5 payment in the Payments tab to generate official ID & QR token.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = StatusComingSoonOrange
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                "Mentor" -> {
                    if (adminData.mentorEnquiries.isEmpty()) {
                        item { EmptyAdminCard("No Talk With Mentor requests yet.") }
                    } else {
                        items(adminData.mentorEnquiries, key = { it.id }) { enq ->
                            var replyText by remember(enq.id) { mutableStateOf(enq.mentorResponse) }
                            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${enq.studentName} (${enq.studentClass})", style = MaterialTheme.typography.titleSmall)
                                        StatusBadgePill(enq.enquiryStatus.replace("_", " "), RoyalBlue.copy(alpha = 0.14f), RoyalBlue)
                                    }
                                    if (enq.topic.isNotBlank()) {
                                        Text("Topic: ${enq.topic}", style = MaterialTheme.typography.labelLarge)
                                        Text(enq.question, style = MaterialTheme.typography.bodySmall)
                                    } else {
                                        Text("Waiting for payment verification / student question submission.", style = MaterialTheme.typography.bodySmall)
                                    }
                                    OutlinedTextField(
                                        value = replyText,
                                        onValueChange = { replyText = it },
                                        label = { Text("Mentor Response") },
                                        minLines = 2,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onRespondMentor(enq.id, "RESPONDED", replyText, "IN_APP") },
                                            enabled = replyText.isNotBlank(),
                                            colors = ButtonDefaults.buttonColors(containerColor = StatusBramhastraGreen, contentColor = PureWhite),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Send Response")
                                        }
                                        OutlinedButton(
                                            onClick = { onRespondMentor(enq.id, "CLOSED", replyText, "IN_APP") },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Close")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "Manage" -> {
                    // Publish Notice
                    item {
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Publish Academy Notice", style = MaterialTheme.typography.titleSmall)
                                OutlinedTextField(
                                    value = noticeTitle,
                                    onValueChange = { noticeTitle = it },
                                    label = { Text("Notice Title") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = noticeMessage,
                                    onValueChange = { noticeMessage = it },
                                    label = { Text("Announcement Message") },
                                    minLines = 2,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        if (noticeTitle.trim().length >= 2 && noticeMessage.trim().length >= 2) {
                                            onPublishNotice(noticeTitle, noticeMessage, "ADMISSION")
                                            noticeTitle = ""
                                            noticeMessage = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = GoldBright),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Publish Notice")
                                }
                            }
                        }
                    }

                    // Course Price Management
                    item {
                        Text("Manage Course Prices", style = MaterialTheme.typography.titleMedium)
                    }
                    items(courses.filter { it.category != "CLASS_XI_XII" }, key = { it.courseCode }) { course ->
                        var priceInput by remember(course.courseCode, course.priceInr) { mutableStateOf(course.priceInr.toString()) }
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(course.title, style = MaterialTheme.typography.labelLarge)
                                    Text(course.session, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                OutlinedTextField(
                                    value = priceInput,
                                    onValueChange = { priceInput = it.filter { c -> c.isDigit() } },
                                    label = { Text("₹") },
                                    singleLine = true,
                                    modifier = Modifier.width(96.dp)
                                )
                                Button(
                                    onClick = {
                                        priceInput.toLongOrNull()?.let { onUpdateCoursePrice(course, it) }
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Save")
                                }
                            }
                        }
                    }

                    // Search Students & Mark Attendance
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Student Directory & Attendance", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Search students by name, class, or ID") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                        )
                    }
                    val filteredUsers = adminData.users.filter { u ->
                        searchQuery.isBlank() ||
                            u.fullName.contains(searchQuery, ignoreCase = true) ||
                            u.studentClass.contains(searchQuery, ignoreCase = true) ||
                            u.studentCode.contains(searchQuery, ignoreCase = true)
                    }
                    items(filteredUsers, key = { it.userId.ifBlank { it.id } }) { student ->
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("${student.fullName} • ${student.studentClass}", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "ID: ${student.studentCode} • ${student.learningMode} • ${student.email}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onMarkAttendance(student, "PRESENT", student.learningMode.takeIf { it == "OFFLINE" } ?: "ONLINE") },
                                        colors = ButtonDefaults.buttonColors(containerColor = StatusBramhastraGreen, contentColor = PureWhite),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Present", style = MaterialTheme.typography.labelMedium)
                                    }
                                    OutlinedButton(
                                        onClick = { onMarkAttendance(student, "ABSENT", student.learningMode.takeIf { it == "OFFLINE" } ?: "ONLINE") },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Absent", style = MaterialTheme.typography.labelMedium, color = StatusErrorRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminKpiChip(label: String, value: String, modifier: Modifier = Modifier) {
    LiquidGlassCard(darkSurface = true, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoCodeFamily),
                color = GoldBright,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite.copy(alpha = 0.85f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun EmptyAdminCard(message: String) {
    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(18.dp)
        )
    }
}
