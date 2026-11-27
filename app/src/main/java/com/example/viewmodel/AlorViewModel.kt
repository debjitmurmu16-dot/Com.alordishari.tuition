package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppConstants
import com.example.core.AppLanguage
import com.example.data.AiStreamChunk
import com.example.data.AlorAiRepository
import com.example.data.AlorRepository
import com.example.data.AppConfig
import com.example.data.AttendanceRecord
import com.example.data.Course
import com.example.data.DefaultCatalog
import com.example.data.Enrollment
import com.example.data.MembershipCard
import com.example.data.MembershipVerification
import com.example.data.MentorEnquiry
import com.example.data.Notice
import com.example.data.PaymentRecord
import com.example.data.PracticeExam
import com.example.data.StudyMaterial
import com.example.data.TestAttempt
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "AlorViewModel"

sealed interface DataState<out T> {
    data object Loading : DataState<Nothing>
    data class Success<T>(val data: T) : DataState<T>
    data class Error(val message: String) : DataState<Nothing>
}

data class AiChatMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val isError: Boolean = false
)

data class AiUiState(
    val messages: List<AiChatMessage> = emptyList(),
    val streamingText: String? = null,
    val loading: Boolean = false,
    val error: String? = null
)

data class AdminDashboardData(
    val users: List<UserProfile> = emptyList(),
    val payments: List<PaymentRecord> = emptyList(),
    val enrollments: List<Enrollment> = emptyList(),
    val mentorEnquiries: List<MentorEnquiry> = emptyList(),
    val memberships: List<MembershipCard> = emptyList(),
    val error: String? = null
)

