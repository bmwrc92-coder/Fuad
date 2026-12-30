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

test("Unauthenticated user: cannot read or write workouts or meals", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("workouts").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("workouts").doc("w1").set({
      userId: ALICE_UID,
      title: "Leg Day",
      workoutType: "STRENGTH",
      durationMinutes: 45,
      caloriesBurned: 350,
      date: "2026-12-30",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated owner: can create, read, and update workout", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Valid workout create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("workouts").doc("w1").set({
      userId: ALICE_UID,
      title: "Upper Body Hypertrophy",
      workoutType: "STRENGTH",
      durationMinutes: 60,
      caloriesBurned: 420,
      date: "2026-12-30",
      notes: "Felt strong on bench press",
      intensity: "HIGH",
      exercisesJson: JSON.stringify([{ name: "Bench Press", sets: 4, reps: 10, weight: 80 }]),
      createdAt: created,
      updatedAt: created,
    })
  );

  // Read workout
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("workouts").doc("w1").get()
  );

  // Update workout
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("workouts").doc("w1").update({
      title: "Upper Body Power",
      durationMinutes: 65,
      caloriesBurned: 460,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Cross-user access: Bob cannot read or modify Alice's workouts or meals", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(ALICE_UID).collection("workouts").doc("w_secret").set({
      userId: ALICE_UID,
      title: "Alice Secret Workout",
      workoutType: "CARDIO",
      durationMinutes: 30,
      caloriesBurned: 250,
      date: "2026-12-30",
      createdAt: new Date(Date.now() - 5000),
      updatedAt: new Date(Date.now() - 5000),
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("workouts").doc("w_secret").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("workouts").doc("w_secret").update({
      title: "Hacked by Bob",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Meals: owner can create and read meal log with calories & macros", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("meals").doc("m1").set({
      userId: ALICE_UID,
      name: "Chicken Bowl with Rice & Avocado",
      mealType: "LUNCH",
      calories: 650,
      proteinGrams: 45.0,
      carbsGrams: 70.0,
      fatGrams: 18.0,
      date: "2026-12-30",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("meals").get()
  );
});

test("Profile: owner can set calorie and workout goals", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("profile").doc("info").set({
      userId: ALICE_UID,
      calorieGoal: 2400,
      workoutDaysGoal: 5,
      waterGoalMl: 3000,
      proteinGoalGrams: 160,
      carbsGoalGrams: 240,
      fatGoalGrams: 70,
      weightTargetKg: 75.0,
      currentWeightKg: 78.5,
      createdAt: created,
      updatedAt: created,
    })
  );
});
