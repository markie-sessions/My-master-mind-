const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_builder_123";
const BOB_UID = "bob_contractor_456";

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

test("Unauthenticated users cannot read or write synced projects or cut sheets", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("projects").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("projects").doc("proj_1").set({
      userId: ALICE_UID,
      localId: 1,
      name: "Unauthorized Job",
      quotedBidAmount: "",
      items: [],
      expenses: [],
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("cutSheets").get());
});

test("Owner can create, list, partially update, and delete CloudProject with full synced fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("projects").doc("proj_1").set({
      userId: ALICE_UID,
      localId: 1,
      name: "Oak Street Ranch",
      quotedBidAmount: "48500",
      items: [
        { id: 101, title: "Wall Studs", text: "120 studs", costText: "540.00", checked: false, deliveryStatus: "ordered" },
      ],
      expenses: [
        { id: 201, vendor: "Lumber Yard", category: "Materials", amount: 540.0, dateLabel: "Dec 14" },
      ],
      clientName: "Taylor Family",
      clientPhone: "555-0192",
      jobAddress: "412 Oak St",
      gateNote: "Side gate code 4490",
      invoices: [
        {
          id: 301,
          title: "Framing Draw",
          milestoneType: "Framing Dry-In",
          amount: 12000.0,
          paidAmount: 6000.0,
          status: "partial",
          dueDateLabel: "Net 7",
          notes: "Approved on site",
          createdLabel: "Dec 15",
        },
      ],
      crewLogs: [
        { id: 401, dateLabel: "Dec 15", crewName: "Framing Crew", workers: 3, hours: 8.0, loadedRate: 42.0, note: "Walls stood" },
      ],
      safetySignOffs: [
        {
          id: 501,
          topicTitle: "Fall Protection, Ladders & Roof Harness",
          tradeTag: "Framing / Roofing",
          crewNames: "Carlos, Mike, Jose",
          dateLabel: "Dec 15, 7:00 AM",
          notes: "All harnesses checked",
        },
      ],
      timers: [
        {
          id: 601,
          title: "Slab Walkable Cure",
          category: "Concrete Cure",
          startedAtMillis: Date.now() - 3600000,
          targetHours: 24.0,
          note: "Keep moist",
        },
      ],
      clientSignatureBase64: "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJ",
      housePlanJson: "{\"lengthFt\":44.0,\"widthFt\":30.0}",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("projects").orderBy("updatedAt", "desc").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("projects").doc("proj_1").update({
      name: "Oak Street Ranch + Garage",
      quotedBidAmount: "51000",
      items: [
        { id: 101, title: "Wall Studs", text: "140 studs", costText: "630.00", checked: true, deliveryStatus: "delivered" },
      ],
      expenses: [
        { id: 201, vendor: "Lumber Yard", category: "Materials", amount: 630.0, dateLabel: "Dec 14" },
      ],
      clientName: "Taylor Family",
      clientPhone: "555-0192",
      jobAddress: "412 Oak St",
      gateNote: "Gate open after 7 AM",
      invoices: [],
      crewLogs: [],
      safetySignOffs: [],
      timers: [],
      clientSignatureBase64: "",
      housePlanJson: "",
      updatedAt: updated,
    })
  );

  // Reject ghost fields and immutable createdAt overwrite
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("projects").doc("proj_2").set({
      id: "proj_2",
      userId: ALICE_UID,
      localId: 2,
      name: "Ghost Field Test",
      quotedBidAmount: "",
      items: [],
      expenses: [],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("projects").doc("proj_1").update({
      createdAt: updated,
      updatedAt: updated,
    })
  );

  // Reject oversized clientName or invalid list type
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("projects").doc("proj_bad").set({
      userId: ALICE_UID,
      localId: 4,
      name: "Bad Types",
      quotedBidAmount: "",
      items: [],
      expenses: [],
      safetySignOffs: "not-a-list",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("projects").doc("proj_future").set({
      userId: ALICE_UID,
      localId: 3,
      name: "Future Time",
      quotedBidAmount: "",
      items: [],
      expenses: [],
      createdAt: new Date(Date.now() + 60000),
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("projects").doc("proj_1").delete()
  );
});

test("Owner can create, list, and update CloudCutSheet; cross-user access is denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 8000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cutSheets").doc("sheet_10").set({
      userId: ALICE_UID,
      localId: 10,
      title: "Kitchen Cupboard Install (L-Shape Corner)",
      sourceTool: "Kitchen Cupboard Install Planner",
      material: "36\" Upper Cupboards + 54\" Ledger",
      instructions: "Anchor 1x4 temp ledger at 54 inches off floor.",
      cuts: [
        { id: 1, label: "Temp Ledger", length: "12 ft", qty: 2, angle: "90° Square", note: "Hit studs", done: false },
      ],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cutSheets").orderBy("updatedAt", "desc").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cutSheets").doc("sheet_10").update({
      title: "Kitchen Cupboard Install (U-Shape)",
      sourceTool: "Kitchen Cupboard Install Planner",
      material: "36\" Upper Cupboards + 54\" Ledger",
      instructions: "Updated ledger length.",
      cuts: [
        { id: 1, label: "Temp Ledger", length: "16 ft", qty: 2, angle: "90° Square", note: "Hit studs", done: true },
      ],
      updatedAt: updated,
    })
  );

  // Cross-user isolation checks
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cutSheets").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cutSheets").doc("sheet_10").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("cutSheets").doc("sheet_10").update({
      title: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("projects").get());
});