class AlorViewModel(
    private val repository: AlorRepository,
    private val aiRepository: AlorAiRepository,
    val currentUserId: String,
    private val currentUserEmail: String?,
    private val currentUserEmailVerified: Boolean
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _errorBanner = MutableStateFlow<String?>(null)
    val errorBanner: StateFlow<String?> = _errorBanner.asStateFlow()

    private val _verificationResult = MutableStateFlow<MembershipVerification?>(null)
    val verificationResult: StateFlow<MembershipVerification?> = _verificationResult.asStateFlow()

    private val _verificationChecked = MutableStateFlow(false)
    val verificationChecked: StateFlow<Boolean> = _verificationChecked.asStateFlow()

    private val _aiState = MutableStateFlow(AiUiState())
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val _adminData = MutableStateFlow(AdminDashboardData())
    val adminData: StateFlow<AdminDashboardData> = _adminData.asStateFlow()

    private var adminJobs = mutableListOf<Job>()

    private fun <T> Flow<T>.toSafeStateFlow(initial: DataState<T> = DataState.Loading): StateFlow<DataState<T>> =
        this.map<T, DataState<T>> { DataState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Stream error", root)
                emit(DataState.Error(root.localizedMessage ?: "Failed to sync data"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = initial
            )

    val userProfile: StateFlow<DataState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toSafeStateFlow()

    val appConfig: StateFlow<DataState<AppConfig>> =
        repository.observeAppConfig().toSafeStateFlow()

    val courses: StateFlow<List<Course>> = repository.observeCourses()
        .map { remote -> mergeCourses(remote) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Using default course catalog due to stream issue", firestoreError ?: error)
            emit(DefaultCatalog.defaultCourses)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DefaultCatalog.defaultCourses)

    val notices: StateFlow<List<Notice>> = repository.observeNotices()
        .map { remote -> if (remote.isEmpty()) DefaultCatalog.defaultNotices else remote + DefaultCatalog.defaultNotices }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(DefaultCatalog.defaultNotices)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DefaultCatalog.defaultNotices)

    val studyMaterials: StateFlow<List<StudyMaterial>> = repository.observeStudyMaterials()
        .map { remote -> remote + DefaultCatalog.defaultStudyMaterials }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(DefaultCatalog.defaultStudyMaterials)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DefaultCatalog.defaultStudyMaterials)

    val myPayments: StateFlow<DataState<List<PaymentRecord>>> =
        repository.observeMyPayments(currentUserId).toSafeStateFlow()

    val myEnrollments: StateFlow<DataState<List<Enrollment>>> =
        repository.observeMyEnrollments(currentUserId).toSafeStateFlow()

    val myMentorEnquiries: StateFlow<DataState<List<MentorEnquiry>>> =
        repository.observeMyMentorEnquiries(currentUserId).toSafeStateFlow()

    val myMembership: StateFlow<DataState<MembershipCard?>> =
        repository.observeMyMembership(currentUserId).toSafeStateFlow()

    val myTestAttempts: StateFlow<DataState<List<TestAttempt>>> =
        repository.observeMyTestAttempts(currentUserId).toSafeStateFlow()

    val myAttendance: StateFlow<DataState<List<AttendanceRecord>>> =
        repository.observeMyAttendance(currentUserId).toSafeStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfileExists()
                .onFailure { _errorBanner.value = it.localizedMessage ?: "Could not initialize profile." }
            val admin = repository.checkIsAdmin(currentUserId, currentUserEmail, currentUserEmailVerified)
            _isAdmin.value = admin
            if (admin) {
                startAdminStreams()
            }
        }
    }

    private fun mergeCourses(remote: List<Course>): List<Course> {
        if (remote.isEmpty()) return DefaultCatalog.defaultCourses
        val overrides = remote.associateBy { it.courseCode }
        val merged = DefaultCatalog.defaultCourses.map { base -> overrides[base.courseCode] ?: base }
        val extra = remote.filter { r -> DefaultCatalog.defaultCourses.none { it.courseCode == r.courseCode } }
        return merged + extra
    }

    private fun startAdminStreams() {
        adminJobs.forEach { it.cancel() }
        adminJobs.clear()

        adminJobs += viewModelScope.launch {
            repository.observeAllUsersAdmin()
                .catch { handleAdminStreamError(it) }
                .collect { list -> _adminData.update { it.copy(users = list) } }
        }
        adminJobs += viewModelScope.launch {
            repository.observeAllPaymentsAdmin()
                .catch { handleAdminStreamError(it) }
                .collect { list -> _adminData.update { it.copy(payments = list) } }
        }
        adminJobs += viewModelScope.launch {
            repository.observeAllEnrollmentsAdmin()
                .catch { handleAdminStreamError(it) }
                .collect { list -> _adminData.update { it.copy(enrollments = list) } }
        }
        adminJobs += viewModelScope.launch {
            repository.observeAllMentorEnquiriesAdmin()
                .catch { handleAdminStreamError(it) }
                .collect { list -> _adminData.update { it.copy(mentorEnquiries = list) } }
        }
        adminJobs += viewModelScope.launch {
            repository.observeAllMembershipsAdmin()
                .catch { handleAdminStreamError(it) }
                .collect { list -> _adminData.update { it.copy(memberships = list) } }
        }
    }

    private fun handleAdminStreamError(error: Throwable) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val msg = (firestoreError ?: error).localizedMessage ?: "Admin stream error"
        Log.w(TAG, "Admin stream error: $msg", error)
        _adminData.update { it.copy(error = msg) }
    }

    fun clearBanners() {
        _statusBanner.value = null
        _errorBanner.value = null
    }

    fun currentStudentName(): String =
        (userProfile.value as? DataState.Success)?.data?.fullName?.ifBlank { "Student" } ?: "Student"

    fun currentStudentClass(): String =
        (userProfile.value as? DataState.Success)?.data?.studentClass?.ifBlank { "Class X" } ?: "Class X"

    fun currentConfig(): AppConfig =
        (appConfig.value as? DataState.Success)?.data ?: AppConfig()

    fun currentPaymentsList(): List<PaymentRecord> =
        (myPayments.value as? DataState.Success)?.data ?: emptyList()

    fun currentEnrollmentsList(): List<Enrollment> =
        (myEnrollments.value as? DataState.Success)?.data ?: emptyList()

    fun latestShaktimanEnrollment(): Enrollment? {
        val list = currentEnrollmentsList()
        return list.firstOrNull { it.courseCategory == "SHAKTIMAN" }
    }

    fun isShaktimanActive(): Boolean {
        val enr = latestShaktimanEnrollment() ?: return false
        return AppConstants.evaluateValidity(enr.status, enr.expiryDateIso).active
    }

    // --- STUDENT ACTIONS ---

    fun updateProfile(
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
    ) {
        viewModelScope.launch {
            repository.updateUserProfile(
                fullName = fullName,
                email = email,
                phone = phone,
                studentClass = studentClass,
                academicSession = academicSession,
                learningMode = learningMode,
                photoUri = photoUri,
                parentPhone = parentPhone,
                parentEmail = parentEmail,
                address = address,
                markCompleted = true
            ).onSuccess {
                _statusBanner.value = "Student registration profile saved successfully."
            }.onFailure {
                _errorBanner.value = it.localizedMessage ?: "Could not update profile."
            }
        }
    }

    fun syncLinkedAccountContact(email: String?, phone: String?, message: String) {
        viewModelScope.launch {
            repository.syncLinkedContactInfo(email, phone)
            _statusBanner.value = message
        }
    }

    fun submitCoursePayment(course: Course, utrNumber: String, screenshotRef: String?) {
        viewModelScope.launch {
            repository.submitCourseEnrollmentPayment(
                course = course,
                studentName = currentStudentName(),
                studentClass = currentStudentClass(),
                utrNumber = utrNumber,
                screenshotRef = screenshotRef,
                existingPayments = currentPaymentsList(),
                existingEnrollments = currentEnrollmentsList()
            ).onSuccess {
                _statusBanner.value =
                    "UTR submitted for ${course.title} (₹${course.priceInr}). Status: Pending Verification — awaiting manual Teacher/Admin verification."
            }.onFailure {
                _errorBanner.value = it.localizedMessage ?: "Could not submit payment."
            }
        }
    }

    fun submitMentorPayment(utrNumber: String, screenshotRef: String?) {
        viewModelScope.launch {
            repository.submitMentorPayment(
                studentName = currentStudentName(),
                studentClass = currentStudentClass(),
                utrNumber = utrNumber,
                screenshotRef = screenshotRef,
                feeInr = currentConfig().mentorFeeInr,
                existingPayments = currentPaymentsList()
            ).onSuccess {
                _statusBanner.value =
                    "₹${currentConfig().mentorFeeInr} UTR submitted for Talk With Mentor. Once verified by Admin, you can submit your consultation question."
            }.onFailure {
                _errorBanner.value = it.localizedMessage ?: "Could not submit Talk With Mentor payment."
            }
        }
    }

    fun submitVerifiedMentorQuestion(enquiryId: String, topic: String, question: String) {
        viewModelScope.launch {
            repository.submitVerifiedMentorQuestion(enquiryId, topic, question)
                .onSuccess {
                    _statusBanner.value = "Consultation request submitted to ${AppConstants.MENTOR_NAME}."
                }.onFailure {
                    _errorBanner.value = it.localizedMessage ?: "Could not submit consultation question."
                }
        }
    }

    fun submitMembershipApplication(
        fullName: String,
        studentClass: String,
        academicSession: String,
        phone: String,
        photoUri: String?,
        utrNumber: String,
        screenshotRef: String?
    ) {
        viewModelScope.launch {
            val existing = (myMembership.value as? DataState.Success)?.data
            repository.submitMembershipApplication(
                fullName = fullName,
                studentClass = studentClass,
                academicSession = academicSession,
                rawPhone = phone,
                photoUri = photoUri,
                utrNumber = utrNumber,
                screenshotRef = screenshotRef,
                feeInr = currentConfig().membershipFeeInr,
                existingMembership = existing,
                existingPayments = currentPaymentsList()
            ).onSuccess {
                _statusBanner.value =
                    "Membership application & ₹${currentConfig().membershipFeeInr} UTR submitted. Card activates after manual Admin approval."
            }.onFailure {
                _errorBanner.value = it.localizedMessage ?: "Could not submit membership application."
            }
        }
    }

    fun verifyQrToken(tokenInput: String) {
        viewModelScope.launch {
            _verificationChecked.value = false
            repository.verifyMembershipByToken(tokenInput)
                .onSuccess { result ->
                    _verificationResult.value = result
                    _verificationChecked.value = true
                }
                .onFailure {
                    _verificationResult.value = null
                    _verificationChecked.value = true
                    _errorBanner.value = it.localizedMessage ?: "Verification failed."
                }
        }
    }

    fun clearVerificationState() {
        _verificationResult.value = null
        _verificationChecked.value = false
    }

    fun submitTestAttempt(
        exam: PracticeExam,
        correctCount: Int,
        wrongCount: Int,
        unansweredCount: Int,
        onSaved: (TestAttempt) -> Unit
    ) {
        viewModelScope.launch {
            repository.recordTestAttempt(
                studentName = currentStudentName(),
                exam = exam,
                correctCount = correctCount,
                wrongCount = wrongCount,
                unansweredCount = unansweredCount
            ).onSuccess { attempt ->
                _statusBanner.value = "Test saved! Score: ${attempt.score} / ${attempt.maxScore}"
                onSaved(attempt)
            }.onFailure {
                _errorBanner.value = it.localizedMessage ?: "Could not save test result."
            }
        }
    }

    // --- ALOR AI LEARNING ASSISTANT (FIREBASE AI LOGIC) ---

    fun askAlorAi(prompt: String, language: AppLanguage) {
        val clean = prompt.trim()
        if (clean.isBlank() || _aiState.value.loading) return

        val userMsg = AiChatMessage(
            id = "u_${System.currentTimeMillis()}",
            fromUser = true,
            text = clean
        )
        _aiState.update {
            it.copy(
                messages = it.messages + userMsg,
                streamingText = "",
                loading = true,
                error = null
            )
        }

        viewModelScope.launch {
            aiRepository.askTutorStream(currentStudentClass(), language, clean).collect { chunk ->
                when (chunk) {
                    is AiStreamChunk.Partial -> {
                        _aiState.update { it.copy(streamingText = chunk.text) }
                    }
                    is AiStreamChunk.Completed -> {
                        val reply = AiChatMessage(
                            id = "a_${System.currentTimeMillis()}",
                            fromUser = false,
                            text = chunk.text
                        )
                        _aiState.update {
                            it.copy(
                                messages = it.messages + reply,
                                streamingText = null,
                                loading = false,
                                error = null
                            )
                        }
                    }
                    is AiStreamChunk.Error -> {
                        val errMsg = AiChatMessage(
                            id = "e_${System.currentTimeMillis()}",
                            fromUser = false,
                            text = chunk.message,
                            isError = true
                        )
                        _aiState.update {
                            it.copy(
                                messages = it.messages + errMsg,
                                streamingText = null,
                                loading = false,
                                error = chunk.message
                            )
                        }
                    }
                }
            }
        }
    }

    // --- ADMIN ACTIONS ---

    fun verifyPaymentAdmin(payment: PaymentRecord, note: String) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            repository.verifyPaymentAndActivate(payment, currentConfig(), note)
                .onSuccess { _statusBanner.value = "Payment verified & service activated for ${payment.studentName}." }
                .onFailure { _errorBanner.value = it.localizedMessage ?: "Verification failed." }
        }
    }

    fun rejectPaymentAdmin(payment: PaymentRecord, reason: String) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            repository.rejectPayment(payment, reason)
                .onSuccess { _statusBanner.value = "Payment rejected for ${payment.studentName}." }
                .onFailure { _errorBanner.value = it.localizedMessage ?: "Rejection failed." }
        }
    }

    fun renewShaktimanAdmin(enrollment: Enrollment) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            repository.renewShaktimanAdmin(enrollment)
                .onSuccess { _statusBanner.value = "Shaktiman renewed for 1 calendar month (IST) for ${enrollment.studentName}." }
                .onFailure { _errorBanner.value = it.localizedMessage ?: "Renewal failed." }
        }
    }

    fun respondMentorEnquiryAdmin(enquiryId: String, status: String, response: String, channel: String) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            repository.respondToMentorEnquiry(enquiryId, status, response, channel)
                .onSuccess { _statusBanner.value = "Mentor response saved ($status)." }
                .onFailure { _errorBanner.value = it.localizedMessage ?: "Could not save response." }
        }
    }

    fun updateMembershipPolicyAdmin(days: Long, label: String) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            repository.updateMembershipPolicyConfig(days, label)
                .onSuccess { _statusBanner.value = "Membership validity policy updated to $label." }
                .onFailure { _errorBanner.value = it.localizedMessage ?: "Policy update failed." }
        }
    }

    fun updateCoursePriceAdmin(course: Course, newPriceInr: Long) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            repository.updateCoursePriceAdmin(course, newPriceInr)
                .onSuccess { _statusBanner.value = "Updated ${course.title} price to ₹$newPriceInr." }
                .onFailure { _errorBanner.value = it.localizedMessage ?: "Price update failed." }
        }
    }

    fun publishNoticeAdmin(title: String, message: String, category: String) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            repository.publishNoticeAdmin(title, message, category)
                .onSuccess { _statusBanner.value = "Notice published to all students." }
                .onFailure { _errorBanner.value = it.localizedMessage ?: "Could not publish notice." }
        }
    }

    fun markAttendanceAdmin(student: UserProfile, status: String, mode: String) {
        if (!_isAdmin.value) return
        viewModelScope.launch {
            repository.markAttendanceAdmin(student.userId, student.fullName, student.studentClass, status, mode)
                .onSuccess { _statusBanner.value = "Attendance marked ($status) for ${student.fullName}." }
                .onFailure { _errorBanner.value = it.localizedMessage ?: "Could not mark attendance." }
        }
    }
}
