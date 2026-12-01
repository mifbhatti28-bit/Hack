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

test("Unauthenticated user: denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Rogue",
      xp: 0,
      securityLevel: "Level 1",
      completedLessonsCount: 0,
      assessmentsCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("security_reports").get());
});

test("UserProfile: owner create/update succeeds; cross-user, list, ghost fields, and future timestamps fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Valid create matching Kotlin UserProfile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Analyst",
      email: "alice@example.com",
      xp: 100,
      securityLevel: "Level 1 • Recruit",
      completedLessonsCount: 2,
      assessmentsCount: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 250,
      completedLessonsCount: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject listing /users collection
  await assertFails(aliceDb.collection("users").get());

  // Reject cross-user read and write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ xp: 9999, updatedAt: new Date(Date.now() - 500) }));

  // Reject ghost field (shadow update)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      xp: 0,
      securityLevel: "Level 1",
      completedLessonsCount: 0,
      assessmentsCount: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("UserSettings: preferences create/update enforces enum and ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("settings").doc("preferences").set({
      userId: ALICE_UID,
      language: "en",
      darkTheme: true,
      preferredModel: "gemini-3.8-flash",
      defaultAiMode: "Defensive Security Mode",
      notificationsEnabled: true,
      saveHistoryEnabled: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("settings").doc("preferences").update({
      language: "ur",
      preferredModel: "gemini-4-argon",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Invalid model or language rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("settings").doc("preferences").update({
      preferredModel: "gemini-1.5-pro",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Arbitrary doc ID rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("settings").doc("other").set({
      userId: ALICE_UID,
      language: "en",
      darkTheme: true,
      preferredModel: "gemini-3.8-flash",
      defaultAiMode: "Beginner Mode",
      notificationsEnabled: true,
      saveHistoryEnabled: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user read rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("settings").doc("preferences").get());
});

test("ChatSessions and Messages: parent gate & owner isolation enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Orphaned message without session must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_sessions").doc("s1").collection("messages").doc("m1").set({
      userId: ALICE_UID,
      sessionId: "s1",
      role: "user",
      content: "Explain TLS 1.3",
      mode: "Beginner Mode",
      language: "en",
      createdAt: now,
    })
  );

  // Create session then message
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_sessions").doc("s1").set({
      userId: ALICE_UID,
      title: "TLS 1.3 Handshake",
      mode: "Beginner Mode",
      language: "en",
      lastMessagePreview: "Explain TLS 1.3",
      messageCount: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_sessions").doc("s1").collection("messages").doc("m1").set({
      userId: ALICE_UID,
      sessionId: "s1",
      role: "user",
      content: "Explain TLS 1.3",
      mode: "Beginner Mode",
      language: "en",
      createdAt: now,
    })
  );

  // Messages are immutable
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_sessions").doc("s1").collection("messages").doc("m1").update({
      content: "Tampered",
    })
  );

  // Bob cannot list Alice's sessions
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("chat_sessions").get());
});

test("LessonProgress, QuizResults, SecurityReports, AnalysisHistory: valid writes succeed; invalid payloads fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Lesson progress
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lesson_progress").doc("l1_intro").set({
      userId: ALICE_UID,
      lessonId: "l1_intro",
      levelNumber: 1,
      completed: true,
      quizScore: 100,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("lesson_progress").get());

  // Reject @DocumentId "id" key in document body
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("lesson_progress").doc("l1_eth").set({
      id: "l1_eth",
      userId: ALICE_UID,
      lessonId: "l1_eth",
      levelNumber: 1,
      completed: true,
      quizScore: 100,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Quiz result
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_results").doc("qr_1").set({
      userId: ALICE_UID,
      quizId: "l1_intro",
      title: "Introduction to Cybersecurity",
      score: 100,
      totalQuestions: 3,
      passed: true,
      createdAt: now,
    })
  );

  // Security report
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("security_reports").doc("rep_1").set({
      userId: ALICE_UID,
      projectName: "Authorized Demo Portal",
      scope: "https://example.com (Passive Header Audit)",
      authorizationConfirmed: true,
      summary: "Missing Content-Security-Policy header observed.",
      resultType: "VERIFIED",
      findings: [
        {
          title: "Missing Content-Security-Policy",
          severity: "Medium",
          evidence: "Response lacked CSP header",
          recommendation: "Configure strict script-src policy",
        },
      ],
      remediationChecklist: ["Add CSP header", "Enable HSTS preload"],
      criticalCount: 0,
      highCount: 0,
      mediumCount: 1,
      lowCount: 0,
      infoCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Analysis history
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("analysis_history").doc("hist_1").set({
      userId: ALICE_UID,
      toolType: "Website Analyzer",
      targetLabel: "example.com",
      summary: "TLS 1.3 active; 2 security headers missing",
      severity: "Medium",
      simulated: false,
      createdAt: now,
    })
  );

  // Cross-user isolation on reports & history
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("security_reports").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("analysis_history").get());
});
