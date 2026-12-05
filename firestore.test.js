const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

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
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("bug_reports").doc("rep_1").set({
      userId: ALICE_UID,
      title: "IDOR on profile",
      target: "https://lab.local/api/v1/users/102",
      vulnClass: "IDOR",
      severity: "High",
      stepsToReproduce: "Change ID",
      impact: "PII leak",
      remediation: "Check ownership",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner: user profile create, partial update, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Cosmin Learner",
      studyHoursGoal: 9,
      completedLessonsCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      completedLessonsCount: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ghost field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read/write rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
});

test("Owner: lesson_progress, notes, bug_reports, and quiz_attempts CRUD & validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Lesson progress
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lesson_progress").doc("step_1").set({
      userId: ALICE_UID,
      lessonId: "step_1",
      completed: true,
      bookmarked: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lesson_progress").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("lesson_progress").get()
  );

  // Personal note
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set({
      userId: ALICE_UID,
      lessonId: "step_3",
      title: "JS Endpoint Notes",
      content: "Look for similar suffixes after finding known endpoints.",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").update({
      content: "Updated note content",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bug report with severity enum & @DocumentId exclusion check
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bug_reports").doc("rep_1").set({
      userId: ALICE_UID,
      title: "IDOR in /api/v2/invoices/{id}",
      target: "https://lab.example.com",
      vulnClass: "IDOR",
      severity: "High",
      stepsToReproduce: "1. Replace invoice id",
      impact: "Access other users invoices",
      remediation: "Verify authenticated user owns invoice",
      createdAt: created,
      updatedAt: created,
    })
  );
  // Extra `id` field must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bug_reports").doc("rep_2").set({
      id: "rep_2",
      userId: ALICE_UID,
      title: "Bad ID payload",
      target: "https://lab.example.com",
      vulnClass: "XSS",
      severity: "Medium",
      stepsToReproduce: "Step 1",
      impact: "XSS",
      remediation: "Encode",
      createdAt: created,
      updatedAt: created,
    })
  );
  // Invalid severity enum must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bug_reports").doc("rep_3").set({
      userId: ALICE_UID,
      title: "Invalid Severity",
      target: "https://lab.example.com",
      vulnClass: "XSS",
      severity: "SuperCritical",
      stepsToReproduce: "Step 1",
      impact: "XSS",
      remediation: "Encode",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Quiz attempts: create succeeds, update denied
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_attempts").doc("qa_1").set({
      userId: ALICE_UID,
      moduleId: "step_2",
      score: 4,
      totalQuestions: 5,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_attempts").doc("qa_1").update({
      score: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_attempts").doc("qa_2").set({
      userId: ALICE_UID,
      moduleId: "step_2",
      score: 4,
      totalQuestions: 5,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});
