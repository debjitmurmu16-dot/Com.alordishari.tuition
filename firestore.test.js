const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_01";
const BOB_UID = "bob_student_02";
const ADMIN_UID = "admin_bhajahari_01";
const ADMIN_EMAIL = "murmusanjitkumar493@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msAgo = 2000) {
  return new Date(Date.now() - msAgo);
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("courses").where("published", "==", true).get());
  await assertFails(db.collection("payments").where("userId", "==", ALICE_UID).get());
  await assertFails(db.collection("memberships").doc(ALICE_UID).get());
  await assertFails(db.collection("membership_verifications").doc("ADV-TOKEN123456").get());
});

test("User profile: student creates own STUDENT profile, cannot self-escalate role, cross-user PII blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(5000);

  // Valid create matching AlorRepository.ensureUserProfileExists()
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice Roy",
      email: "alice@example.com",
      phone: "9876543210",
      studentClass: "Class X",
      academicSession: "2026-27",
      learningMode: "ONLINE",
      role: "STUDENT",
      studentCode: "AD-STU-AB12CD",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Role escalation on create denied
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      fullName: "Bob Escalator",
      email: "bob@example.com",
      phone: "",
      studentClass: "Class X",
      academicSession: "2026-27",
      learningMode: "ONLINE",
      role: "SUPER_ADMIN",
      studentCode: "AD-STU-XY98ZW",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Cross-user PII read denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  // Valid profile update by owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fullName: "Alice Roy Sen",
      phone: "9876543211",
      studentClass: "Class X",
      academicSession: "2026-27",
      learningMode: "HYBRID",
      updatedAt: pastDate(1000),
    })
  );

  // Role escalation on update denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "SUPER_ADMIN",
      updatedAt: pastDate(500),
    })
  );

  // Shadow update with ghost field denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isVerified: true,
      updatedAt: pastDate(500),
    })
  );
});

