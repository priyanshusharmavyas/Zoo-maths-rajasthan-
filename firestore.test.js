const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_kid_1";
const BOB_UID = "bob_kid_2";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 1000);
  return {
    userId: uid,
    displayName: "Leo Explorer",
    selectedClass: 1,
    activeAnimalId: "lion",
    totalStars: 0,
    acorns: 25,
    currentStreak: 0,
    bestStreak: 0,
    questionsSolved: 0,
    questionsCorrect: 0,
    additionCorrect: 0,
    additionTotal: 0,
    subtractionCorrect: 0,
    subtractionTotal: 0,
    multiplicationCorrect: 0,
    multiplicationTotal: 0,
    divisionCorrect: 0,
    divisionTotal: 0,
    unlockedAnimals: ["lion", "bunny"],
    unlockedBadges: [],
    miniGameBestScore: 0,
    chestsOpened: 0,
    soundEnabled: true,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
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

test("Unauthenticated user cannot read or write any ZooMath documents", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("levelProgress").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("sessions").get());
});

test("Owner can create and partially update profile; ghost fields and immutable mutations fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(profileRef.set(validProfilePayload(ALICE_UID)));

  await assertSucceeds(
    profileRef.update({
      selectedClass: 2,
      totalStars: 3,
      acorns: 45,
      questionsSolved: 5,
      questionsCorrect: 5,
      additionCorrect: 5,
      additionTotal: 5,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field (Shadow Update test)
  await assertFails(
    profileRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject future timestamp
  await assertFails(
    profileRef.update({
      acorns: 999,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject out-of-range classGrade
  await assertFails(
    profileRef.update({
      selectedClass: 9,
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Cross-user isolation blocks reading or modifying another child's profile or progress", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const adminDb = context.firestore();
    await adminDb.collection("users").doc(BOB_UID).set(validProfilePayload(BOB_UID));
    await adminDb.collection("users").doc(BOB_UID).collection("levelProgress").doc("c1_l1").set({
      userId: BOB_UID,
      classGrade: 1,
      levelNumber: 1,
      stars: 3,
      bestScore: 100,
      attempts: 1,
      createdAt: new Date(Date.now() - 5000),
      updatedAt: new Date(Date.now() - 5000),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).update({ acorns: 999, updatedAt: new Date(Date.now() - 500) }));
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("levelProgress").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("sessions").get());
});

test("LevelProgress and PracticeSession subcollections enforce schema, no @DocumentId 'id' key, and list access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Empty list query succeeds on user-scoped subcollections
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("levelProgress").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("sessions").get());

  // Valid levelProgress create & partial update
  const lvlRef = aliceDb.collection("users").doc(ALICE_UID).collection("levelProgress").doc("c1_l1");
  await assertSucceeds(
    lvlRef.set({
      userId: ALICE_UID,
      classGrade: 1,
      levelNumber: 1,
      stars: 2,
      bestScore: 80,
      attempts: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    lvlRef.update({
      stars: 3,
      bestScore: 100,
      attempts: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject extra 'id' field when @DocumentId is used in Kotlin
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("levelProgress").doc("c1_l2").set({
      id: "c1_l2",
      userId: ALICE_UID,
      classGrade: 1,
      levelNumber: 2,
      stars: 3,
      bestScore: 100,
      attempts: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid session create
  const sessRef = aliceDb.collection("users").doc(ALICE_UID).collection("sessions").doc("sess_1");
  await assertSucceeds(
    sessRef.set({
      userId: ALICE_UID,
      mode: "quest",
      operation: "ADDITION",
      classGrade: 1,
      score: 100,
      correctCount: 5,
      totalCount: 5,
      starsEarned: 3,
      acornsEarned: 20,
      createdAt: now,
    })
  );

  // Sessions are append-only
  await assertFails(sessRef.update({ score: 999 }));
  await assertFails(sessRef.delete());
});
