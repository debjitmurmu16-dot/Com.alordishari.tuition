package com.example.data

import android.content.Context
import com.example.R
import com.example.core.AppConstants
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom
import java.util.Locale

class AlorRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun randomAlphaNum(length: Int): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val rng = SecureRandom()
        return buildString(length) {
            repeat(length) { append(chars[rng.nextInt(chars.length)]) }
        }
    }

    private fun <T> Flow<T>.logFirestoreErrors(operation: OperationType, path: String, expectedUid: String?): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && (expectedUid == null || auth.currentUser?.uid == expectedUid)) {
                handleFirestoreError(exceptionToLog, operation, path)
            }
            throw error
        }

    // --- ADMIN & USER PROFILE ---

    suspend fun checkIsAdmin(uid: String, email: String?, emailVerified: Boolean): Boolean {
        if (email == AppConstants.BOOTSTRAPPED_ADMIN_EMAIL && emailVerified) return true
        return try {
            val snap = db.collection("admins").document(uid).get().await()
            snap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/$uid")
            false
        }
    }

    suspend fun ensureUserProfileExists(): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/${user.uid}"
        return try {
            val docRef = db.collection("users").document(user.uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val studentCode = "AD-STU-${randomAlphaNum(6)}"
                val payload = mapOf(
                    "userId" to user.uid,
                    "fullName" to (user.displayName?.takeIf { it.isNotBlank() } ?: "Alor Dishari Student"),
                    "email" to (user.email ?: ""),
                    "phone" to (user.phoneNumber ?: ""),
                    "studentClass" to "Class X",
                    "academicSession" to "2026-27",
                    "learningMode" to "ONLINE",
                    "role" to "STUDENT",
                    "studentCode" to studentCode,
                    "profileCompleted" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logFirestoreErrors(OperationType.GET, path, userId)
        )
    }

    suspend fun updateUserProfile(
        fullName: String,
        email: String?,
        phone: String,
        studentClass: String,
        academicSession: String,
        learningMode: String,
        photoUri: String?,
        parentPhone: String?,
        parentEmail: String?,
        address: String?,
        markCompleted: Boolean = true
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            require(fullName.trim().length in 1..100) { "Full name must be between 1 and 100 characters." }
            val updates = mutableMapOf<String, Any?>(
                "fullName" to fullName.trim(),
                "email" to email?.trim()?.take(120),
                "phone" to phone.trim().take(20),
                "studentClass" to studentClass.trim().ifBlank { "Class X" },
                "academicSession" to academicSession.trim().ifBlank { "2026-27" },
                "learningMode" to learningMode.takeIf { it in listOf("ONLINE", "OFFLINE", "HYBRID") }.orEmpty().ifBlank { "ONLINE" },
                "photoUri" to photoUri?.trim()?.take(500),
                "parentPhone" to parentPhone?.trim()?.take(20),
                "parentEmail" to parentEmail?.trim()?.take(120),
                "address" to address?.trim()?.take(240),
                "profileCompleted" to markCompleted,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun syncLinkedContactInfo(email: String?, phone: String?): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!email.isNullOrBlank()) updates["email"] = email.trim().take(120)
            if (!phone.isNullOrBlank()) updates["phone"] = phone.trim().take(20)
            if (updates.size > 1) {
                db.collection("users").document(uid).update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- PUBLIC PUBLISHED CATALOGS (ALIGNED WITH published == true) ---

    fun observeAppConfig(): Flow<AppConfig> = flow {
        val path = "app_config/membership_policy"
        emitAll(
            db.collection("app_config").document("membership_policy")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(AppConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: AppConfig()
                    } else AppConfig()
                }
                .logFirestoreErrors(OperationType.GET, path, auth.currentUser?.uid)
        )
    }

    fun observeCourses(): Flow<List<Course>> = flow {
        val path = "courses"
        emitAll(
            db.collection("courses")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap -> snap.toObjects(Course::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, auth.currentUser?.uid)
        )
    }

    fun observeNotices(): Flow<List<Notice>> = flow {
        val path = "notices"
        emitAll(
            db.collection("notices")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Notice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, path, auth.currentUser?.uid)
        )
    }

    fun observeStudyMaterials(): Flow<List<StudyMaterial>> = flow {
        val path = "study_materials"
        emitAll(
            db.collection("study_materials")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudyMaterial::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, path, auth.currentUser?.uid)
        )
    }

    // --- STUDENT-SCOPED STREAMS (STRICTLY FILTERED BY userId == uid) ---

    fun observeMyPayments(userId: String): Flow<List<PaymentRecord>> = flow {
        emitAll(
            db.collection("payments")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PaymentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "payments", userId)
        )
    }

    fun observeMyEnrollments(userId: String): Flow<List<Enrollment>> = flow {
        emitAll(
            db.collection("enrollments")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Enrollment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "enrollments", userId)
        )
    }

    fun observeMyMentorEnquiries(userId: String): Flow<List<MentorEnquiry>> = flow {
        emitAll(
            db.collection("mentor_enquiries")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(MentorEnquiry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "mentor_enquiries", userId)
        )
    }

    fun observeMyMembership(userId: String): Flow<MembershipCard?> = flow {
        emitAll(
            db.collection("memberships").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(MembershipCard::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logFirestoreErrors(OperationType.GET, "memberships/$userId", userId)
        )
    }

    fun observeMyTestAttempts(userId: String): Flow<List<TestAttempt>> = flow {
        emitAll(
            db.collection("test_attempts")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(TestAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "test_attempts", userId)
        )
    }

    fun observeMyAttendance(userId: String): Flow<List<AttendanceRecord>> = flow {
        emitAll(
            db.collection("attendance")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AttendanceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.dateIso }
                }
                .logFirestoreErrors(OperationType.LIST, "attendance", userId)
        )
    }

    // --- STUDENT MUTATIONS (MANUAL VERIFICATION ENFORCED) ---

    private fun validateUtr(utr: String): String {
        val clean = utr.trim().uppercase(Locale.ENGLISH)
        require(clean.length in 6..40 && clean.matches(Regex("^[A-Z0-9_\\-]+$"))) {
            "Enter a valid UTR / Reference Number (6–40 alphanumeric characters)."
        }
        return clean
    }

    suspend fun submitCourseEnrollmentPayment(
        course: Course,
        studentName: String,
        studentClass: String,
        utrNumber: String,
        screenshotRef: String?,
        existingPayments: List<PaymentRecord>,
        existingEnrollments: List<Enrollment> = emptyList()
    ): Result<Unit> {
        val uid = requireUserId()
        val cleanUtr = try { validateUtr(utrNumber) } catch (e: Exception) { return Result.failure(e) }
        if (existingPayments.any { it.utrNumber.equals(cleanUtr, ignoreCase = true) }) {
            return Result.failure(IllegalArgumentException("Duplicate UTR detected. This UTR has already been submitted."))
        }
        val isScheduledDec5 = course.admissionMode == "SCHEDULED_DEC_5_2026" || course.category == "CLASSES_V_IX"
        if (isScheduledDec5 && !AppConstants.areClassesVToIxAdmissionsOpen()) {
            return Result.failure(IllegalStateException(AppConstants.CLASSES_V_IX_ANNOUNCEMENT_EN))
        }
        if (course.category == "CLASS_XI_XII" || course.admissionMode == "DIRECT_ENQUIRY") {
            return Result.failure(IllegalStateException("Class XI–XII is Direct Enquiry Only."))
        }

        // Prevent duplicate pending or active enrollments for the same course (allow Shaktiman renewal if expired or expiring soon)
        val courseKey = course.id.ifBlank { course.courseCode }
        val matchingEnrollments = existingEnrollments.filter { it.courseId == courseKey }
        if (matchingEnrollments.any { it.status == "PENDING_VERIFICATION" }) {
            return Result.failure(
                IllegalStateException("A payment for ${course.title} is already pending Admin verification.")
            )
        }
        if (course.category == "SHAKTIMAN") {
            val activeShaktiman = matchingEnrollments.firstOrNull { enr ->
                val v = AppConstants.evaluateValidity(enr.status, enr.expiryDateIso)
                v.active && !v.expiringSoon
            }
            if (activeShaktiman != null) {
                return Result.failure(
                    IllegalStateException("Your SHAKTIMAN COURSE is already active until ${AppConstants.formatIsoDateForDisplay(activeShaktiman.expiryDateIso)}.")
                )
            }
        } else if (matchingEnrollments.any { it.status == "ACTIVE" }) {
            return Result.failure(
                IllegalStateException("You are already enrolled in ${course.title}.")
            )
        }

        val paymentRef = db.collection("payments").document()
        val enrollmentRef = db.collection("enrollments").document()
        val serviceType = if (course.category == "SHAKTIMAN") "SHAKTIMAN" else "COURSE"
        val enrollmentCategory = when (course.category) {
            "SHAKTIMAN", "BRAMHASTRA", "POWER_BATCH", "POWER_BATCH_X", "MADHYAMIK", "CLASSES_V_IX" -> course.category
            else -> "POWER_BATCH"
        }

        val paymentPayload = mutableMapOf<String, Any?>(
            "userId" to uid,
            "studentName" to studentName.trim().ifBlank { "Student" }.take(100),
            "studentClass" to studentClass.trim().ifBlank { "Class X" }.take(40),
            "serviceType" to serviceType,
            "referenceId" to enrollmentRef.id,
            "itemTitle" to course.title.take(140),
            "amountInr" to course.priceInr.coerceAtLeast(1L),
            "upiId" to AppConstants.UPI_ID,
            "utrNumber" to cleanUtr,
            "screenshotRef" to screenshotRef?.take(500),
            "status" to "PENDING",
            "receiptNumber" to "",
            "adminNote" to "",
            "verifiedBy" to "",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null } as Map<String, Any>

        val enrollmentPayload = mapOf(
            "userId" to uid,
            "studentName" to studentName.trim().ifBlank { "Student" }.take(100),
            "courseId" to courseKey,
            "courseTitle" to course.title.take(140),
            "courseCategory" to enrollmentCategory,
            "classLevel" to course.classLevel.take(40),
            "session" to course.session.take(30),
            "paymentId" to paymentRef.id,
            "amountInr" to course.priceInr.coerceAtLeast(1L),
            "status" to "PENDING_VERIFICATION",
            "activationDateIso" to "",
            "expiryDateIso" to "",
            "renewalCount" to 0L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )

        return try {
            val batch = db.batch()
            batch.set(paymentRef, paymentPayload)
            batch.set(enrollmentRef, enrollmentPayload)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "payments/${paymentRef.id}")
            Result.failure(e)
        }
    }

    suspend fun submitMentorPayment(
        studentName: String,
        studentClass: String,
        utrNumber: String,
        screenshotRef: String?,
        feeInr: Long,
        existingPayments: List<PaymentRecord>
    ): Result<Unit> {
        val uid = requireUserId()
        val cleanUtr = try { validateUtr(utrNumber) } catch (e: Exception) { return Result.failure(e) }
        if (existingPayments.any { it.utrNumber.equals(cleanUtr, ignoreCase = true) }) {
            return Result.failure(IllegalArgumentException("Duplicate UTR detected. This reference was already submitted."))
        }

        val paymentRef = db.collection("payments").document()
        val enquiryRef = db.collection("mentor_enquiries").document()

        val paymentPayload = mutableMapOf<String, Any?>(
            "userId" to uid,
            "studentName" to studentName.trim().ifBlank { "Student" }.take(100),
            "studentClass" to studentClass.trim().ifBlank { "Class X" }.take(40),
            "serviceType" to "TALK_WITH_MENTOR",
            "referenceId" to enquiryRef.id,
            "itemTitle" to "Talk With Mentor — Bhajahari Gorai",
            "amountInr" to feeInr.coerceAtLeast(1L),
            "upiId" to AppConstants.UPI_ID,
            "utrNumber" to cleanUtr,
            "screenshotRef" to screenshotRef?.take(500),
            "status" to "PENDING",
            "receiptNumber" to "",
            "adminNote" to "",
            "verifiedBy" to "",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null } as Map<String, Any>

        val enquiryPayload = mapOf(
            "userId" to uid,
            "studentName" to studentName.trim().ifBlank { "Student" }.take(100),
            "studentClass" to studentClass.trim().ifBlank { "Class X" }.take(40),
            "topic" to "",
            "question" to "",
            "paymentId" to paymentRef.id,
            "utrNumber" to cleanUtr,
            "paymentStatus" to "PAYMENT_PENDING",
            "enquiryStatus" to "PAYMENT_PENDING",
            "mentorResponse" to "",
            "responseChannel" to "IN_APP",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )

        return try {
            val batch = db.batch()
            batch.set(paymentRef, paymentPayload)
            batch.set(enquiryRef, enquiryPayload)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "mentor_enquiries/${enquiryRef.id}")
            Result.failure(e)
        }
    }

    /**
     * Step 5 of Talk With Mentor flow: allowed ONLY after Admin has verified ₹5 payment.
     */
    suspend fun submitVerifiedMentorQuestion(
        enquiryId: String,
        topic: String,
        question: String
    ): Result<Unit> {
        requireUserId()
        val path = "mentor_enquiries/$enquiryId"
        return try {
            require(topic.trim().length in 3..120) { "Topic must be 3–120 characters." }
            require(question.trim().length in 5..1000) { "Question must be 5–1000 characters." }
            db.collection("mentor_enquiries").document(enquiryId).update(
                mapOf(
                    "topic" to topic.trim(),
                    "question" to question.trim(),
                    "enquiryStatus" to "REQUEST_SUBMITTED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /**
     * Separate ₹5 Digital Membership Card application (document ID == userId prevents duplicate memberships!).
     */
    suspend fun submitMembershipApplication(
        fullName: String,
        studentClass: String,
        academicSession: String,
        rawPhone: String,
        photoUri: String?,
        utrNumber: String,
        screenshotRef: String?,
        feeInr: Long,
        existingMembership: MembershipCard?,
        existingPayments: List<PaymentRecord>
    ): Result<Unit> {
        val uid = requireUserId()
        if (existingMembership != null && existingMembership.status in listOf("PENDING", "ACTIVE")) {
            return Result.failure(
                IllegalStateException("A ${existingMembership.status} membership already exists for your account.")
            )
        }
        val cleanUtr = try { validateUtr(utrNumber) } catch (e: Exception) { return Result.failure(e) }
        if (existingPayments.any { it.utrNumber.equals(cleanUtr, ignoreCase = true) }) {
            return Result.failure(IllegalArgumentException("Duplicate UTR detected. This reference was already submitted."))
        }

        val paymentRef = db.collection("payments").document()
        val membershipRef = db.collection("memberships").document(uid)
        val masked = AppConstants.maskPhoneNumber(rawPhone)

        val paymentPayload = mutableMapOf<String, Any?>(
            "userId" to uid,
            "studentName" to fullName.trim().ifBlank { "Student" }.take(100),
            "studentClass" to studentClass.trim().ifBlank { "Class X" }.take(40),
            "serviceType" to "MEMBERSHIP_CARD",
            "referenceId" to uid,
            "itemTitle" to "ALOR DISHARI Digital Membership Card",
            "amountInr" to feeInr.coerceAtLeast(1L),
            "upiId" to AppConstants.UPI_ID,
            "utrNumber" to cleanUtr,
            "screenshotRef" to screenshotRef?.take(500),
            "status" to "PENDING",
            "receiptNumber" to "",
            "adminNote" to "",
            "verifiedBy" to "",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null } as Map<String, Any>

        return try {
            val batch = db.batch()
            batch.set(paymentRef, paymentPayload)
            if (existingMembership == null) {
                val createPayload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "fullName" to fullName.trim().ifBlank { "Student" }.take(100),
                    "studentClass" to studentClass.trim().ifBlank { "Class X" }.take(40),
                    "academicSession" to academicSession.trim().ifBlank { "2026-27" }.take(24),
                    "phoneMasked" to masked,
                    "photoUri" to photoUri?.take(500),
                    "paymentId" to paymentRef.id,
                    "utrNumber" to cleanUtr,
                    "membershipCode" to "",
                    "verificationToken" to "",
                    "status" to "PENDING",
                    "issueDateIso" to "",
                    "expiryDateIso" to "",
                    "validityPolicyLabel" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                batch.set(membershipRef, createPayload)
            } else {
                val reapplyPayload = mutableMapOf<String, Any?>(
                    "fullName" to fullName.trim().ifBlank { "Student" }.take(100),
                    "studentClass" to studentClass.trim().ifBlank { "Class X" }.take(40),
                    "academicSession" to academicSession.trim().ifBlank { "2026-27" }.take(24),
                    "phoneMasked" to masked,
                    "photoUri" to photoUri?.take(500),
                    "paymentId" to paymentRef.id,
                    "utrNumber" to cleanUtr,
                    "membershipCode" to "",
                    "verificationToken" to "",
                    "status" to "PENDING",
                    "issueDateIso" to "",
                    "expiryDateIso" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                batch.update(membershipRef, reapplyPayload)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "memberships/$uid")
            Result.failure(e)
        }
    }

    suspend fun verifyMembershipByToken(rawInput: String): Result<MembershipVerification?> {
        requireUserId()
        val token = rawInput.trim().removePrefix("ALORDISHARI:VERIFY:").trim()
        if (token.isBlank() || !token.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) {
            return Result.failure(IllegalArgumentException("Enter a valid verification token."))
        }
        val path = "membership_verifications/$token"
        return try {
            val snap = db.collection("membership_verifications").document(token).get().await()
            val item = if (snap.exists()) {
                snap.toObject(MembershipVerification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null
            Result.success(item)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun recordTestAttempt(
        studentName: String,
        exam: PracticeExam,
        correctCount: Int,
        wrongCount: Int,
        unansweredCount: Int
    ): Result<TestAttempt> {
        val uid = requireUserId()
        val total = exam.questions.size
        val score = correctCount * 4 - wrongCount
        val maxScore = total * 4
        val accuracy = if (total > 0) ((correctCount * 100) / total).coerceIn(0, 100) else 0
        val docRef = db.collection("test_attempts").document()

        val payload = mapOf(
            "userId" to uid,
            "studentName" to studentName.trim().ifBlank { "Student" }.take(100),
            "testId" to exam.id,
            "testTitle" to exam.title.take(140),
            "classLevel" to exam.classLevel,
            "testType" to exam.testType,
            "totalQuestions" to total.toLong(),
            "correctCount" to correctCount.toLong(),
            "wrongCount" to wrongCount.toLong(),
            "unansweredCount" to unansweredCount.toLong(),
            "score" to score.toLong(),
            "maxScore" to maxScore.toLong(),
            "accuracyPercent" to accuracy.toLong(),
            "createdAt" to FieldValue.serverTimestamp()
        )

        return try {
            docRef.set(payload).await()
            Result.success(
                TestAttempt(
                    id = docRef.id,
                    userId = uid,
                    studentName = studentName,
                    testId = exam.id,
                    testTitle = exam.title,
                    classLevel = exam.classLevel,
                    testType = exam.testType,
                    totalQuestions = total.toLong(),
                    correctCount = correctCount.toLong(),
                    wrongCount = wrongCount.toLong(),
                    unansweredCount = unansweredCount.toLong(),
                    score = score.toLong(),
                    maxScore = maxScore.toLong(),
                    accuracyPercent = accuracy.toLong()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "test_attempts/${docRef.id}")
            Result.failure(e)
        }
    }

    // --- ADMIN STREAMS (OBSERVED ONLY WHEN isAdmin == true) ---

    fun observeAllUsersAdmin(): Flow<List<UserProfile>> = flow {
        emitAll(
            db.collection("users")
                .snapshots()
                .map { it.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, "users", auth.currentUser?.uid)
        )
    }

    fun observeAllPaymentsAdmin(): Flow<List<PaymentRecord>> = flow {
        emitAll(
            db.collection("payments")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PaymentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "payments", auth.currentUser?.uid)
        )
    }

    fun observeAllEnrollmentsAdmin(): Flow<List<Enrollment>> = flow {
        emitAll(
            db.collection("enrollments")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Enrollment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "enrollments", auth.currentUser?.uid)
        )
    }

    fun observeAllMentorEnquiriesAdmin(): Flow<List<MentorEnquiry>> = flow {
        emitAll(
            db.collection("mentor_enquiries")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MentorEnquiry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "mentor_enquiries", auth.currentUser?.uid)
        )
    }

    fun observeAllMembershipsAdmin(): Flow<List<MembershipCard>> = flow {
        emitAll(
            db.collection("memberships")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MembershipCard::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "memberships", auth.currentUser?.uid)
        )
    }

    // --- ADMIN VERIFICATION & MANAGEMENT ACTIONS ---

    suspend fun verifyPaymentAndActivate(
        payment: PaymentRecord,
        appConfig: AppConfig,
        adminNote: String = "Verified by Admin"
    ): Result<Unit> {
        val adminUid = requireUserId()
        val today = AppConstants.todayIst()
        val receiptNo = "AD-RCP-${today.year}-${randomAlphaNum(6)}"

        return try {
            val batch = db.batch()
            val payRef = db.collection("payments").document(payment.id)
            batch.update(
                payRef,
                mapOf(
                    "status" to "VERIFIED",
                    "receiptNumber" to receiptNo,
                    "adminNote" to adminNote.take(300),
                    "verifiedBy" to adminUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            when (payment.serviceType) {
                "SHAKTIMAN" -> {
                    val expiry = AppConstants.calculateShaktimanExpiryDate(today)
                    val enrRef = db.collection("enrollments").document(payment.referenceId)
                    batch.update(
                        enrRef,
                        mapOf(
                            "status" to "ACTIVE",
                            "activationDateIso" to today.toString(),
                            "expiryDateIso" to expiry.toString(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                "COURSE" -> {
                    val enrRef = db.collection("enrollments").document(payment.referenceId)
                    batch.update(
                        enrRef,
                        mapOf(
                            "status" to "ACTIVE",
                            "activationDateIso" to today.toString(),
                            "expiryDateIso" to "",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                "TALK_WITH_MENTOR" -> {
                    val enqRef = db.collection("mentor_enquiries").document(payment.referenceId)
                    batch.update(
                        enqRef,
                        mapOf(
                            "paymentStatus" to "PAYMENT_VERIFIED",
                            "enquiryStatus" to "PAYMENT_VERIFIED",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                "MEMBERSHIP_CARD" -> {
                    val memDoc = db.collection("memberships").document(payment.referenceId).get().await()
                    val mem = memDoc.toObject(MembershipCard::class.java)
                    val memCode = "AD-MEM-${today.year}-${randomAlphaNum(6)}"
                    val token = "ADV-${randomAlphaNum(14)}"
                    val expiry = AppConstants.calculateMembershipExpiryDate(today, appConfig.validityDays.toInt())
                    val memRef = db.collection("memberships").document(payment.referenceId)
                    batch.update(
                        memRef,
                        mapOf(
                            "membershipCode" to memCode,
                            "verificationToken" to token,
                            "status" to "ACTIVE",
                            "issueDateIso" to today.toString(),
                            "expiryDateIso" to expiry.toString(),
                            "validityPolicyLabel" to appConfig.validityLabel,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    val verRef = db.collection("membership_verifications").document(token)
                    batch.set(
                        verRef,
                        mapOf(
                            "membershipCode" to memCode,
                            "holderName" to (mem?.fullName?.ifBlank { payment.studentName } ?: payment.studentName),
                            "studentClass" to (mem?.studentClass?.ifBlank { payment.studentClass } ?: payment.studentClass),
                            "academicSession" to (mem?.academicSession?.ifBlank { "2026-27" } ?: "2026-27"),
                            "status" to "ACTIVE",
                            "issueDateIso" to today.toString(),
                            "expiryDateIso" to expiry.toString(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "payments/${payment.id}")
            Result.failure(e)
        }
    }

    suspend fun rejectPayment(payment: PaymentRecord, reason: String): Result<Unit> {
        val adminUid = requireUserId()
        return try {
            val batch = db.batch()
            val payRef = db.collection("payments").document(payment.id)
            batch.update(
                payRef,
                mapOf(
                    "status" to "REJECTED",
                    "adminNote" to reason.ifBlank { "UTR verification failed" }.take(300),
                    "verifiedBy" to adminUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            when (payment.serviceType) {
                "SHAKTIMAN", "COURSE" -> {
                    batch.update(
                        db.collection("enrollments").document(payment.referenceId),
                        mapOf("status" to "REJECTED", "updatedAt" to FieldValue.serverTimestamp())
                    )
                }
                "TALK_WITH_MENTOR" -> {
                    batch.update(
                        db.collection("mentor_enquiries").document(payment.referenceId),
                        mapOf(
                            "paymentStatus" to "PAYMENT_REJECTED",
                            "enquiryStatus" to "PAYMENT_REJECTED",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                "MEMBERSHIP_CARD" -> {
                    batch.update(
                        db.collection("memberships").document(payment.referenceId),
                        mapOf("status" to "REJECTED", "updatedAt" to FieldValue.serverTimestamp())
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "payments/${payment.id}")
            Result.failure(e)
        }
    }

    suspend fun renewShaktimanAdmin(enrollment: Enrollment): Result<Unit> {
        requireUserId()
        val today = AppConstants.todayIst()
        val expiry = AppConstants.calculateShaktimanExpiryDate(today)
        return try {
            db.collection("enrollments").document(enrollment.id).update(
                mapOf(
                    "status" to "ACTIVE",
                    "activationDateIso" to today.toString(),
                    "expiryDateIso" to expiry.toString(),
                    "renewalCount" to (enrollment.renewalCount + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "enrollments/${enrollment.id}")
            Result.failure(e)
        }
    }

    suspend fun respondToMentorEnquiry(
        enquiryId: String,
        newStatus: String,
        responseText: String,
        channel: String
    ): Result<Unit> {
        requireUserId()
        return try {
            db.collection("mentor_enquiries").document(enquiryId).update(
                mapOf(
                    "enquiryStatus" to newStatus,
                    "mentorResponse" to responseText.trim().take(2000),
                    "responseChannel" to channel,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "mentor_enquiries/$enquiryId")
            Result.failure(e)
        }
    }

    suspend fun updateMembershipPolicyConfig(validityDays: Long, validityLabel: String): Result<Unit> {
        requireUserId()
        return try {
            val payload = mapOf(
                "validityDays" to validityDays.coerceIn(1L, 3650L),
                "validityLabel" to validityLabel.trim().ifBlank { "$validityDays Days" }.take(80),
                "membershipFeeInr" to 5L,
                "mentorFeeInr" to 5L,
                "upiId" to AppConstants.UPI_ID,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("app_config").document("membership_policy").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "app_config/membership_policy")
            Result.failure(e)
        }
    }

    suspend fun updateCoursePriceAdmin(course: Course, newPriceInr: Long): Result<Unit> {
        requireUserId()
        val docId = course.id.ifBlank { course.courseCode.lowercase(Locale.ENGLISH) }
        return try {
            val payload = mapOf(
                "courseCode" to course.courseCode,
                "title" to course.title,
                "bengaliTitle" to course.bengaliTitle,
                "batchName" to course.batchName,
                "classLevel" to course.classLevel,
                "session" to course.session,
                "priceInr" to newPriceInr.coerceIn(0L, 500000L),
                "category" to course.category,
                "admissionMode" to course.admissionMode,
                "description" to course.description,
                "published" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("courses").document(docId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "courses/$docId")
            Result.failure(e)
        }
    }

    suspend fun publishNoticeAdmin(title: String, message: String, category: String): Result<Unit> {
        val uid = requireUserId()
        val ref = db.collection("notices").document()
        return try {
            val payload = mapOf(
                "title" to title.trim().take(140),
                "message" to message.trim().take(1500),
                "category" to category.takeIf { it in listOf("ADMISSION", "EXAM", "SHAKTIMAN", "GENERAL") }.orEmpty().ifBlank { "GENERAL" },
                "published" to true,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "notices/${ref.id}")
            Result.failure(e)
        }
    }

    suspend fun markAttendanceAdmin(
        studentUid: String,
        studentName: String,
        classLevel: String,
        status: String,
        mode: String
    ): Result<Unit> {
        val adminUid = requireUserId()
        val todayIso = AppConstants.todayIst().toString()
        val ref = db.collection("attendance").document()
        return try {
            val payload = mapOf(
                "userId" to studentUid,
                "studentName" to studentName.take(100),
                "classLevel" to classLevel.take(40),
                "dateIso" to todayIso,
                "status" to status,
                "mode" to mode,
                "markedBy" to adminUid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "attendance/${ref.id}")
            Result.failure(e)
        }
    }
}
