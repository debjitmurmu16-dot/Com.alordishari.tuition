package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppConstants
import com.example.core.AppLanguage
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlueLight
import com.example.ui.theme.StatusBramhastraGreen

/**
 * Reusable Official Mentor Profile Card in premium Navy Blue & Gold.
 * Displays Bhajahari Gorai, M.A., B.Ed. qualification badges, institution, centre, and official contact actions.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OfficialMentorProfileCard(
    sectionLabel: String,
    language: AppLanguage,
    showContactActions: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LiquidGlassCard(
        darkSurface = true,
        goldAccent = true,
        modifier = modifier
            .fillMaxWidth()
            .testTag("official_mentor_profile_card")
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = sectionLabel.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldBright,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = GoldBright.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "OFFICIAL MENTOR",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(GoldBright.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = AppConstants.MENTOR_NAME,
                        tint = GoldBright,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = AppConstants.MENTOR_NAME,
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (language == AppLanguage.BN) AppConstants.MENTOR_ROLE_BN else AppConstants.MENTOR_ROLE_EN,
                        style = MaterialTheme.typography.bodyMedium,
                        color = RoyalBlueLight
                    )
                }
            }

            // Educational Qualification Badges (M.A., B.Ed. only)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppConstants.MENTOR_QUALIFICATIONS.forEach { degree ->
                    QualificationBadge(degree = degree)
                }
                Text(
                    text = "Qualification: ${AppConstants.MENTOR_QUALIFICATION}",
                    style = MaterialTheme.typography.labelMedium,
                    color = PureWhite.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .padding(start = 4.dp)
                )
            }

            HorizontalDivider(color = PureWhite.copy(alpha = 0.16f))

            // Institution & Centre Metadata
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Institution: ${AppConstants.ACADEMY_NAME}",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Centre: ${AppConstants.CENTRE_LOCATION}",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.92f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (showContactActions) {
                OfficialContactButtonsBlock(
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

/**
 * Dedicated "OUR TUITION CENTRE LOCATION" Card in premium Navy Blue & Gold.
 * Displays Jamtora, Kamalpur, official contact details (optional), and the "Get Directions" Google Maps button.
 */
@Composable
fun TuitionCentreLocationCard(
    showContactButtons: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LiquidGlassCard(
        darkSurface = true,
        goldAccent = true,
        modifier = modifier
            .fillMaxWidth()
            .testTag("tuition_centre_location_card")
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = GoldBright.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.6f)),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Tuition Centre Location",
                            tint = GoldBright,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "OUR TUITION CENTRE LOCATION",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = AppConstants.ACADEMY_NAME,
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.85f)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = NavyDeep.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = AppConstants.CENTRE_LOCATION,
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Mentor: ${AppConstants.MENTOR_NAME} (${AppConstants.MENTOR_QUALIFICATION})",
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldBright
                    )
                }
            }

            Button(
                onClick = { AppConstants.openGoogleMapsDirections(context) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldBright,
                    contentColor = NavyDeep
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("location_get_directions_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Directions,
                    contentDescription = "Get Directions on Google Maps",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Get Directions",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            if (showContactButtons) {
                HorizontalDivider(color = PureWhite.copy(alpha = 0.16f))
                Text(
                    text = "Official Contact Numbers & WhatsApp Enquiry",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldBright
                )
                OfficialContactButtonsBlock()
            }
        }
    }
}

@Composable
fun OfficialContactButtonsBlock(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { AppConstants.openPhoneDialer(context, AppConstants.OFFICIAL_PHONE_1) },
                border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("contact_phone_1_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = "Call ${AppConstants.OFFICIAL_PHONE_1}",
                    tint = GoldBright,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = AppConstants.OFFICIAL_PHONE_1,
                    color = PureWhite,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            OutlinedButton(
                onClick = { AppConstants.openPhoneDialer(context, AppConstants.OFFICIAL_PHONE_2) },
                border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("contact_phone_2_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = "Call ${AppConstants.OFFICIAL_PHONE_2}",
                    tint = GoldBright,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = AppConstants.OFFICIAL_PHONE_2,
                    color = PureWhite,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Button(
            onClick = {
                AppConstants.openWhatsAppEnquiry(
                    context,
                    "Hello Sir, I have an enquiry regarding ALOR DISHARI English Tuition."
                )
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = StatusBramhastraGreen,
                contentColor = PureWhite
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("contact_whatsapp_button")
        ) {
            Icon(
                imageVector = Icons.Default.Chat,
                contentDescription = "WhatsApp Enquiry",
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Official WhatsApp Enquiry", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun QualificationBadge(
    degree: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = GoldBright,
        border = BorderStroke(1.dp, GoldRoyal),
        modifier = modifier
    ) {
        Text(
            text = degree,
            style = MaterialTheme.typography.labelMedium,
            color = NavyDeep,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}
