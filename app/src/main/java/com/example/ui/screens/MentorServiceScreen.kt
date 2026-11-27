package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppConstants
import com.example.data.MentorEnquiry
import com.example.ui.components.QualificationBadge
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
import com.example.ui.theme.StatusMentorBlue

@Composable
fun MentorServiceScreen(
    enquiries: List<MentorEnquiry>,
    feeInr: Long,
    onBack: () -> Unit,
    onStartMentorPayment: () -> Unit,
    onSubmitQuestion: (enquiryId: String, topic: String, question: String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("talk_with_mentor_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("TALK WITH MENTOR", style = MaterialTheme.typography.headlineSmall)
            }
        }

        // Premium Mentor Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(NavyPrimary)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_mentor_banner_1795744943324),
                    contentDescription = "Talk With Mentor Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(NavyDeep.copy(alpha = 0.65f), NavyDeep.copy(alpha = 0.94f))
                            )
                        )
                )
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadgePill("PREMIUM BLUE • ₹$feeInr", StatusMentorBlue, PureWhite)
                        Text(
                            "₹$feeInr",
                            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = MonoCodeFamily),
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = AppConstants.MENTOR_NAME,
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppConstants.MENTOR_QUALIFICATIONS.forEach { degree ->
                            QualificationBadge(degree = degree)
                        }
                        Text(
                            text = AppConstants.MENTOR_QUALIFICATION,
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldBright
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${AppConstants.ACADEMY_NAME} • Centre: ${AppConstants.CENTRE_LOCATION}",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.92f)
                        )
                    }
                    Text(
                        text = "Official Contact: ${AppConstants.OFFICIAL_PHONE_1} / ${AppConstants.OFFICIAL_PHONE_2}",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.85f)
                    )
                    Text(
                        text = "How it works: Pay ₹$feeInr via UPI → Submit UTR → Admin verifies payment → Submit your topic & question → Mentor responds via approved channel. Responses are scheduled; personal instant replies are not guaranteed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.78f)
                    )
                    Button(
                        onClick = onStartMentorPayment,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldBright, contentColor = NavyDeep),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("pay_mentor_fee_button")
                    ) {
                        Icon(Icons.Default.SupportAgent, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Pay ₹$feeInr & Request Consultation", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { AppConstants.openGoogleMapsDirections(context) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("mentor_get_directions_button")
                    ) {
                        Icon(Icons.Default.Directions, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Get Directions — ${AppConstants.CENTRE_LOCATION}", color = PureWhite)
                    }
                }
            }
        }

        item {
            Text("Your Mentor Consultations (${enquiries.size})", style = MaterialTheme.typography.titleLarge)
        }

        if (enquiries.isEmpty()) {
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No consultation requests yet. Complete the ₹$feeInr UPI payment and submit your UTR to start.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(enquiries, key = { it.id }) { enq ->
                MentorEnquiryItemCard(
                    enquiry = enq,
                    onSubmitQuestion = { topic, question -> onSubmitQuestion(enq.id, topic, question) }
                )
            }
        }
    }
}

@Composable
private fun MentorEnquiryItemCard(
    enquiry: MentorEnquiry,
    onSubmitQuestion: (String, String) -> Unit
) {
    var topic by remember(enquiry.id) { mutableStateOf(enquiry.topic) }
    var question by remember(enquiry.id) { mutableStateOf(enquiry.question) }

    val (statusBg, statusFg) = when (enquiry.enquiryStatus) {
        "PAYMENT_VERIFIED", "RESPONDED" -> StatusBramhastraGreenContainer to StatusBramhastraGreen
        "PAYMENT_REJECTED" -> StatusErrorRed.copy(alpha = 0.14f) to StatusErrorRed
        "REQUEST_SUBMITTED", "IN_REVIEW" -> RoyalBlue.copy(alpha = 0.14f) to RoyalBlue
        else -> StatusComingSoonOrangeContainer to StatusComingSoonOrange
    }

    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "UTR: ${enquiry.utrNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                StatusBadgePill(enquiry.enquiryStatus.replace("_", " "), statusBg, statusFg)
            }

            if (enquiry.paymentStatus == "PAYMENT_PENDING") {
                Text(
                    text = "Awaiting manual Admin verification of your ₹5 UTR before you can submit your consultation question.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusComingSoonOrange
                )
            }

            if (enquiry.paymentStatus == "PAYMENT_VERIFIED" && enquiry.enquiryStatus == "PAYMENT_VERIFIED") {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StatusBramhastraGreenContainer
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = StatusBramhastraGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Payment Verified! Submit your question for ${AppConstants.MENTOR_NAME} below.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NavyDeep
                        )
                    }
                }
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text("Topic / Subject") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    label = { Text("Your Question for Mentor") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onSubmitQuestion(topic, question) },
                    enabled = topic.trim().length >= 3 && question.trim().length >= 5,
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = GoldBright),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submit Consultation Request")
                }
            }

            if (enquiry.topic.isNotBlank() && enquiry.enquiryStatus != "PAYMENT_VERIFIED") {
                Text("Topic: ${enquiry.topic}", style = MaterialTheme.typography.titleSmall)
                Text(enquiry.question, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            if (enquiry.mentorResponse.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NavyPrimary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Mentor Response (${enquiry.responseChannel.replace("_", " ")})",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldBright
                        )
                        Text(
                            text = enquiry.mentorResponse,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite
                        )
                    }
                }
            }
        }
    }
}
