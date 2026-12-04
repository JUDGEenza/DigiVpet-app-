const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_tamer_123";
const BOB_UID = "bob_tamer_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, now) {
  return {
    userId: uid,
    displayName: "Tai Kamiya",
    tamerRank: "ROOKIE_TAMER",
    totalWins: 3,
    totalLosses: 1,
    totalBattles: 4,
    totalMealsFed: 10,
    totalTrainings: 6,
    totalEvolutions: 1,
    unlockedSpeciesCount: 2,
    activePartnerId: "partner_primary",
    createdAt: now,
    updatedAt: now,
  };
}

function validPartner(uid, now) {
  return {
    userId: uid,
    speciesId: "agumon",
    nickname: "Agumon",
    stage: "ROOKIE",
    level: 5,
    xp: 120,
    hunger: 85,
    happiness: 90,
    energy: 80,
    hygiene: 95,
    discipline: 70,
    strength: 38,
    agility: 32,
    defense: 28,
    wins: 3,
    losses: 1,
    battlesFought: 4,
    trainingCount: 6,
    mealsFed: 10,
    careMistakes: 0,
    poopCount: 0,
    sleeping: false,
    sick: false,
    evolutionsCount: 2,
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated user cannot read or write any user data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, past))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("partners").get()
  );
});

test("Owner can create and update TamerProfile, rejecting ghost fields and immutable mutations", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalWins: 4,
      totalBattles: 5,
      tamerRank: "BRONZE_TAMER",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalWins: 5,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Owner can manage partners, battles, and digidex subcollections", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  const partnerRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("partners")
    .doc("partner_primary");

  await assertSucceeds(partnerRef.set(validPartner(ALICE_UID, created)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("partners").get()
  );

  // Update partner after training & evolution
  await assertSucceeds(
    partnerRef.update({
      speciesId: "greymon",
      nickname: "Greymon",
      stage: "CHAMPION",
      level: 10,
      xp: 0,
      strength: 72,
      trainingCount: 12,
      evolutionsCount: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid stage enum
  await assertFails(
    partnerRef.update({
      stage: "SUPER_MEGA",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject @DocumentId 'id' leakage
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("partners")
      .doc("partner_2")
      .set({
        id: "partner_2",
        ...validPartner(ALICE_UID, created),
      })
  );

  // Battle log create succeeds, update fails (immutable)
  const battleRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("battles")
    .doc("battle_1");

  await assertSucceeds(
    battleRef.set({
      userId: ALICE_UID,
      partnerId: "partner_primary",
      partnerSpeciesId: "agumon",
      partnerName: "Agumon",
      opponentSpeciesId: "devimon",
      opponentName: "Devimon",
      won: true,
      damageDealt: 145,
      damageTaken: 60,
      xpGained: 55,
      createdAt: created,
    })
  );
  await assertFails(battleRef.update({ won: false }));

  // Digidex create & update
  const dexRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("digidex")
    .doc("agumon");
  await assertSucceeds(
    dexRef.set({
      userId: ALICE_UID,
      speciesId: "agumon",
      timesRaised: 1,
      bestLevel: 5,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    dexRef.update({
      timesRaised: 1,
      bestLevel: 9,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation blocks Bob from reading or writing Alice data", async () => {
  const past = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, past));
    await db
      .collection("users")
      .doc(ALICE_UID)
      .collection("partners")
      .doc("partner_primary")
      .set(validPartner(ALICE_UID, past));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("partners").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("partners")
      .doc("partner_primary")
      .update({ nickname: "Stolen" })
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("digidex")
      .doc("agumon")
      .set({
        userId: BOB_UID,
        speciesId: "agumon",
        timesRaised: 1,
        bestLevel: 1,
        createdAt: past,
        updatedAt: past,
      })
  );
});
