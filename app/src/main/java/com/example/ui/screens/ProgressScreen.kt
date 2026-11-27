package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppConstants
import com.example.core.AppLanguage
import com.example.data.AttendanceRecord
import com.example.data.Enrollment
import com.example.data.TestAttempt
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.MonoCodeFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.StatusBramhastraGreen
import com.example.ui.theme.StatusBramhastraGreenContainer
import com.example.ui.theme.StatusComingSoonOrange
import com.example.ui.theme.StatusComingSoonOrangeContainer
import com.example.ui.theme.StatusErrorRed

@Composable
fun ProgressScreen(
    attempts: List<TestAttempt>,
    enrollments: List<Enrollment>,
    attendance: List<AttendanceRecord>,
    language: AppLanguage,
    onRenewShaktiman: () -> Unit
) {
    val strings = remember(language) { stringsFor(language) }
    val avgAccuracy = remember(attempts) {
        if (attempts.isEmpty()) 0 else attempts.map { it.accuracyPercent }.average().toInt()
    }
    val bestScore = remember(attempts) {
        attempts.maxOfOrNull { it.score } ?: 0L
    }
    val shaktiman = remember(enrollments) {
        enrollments.firstOrNull { it.courseCategory == "SHAKTIMAN" }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("progress_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = if (language == AppLanguage.BN) "অগ্রগতি ও ফলাফল বিশ্লেষণ" else "Performance & Learning Progress",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        // Analytics KPI Summary
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricStatCard("Tests Taken", "${attempts.size}", Modifier.weight(1f))
                MetricStatCard("Avg Accuracy", "$avgAccuracy%", Modifier.weight(1f))
                MetricStatCard("Best Score", "$bestScore", Modifier.weight(1f))
            }
        }

        // Shaktiman 1-Month Validity Tracker (Dedicated Section)
        item {
            LiquidGlassCard(darkSurface = true, goldAccent = true, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = strings.shaktimanValidityTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldBright
                    )
                    if (shaktiman == null) {
                        Text(
                            text = "Not enrolled yet. SHAKTIMAN COURSE is open 24/7 with 1 calendar month validity (Asia/Kolkata).",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.85f)
                        )
                        Button(
                            onClick = onRenewShaktiman,
                            colors = ButtonDefaults.buttonColors(containerColor = GoldBright, contentColor = NavyDeep),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(strings.enrolNow)
                        }
                    } else {
                        val validity = AppConstants.evaluateValidity(shaktiman.status, shaktiman.expiryDateIso)
                        val progress = (validity.daysRemaining.toFloat() / 30f).coerceIn(0f, 1f)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadgePill(
                                text = when {
                                    validity.active -> "ACTIVE • ${validity.daysRemaining} days left"
                                    shaktiman.status == "PENDING_VERIFICATION" -> "PENDING VERIFICATION"
                                    else -> "EXPIRED"
                                },
                                bgColor = if (validity.active) StatusBramhastraGreen else StatusComingSoonOrange,
                                textColor = PureWhite
                            )
                            Text(
                                text = "Renewals: ${shaktiman.renewalCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite.copy(alpha = 0.78f)
                            )
                        }
                        if (shaktiman.activationDateIso.isNotBlank()) {
                            Text(
                                text = "Activation: ${AppConstants.formatIsoDateForDisplay(shaktiman.activationDateIso)}  →  Expiry: ${AppConstants.formatIsoDateForDisplay(shaktiman.expiryDateIso)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite
                            )
                            LinearProgressIndicator(
                                progress = { progress },
                                color = GoldBright,
                                trackColor = PureWhite.copy(alpha = 0.2f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                            )
                        }
                        if (validity.expiringSoon) {
                            Text(
                                text = "Expiry Reminder: Your Shaktiman access expires within 5 days. Renew to keep uninterrupted access.",
                                style = MaterialTheme.typography.bodySmall,
                                color = GoldBright
                            )
                        }
                        if (!validity.active || validity.expiringSoon) {
                            Button(
                                onClick = onRenewShaktiman,
                                colors = ButtonDefaults.buttonColors(containerColor = GoldBright, contentColor = NavyDeep),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(strings.renewNow)
                            }
                        }
                    }
                }
            }
        }

        // Test History
        item {
            Text("Test History (+4 / -1 / 0)", style = MaterialTheme.typography.titleLarge)
        }
        if (attempts.isEmpty()) {
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No test attempts recorded yet. Visit the Test tab to take a Chapter or Mock Exam.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(attempts, key = { it.id.ifBlank { "${it.testId}_${it.score}" } }) { attempt ->
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(attempt.testTitle, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            Text(
                                text = "${attempt.score}/${attempt.maxScore}",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoCodeFamily),
                                color = RoyalBlue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusBadgePill("✓ ${attempt.correctCount}", StatusBramhastraGreenContainer, StatusBramhastraGreen)
                            StatusBadgePill("✗ ${attempt.wrongCount}", StatusErrorRed.copy(alpha = 0.14f), StatusErrorRed)
                            StatusBadgePill("○ ${attempt.unansweredCount}", StatusComingSoonOrangeContainer, StatusComingSoonOrange)
                            StatusBadgePill("${attempt.accuracyPercent}%", RoyalBlue.copy(alpha = 0.12f), RoyalBlue)
                        }
                    }
                }
            }
        }

        // Attendance Records
        item {
            Text("Attendance Log (Online / Offline)", style = MaterialTheme.typography.titleLarge)
        }
        if (attendance.isEmpty()) {
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Attendance records marked by your Teacher/Admin will appear here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(attendance, key = { it.id.ifBlank { it.dateIso } }) { rec ->
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(AppConstants.formatIsoDateForDisplay(rec.dateIso), style = MaterialTheme.typography.titleSmall)
                            Text("${rec.classLevel} • ${rec.mode}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusBadgePill(
                            rec.status,
                            if (rec.status == "PRESENT") StatusBramhastraGreenContainer else StatusComingSoonOrangeContainer,
                            if (rec.status == "PRESENT") StatusBramhastraGreen else StatusComingSoonOrange
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    LiquidGlassCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = MonoCodeFamily),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