test("Email spoofing guard: unverified admin email is rejected; verified admin email succeeds", async () => {
  const spoofedAdminDb = testEnv
    .authenticatedContext("spoof_uid", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();

  const verifiedAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();

  const noticePayload = {
    title: "Bramhastra Batch Update",
    message: "Classes start at 7 PM IST.",
    category: "ADMISSION",
    published: true,
    createdBy: ADMIN_UID,
    createdAt: pastDate(2000),
    updatedAt: pastDate(2000),
  };

  await assertFails(spoofedAdminDb.collection("notices").doc("notice_1").set(noticePayload));
  await assertSucceeds(verifiedAdminDb.collection("notices").doc("notice_1").set(noticePayload));
});

test("Manual payment, ₹5 Shaktiman & Power Batch enrollment: student submits PENDING only, cannot self-verify; admin activates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const ts = pastDate(5000);

  // Student cannot create VERIFIED payment
  await assertFails(
    aliceDb.collection("payments").doc("pay_cheat").set({
      userId: ALICE_UID,
      studentName: "Alice Roy",
      studentClass: "Class X",
      serviceType: "SHAKTIMAN",
      referenceId: "enr_1",
      itemTitle: "SHAKTIMAN COURSE",
      amountInr: 5,
      upiId: "bhajaharigorai8@okhdfcbank",
      utrNumber: "UTR123456789",
      status: "VERIFIED",
      receiptNumber: "FAKE-RCP",
      adminNote: "",
      verifiedBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid PENDING ₹5 Shaktiman payment & enrollment create
  await assertSucceeds(
    aliceDb.collection("payments").doc("pay_1").set({
      userId: ALICE_UID,
      studentName: "Alice Roy",
      studentClass: "Class X",
      serviceType: "SHAKTIMAN",
      referenceId: "enr_1",
      itemTitle: "SHAKTIMAN COURSE",
      amountInr: 5,
      upiId: "bhajaharigorai8@okhdfcbank",
      utrNumber: "UTR123456789",
      status: "PENDING",
      receiptNumber: "",
      adminNote: "",
      verifiedBy: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("enrollments").doc("enr_1").set({
      userId: ALICE_UID,
      studentName: "Alice Roy",
      courseId: "course_shaktiman_monthly",
      courseTitle: "SHAKTIMAN COURSE",
      courseCategory: "SHAKTIMAN",
      classLevel: "All Classes (V–XII)",
      session: "Always Open 24/7",
      paymentId: "pay_1",
      amountInr: 5,
      status: "PENDING_VERIFICATION",
      activationDateIso: "",
      expiryDateIso: "",
      renewalCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid PENDING Power Batch Class X 2027-28 enrollment
  await assertSucceeds(
    aliceDb.collection("enrollments").doc("enr_pb_x").set({
      userId: ALICE_UID,
      studentName: "Alice Roy",
      courseId: "course_power_batch_x_2728",
      courseTitle: "POWER BATCH – CLASS X",
      courseCategory: "POWER_BATCH_X",
      classLevel: "Class X",
      session: "2027–28",
      paymentId: "pay_pb_x",
      amountInr: 4900,
      status: "PENDING_VERIFICATION",
      activationDateIso: "",
      expiryDateIso: "",
      renewalCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student cannot self-verify payment or activate Shaktiman
  await assertFails(
    aliceDb.collection("payments").doc("pay_1").update({
      status: "VERIFIED",
      receiptNumber: "AD-RCP-2026-0001",
      verifiedBy: ALICE_UID,
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    aliceDb.collection("enrollments").doc("enr_1").update({
      status: "ACTIVE",
      activationDateIso: "2026-11-26",
      expiryDateIso: "2026-12-26",
      updatedAt: pastDate(1000),
    })
  );

  // Filtered student query succeeds; unfiltered query fails for student
  await assertSucceeds(aliceDb.collection("payments").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("payments").get());

  // Admin verifies payment & activates Shaktiman with 1-month validity
  await assertSucceeds(
    adminDb.collection("payments").doc("pay_1").update({
      status: "VERIFIED",
      receiptNumber: "AD-RCP-2026-ABCDEF",
      adminNote: "Verified UTR",
      verifiedBy: ADMIN_UID,
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    adminDb.collection("enrollments").doc("enr_1").update({
      status: "ACTIVE",
      activationDateIso: "2026-11-26",
      expiryDateIso: "2026-12-26",
      updatedAt: pastDate(1000),
    })
  );
});

test("Talk With Mentor ₹5: student cannot submit question before admin verifies payment", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("mentor_enquiries").doc("enq_1").set({
      userId: ALICE_UID,
      studentName: "Alice Roy",
      studentClass: "Class X",
      topic: "",
      question: "",
      paymentId: "pay_m1",
      utrNumber: "UTR99887766",
      paymentStatus: "PAYMENT_PENDING",
      enquiryStatus: "PAYMENT_PENDING",
      mentorResponse: "",
      responseChannel: "IN_APP",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student CANNOT submit consultation request while payment is still pending
  await assertFails(
    aliceDb.collection("mentor_enquiries").doc("enq_1").update({
      topic: "Narration Help",
      question: "How do I change optative sentences?",
      enquiryStatus: "REQUEST_SUBMITTED",
      updatedAt: pastDate(1000),
    })
  );

  // Admin verifies payment
  await assertSucceeds(
    adminDb.collection("mentor_enquiries").doc("enq_1").update({
      paymentStatus: "PAYMENT_VERIFIED",
      enquiryStatus: "PAYMENT_VERIFIED",
      updatedAt: pastDate(900),
    })
  );

  // Now student CAN submit consultation request
  await assertSucceeds(
    aliceDb.collection("mentor_enquiries").doc("enq_1").update({
      topic: "Narration Help",
      question: "How do I change optative sentences?",
      enquiryStatus: "REQUEST_SUBMITTED",
      updatedAt: pastDate(800),
    })
  );

  // Mentor/Admin responds
  await assertSucceeds(
    adminDb.collection("mentor_enquiries").doc("enq_1").update({
      enquiryStatus: "RESPONDED",
      mentorResponse: "Use prayed/wished + that + subject + might + verb.",
      responseChannel: "IN_APP",
      updatedAt: pastDate(500),
    })
  );
});

test("Membership Card ₹5 & non-PII QR verification: one per user, admin activates, token lookup allowed but list denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const ts = pastDate(5000);

  // Cannot create membership under another doc ID
  await assertFails(
    aliceDb.collection("memberships").doc("duplicate_id").set({
      userId: ALICE_UID,
      fullName: "Alice Roy",
      studentClass: "Class X",
      academicSession: "2026-27",
      phoneMasked: "+91 ******4076",
      paymentId: "pay_mem1",
      utrNumber: "UTR55443322",
      membershipCode: "",
      verificationToken: "",
      status: "PENDING",
      issueDateIso: "",
      expiryDateIso: "",
      validityPolicyLabel: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid single membership application keyed by ALICE_UID
  await assertSucceeds(
    aliceDb.collection("memberships").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice Roy",
      studentClass: "Class X",
      academicSession: "2026-27",
      phoneMasked: "+91 ******4076",
      paymentId: "pay_mem1",
      utrNumber: "UTR55443322",
      membershipCode: "",
      verificationToken: "",
      status: "PENDING",
      issueDateIso: "",
      expiryDateIso: "",
      validityPolicyLabel: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Admin approves & publishes non-PII verification doc
  await assertSucceeds(
    adminDb.collection("memberships").doc(ALICE_UID).update({
      membershipCode: "AD-MEM-2026-881122",
      verificationToken: "ADV-SECURETOKEN1",
      status: "ACTIVE",
      issueDateIso: "2026-11-26",
      expiryDateIso: "2027-11-26",
      validityPolicyLabel: "1 Academic Year (365 Days)",
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    adminDb.collection("membership_verifications").doc("ADV-SECURETOKEN1").set({
      membershipCode: "AD-MEM-2026-881122",
      holderName: "Alice Roy",
      studentClass: "Class X",
      academicSession: "2026-27",
      status: "ACTIVE",
      issueDateIso: "2026-11-26",
      expiryDateIso: "2027-11-26",
      updatedAt: pastDate(1000),
    })
  );

  // Another signed-in user CANNOT read Alice's full membership doc, CANNOT list verifications,
  // but CAN verify a single QR token directly via get()
  await assertFails(bobDb.collection("memberships").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("membership_verifications").get());
  await assertSucceeds(
    bobDb.collection("membership_verifications").doc("ADV-SECURETOKEN1").get()
  );
});

test("Test attempts: enforces +4 correct / -1 wrong / 0 unanswered math invariant", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = pastDate(2000);

  // Valid score: 4*4 - 1 = 15
  await assertSucceeds(
    aliceDb.collection("test_attempts").doc("att_1").set({
      userId: ALICE_UID,
      studentName: "Alice Roy",
      testId: "exam_x_bramhastra_grammar_1",
      testTitle: "Class X Grammar Test",
      classLevel: "Class X",
      testType: "CHAPTER",
      totalQuestions: 5,
      correctCount: 4,
      wrongCount: 1,
      unansweredCount: 0,
      score: 15,
      maxScore: 20,
      accuracyPercent: 80,
      createdAt: ts,
    })
  );

  // Tampered score rejected by rule
  await assertFails(
    aliceDb.collection("test_attempts").doc("att_cheat").set({
      userId: ALICE_UID,
      studentName: "Alice Roy",
      testId: "exam_x_bramhastra_grammar_1",
      testTitle: "Class X Grammar Test",
      classLevel: "Class X",
      testType: "CHAPTER",
      totalQuestions: 5,
      correctCount: 1,
      wrongCount: 4,
      unansweredCount: 0,
      score: 20,
      maxScore: 20,
      accuracyPercent: 100,
      createdAt: ts,
    })
  );
});
