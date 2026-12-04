const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_survivor_01";
const BOB_UID = "bob_survivor_02";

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

// --- 1. USER PROFILE & PRIVATE SUBCOLLECTIONS ---

test("Unauthenticated users are denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("chat_messages").where("channel", "==", "general").get());
  await assertFails(unauth.collection("market_reports").where("status", "==", "active").get());
  await assertFails(unauth.collection("alert_events").where("active", "==", true).get());
  await assertFails(unauth.collection("character_profiles").where("visibility", "==", "public").get());
});

test("UserProfile: owner create/update succeeds; cross-user & ghost fields fail", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "ViperSB",
      dfCharacterName: "ViperSB",
      preferredOutpost: "Secronom Bunker",
      achievementPoints: 0,
      notifyOutpost: true,
      notifyBoss: true,
      notifyMarket: true,
      notifyEvents: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      preferredOutpost: "Camp Valcrest",
      achievementPoints: 150,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read & write fail
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bob.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost field & future timestamp & immutable createdAt mutation fail
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      achievementPoints: 300,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("User achievements & mission_progress subcollections: owner scoped & empty list safe", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Empty list query succeeds for owner, fails for other user
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("achievements").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("achievements").get());

  // Create achievement (matching Kotlin payload, no `id` field)
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("achievements").doc("ach_boss_hunter").set({
      achievementId: "ach_boss_hunter",
      progress: 1,
      target: 5,
      unlocked: false,
      xpReward: 200,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("achievements").doc("ach_boss_hunter").update({
      progress: 5,
      unlocked: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Mission progress create & update
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("mission_progress").doc("mis_dr_black").set({
      missionId: "mis_dr_black",
      completedSteps: [0, 1],
      completed: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("mission_progress").doc("mis_dr_black").update({
      completedSteps: [0, 1, 2, 3],
      completed: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("mission_progress").get());
});

// --- 2. GLOBAL CHAT MESSAGES ---

test("ChatMessage: channel-filtered list succeeds, unfiltered fails, immutable updates fail", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection("chat_messages").doc("msg_001").set({
      userId: ALICE_UID,
      authorName: "ViperSB",
      channel: "jefes",
      text: "Flaming Black Titan avistado en SE 3x2 desde Secronom!",
      outpostTag: "Secronom Bunker",
      createdAt: now,
    })
  );

  // Filtered query succeeds for any authenticated survivor
  await assertSucceeds(
    bob.collection("chat_messages").where("channel", "==", "jefes").get()
  );

  // Unfiltered query rejected
  await assertFails(bob.collection("chat_messages").get());

  // Spoofing userId rejected
  await assertFails(
    bob.collection("chat_messages").doc("msg_spoof").set({
      userId: ALICE_UID,
      authorName: "Fake",
      channel: "general",
      text: "Spoof",
      createdAt: now,
    })
  );

  // Updates forbidden; only author can delete
  await assertFails(alice.collection("chat_messages").doc("msg_001").update({ text: "Edited" }));
  await assertFails(bob.collection("chat_messages").doc("msg_001").delete());
  await assertSucceeds(alice.collection("chat_messages").doc("msg_001").delete());
});

// --- 3. MARKET REPORTS ---

test("MarketReport: create, status-filtered list, owner update/delete, negative bounds", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection("market_reports").doc("mkt_001").set({
      userId: ALICE_UID,
      reporterName: "ViperSB",
      itemId: "wpn_wraith_cannon",
      itemName: "Wraith Cannon",
      category: "weapon",
      price: 42500000,
      outpost: "Secronom Bunker",
      condition: "gc",
      status: "active",
      createdAt: now,
    })
  );

  await assertSucceeds(bob.collection("market_reports").where("status", "==", "active").get());
  await assertFails(bob.collection("market_reports").get());

  // Invalid price <= 0 rejected
  await assertFails(
    alice.collection("market_reports").doc("mkt_bad").set({
      userId: ALICE_UID,
      reporterName: "ViperSB",
      itemId: "wpn_wraith_cannon",
      itemName: "Wraith Cannon",
      category: "weapon",
      price: 0,
      outpost: "Secronom Bunker",
      condition: "std",
      status: "active",
      createdAt: now,
    })
  );

  // Owner can update price; Bob cannot
  await assertSucceeds(alice.collection("market_reports").doc("mkt_001").update({ price: 41000000 }));
  await assertFails(bob.collection("market_reports").doc("mkt_001").update({ price: 1 }));
});

// --- 4. ALERT EVENTS ---

test("AlertEvent: active-filtered list, create, owner deactivate", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection("alert_events").doc("alt_001").set({
      userId: ALICE_UID,
      authorName: "ViperSB",
      title: "Ataque al Outpost: Secronom",
      body: "Oleada activa en Secronom Bunker. Bonificacion de EXP disponible.",
      alertType: "outpost_attack",
      zone: "Secronom Bunker",
      severity: "critical",
      active: true,
      createdAt: now,
    })
  );

  await assertSucceeds(bob.collection("alert_events").where("active", "==", true).get());
  await assertFails(bob.collection("alert_events").get());
  await assertFails(bob.collection("alert_events").doc("alt_001").delete());
  await assertSucceeds(alice.collection("alert_events").doc("alt_001").update({ active: false }));
});

