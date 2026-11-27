package com.example

import com.example.core.AppConstants
import com.example.core.IstDate
import com.example.core.formatE164Phone
import com.example.data.DefaultCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun shaktimanValidity_isExactOneCalendarMonth() {
        assertEquals(
            IstDate(2026, 2, 10),
            AppConstants.calculateShaktimanExpiryDate(IstDate(2026, 1, 10))
        )
        // Month-end clamping (non-leap and leap year)
        assertEquals(
            IstDate(2026, 2, 28),
            AppConstants.calculateShaktimanExpiryDate(IstDate(2026, 1, 31))
        )
        assertEquals(
            IstDate(2028, 2, 29),
            AppConstants.calculateShaktimanExpiryDate(IstDate(2028, 1, 31))
        )
        // Year rollover
        assertEquals(
            IstDate(2027, 1, 15),
            AppConstants.calculateShaktimanExpiryDate(IstDate(2026, 12, 15))
        )
    }

    @Test
    fun evaluateValidity_detectsActiveExpiringSoonAndExpired() {
        val active = AppConstants.evaluateValidity(
            status = "ACTIVE",
            expiryDateIso = "2026-06-20",
            today = IstDate(2026, 6, 1)
        )
        assertTrue(active.active)
        assertFalse(active.expired)
        assertFalse(active.expiringSoon)
        assertEquals(19L, active.daysRemaining)

        val expiringSoon = AppConstants.evaluateValidity(
            status = "ACTIVE",
            expiryDateIso = "2026-06-05",
            today = IstDate(2026, 6, 1)
        )
        assertTrue(expiringSoon.active)
        assertTrue(expiringSoon.expiringSoon)
        assertEquals(4L, expiringSoon.daysRemaining)

        val expired = AppConstants.evaluateValidity(
            status = "ACTIVE",
            expiryDateIso = "2026-05-31",
            today = IstDate(2026, 6, 1)
        )
        assertFalse(expired.active)
        assertTrue(expired.expired)
        assertEquals(0L, expired.daysRemaining)
    }

    @Test
    fun classesVToIxAdmissionUnlock_switchesAtDec5_2026_IST() {
        val oneSecondBefore = AppConstants.CLASSES_V_IX_OPEN_EPOCH_MILLIS - 1000L
        assertFalse(AppConstants.areClassesVToIxAdmissionsOpen(oneSecondBefore))
        val countdownBefore = AppConstants.getClassesVToIxCountdown(oneSecondBefore)
        assertFalse(countdownBefore.isOpen)
        assertEquals(1L, countdownBefore.seconds)

        val exactOpen = AppConstants.CLASSES_V_IX_OPEN_EPOCH_MILLIS
        assertTrue(AppConstants.areClassesVToIxAdmissionsOpen(exactOpen))
        val countdownAtOpen = AppConstants.getClassesVToIxCountdown(exactOpen)
        assertTrue(countdownAtOpen.isOpen)
    }

    @Test
    fun phoneFormattingAndMasking_workCorrectly() {
        assertEquals("+918145614076", formatE164Phone("+91", "8145614076"))
        assertNull(formatE164Phone("+91", "12345"))
        assertEquals("+91 ******4076", AppConstants.maskPhoneNumber("8145614076"))
        assertEquals("+91 ******3487", AppConstants.maskPhoneNumber("+91 79085 23487"))
    }

    @Test
    fun catalog_separatesPowerBatchBramhastraAndShaktiman5RsCorrectly() {
        val courses = DefaultCatalog.defaultCourses

        // 1. Shaktiman Master Course — ₹5, Always Open 24/7
        val shaktiman = courses.first { it.courseCode == "SHAKTIMAN-MONTHLY" }
        assertEquals("SHAKTIMAN COURSE", shaktiman.title)
        assertEquals("Master Course", shaktiman.batchName)
        assertEquals(5L, shaktiman.priceInr)
        assertEquals("ALWAYS_OPEN", shaktiman.admissionMode)

        // 2. Bramhastra Batch — Class X Session 2026–27, ₹999, separate from Power Batch Class X 2027–28
        val bramhastra = courses.first { it.courseCode == "BRAMHASTRA-X-2627" }
        assertEquals("BRAMHASTRA BATCH", bramhastra.title)
        assertEquals("2026–27", bramhastra.session)
        assertEquals(999L, bramhastra.priceInr)
        assertEquals("OPEN", bramhastra.admissionMode)

        // 3. Six separate POWER BATCH courses for Session 2027–28 with exact prices
        val pbV = courses.first { it.courseCode == "CLASS-V-2728" }
        val pbVI = courses.first { it.courseCode == "CLASS-VI-2728" }
        val pbVII = courses.first { it.courseCode == "CLASS-VII-2728" }
        val pbVIII = courses.first { it.courseCode == "CLASS-VIII-2728" }
        val pbIX = courses.first { it.courseCode == "CLASS-IX-2728" }
        val pbX = courses.first { it.courseCode == "POWER-BATCH-X-2728" }

        assertEquals("POWER BATCH – CLASS V", pbV.title)
        assertEquals(1799L, pbV.priceInr)
        assertEquals("SCHEDULED_DEC_5_2026", pbV.admissionMode)

        assertEquals("POWER BATCH – CLASS VI", pbVI.title)
        assertEquals(1799L, pbVI.priceInr)
        assertEquals("SCHEDULED_DEC_5_2026", pbVI.admissionMode)

        assertEquals("POWER BATCH – CLASS VII", pbVII.title)
        assertEquals(1799L, pbVII.priceInr)
        assertEquals("SCHEDULED_DEC_5_2026", pbVII.admissionMode)

        assertEquals("POWER BATCH – CLASS VIII", pbVIII.title)
        assertEquals(2399L, pbVIII.priceInr)
        assertEquals("SCHEDULED_DEC_5_2026", pbVIII.admissionMode)

        assertEquals("POWER BATCH – CLASS IX", pbIX.title)
        assertEquals(2399L, pbIX.priceInr)
        assertEquals("SCHEDULED_DEC_5_2026", pbIX.admissionMode)

        assertEquals("POWER BATCH – CLASS X", pbX.title)
        assertEquals("2027–28", pbX.session)
        assertEquals(4900L, pbX.priceInr)
        assertEquals("OPEN", pbX.admissionMode)

        // 4. Class XI–XII Direct Enquiry Only
        val xiXii = courses.first { it.courseCode == "CLASS-XI-XII-HS" }
        assertEquals(0L, xiXii.priceInr)
        assertEquals("DIRECT_ENQUIRY", xiXii.admissionMode)
    }

    @Test
    fun officialMentorAndLocationDetails_matchExactApprovedValues() {
        assertEquals("Bhajahari Gorai", AppConstants.MENTOR_NAME)
        assertEquals("M.A., B.Ed.", AppConstants.MENTOR_QUALIFICATION)
        assertEquals(listOf("M.A.", "B.Ed."), AppConstants.MENTOR_QUALIFICATIONS)
        assertEquals("ALOR DISHARI ENGLISH TUITION", AppConstants.ACADEMY_NAME)
        assertEquals("Jamtora, Kamalpur", AppConstants.CENTRE_LOCATION)
        assertEquals("https://maps.app.goo.gl/AfKqRVsYqC2uA5rz5", AppConstants.GOOGLE_MAPS_URL)
        assertEquals("8145614076", AppConstants.OFFICIAL_PHONE_1)
        assertEquals("7908523487", AppConstants.OFFICIAL_PHONE_2)
        assertEquals("https://wa.me/918145614076", AppConstants.WHATSAPP_URL)
    }
}
