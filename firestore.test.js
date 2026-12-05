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

function validUnitPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 5000);
  return {
    userId: uid,
    noLambung: "EX-012",
    jenisUnit: "Excavator",
    kelasUnit: "SK 330",
    tipePekerjaan: "Loading OB",
    areaKerja: "Pit Utara Blok B",
    statusUnitA2B: "Unit Lama",
    tglExpired: "2027-01-15",
    suratPreCommKTT: "Close",
    suratRadioKTT: "Open",
    historicalUnit: "Close",
    statusCommRadio: "Open",
    statusDokUnit: "Close",
    fotosRadio: ["content://media/picker/1"],
    fotosUnit: ["content://media/picker/2"],
    tglPreComm: "2026-12-01",
    tglComm: "2026-12-04",
    jadwalComm: "2026-12-04",
    statusPendaftaran: "Sudah Didaftarkan",
    statusCommissioning: "Open",
    temuanPreComm: [{ nama: "Lampu rotary redup", status: "Open" }],
    temuanComm: [{ nama: "APAR expired", status: "Close" }],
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

test("Unauthenticated user cannot read or write units", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/units`).get());
  await assertFails(
    unauthDb.collection(`users/${ALICE_UID}/units`).doc("unit_1").set(validUnitPayload(ALICE_UID))
  );
});

test("Authenticated owner can create, list, update, and delete CommissioningUnit", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/units`).doc("unit_1").set(validUnitPayload(ALICE_UID))
  );

  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/units`).get());

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/units`).doc("unit_1").update({
      statusCommissioning: "Close",
      temuanPreComm: [{ nama: "Lampu rotary redup", status: "Close" }],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/units`).doc("unit_1").delete()
  );
});

test("Unit Baru succeeds with empty tglExpired; Unit Lama fails with empty tglExpired", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/units`).doc("unit_baru").set(
      validUnitPayload(ALICE_UID, { statusUnitA2B: "Unit Baru", tglExpired: "" })
    )
  );
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/units`).doc("unit_lama_bad").set(
      validUnitPayload(ALICE_UID, { statusUnitA2B: "Unit Lama", tglExpired: "" })
    )
  );
});

test("Cross-user access, extra @DocumentId id key, and immutable field mutation are denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/units`).doc("unit_1").set(validUnitPayload(ALICE_UID))
  );

  await assertFails(bobDb.collection(`users/${ALICE_UID}/units`).get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/units`).doc("unit_1").get());
  await assertFails(
    bobDb.collection(`users/${ALICE_UID}/units`).doc("unit_1").update({
      statusCommissioning: "Close",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject extra id field or shadow field
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/units`).doc("unit_2").set(
      validUnitPayload(ALICE_UID, { id: "unit_2" })
    )
  );

  // Reject mutating createdAt
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/units`).doc("unit_1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
