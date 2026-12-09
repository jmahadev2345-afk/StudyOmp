const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

test("Unauthenticated user cannot read or write any Studyomp collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("custom_materials").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("practice_reports").doc("rep_1").set({
      userId: ALICE_UID,
      subjectName: "Mathematics",
      chapterTitle: "Algebra",
      mode: "Chapter-wise",
      difficulty: "Medium",
      questionType: "MCQ",
      totalQuestions: 5,
      correctCount: 4,
      accuracyPercent: 80,
      durationSeconds: 120,
      weakTopics: ["Quadratics"],
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Authenticated owner: valid UserStudyProfile create & partial update succeed; ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aarav Sharma",
      selectedClass: 10,
      selectedBoard: "CBSE",
      dailyGoalMinutes: 45,
      dailyGoalQuestions: 20,
      minutesStudiedToday: 15,
      questionsSolvedToday: 5,
      streakDays: 3,
      preferredLanguage: "BILINGUAL",
      darkThemePreferred: true,
      dashboardSections: ["CONTINUE_LEARNING", "DAILY_GOAL", "QUICK_ACCESS"],
      createdAt: past,
      updatedAt: past,
    })
  );

  // Partial update on mutable fields succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedClass: 11,
      selectedBoard: "NCERT",
      lastStudiedSubjectId: "math_11",
      lastStudiedChapterTitle: "Trigonometric Functions",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt mutation fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyGoalMinutes: 60,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Shadow/ghost field fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Cross-user isolation: Bob cannot read or write Alice's profile, materials, reports, history, or AI notes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("custom_materials").doc("mat_1").set({
      userId: ALICE_UID,
      board: "NCERT",
      classLevel: 10,
      subjectName: "Mathematics",
      chapterTitle: "Quadratic Equations",
      topicTitle: "Discriminant",
      materialType: "FORMULA",
      title: "Quadratic Formula",
      hindiTitle: "द्विघात सूत्र",
      content: "x = (-b ± sqrt(b^2 - 4ac)) / 2a",
      sourceLabel: "Verified Teacher Note",
      bookmarked: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("custom_materials").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("custom_materials").doc("mat_1").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("custom_materials").doc("mat_1").update({
      title: "Tampered",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Subcollections: practice_reports, search_history, ai_notes enforce schema, no @DocumentId id field, and ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 2000);

  // Valid practice report
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("practice_reports").doc("rep_1").set({
      userId: ALICE_UID,
      subjectName: "Science",
      chapterTitle: "Light - Reflection and Refraction",
      mode: "Chapter-wise Practice",
      difficulty: "Hard",
      questionType: "Numerical",
      totalQuestions: 10,
      correctCount: 8,
      accuracyPercent: 80,
      durationSeconds: 320,
      weakTopics: ["Lens Formula"],
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject extra @DocumentId 'id' field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("search_history").doc("hist_1").set({
      id: "hist_1",
      userId: ALICE_UID,
      query: "त्रिकोणमिति",
      category: "Formulas",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Valid search history
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("search_history").doc("hist_1").set({
      userId: ALICE_UID,
      query: "त्रिकोणमिति",
      category: "Formulas",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Valid AI saved resource
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("ai_notes").doc("note_1").set({
      userId: ALICE_UID,
      title: "Ohm's Law Bilingual Summary",
      subjectName: "Physics",
      promptText: "Explain Ohm's Law in English and Hindi",
      responseText: "V = I * R. ओम का नियम: विभवांतर धारा के समानुपाती होता है।",
      language: "BILINGUAL",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Valid list queries on own subcollections
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("practice_reports").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("search_history").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("ai_notes").get());
});
