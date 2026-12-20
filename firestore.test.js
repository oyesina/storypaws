const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_kid_123";
const BOB_UID = "bob_kid_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, override = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    userId: uid,
    nickname: "PipExplorer",
    childAge: 0,
    onboardingDone: false,
    avatarAnimal: "FOX",
    avatarBg: "SUNSHINE",
    avatarAccessory: "EXPLORER_HAT",
    avatarFrame: "CLASSIC",
    petSpecies: "DRAGON",
    petName: "Mochi",
    petXp: 0,
    petHappiness: 80,
    stars: 20,
    currentStreak: 0,
    bestStreak: 0,
    lastReadDate: "",
    dailyMinutesGoal: 10,
    todayMinutes: 0,
    totalMinutes: 0,
    lessonsCompleted: 0,
    chatTurnsCount: 0,
    cheersGiven: 0,
    themeChanges: 0,
    earnedBadges: [],
    themeId: "MEADOW",
    darkMode: false,
    autoVoice: true,
    voiceId: "KORE",
    clubhousePosting: true,
    createdAt: past,
    updatedAt: past,
    ...override,
  };
}

function validLessonPayload(uid, override = {}) {
  return {
    userId: uid,
    lessonType: "STORY",
    guideName: "Barnaby Bear",
    topic: "The Glowing Meadow",
    minutes: 5,
    starsEarned: 15,
    dateKey: "2026-12-20",
    createdAt: new Date(Date.now() - 2000),
    ...override,
  };
}

function validClubMessagePayload(uid, override = {}) {
  const past = new Date(Date.now() - 2000);
  return {
    userId: uid,
    senderName: "PipExplorer",
    senderAnimal: "FOX",
    senderBg: "SUNSHINE",
    badgeLabel: "Story Starter",
    messageType: "ACHIEVEMENT",
    text: "I finished my first story with Barnaby Bear!",
    room: "achievements",
    moderationStatus: "APPROVED",
    cheersCount: 0,
    createdAt: past,
    updatedAt: past,
    ...override,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("lessons").get());
  await assertFails(unauthDb.collection("clubhouseMessages").where("room", "==", "achievements").where("moderationStatus", "==", "APPROVED").get());
});

test("Owner can create and partially update profile; cross-user and ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).update({
    nickname: "SunnyReader",
    childAge: 7,
    onboardingDone: true,
    themeId: "BERRY",
    voiceId: "PUCK",
    themeChanges: 1,
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Invalid childAge (>18) denied
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({
    childAge: 25,
    updatedAt: new Date(Date.now() - 900),
  }));

  // Invalid voiceId denied
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({
    voiceId: "ROBOT_99",
    updatedAt: new Date(Date.now() - 900),
  }));

  // Cross-user read/update denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ nickname: "Hacker" }));

  // Immutable createdAt mutation denied
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({
    createdAt: new Date(Date.now() - 500),
    updatedAt: new Date(Date.now() - 500),
  }));

  // Ghost field denied on create
  await assertFails(bobDb.collection("users").doc(BOB_UID).set(validProfilePayload(BOB_UID, { isAdmin: true })));

  // Future timestamp denied
  await assertFails(bobDb.collection("users").doc(BOB_UID).set(validProfilePayload(BOB_UID, {
    createdAt: new Date(Date.now() + 60000),
    updatedAt: new Date(Date.now() + 60000),
  })));
});

test("Lessons subcollection is owner-isolated and rejects invalid data", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("lessons").doc("lesson_1").set(validLessonPayload(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("lessons").get());

  // Cross-user read/list/create denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("lessons").doc("lesson_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("lessons").get());
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("lessons").doc("lesson_2").set(validLessonPayload(ALICE_UID, { lessonType: "INVALID" })));
});

test("Clubhouse requires approved moderation status, aligned query, and +1 cheers only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("clubhouseMessages").doc("msg_1").set(validClubMessagePayload(ALICE_UID)));

  // Aligned list query succeeds
  await assertSucceeds(
    bobDb.collection("clubhouseMessages")
      .where("room", "==", "achievements")
      .where("moderationStatus", "==", "APPROVED")
      .get()
  );

  // Unfiltered list query denied
  await assertFails(bobDb.collection("clubhouseMessages").get());

  // Bob can cheer (+1 only)
  await assertSucceeds(
    bobDb.collection("clubhouseMessages").doc("msg_1").update({
      cheersCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot jump cheersCount by +5 or edit text
  await assertFails(
    bobDb.collection("clubhouseMessages").doc("msg_1").update({
      cheersCount: 6,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(
    bobDb.collection("clubhouseMessages").doc("msg_1").update({
      text: "Edited text!",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Cannot post unapproved message
  await assertFails(
    bobDb.collection("clubhouseMessages").doc("msg_2").set(validClubMessagePayload(BOB_UID, { moderationStatus: "PENDING" }))
  );

  // Owner can delete own post; Bob cannot
  await assertFails(bobDb.collection("clubhouseMessages").doc("msg_1").delete());
  await assertSucceeds(aliceDb.collection("clubhouseMessages").doc("msg_1").delete());
});
