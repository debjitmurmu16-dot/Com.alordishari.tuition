package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppConstants
import com.example.core.AppLanguage
import com.example.data.Course
import com.example.data.Enrollment
import com.example.data.MembershipCard
import com.example.data.Notice
import com.example.data.PaymentRecord
import com.example.data.UserProfile
import com.example.ui.components.OfficialMentorProfileCard
import com.example.ui.components.TuitionCentreLocationCard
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
import com.example.ui.theme.StatusClassXiXiiBlue
import com.example.ui.theme.StatusClassXiXiiBlueContainer
import com.example.ui.theme.StatusComingSoonOrange
import com.example.ui.theme.StatusComingSoonOrangeContainer
import com.example.ui.theme.StatusMentorBlue
import com.example.ui.theme.StatusShaktimanGold
import com.example.ui.theme.StatusShaktimanGoldContainer
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    isSignedIn: Boolean,
    profile: UserProfile?,
    courses: List<Course>,
    notices: List<Notice>,
    enrollments: List<Enrollment>,
    payments: List<PaymentRecord>,
    membership: MembershipCard?,
    language: AppLanguage,
    startupNotice: String? = null,
    onRetryStartup: (() -> Unit)? = null,
    onSignInClick: () -> Unit,
    onEnrolCourse: (Course) -> Unit,
    onOpenTalkWithMentor: () -> Unit,
    onOpenMembershipCard: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onOpenTests: () -> Unit
) {
    val context = LocalContext.current
    val strings = remember(language) { stringsFor(language) }
    var countdown by remember { mutableStateOf(AppConstants.getClassesVToIxCountdown()) }

    // Live Asia/Kolkata countdown ticker until 5 December 2026 00:00 IST
    LaunchedEffect(Unit) {
        while (!countdown.isOpen) {
            countdown = AppConstants.getClassesVToIxCountdown()
            delay(1000L)
        }
    }

    val shaktimanCourse = remember(courses) { courses.firstOrNull { it.category == "SHAKTIMAN" } }
    val bramhastraCourse = remember(courses) { courses.firstOrNull { it.category == "BRAMHASTRA" } }
    val powerBatchCourses = remember(courses) {
        val order = listOf("Class V", "Class VI", "Class VII", "Class VIII", "Class IX", "Class X")
        courses
            .filter { it.category in listOf("POWER_BATCH", "POWER_BATCH_X", "MADHYAMIK", "CLASSES_V_IX") }
            .sortedBy { c -> order.indexOf(c.classLevel).let { if (it < 0) 99 else it } }
    }
    val xiXiiCourse = remember(courses) { courses.firstOrNull { it.category == "CLASS_XI_XII" } }
    val paymentsById = remember(payments) { payments.associateBy { it.id } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (!startupNotice.isNullOrBlank()) {
            item(key = "startup_notice_banner") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = StatusComingSoonOrangeContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = startupNotice,
                            style = MaterialTheme.typography.bodySmall,
                            color = NavyDeep
                        )
                        if (onRetryStartup != null) {
                            OutlinedButton(
                                onClick = onRetryStartup,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text("Retry Connection", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }

        // 1. Hero Welcome Dashboard Banner (Actual Alor Dishari Launch Homepage)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(NavyPrimary)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_academy_1795744944622),
                    contentDescription = "Alor Dishari Hero Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    NavyDeep.copy(alpha = 0.93f),
                                    NavyPrimary.copy(alpha = 0.74f),
                                    NavyDeep.copy(alpha = 0.35f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = GoldBright.copy(alpha = 0.18f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.app_icon_alor_dishari_1795744941911),
                                contentDescription = null,
                                contentScale = ContentScale.Crop
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = AppConstants.ACADEMY_NAME,
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldBright
                        )
                    }
                    Text(
                        text = if (isSignedIn) {
                            "${strings.welcomeBack}, ${profile?.fullName?.substringBefore(" ") ?: "Scholar"}"
                        } else {
                            "English Excellence for Classes V–XII"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite
                    )
                    Text(
                        text = strings.tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite.copy(alpha = 0.92f)
                    )
                    if (isSignedIn) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            StatusBadgePill(
                                text = profile?.studentClass ?: "Class X",
                                bgColor = PureWhite.copy(alpha = 0.16f),
                                textColor = PureWhite
                            )
                            StatusBadgePill(
                                text = profile?.learningMode ?: "ONLINE",
                                bgColor = RoyalBlue.copy(alpha = 0.85f),
                                textColor = PureWhite
                            )
                            if (membership?.status == "ACTIVE") {
                                StatusBadgePill(
                                    text = "MEMBER ✓",
                                    bgColor = GoldBright,
                                    textColor = NavyDeep
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = onSignInClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldBright,
                                contentColor = NavyDeep
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .testTag("home_sign_in_button")
                        ) {
                            Icon(Icons.Default.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.signInRegister, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 2. MY COURSES DASHBOARD (Only enrolled courses displayed for signed-in students)
        if (isSignedIn && enrollments.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${strings.myCoursesTitle} (${enrollments.size})",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    StatusBadgePill("ENROLLED", StatusBramhastraGreenContainer, StatusBramhastraGreen)
                }
            }
            itemsIndexed(enrollments, key = { idx, enr -> "my_${idx}_${enr.id}" }) { _, enr ->
                MyCourseDashboardCard(
                    enrollment = enr,
                    matchingPayment = paymentsById[enr.paymentId],
                    onRenewShaktiman = if (enr.courseCategory == "SHAKTIMAN" && shaktimanCourse != null) {
                        { onEnrolCourse(shaktimanCourse) }
                    } else null
                )
            }
        }

        // 3. Quick Services Grid: Talk With Mentor (₹5), Digital Membership Card (₹5), ALOR AI Tutor
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickServiceTile(
                        title = strings.talkWithMentor,
                        badge = "₹5 • MENTOR",
                        subtitle = AppConstants.MENTOR_NAME,
                        icon = Icons.Default.SupportAgent,
                        accentColor = StatusMentorBlue,
                        onClick = onOpenTalkWithMentor,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_talk_with_mentor_card")
                    )
                    QuickServiceTile(
                        title = strings.membershipCard,
                        badge = if (membership?.status == "ACTIVE") "ACTIVE ✓" else "₹5 • CARD",
                        subtitle = membership?.membershipCode?.ifBlank { "Official Digital ID" }
                            ?: "Official Digital ID",
                        icon = Icons.Default.Badge,
                        accentColor = GoldRoyal,
                        onClick = onOpenMembershipCard,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_membership_card")
                    )
                }

                LiquidGlassCard(
                    darkSurface = true,
                    goldAccent = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenAiAssistant)
                        .testTag("home_ai_assistant_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(GoldBright.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = strings.aiAssistant,
                                tint = GoldBright
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.aiAssistant,
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite
                            )
                            Text(
                                text = "Ask grammar, essay, letter & Madhyamik doubts in English or বাংলা",
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite.copy(alpha = 0.8f)
                            )
                        }
                        StatusBadgePill("LIVE AI", GoldBright, NavyDeep)
                    }
                }
            }
        }

        // 4. CATEGORY 1: SHAKTIMAN COURSE – MASTER COURSE (₹5 ONLY • ALWAYS OPEN 24/7)
        if (shaktimanCourse != null) {
            item {
                SectionCategoryHeader(
                    icon = Icons.Default.WorkspacePremium,
                    iconTint = GoldRoyal,
                    title = strings.shaktimanSectionTitle,
                    subtitle = "Separate from Power Batches • Master Course • Only ₹5 / Month"
                )
            }
            item {
                CourseAdmissionCard(
                    course = shaktimanCourse,
                    language = language,
                    classesVToIxOpen = countdown.isOpen,
                    onEnrol = { onEnrolCourse(shaktimanCourse) },
                    onWhatsAppEnquiry = {}
                )
            }
        }

        // 5. ONGOING BATCH: BRAMHASTRA BATCH – CLASS X SESSION 2026–27 (₹999)
        if (bramhastraCourse != null) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionCategoryHeader(
                        icon = Icons.Default.School,
                        iconTint = StatusBramhastraGreen,
                        title = "BRAMHASTRA BATCH — Session 2026–27",
                        subtitle = "Ongoing Class X Batch (Separate from 2027–28 Power Batch)"
                    )
                }
            }
            item {
                CourseAdmissionCard(
                    course = bramhastraCourse,
                    language = language,
                    classesVToIxOpen = countdown.isOpen,
                    onEnrol = { onEnrolCourse(bramhastraCourse) },
                    onWhatsAppEnquiry = {}
                )
            }
        }

        // 6. CATEGORY 2: POWER BATCH – SESSION 2027–28 (6 Separate Class-wise Academic Batches)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionCategoryHeader(
                    icon = Icons.Default.Bolt,
                    iconTint = RoyalBlue,
                    title = strings.powerBatchTitle,
                    subtitle = "Regular Class-wise Academic Batches (Classes V–X)",
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = onOpenTests,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("+4/-1 Tests", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Live Asia/Kolkata Countdown Banner for Power Batch Classes V–IX (5 December 2026)
        item {
            LiquidGlassCard(
                darkSurface = false,
                goldAccent = false,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (countdown.isOpen) StatusBramhastraGreenContainer.copy(alpha = 0.65f)
                            else StatusComingSoonOrangeContainer.copy(alpha = 0.85f)
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (countdown.isOpen) Icons.Default.School else Icons.Default.Schedule,
                            contentDescription = null,
                            tint = if (countdown.isOpen) StatusBramhastraGreen else StatusComingSoonOrange
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (countdown.isOpen) {
                                "POWER BATCH (Classes V–IX) Admissions Are Now OPEN!"
                            } else {
                                strings.classesVIxAnnouncement
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = NavyDeep,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (!countdown.isOpen) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CountdownUnitBox("${countdown.days}", "DAYS", Modifier.weight(1f))
                            CountdownUnitBox("${countdown.hours}", "HRS", Modifier.weight(1f))
                            CountdownUnitBox("${countdown.minutes}", "MIN", Modifier.weight(1f))
                            CountdownUnitBox("${countdown.seconds}", "SEC", Modifier.weight(1f))
                        }
                        Text(
                            text = "Timezone: Asia/Kolkata (IST) • Auto-opens on 5 December 2026 • Class X 2027–28 is configured separately",
                            style = MaterialTheme.typography.bodySmall,
                            color = NavyDeep.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        // All 6 Separate POWER BATCH Cards (Class V, VI, VII, VIII, IX, X)
        itemsIndexed(powerBatchCourses, key = { idx, c -> "pb_${idx}_${c.id.ifBlank { c.courseCode }}" }) { _, course ->
            CourseAdmissionCard(
                course = course,
                language = language,
                classesVToIxOpen = countdown.isOpen,
                onEnrol = { onEnrolCourse(course) },
                onWhatsAppEnquiry = {}
            )
        }

        // 7. CLASS XI–XII DIRECT ENQUIRY ONLY (Preserved)
        if (xiXiiCourse != null) {
            item {
                SectionCategoryHeader(
                    icon = Icons.Default.Chat,
                    iconTint = StatusClassXiXiiBlue,
                    title = "Class XI–XII — Higher Secondary",
                    subtitle = "Direct WhatsApp Enquiry Only (No Online Payment)"
                )
            }
            item {
                CourseAdmissionCard(
                    course = xiXiiCourse,
                    language = language,
                    classesVToIxOpen = countdown.isOpen,
                    onEnrol = {},
                    onWhatsAppEnquiry = {
                        AppConstants.openWhatsAppEnquiry(
                            context,
                            AppConstants.CLASS_XI_XII_WHATSAPP_MESSAGE
                        )
                    }
                )
            }
        }

        // 8. Official Mentor Profile (Bhajahari Gorai — M.A., B.Ed.) & Official Contact Info
        item(key = "home_official_mentor_profile") {
            OfficialMentorProfileCard(
                sectionLabel = strings.mentorProfile,
                language = language,
                showContactActions = true
            )
        }

        // 8B. Dedicated "OUR TUITION CENTRE LOCATION" Section (Jamtora, Kamalpur + Google Maps Get Directions)
        item(key = "home_tuition_centre_location") {
            TuitionCentreLocationCard(
                showContactButtons = false
            )
        }

        // 9. Latest Notices
        item {
            Text(
                text = strings.latestNotices,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        itemsIndexed(notices.take(5), key = { idx, n -> "notice_${idx}_${n.id.ifBlank { n.title }}" }) { _, notice ->
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = null,
                        tint = RoyalBlue,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = notice.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = notice.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCategoryHeader(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CourseAdmissionCard(
    course: Course,
    language: AppLanguage,
    classesVToIxOpen: Boolean,
    onEnrol: () -> Unit,
    onWhatsAppEnquiry: () -> Unit
) {
    val strings = remember(language) { stringsFor(language) }
    val isShaktiman = course.category == "SHAKTIMAN"
    val isBramhastra = course.category == "BRAMHASTRA"
    val isPowerBatch = course.category in listOf("POWER_BATCH", "POWER_BATCH_X", "MADHYAMIK", "CLASSES_V_IX")
    val isXiXii = course.category == "CLASS_XI_XII"
    val isScheduledVToIx = (course.admissionMode == "SCHEDULED_DEC_5_2026" || course.category == "CLASSES_V_IX") && !classesVToIxOpen

    val (badgeText, badgeBg, badgeFg) = when {
        isShaktiman -> Triple("${strings.masterCourse.uppercase()} • ${strings.alwaysOpen247}", StatusShaktimanGoldContainer, NavyDeep)
        isBramhastra -> Triple("${strings.ongoingBatch} • ${strings.admissionsOpen}", StatusBramhastraGreenContainer, StatusBramhastraGreen)
        isXiXii -> Triple(strings.directEnquiryOnly, StatusClassXiXiiBlueContainer, StatusClassXiXiiBlue)
        isScheduledVToIx -> Triple("POWER BATCH • ${strings.comingSoon}", StatusComingSoonOrangeContainer, StatusComingSoonOrange)
        isPowerBatch -> Triple("POWER BATCH • ${strings.admissionsOpen}", StatusBramhastraGreenContainer, StatusBramhastraGreen)
        else -> Triple(strings.admissionsOpen, StatusBramhastraGreenContainer, StatusBramhastraGreen)
    }

    LiquidGlassCard(
        darkSurface = isShaktiman,
        goldAccent = isShaktiman,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("course_card_${course.courseCode.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadgePill(badgeText, badgeBg, badgeFg)
                if (!isXiXii) {
                    Text(
                        text = if (isShaktiman) "Only ₹${course.priceInr}" else "₹${course.priceInr}",
                        style = MaterialTheme.typography.headlineSmall.copy(fontFamily = MonoCodeFamily),
                        color = if (isShaktiman) GoldBright else MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (language == AppLanguage.BN && course.bengaliTitle.isNotBlank()) course.bengaliTitle else course.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (isShaktiman) PureWhite else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = when {
                        isShaktiman -> "Category: Master Course  •  Availability: 24/7  •  One Month Course Access"
                        else -> "${course.classLevel}  •  Session ${course.session}"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isShaktiman) GoldBright else RoyalBlue
                )
            }

            Text(
                text = if (isXiXii) strings.contactSirXiXii else course.description,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isShaktiman) PureWhite.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (isShaktiman) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GoldBright.copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "One Calendar Month validity from Admin activation (IST) • Separate from Power Batches & Membership Card",
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldBright
                        )
                    }
                }
            } else if (isScheduledVToIx) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = StatusComingSoonOrangeContainer.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = "Admission opens on 5 December 2026 (00:00 IST). Enrolment & payment unlock automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NavyDeep,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            when {
                isXiXii -> {
                    Button(
                        onClick = onWhatsAppEnquiry,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StatusClassXiXiiBlue,
                            contentColor = PureWhite
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("enquire_xi_xii_button")
                    ) {
                        Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.enquireNow)
                    }
                }
                isScheduledVToIx -> {
                    Button(
                        onClick = {},
                        enabled = false,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("locked_button_${course.courseCode.lowercase()}")
                    ) {
                        Icon(Icons.Default.LockClock, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("${strings.comingSoon} — Opens 5 Dec 2026")
                    }
                }
                else -> {
                    Button(
                        onClick = onEnrol,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                isShaktiman -> StatusShaktimanGold
                                isBramhastra -> StatusBramhastraGreen
                                else -> NavyPrimary
                            },
                            contentColor = if (isShaktiman) NavyDeep else PureWhite
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("enrol_button_${course.courseCode.lowercase()}")
                    ) {
                        Text(
                            text = when {
                                isShaktiman -> "${strings.buyNow} — Only ₹${course.priceInr} (1 Month)"
                                isBramhastra -> "${strings.joinNow} — ₹${course.priceInr}"
                                else -> "${strings.buyNow} / ${strings.enrolNow} — ₹${course.priceInr}"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CountdownUnitBox(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = NavyPrimary,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value.padStart(2, '0'),
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoCodeFamily),
                color = GoldBright
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun QuickServiceTile(
    title: String,
    badge: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = title, tint = accentColor, modifier = Modifier.size(20.dp))
                }
                StatusBadgePill(badge, accentColor.copy(alpha = 0.14f), accentColor)
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
fun StatusBadgePill(text: String, bgColor: Color, textColor: Color) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bgColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
