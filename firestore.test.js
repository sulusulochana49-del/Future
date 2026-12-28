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

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function samplePlan(uid, now) {
  return {
    userId: uid,
    title: "My 2035 Vision",
    targetYear: 2035,
    active: true,
    tenthBoard: "Kerala SSLC",
    tenthStream: "science_cs",
    tenthTargetScore: 95,
    tenthSubjects: ["maths", "cs", "physics"],
    educationPath: "btech",
    educationRegion: "india",
    entranceExam: "jee",
    learningMode: "practical",
    careerTrack: "ai_engineer",
    careerFocus: "Building AI products",
    answers: { q01: "0", q02: "1" },
    lifestyle: { city: "bengaluru", homeType: "smart_apartment" },
    financial: { monthlyIncomeLakhs: 5, savingsPercent: 40 },
    timeline: [{ milestoneId: "m1", year: 2027, phase: "short_term", title: "10th Exams", description: "Target 95%", completed: false }],
    completionPercent: 72,
    createdAt: now,
    updatedAt: now,
  };
}

function sampleProfile(uid, now) {
  return {
    userId: uid,
    fullName: "Alice Nair",
    age: 16,
    location: "Kochi, Kerala",
    currentStage: "10th Class",
    dreamHeadline: "Your Life. Your Goals. Your Future.",
    language: "en",
    email: "alice@example.com",
    createdAt: now,
    updatedAt: now,
  };
}

function sampleReport(uid, now) {
  return {
    userId: uid,
    planId: "plan_primary",
    planTitle: "My 2035 Vision",
    language: "en",
    visionTitle: "AI Architect 2035",
    executiveSummary: "Strong foundation in maths and CS.",
    careerRoadmap: ["Master Python", "Build AI apps"],
    educationSteps: ["Score 95% in SSLC", "Prepare for JEE"],
    financialStrategy: "Invest 40% via index SIPs.",
    lifestyleInsight: "Balance deep focus with fitness.",
    actionChecklist: ["Start daily 60 min coding"],
    readinessScore: 84,
    modelUsed: "gemini-4-hydrogen",
    createdAt: now,
  };
}

test("Unauthenticated users are denied all reads and writes", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);
  await assertFails(db.collection("users").doc(ALICE_UID).collection("plans").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("plans").doc("p1").set(samplePlan(ALICE_UID, now)));
  await assertFails(db.collection("users").doc(ALICE_UID).collection("profile").doc("info").set(sampleProfile(ALICE_UID, now)));
});

test("Owner can create, update, list, and delete their plans", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const planRef = db.collection("users").doc(ALICE_UID).collection("plans").doc("plan_primary");

  await assertSucceeds(planRef.set(samplePlan(ALICE_UID, created)));
  await assertSucceeds(db.collection("users").doc(ALICE_UID).collection("plans").orderBy("updatedAt", "desc").get());
  await assertSucceeds(planRef.update({ title: "Global AI Path", updatedAt: new Date(Date.now() - 1000) }));

  // Immutable createdAt mutation rejected
  await assertFails(planRef.update({ createdAt: new Date(Date.now() - 500), updatedAt: new Date(Date.now() - 500) }));
  // Shadow ghost field rejected
  await assertFails(planRef.update({ isAdmin: true, updatedAt: new Date(Date.now() - 500) }));
  // Future timestamp rejected
  await assertFails(planRef.update({ updatedAt: new Date(Date.now() + 60000) }));

  await assertSucceeds(planRef.delete());
});

test("Cross-user access to profile, plans, and reports is denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("profile").doc("info").set(sampleProfile(ALICE_UID, now)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("plans").doc("p1").set(samplePlan(ALICE_UID, now)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("reports").doc("r1").set(sampleReport(ALICE_UID, now)));

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("profile").doc("info").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("plans").doc("p1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("plans").doc("p1").update({ title: "Hijacked", updatedAt: now }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("reports").doc("r1").get());
});

test("Reports are immutable after creation and allow owner delete", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const repRef = db.collection("users").doc(ALICE_UID).collection("reports").doc("rep_1");

  await assertSucceeds(repRef.set(sampleReport(ALICE_UID, now)));
  await assertFails(repRef.update({ visionTitle: "Tampered" }));
  await assertSucceeds(repRef.delete());
});
