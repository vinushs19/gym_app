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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write workoutEntries or bodyMeasurements", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("workoutEntries").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("bodyMeasurements").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("workoutEntries")
      .doc("entry_1")
      .set({
        userId: ALICE_UID,
        dateKey: "2026-11-24",
        dayOfWeek: "Tuesday",
        muscleGroup: "Chest",
        exerciseName: "Bench Press",
        sets: [{ setNumber: 1, weightKg: 20, reps: 12 }],
        createdAt: new Date(Date.now() - 1000),
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});

test("Owner can create, update, list, and delete workoutEntries with per-set weight and reps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const colRef = aliceDb.collection("users").doc(ALICE_UID).collection("workoutEntries");

  await assertSucceeds(
    colRef.doc("entry_1").set({
      userId: ALICE_UID,
      dateKey: "2026-11-24",
      dayOfWeek: "Monday",
      muscleGroup: "Chest",
      exerciseName: "Bench Press",
      sets: [
        { setNumber: 1, weightKg: 20.0, reps: 12 },
        { setNumber: 2, weightKg: 25.0, reps: 10 },
        { setNumber: 3, weightKg: 30.0, reps: 8 },
        { setNumber: 4, weightKg: 35.0, reps: 6 },
      ],
      notes: "Felt strong on top set",
      createdAt: created,
      updatedAt: created,
    })
  );

  // List matches repository query
  await assertSucceeds(colRef.get());

  // Partial update preserving createdAt
  await assertSucceeds(
    colRef.doc("entry_1").update({
      sets: [
        { setNumber: 1, weightKg: 20.0, reps: 12 },
        { setNumber: 2, weightKg: 27.5, reps: 10 },
      ],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    colRef.doc("entry_1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost/extra `id` field
  await assertFails(
    colRef.doc("entry_2").set({
      id: "entry_2",
      userId: ALICE_UID,
      dateKey: "2026-11-24",
      dayOfWeek: "Monday",
      muscleGroup: "Chest",
      exerciseName: "Incline Press",
      sets: [{ setNumber: 1, weightKg: 20, reps: 10 }],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject empty sets array
  await assertFails(
    colRef.doc("entry_3").set({
      userId: ALICE_UID,
      dateKey: "2026-11-24",
      dayOfWeek: "Monday",
      muscleGroup: "Chest",
      exerciseName: "Flyes",
      sets: [],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Delete succeeds
  await assertSucceeds(colRef.doc("entry_1").delete());
});

test("Owner can create, update, list, and delete bodyMeasurements with optional fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const colRef = aliceDb.collection("users").doc(ALICE_UID).collection("bodyMeasurements");

  await assertSucceeds(
    colRef.doc("meas_1").set({
      userId: ALICE_UID,
      dateKey: "2026-11-24",
      bodyWeightKg: 76.5,
      chestCm: 104.0,
      waistCm: 81.0,
      bicepsCm: 38.5,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(colRef.get());

  await assertSucceeds(
    colRef.doc("meas_1").update({
      bodyWeightKg: 77.0,
      bicepsCm: 39.0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject future timestamp
  await assertFails(
    colRef.doc("meas_2").set({
      userId: ALICE_UID,
      dateKey: "2026-11-24",
      bodyWeightKg: 77.0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject out-of-range weight
  await assertFails(
    colRef.doc("meas_3").set({
      userId: ALICE_UID,
      dateKey: "2026-11-24",
      bodyWeightKg: 5.0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(colRef.doc("meas_1").delete());
});

test("Cross-user isolation: Alice cannot access or modify Bob's records", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).collection("workoutEntries").doc("bob_e1").set({
      userId: BOB_UID,
      dateKey: "2026-11-24",
      dayOfWeek: "Tuesday",
      muscleGroup: "Back",
      exerciseName: "Lat Pulldown",
      sets: [{ setNumber: 1, weightKg: 50, reps: 10 }],
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("users").doc(BOB_UID).collection("bodyMeasurements").doc("bob_m1").set({
      userId: BOB_UID,
      dateKey: "2026-11-24",
      bodyWeightKg: 82.0,
      createdAt: created,
      updatedAt: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("workoutEntries").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("workoutEntries").doc("bob_e1").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("workoutEntries").doc("bob_e1").delete());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("bodyMeasurements").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("bodyMeasurements").doc("bob_m1").get());
});
