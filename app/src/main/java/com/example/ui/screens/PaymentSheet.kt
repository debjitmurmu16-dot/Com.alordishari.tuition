package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppConstants
import com.example.ui.theme.GoldBright
import com.example.ui.theme.MonoCodeFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StatusComingSoonOrange
import com.example.ui.theme.StatusComingSoonOrangeContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualUpiPaymentSheet(
    title: String,
    subtitle: String,
    amountInr: Long,
    onDismiss: () -> Unit,
    onSubmitUtr: (utrNumber: String, screenshotRef: String?) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var utrNumber by remember { mutableStateOf("") }
    var screenshotUri by remember { mutableStateOf<String?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }

    // Zero-permission Android Photo Picker per Google Play Policy
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            screenshotUri = uri.toString()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Amount + UPI ID Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = NavyPrimary,
                modifier = Modifier.fillMaxWidth()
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
                        Text(
                            text = "Payable Amount",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "₹$amountInr",
                            style = MaterialTheme.typography.headlineMedium,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NavyDeep.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "OFFICIAL UPI ID (${AppConstants.MENTOR_NAME})",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright
                            )
                            Text(
                                text = AppConstants.UPI_ID,
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoCodeFamily),
                                color = PureWhite
                            )
                        }
                        IconButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("UPI ID", AppConstants.UPI_ID))
                                Toast.makeText(context, "UPI ID copied: ${AppConstants.UPI_ID}", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("copy_upi_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy UPI ID",
                                tint = GoldBright
                            )
                        }
                    }
                    Text(
                        text = "1. Copy the UPI ID above and pay ₹$amountInr via GPay / PhonePe / Paytm.\n" +
                            "2. Copy your 12-digit UTR / UPI Reference Number.\n" +
                            "3. Submit UTR below (optionally attach receipt screenshot).",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.86f)
                    )
                }
            }

            // Manual Verification Warning
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = StatusComingSoonOrangeContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = StatusComingSoonOrange,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Manual Payment Verification: Submitting a UTR marks your payment as PENDING. Access activates only after an authorised Teacher/Admin verifies it.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NavyDeep
                    )
                }
            }

            OutlinedTextField(
                value = utrNumber,
                onValueChange = {
                    utrNumber = it
                    validationError = null
                },
                label = { Text("UTR / UPI Transaction Reference Number *") },
                placeholder = { Text("e.g. 432198765432") },
                singleLine = true,
                isError = validationError != null,
                supportingText = {
                    if (validationError != null) {
                        Text(validationError!!, color = MaterialTheme.colorScheme.error)
                    } else {
                        Text("6–40 alphanumeric characters. Duplicate UTRs are blocked.")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("utr_input")
            )

            OutlinedButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("pick_payment_screenshot_button")
            ) {
                Icon(Icons.Default.Image, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (screenshotUri == null) "Attach Payment Screenshot (Optional)"
                    else "Receipt Screenshot Attached ✓"
                )
            }

            Button(
                onClick = {
                    val clean = utrNumber.trim()
                    if (clean.length !in 6..40 || !clean.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) {
                        validationError = "Please enter a valid 6–40 character alphanumeric UTR / Reference number."
                    } else {
                        onSubmitUtr(clean, screenshotUri)
                        onDismiss()
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NavyPrimary,
                    contentColor = GoldBright
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_utr_button")
            ) {
                Icon(Icons.Default.Verified, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Submit ₹$amountInr UTR for Verification")
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
