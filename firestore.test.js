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
const ADMIN_UID = "admin_789";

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

test("Unauthenticated users cannot read or write academy collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("courses").where("published", "==", true).get());
  await assertFails(
    db.collection("contactInquiries").doc("inq_1").set({
      userId: ALICE_UID,
      name: "Alice",
      email: "alice@example.com",
      subject: "Hello",
      message: "Need help with guitar chords",
      createdAt: new Date(Date.now() - 1000),
    })
  );
});

test("Student profile: owner create, partial update, immutable guards, cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 10000);
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Guitar",
      email: "alice@example.com",
      bio: "Learning acoustic fingerstyle",
      skillLevel: "BEGINNER",
      practiceGoalMinutes: 180,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Partial update allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Shred",
      practiceGoalMinutes: 240,
      updatedAt: now,
    })
  );

  // Reject ghost field / role escalation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: now,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Future Alice",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: now,
    })
  );
});

test("User subcollections: lessonProgress, practiceSessions, reservations isolated per owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("lessonProgress")
      .doc("lesson_1")
      .set({
        userId: ALICE_UID,
        lessonId: "lesson_1",
        courseId: "course_acoustic_101",
        completed: true,
        createdAt: now,
        updatedAt: now,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("practiceSessions")
      .doc("sess_1")
      .set({
        userId: ALICE_UID,
        focusArea: "Pentatonic Speed",
        durationSeconds: 1200,
        bpm: 112,
        notes: "Clean alternate picking",
        createdAt: now,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("reservations")
      .doc("live_1")
      .set({
        userId: ALICE_UID,
        classId: "live_1",
        classTitle: "Blues Bending Clinic",
        scheduledLabel: "Sat 7:00 PM IST",
        status: "RESERVED",
        createdAt: now,
        updatedAt: now,
      })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("practiceSessions").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("practiceSessions").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("reservations")
      .doc("live_1")
      .update({ status: "CANCELLED", updatedAt: now })
  );
});

test("Admin-only courses and liveClasses enforce verified admin role & query filters", async () => {
  const studentDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spoofedAdminDb = testEnv
    .authenticatedContext("spoof_1", {
      email: "dasguptakoushik682@gmail.com",
      email_verified: false,
    })
    .firestore();
  const verifiedAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "dasguptakoushik682@gmail.com",
      email_verified: true,
    })
    .firestore();

  const now = new Date(Date.now() - 1000);
  const coursePayload = {
    ownerId: ADMIN_UID,
    title: "Neon Lead Lab",
    description: "Expressive string bending and vibrato mastery.",
    category: "LEAD",
    difficulty: "INTERMEDIATE",
    requiredTier: "NOBEL",
    durationLabel: "6h 30m",
    published: true,
    createdAt: now,
    updatedAt: now,
  };

  // Student and unverified spoof email cannot create courses
  await assertFails(
    studentDb.collection("courses").doc("c_1").set({ ...coursePayload, ownerId: ALICE_UID })
  );
  await assertFails(
    spoofedAdminDb.collection("courses").doc("c_1").set({ ...coursePayload, ownerId: "spoof_1" })
  );

  // Verified admin creates published course
  await assertSucceeds(verifiedAdminDb.collection("courses").doc("c_1").set(coursePayload));

  // Self-assigning admin doc is always denied
  await assertFails(
    studentDb.collection("admins").doc(ALICE_UID).set({ role: "ADMIN" })
  );

  // Filtered published query succeeds for signed-in student; unfiltered fails
  await assertSucceeds(studentDb.collection("courses").where("published", "==", true).get());
  await assertFails(studentDb.collection("courses").get());

  // Live class creation & query alignment
  const livePayload = {
    ownerId: ADMIN_UID,
    title: "Acoustic Fingerstyle Workshop",
    instructor: "Instructor (Sample)",
    scheduledLabel: "Sun 6:30 PM IST",
    durationMinutes: 60,
    eligibleTier: "NOBEL",
    maxSeats: 25,
    status: "SCHEDULED",
    published: true,
    createdAt: now,
    updatedAt: now,
  };
  await assertSucceeds(verifiedAdminDb.collection("liveClasses").doc("lc_1").set(livePayload));
  await assertFails(
    studentDb.collection("liveClasses").doc("lc_2").set({ ...livePayload, ownerId: ALICE_UID })
  );
  await assertSucceeds(
    studentDb.collection("liveClasses").where("published", "==", true).get()
  );
});

test("Contact inquiries isolate reads to owner or admin", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("contactInquiries").doc("inq_1").set({
      userId: ALICE_UID,
      name: "Alice",
      email: "alice@example.com",
      subject: "Live Class Question",
      message: "How do I prepare for the blues session?",
      createdAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("contactInquiries").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(bobDb.collection("contactInquiries").doc("inq_1").get());
  await assertFails(bobDb.collection("contactInquiries").get());
});