// --- 5. PUBLIC CHARACTER DIRECTORY ---

test("CharacterProfile: public search by nameLower succeeds, owner update only", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection("character_profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      characterName: "ViperSB",
      nameLower: "vipersb",
      level: 325,
      profession: "Soldier",
      outpost: "Secronom Bunker",
      clan: "Fairview Reapers",
      primaryWeapon: "Wraith Cannon",
      armour: "Vengeance Guard",
      weeklyTs: 145000000,
      visibility: "public",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bob.collection("character_profiles")
      .where("visibility", "==", "public")
      .where("nameLower", "==", "vipersb")
      .get()
  );

  // Unfiltered query rejected
  await assertFails(bob.collection("character_profiles").get());

  // Cross-user mutation rejected
  await assertFails(
    bob.collection("character_profiles").doc(ALICE_UID).update({
      level: 415,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Invalid level > 415 rejected
  await assertFails(
    alice.collection("character_profiles").doc(ALICE_UID).update({
      level: 999,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

// --- 6. HOURLY BOSSMAP SPAWNS ---

test("BossSpawn: hourly cycle create, filtered list, owner status update, bounds", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection("boss_spawns").doc("bsp_001").set({
      userId: ALICE_UID,
      reporterName: "ViperSB",
      cycleKey: "2026-12-04-17",
      bossId: "boss_flaming_black_titan",
      bossName: "Flaming Black Titan",
      variant: "flaming",
      gridX: 14,
      gridY: 11,
      zoneTier: "black",
      nearestOutpost: "Secronom Bunker",
      directions: "3E 2S desde Secronom",
      status: "alive",
      createdAt: now,
    })
  );

  // Filtered query matching Kotlin repository succeeds
  await assertSucceeds(
    bob.collection("boss_spawns")
      .where("status", "==", "alive")
      .where("cycleKey", "==", "2026-12-04-17")
      .get()
  );

  // Unfiltered query rejected
  await assertFails(bob.collection("boss_spawns").get());

  // Out-of-bounds grid coordinate rejected
  await assertFails(
    alice.collection("boss_spawns").doc("bsp_bad").set({
      userId: ALICE_UID,
      reporterName: "ViperSB",
      cycleKey: "2026-12-04-17",
      bossId: "boss_wraith",
      bossName: "Wraith",
      variant: "normal",
      gridX: 99,
      gridY: 4,
      zoneTier: "red",
      nearestOutpost: "Fort Pastor",
      directions: "1N",
      status: "alive",
      createdAt: now,
    })
  );

  // Only reporter can mark cleared or delete
  await assertFails(bob.collection("boss_spawns").doc("bsp_001").update({ status: "cleared" }));
  await assertSucceeds(alice.collection("boss_spawns").doc("bsp_001").update({ status: "cleared" }));
  await assertSucceeds(alice.collection("boss_spawns").doc("bsp_001").delete());
});
