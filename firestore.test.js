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

function validResultPayload(userId, overrides = {}) {
  return {
    userId,
    playerName: "Alice",
    puzzleId: 1,
    puzzleTitle: "Quiet Hours",
    status: "WON",
    checksUsed: 11,
    hintsUsed: 0,
    elapsedSeconds: 84,
    solvedCells: 21,
    totalCells: 21,
    zenMode: false,
    visibility: "public",
    createdAt: new Date(Date.now() - 1000),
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

test("Unauthenticated user cannot read or write profiles or game results", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      playerName: "Ghost",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    unauthDb.collection("game_results").where("visibility", "==", "public").get()
  );
  await assertFails(
    unauthDb.collection("game_results").doc("res_1").set(validResultPayload(ALICE_UID))
  );
});

test("Owner can create and update their player profile name; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      playerName: "AliceW",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      playerName: "AliceWonder",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject cross-user read and update
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      playerName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid short player name
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      playerName: "A",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost/extra field
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      playerName: "Bobby",
      email: "bob@example.com",
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Authenticated player can post WON and GAVE_UP stats and read public feed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("game_results").doc("res_won").set(validResultPayload(ALICE_UID))
  );

  await assertSucceeds(
    bobDb.collection("game_results").doc("res_gaveup").set(
      validResultPayload(BOB_UID, {
        playerName: "Bob",
        status: "GAVE_UP",
        solvedCells: 9,
        checksUsed: 5,
      })
    )
  );

  // Aligned query with visibility filter succeeds
  await assertSucceeds(
    aliceDb.collection("game_results").where("visibility", "==", "public").get()
  );

  // Unfiltered list query fails (rules are not filters)
  await assertFails(aliceDb.collection("game_results").get());

  // Cross-user spoofed userId fails
  await assertFails(
    aliceDb.collection("game_results").doc("res_spoof").set(validResultPayload(BOB_UID))
  );

  // Extra @DocumentId 'id' key fails
  await assertFails(
    aliceDb.collection("game_results").doc("res_extra").set(
      validResultPayload(ALICE_UID, { id: "res_extra" })
    )
  );

  // Tampered future timestamp fails
  await assertFails(
    aliceDb.collection("game_results").doc("res_future").set(
      validResultPayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) })
    )
  );

  // Invalid status enum fails
  await assertFails(
    aliceDb.collection("game_results").doc("res_badstatus").set(
      validResultPayload(ALICE_UID, { status: "CHEATED" })
    )
  );

  // Updates to posted results are forbidden (immutable)
  await assertFails(
    aliceDb.collection("game_results").doc("res_won").update({ checksUsed: 1 })
  );

  // Only owner can delete their posted result
  await assertFails(bobDb.collection("game_results").doc("res_won").delete());
  await assertSucceeds(aliceDb.collection("game_results").doc("res_won").delete());
});
