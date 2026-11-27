package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val studentClass: String = "Class X",
    val academicSession: String = "2026-27",
    val learningMode: String = "ONLINE",
    val role: String = "STUDENT",
    val studentCode: String = "",
    val photoUri: String? = null,
    val parentEmail: String? = null,
    val parentPhone: String? = null,
    val address: String? = null,
    val profileCompleted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppConfig(
    @DocumentId val id: String = "",
    val validityDays: Long = 365L,
    val validityLabel: String = "1 Academic Year (365 Days)",
    val membershipFeeInr: Long = 5L,
    val mentorFeeInr: Long = 5L,
    val upiId: String = "bhajaharigorai8@okhdfcbank",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Course(
    @DocumentId val id: String = "",
    val courseCode: String = "",
    val title: String = "",
    val bengaliTitle: String = "",
    val batchName: String = "",
    val classLevel: String = "",
    val session: String = "",
    val priceInr: Long = 0L,
    val category: String = "BRAMHASTRA",
    val admissionMode: String = "OPEN",
    val description: String = "",
    val published: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Notice(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val category: String = "GENERAL",
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyMaterial(
    @DocumentId val id: String = "",
    val title: String = "",
    val bengaliTitle: String = "",
    val classLevel: String = "Class X",
    val chapter: String = "",
    val materialType: String = "NOTES",
    val courseCategory: String = "GENERAL",
    val summary: String = "",
    val contentBody: String = "",
    val resourceUrl: String = "",
    val durationMinutes: Long = 20L,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val studentClass: String = "",
    val serviceType: String = "COURSE",
    val referenceId: String = "",
    val itemTitle: String = "",
    val amountInr: Long = 0L,
    val upiId: String = "bhajaharigorai8@okhdfcbank",
    val utrNumber: String = "",
    val screenshotRef: String? = null,
    val status: String = "PENDING",
    val receiptNumber: String = "",
    val adminNote: String = "",
    val verifiedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Enrollment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val courseCategory: String = "BRAMHASTRA",
    val classLevel: String = "",
    val session: String = "",
    val paymentId: String = "",
    val amountInr: Long = 0L,
    val status: String = "PENDING_VERIFICATION",
    val activationDateIso: String = "",
    val expiryDateIso: String = "",
    val renewalCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MentorEnquiry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val studentClass: String = "",
    val topic: String = "",
    val question: String = "",
    val paymentId: String = "",
    val utrNumber: String = "",
    val paymentStatus: String = "PAYMENT_PENDING",
    val enquiryStatus: String = "PAYMENT_PENDING",
    val mentorResponse: String = "",
    val responseChannel: String = "IN_APP",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MembershipCard(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val studentClass: String = "",
    val academicSession: String = "2026-27",
    val phoneMasked: String = "",
    val photoUri: String? = null,
    val paymentId: String = "",
    val utrNumber: String = "",
    val membershipCode: String = "",
    val verificationToken: String = "",
    val status: String = "PENDING",
    val issueDateIso: String = "",
    val expiryDateIso: String = "",
    val validityPolicyLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MembershipVerification(
    @DocumentId val id: String = "",
    val membershipCode: String = "",
    val holderName: String = "",
    val studentClass: String = "",
    val academicSession: String = "",
    val status: String = "ACTIVE",
    val issueDateIso: String = "",
    val expiryDateIso: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val testId: String = "",
    val testTitle: String = "",
    val classLevel: String = "",
    val testType: String = "CHAPTER",
    val totalQuestions: Long = 0L,
    val correctCount: Long = 0L,
    val wrongCount: Long = 0L,
    val unansweredCount: Long = 0L,
    val score: Long = 0L,
    val maxScore: Long = 0L,
    val accuracyPercent: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AttendanceRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val classLevel: String = "",
    val dateIso: String = "",
    val status: String = "PRESENT",
    val mode: String = "ONLINE",
    val markedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// --- CURATED LOCAL EXAM & CURRICULUM STRUCTURES ---
data class QuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class PracticeExam(
    val id: String,
    val title: String,
    val bengaliTitle: String,
    val classLevel: String,
    val testType: String, // CHAPTER, MOCK, PRACTICE
    val durationMinutes: Int,
    val questions: List<QuizQuestion>
)

object DefaultCatalog {

    val classOptions = listOf(
        "Class V", "Class VI", "Class VII", "Class VIII",
        "Class IX", "Class X", "Class XI", "Class XII"
    )

    val defaultCourses: List<Course> = listOf(
        Course(
            id = "course_shaktiman_monthly",
            courseCode = "SHAKTIMAN-MONTHLY",
            title = "SHAKTIMAN COURSE",
            bengaliTitle = "শক্তিমান কোর্স — মাস্টার কোর্স (মাত্র ₹5)",
            batchName = "Master Course",
            classLevel = "All Classes (V–XII)",
            session = "Always Open 24/7",
            priceInr = 5L,
            category = "SHAKTIMAN",
            admissionMode = "ALWAYS_OPEN",
            description = "SHAKTIMAN COURSE — Master Course (Only ₹5). Admissions Open 24/7 with exact 1-calendar-month access from activation date (Asia/Kolkata). Covers complete grammar mastery, writing excellence, and exclusive bilingual notes."
        ),
        Course(
            id = "course_bramhastra_x_2627",
            courseCode = "BRAMHASTRA-X-2627",
            title = "BRAMHASTRA BATCH",
            bengaliTitle = "দশম শ্রেণি — ব্রহ্মাস্ত্র ব্যাচ (২০২৬–২৭)",
            batchName = "BRAMHASTRA BATCH",
            classLevel = "Class X",
            session = "2026–27",
            priceInr = 999L,
            category = "BRAMHASTRA",
            admissionMode = "OPEN",
            description = "Ongoing Class X Madhyamik Revision & Final Exam Booster Batch (post-Test Exam fee ₹999). Complete grammar drills, writing skills, unseen passages, and model test series."
        ),
        Course(
            id = "course_power_batch_x_2728",
            courseCode = "POWER-BATCH-X-2728",
            title = "POWER BATCH – CLASS X",
            bengaliTitle = "পাওয়ার ব্যাচ – দশম শ্রেণি (২০২৭–২৮)",
            batchName = "POWER BATCH",
            classLevel = "Class X",
            session = "2027–28",
            priceInr = 4900L,
            category = "POWER_BATCH_X",
            admissionMode = "OPEN",
            description = "Full-year WBBSE Class X Session 2027–28 Regular Academic Batch with complete syllabus coverage, weekly chapter tests, handwritten notes, and personal evaluation by Bhajahari Gorai."
        ),
        Course(
            id = "course_power_batch_ix_2728",
            courseCode = "CLASS-IX-2728",
            title = "POWER BATCH – CLASS IX",
            bengaliTitle = "পাওয়ার ব্যাচ – নবম শ্রেণি (২০২৭–২৮)",
            batchName = "POWER BATCH",
            classLevel = "Class IX",
            session = "2027–28",
            priceInr = 2399L,
            category = "POWER_BATCH",
            admissionMode = "SCHEDULED_DEC_5_2026",
            description = "Regular Class IX Academic Batch for Session 2027–28 covering Bliss textbook chapters, grammar transformation, composition, and unseen comprehension. Admissions begin 5 December 2026."
        ),
        Course(
            id = "course_power_batch_viii_2728",
            courseCode = "CLASS-VIII-2728",
            title = "POWER BATCH – CLASS VIII",
            bengaliTitle = "পাওয়ার ব্যাচ – অষ্টম শ্রেণি (২০২৭–২৮)",
            batchName = "POWER BATCH",
            classLevel = "Class VIII",
            session = "2027–28",
            priceInr = 2399L,
            category = "POWER_BATCH",
            admissionMode = "SCHEDULED_DEC_5_2026",
            description = "Structured Class VIII Academic Batch for Session 2027–28 strengthening tense mastery, voice, narration, and structured paragraph/letter writing. Admissions begin 5 December 2026."
        ),
        Course(
            id = "course_power_batch_vii_2728",
            courseCode = "CLASS-VII-2728",
            title = "POWER BATCH – CLASS VII",
            bengaliTitle = "পাওয়ার ব্যাচ – সপ্তম শ্রেণি (২০২৭–২৮)",
            batchName = "POWER BATCH",
            classLevel = "Class VII",
            session = "2027–28",
            priceInr = 1799L,
            category = "POWER_BATCH",
            admissionMode = "SCHEDULED_DEC_5_2026",
            description = "Strong Class VII Academic Batch for Session 2027–28 focusing on English grammar foundation, vocabulary building, reading fluency, and school exam preparation. Admissions begin 5 December 2026."
        ),
        Course(
            id = "course_power_batch_vi_2728",
            courseCode = "CLASS-VI-2728",
            title = "POWER BATCH – CLASS VI",
            bengaliTitle = "পাওয়ার ব্যাচ – ষষ্ঠ শ্রেণি (২০২৭–২৮)",
            batchName = "POWER BATCH",
            classLevel = "Class VI",
            session = "2027–28",
            priceInr = 1799L,
            category = "POWER_BATCH",
            admissionMode = "SCHEDULED_DEC_5_2026",
            description = "Interactive Class VI Academic Batch for Session 2027–28 focusing on parts of speech, sentence construction, textbook prose/poetry, and regular worksheets. Admissions begin 5 December 2026."
        ),
        Course(
            id = "course_power_batch_v_2728",
            courseCode = "CLASS-V-2728",
            title = "POWER BATCH – CLASS V",
            bengaliTitle = "পাওয়ার ব্যাচ – পঞ্চম শ্রেণি (২০২৭–২৮)",
            batchName = "POWER BATCH",
            classLevel = "Class V",
            session = "2027–28",
            priceInr = 1799L,
            category = "POWER_BATCH",
            admissionMode = "SCHEDULED_DEC_5_2026",
            description = "Beginner-friendly Class V Academic Batch for Session 2027–28 designed to build lifelong confidence in bilingual English reading, grammar basics, and spelling. Admissions begin 5 December 2026."
        ),
        Course(
            id = "course_class_xi_xii_enquiry",
            courseCode = "CLASS-XI-XII-HS",
            title = "Class XI–XII — Higher Secondary",
            bengaliTitle = "একাদশ–দ্বাদশ শ্রেণি — উচ্চমাধ্যমিক",
            batchName = "Direct Enquiry Only",
            classLevel = "Class XI–XII",
            session = "2026–28",
            priceInr = 0L,
            category = "CLASS_XI_XII",
            admissionMode = "DIRECT_ENQUIRY",
            description = "Contact Sir for Class XI–XII Course Details. Dedicated Higher Secondary English prose, poetry, drama, ESP writing, and textual grammar mentorship."
        )
    )

    val defaultNotices: List<Notice> = listOf(
        Notice(
            id = "notice_shaktiman_5",
            title = "SHAKTIMAN COURSE (Master Course) — Only ₹5 • Open 24/7",
            message = "Enrol anytime in SHAKTIMAN COURSE for ₹5 with 1-calendar-month validity (Asia/Kolkata) from manual Admin verification. Separate from Power Batches and ₹5 Membership Card.",
            category = "SHAKTIMAN"
        ),
        Notice(
            id = "notice_dec5_admission",
            title = "POWER BATCH (Classes V–IX, Session 2027–28) Opens 5 December 2026",
            message = "Admissions for POWER BATCH – CLASS V to CLASS IX (Session 2027–28) unlock automatically on 5 December 2026 (00:00 IST). POWER BATCH – CLASS X (2027–28) is open separately.",
            category = "ADMISSION"
        ),
        Notice(
            id = "notice_bramhastra_live",
            title = "BRAMHASTRA BATCH (Class X 2026–27) Admissions Open — ₹999",
            message = "Join the ongoing BRAMHASTRA BATCH at ₹999 (after Test Exam) for complete Madhyamik English revision, handwritten notes, and +4/-1 mock exams.",
            category = "ADMISSION"
        )
    )

    val defaultStudyMaterials: List<StudyMaterial> = listOf(
        StudyMaterial(
            id = "mat_x_voice_notes",
            title = "Active & Passive Voice — Complete Rules",
            bengaliTitle = "ভয়েস চেঞ্জ — সম্পূর্ণ নিয়মাবলি ও উদাহরণ",
            classLevel = "Class X",
            chapter = "Grammar: Voice Change",
            materialType = "NOTES",
            courseCategory = "BRAMHASTRA",
            summary = "Handwritten board-ready summary covering Assertive, Interrogative, Imperative, and Complex sentences.",
            contentBody = "1. Identify Subject, Verb, and Object.\n2. Tense Conversion Rule:\n   • Simple Present: am/is/are + V3\n   • Simple Past: was/were + V3\n   • Present Continuous: am/is/are + being + V3\n   • Present Perfect: has/have + been + V3\n3. Imperative Sentences: Use 'Let + object + be + V3' (e.g., Shut the door -> Let the door be shut).\n4. Practice 15 Board PYQs included in the chapter test.",
            durationMinutes = 25L
        ),
        StudyMaterial(
            id = "mat_x_narration_video",
            title = "Direct to Indirect Speech Masterclass",
            bengaliTitle = "ন্যারেশন চেঞ্জ — সহজ বাংলা ব্যাখ্যা",
            classLevel = "Class X",
            chapter = "Grammar: Narration Change",
            materialType = "VIDEO",
            courseCategory = "GENERAL",
            summary = "Step-by-step video guide on reporting verbs, pronoun shifts, and tense backshifting for Madhyamik.",
            contentBody = "Key Takeaways:\n• Reporting verb in Past Tense shifts reported speech tense one step back.\n• Universal truths never change tense (e.g., He said that the sun rises in the east).\n• Time expressions: today -> that day, tomorrow -> the next day, yesterday -> the previous day.",
            durationMinutes = 35L
        ),
        StudyMaterial(
            id = "mat_shaktiman_editorial",
            title = "Shaktiman Exclusive: Editorial & Formal Letter Blueprint",
            bengaliTitle = "শক্তিমান স্পেশাল: এডিটোরিয়াল ও ফর্মাল লেটার লেখার কৌশল",
            classLevel = "Class X",
            chapter = "Shaktiman Writing Mastery",
            materialType = "PDF",
            courseCategory = "SHAKTIMAN",
            summary = "Exclusive Shaktiman Course PDF template bank for scoring 10/10 in Madhyamik & HS writing tasks.",
            contentBody = "Structure of a High-Scoring Editorial Letter:\n1. Sender's Address & Date\n2. To, The Editor, The Telegraph / The Statesman, Kolkata\n3. Subject line (concise, 6–8 words)\n4. Opening Hook: 'Through the columns of your esteemed daily, I wish to draw the kind attention of the concerned authorities...'\n5. Body Paragraph (causes & impacts with linking devices)\n6. Constructive Solution & Formal Closing.",
            durationMinutes = 30L
        ),
        StudyMaterial(
            id = "mat_shaktiman_clauses",
            title = "Shaktiman Exclusive: Synthesis & Splitting of Sentences",
            bengaliTitle = "শক্তিমান স্পেশাল: বাক্য জয়েনিং ও স্প্লিটিং",
            classLevel = "Class IX",
            chapter = "Shaktiman Grammar Lab",
            materialType = "ASSIGNMENT",
            courseCategory = "SHAKTIMAN",
            summary = "20 graded transformation drills covering Noun Clause, Adjective Clause, Adverbial Clause, and Participles.",
            contentBody = "Assignment Instructions:\n• Join each pair into Simple, Complex, and Compound forms.\n• Example: He is very weak. He cannot walk.\n  - Simple: He is too weak to walk.\n  - Complex: He is so weak that he cannot walk.\n  - Compound: He is very weak and so he cannot walk.",
            durationMinutes = 40L
        ),
        StudyMaterial(
            id = "mat_viii_tenses",
            title = "12 Tenses Visual Chart (English + Bengali)",
            bengaliTitle = "১২টি টেন্সের সহজ চার্ট ও ব্যবহার",
            classLevel = "Class VIII",
            chapter = "Grammar: Tenses",
            materialType = "PDF",
            courseCategory = "GENERAL",
            summary = "Complete bilingual tense structure table with Bengali verb endings (করি, করছি, করেছি, করছিলাম).",
            contentBody = "Present Indefinite: Sub + V1(s/es) + Obj (আমি বই পড়ি — I read a book).\nPresent Continuous: Sub + am/is/are + V-ing (আমি বই পড়ছি — I am reading a book).\nPresent Perfect: Sub + has/have + V3 (আমি বইটি পড়েছি — I have read the book).\nPast Indefinite: Sub + V2 + Obj (আমি বই পড়েছিলাম — I read a book).",
            durationMinutes = 20L
        ),
        StudyMaterial(
            id = "mat_v_parts_of_speech",
            title = "Parts of Speech & Sentence Building",
            bengaliTitle = "পার্টস অব স্পিচ ও বাক্য গঠন",
            classLevel = "Class V",
            chapter = "Grammar Foundations",
            materialType = "NOTES",
            courseCategory = "GENERAL",
            summary = "Clear introduction to Noun, Pronoun, Verb, Adjective, Adverb, Preposition, Conjunction, and Interjection.",
            contentBody = "Every English sentence requires a Subject and a Predicate.\n• Noun: Name of person, place, or thing (Rina, Kolkata, Book).\n• Verb: Action or state word (runs, writes, is).\n• Adjective: Describes a noun (bright student, blue sky).",
            durationMinutes = 15L
        ),
        StudyMaterial(
            id = "mat_xii_poetry_notes",
            title = "Class XI–XII Literary Appreciation & Rhetoric Guide",
            bengaliTitle = "একাদশ–দ্বাদশ শ্রেণি: সাহিত্য বিশ্লেষণ ও অলংকার",
            classLevel = "Class XII",
            chapter = "Poetry & Prose Analysis",
            materialType = "NOTES",
            courseCategory = "GENERAL",
            summary = "Sample analytical guide for Higher Secondary students preparing for board descriptive answers.",
            contentBody = "How to frame a 6-mark HS Literature Answer:\n1. Brief contextual introduction naming the poet/author and text.\n2. Direct textual evidence with short embedded quotations.\n3. Thematic significance & concluding reflection.",
            durationMinutes = 30L
        )
    )

    val defaultExams: List<PracticeExam> = listOf(
        PracticeExam(
            id = "exam_x_bramhastra_grammar_1",
            title = "Class X Bramhastra — Grammar & Transformation Test",
            bengaliTitle = "দশম শ্রেণি ব্রহ্মাস্ত্র — গ্রামার ও ট্রান্সফরমেশন টেস্ট",
            classLevel = "Class X",
            testType = "CHAPTER",
            durationMinutes = 15,
            questions = listOf(
                QuizQuestion(
                    id = "q1",
                    prompt = "Choose the correct passive voice: 'The teacher praised the student.'",
                    options = listOf(
                        "The student is praised by the teacher.",
                        "The student was praised by the teacher.",
                        "The student had been praised by the teacher.",
                        "The student were praised by the teacher."
                    ),
                    correctIndex = 1,
                    explanation = "Simple past ('praised') changes to 'was/were + V3' in passive voice."
                ),
                QuizQuestion(
                    id = "q2",
                    prompt = "Convert to indirect speech: He said, \"The earth moves round the sun.\"",
                    options = listOf(
                        "He said that the earth moved round the sun.",
                        "He said that the earth is moving round the sun.",
                        "He said that the earth moves round the sun.",
                        "He told that the earth had moved round the sun."
                    ),
                    correctIndex = 2,
                    explanation = "Universal truths remain in Simple Present tense even when the reporting verb is in past tense."
                ),
                QuizQuestion(
                    id = "q3",
                    prompt = "Fill in with the right phrasal verb: 'The meeting was ____ due to heavy rain.' (postponed)",
                    options = listOf("put out", "put off", "put up with", "put down"),
                    correctIndex = 1,
                    explanation = "'Put off' means to postpone; 'put out' means to extinguish."
                ),
                QuizQuestion(
                    id = "q4",
                    prompt = "Join into a Simple Sentence: 'He was tired. He fell asleep.'",
                    options = listOf(
                        "Being tired, he fell asleep.",
                        "He was tired and he fell asleep.",
                        "Because he was tired, he fell asleep.",
                        "As he was tired so he fell asleep."
                    ),
                    correctIndex = 0,
                    explanation = "'Being tired, he fell asleep' uses a participle phrase with only one finite verb."
                ),
                QuizQuestion(
                    id = "q5",
                    prompt = "Fill in the appropriate preposition: 'She is proficient ____ English literature.'",
                    options = listOf("on", "at", "in", "with"),
                    correctIndex = 2,
                    explanation = "The adjective 'proficient' takes the preposition 'in'."
                )
            )
        ),
        PracticeExam(
            id = "exam_mock_madhyamik_2027",
            title = "Madhyamik Full Mock Test — English Set A",
            bengaliTitle = "মাধ্যমিক ফুল মক টেস্ট — ইংরেজি সেট A",
            classLevel = "Class X",
            testType = "MOCK",
            durationMinutes = 20,
            questions = listOf(
                QuizQuestion(
                    id = "m1",
                    prompt = "Identify the clause type: 'I know the boy who stood first.'",
                    options = listOf(
                        "Noun Clause",
                        "Adjective (Relative) Clause",
                        "Adverbial Clause of Time",
                        "Principal Clause"
                    ),
                    correctIndex = 1,
                    explanation = "'who stood first' qualifies the noun 'boy', making it an Adjective/Relative Clause."
                ),
                QuizQuestion(
                    id = "m2",
                    prompt = "Change into Negative without changing meaning: 'Only a fool would say this.'",
                    options = listOf(
                        "No fool would say this.",
                        "None but a fool would say this.",
                        "Not a fool would say this.",
                        "Nobody except wise men would say this."
                    ),
                    correctIndex = 1,
                    explanation = "'Only' referring to a person transforms to 'None but' in affirmative-to-negative transformation."
                ),
                QuizQuestion(
                    id = "m3",
                    prompt = "Select the correct verb form: 'Neither the captain nor the players ____ present.'",
                    options = listOf("was", "is", "were", "has been"),
                    correctIndex = 2,
                    explanation = "With 'neither...nor', the verb agrees with the nearer subject ('players' -> plural 'were')."
                ),
                QuizQuestion(
                    id = "m4",
                    prompt = "Choose the correct degree transformation: 'No other metal is as useful as iron.' (Superlative)",
                    options = listOf(
                        "Iron is the most useful of all metals.",
                        "Iron is one of the most useful metals.",
                        "Iron is more useful than any other metal.",
                        "Iron is very useful metal."
                    ),
                    correctIndex = 0,
                    explanation = "'No other... as... as' converts to 'the + superlative' ('the most useful of all metals')."
                ),
                QuizQuestion(
                    id = "m5",
                    prompt = "Select the correct phrasal verb for 'resembles': 'The boy ____ his father.'",
                    options = listOf("takes off", "takes after", "takes up", "takes over"),
                    correctIndex = 1,
                    explanation = "'Take after' means to resemble a parent or elder family member."
                )
            )
        ),
        PracticeExam(
            id = "exam_foundation_v_ix_practice",
            title = "Classes V–IX Foundation Grammar Practice",
            bengaliTitle = "পঞ্চম–নবম শ্রেণি ফাউন্ডেশন গ্রামার প্র্যাকটিস",
            classLevel = "Class VIII",
            testType = "PRACTICE",
            durationMinutes = 10,
            questions = listOf(
                QuizQuestion(
                    id = "f1",
                    prompt = "Choose the correct article: 'He is ____ university student.'",
                    options = listOf("an", "a", "the", "no article"),
                    correctIndex = 1,
                    explanation = "'University' starts with a consonant sound /juː/, so 'a' is used."
                ),
                QuizQuestion(
                    id = "f2",
                    prompt = "Identify the tense: 'They have been studying since morning.'",
                    options = listOf(
                        "Present Continuous",
                        "Present Perfect",
                        "Present Perfect Continuous",
                        "Past Perfect Continuous"
                    ),
                    correctIndex = 2,
                    explanation = "'have/has + been + V-ing' with 'since' indicates Present Perfect Continuous tense."
                ),
                QuizQuestion(
                    id = "f3",
                    prompt = "Choose the antonym of 'Diligent':",
                    options = listOf("Hardworking", "Careless", "Bright", "Sincere"),
                    correctIndex = 1,
                    explanation = "'Diligent' means careful and hardworking; its antonym is 'careless' or 'lazy'."
                ),
                QuizQuestion(
                    id = "f4",
                    prompt = "Fill in the blank: 'I prefer tea ____ coffee.'",
                    options = listOf("than", "over", "to", "from"),
                    correctIndex = 2,
                    explanation = "'Prefer' is always followed by the preposition 'to'."
                )
            )
        )
    )
}
