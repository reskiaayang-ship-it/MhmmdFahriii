const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_cultivator_1";
const BOB_UID = "bob_cultivator_2";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, now) {
  return {
    userId: uid,
    cultivatorName: "Master Lin",
    realmIndex: 0,
    realmSubStage: 1,
    cultivationExp: 0,
    furnaceLevel: 1,
    furnaceExp: 0,
    spiritStones: 200,
    immortalJades: 20,
    forgingEssence: 30,
    currentStage: 1,
    highestStage: 1,
    totalForged: 0,
    autoForgeUnlocked: true,
    createdAt: now,
    updatedAt: now,
  };
}

function validWeapon(uid, now) {
  return {
    userId: uid,
    slot: "WEAPON",
    name: "Pedang Besi Spiritual",
    rarity: "SPIRIT",
    level: 3,
    atkBonus: 25,
    hpBonus: 10,
    defBonus: 5,
    spdBonus: 4,
    critPercent: 5,
    lifestealPercent: 0,
    powerScore: 98,
    createdAt: now,
    updatedAt: now,
  };
}

function validSpirit(uid, now) {
  return {
    userId: uid,
    templateId: "vermilion_bird",
    name: "Roh Burung Vermilion",
    title: "Penjaga Api Abadi",
    rarity: "HEAVEN",
    level: 1,
    atkPercent: 18,
    hpPercent: 12,
    skillName: "Kobaran Api Surga",
    skillDesc: "Membakar iblis dengan 160% ATK setiap 3 giliran.",
    deployed: true,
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

test("Unauthenticated user cannot read or write profile, equipment, or spirits", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, now)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("equipment").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("spirits").get());
});

test("Owner can create and update CultivatorProfile, EquipmentItem, and ArtifactSpirit", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      cultivationExp: 120,
      spiritStones: 350,
      totalForged: 4,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("equipment").doc("weapon").set(validWeapon(ALICE_UID, created))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("equipment").doc("weapon").update({
      name: "Pedang Giok Langit",
      rarity: "MYSTIC",
      level: 8,
      atkBonus: 68,
      powerScore: 220,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("spirits").doc("vermilion_bird").set(validSpirit(ALICE_UID, created))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("spirits").doc("vermilion_bird").update({
      level: 2,
      atkPercent: 22,
      hpPercent: 15,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("equipment").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("spirits").get()
  );
});

test("Cross-user reads and writes are strictly denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("equipment").doc("weapon").set(validWeapon(ALICE_UID, created))
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ spiritStones: 9999, updatedAt: new Date(Date.now() - 500) }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("equipment").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("spirits").get());
  await assertFails(bobDb.collection("users").get());
});

test("Rejects shadow fields, @DocumentId 'id' leakage, immutable createdAt changes, and invalid ranges", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validProfile(ALICE_UID, created),
      ghostAdmin: true,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("equipment").doc("weapon").set({
      id: "weapon",
      ...validWeapon(ALICE_UID, created),
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created)));
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      realmIndex: 99,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      spiritStones: 500,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});
