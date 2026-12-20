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
const ADMIN_EMAIL = "adilpashaa066@gmail.com";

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("schemes").get());
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("inquiries").get());
  await assertFails(db.collection("experts").get());
});

test("Citizen profile create, partial update, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Ramesh Gowda",
      email: "ramesh@example.com",
      age: 38,
      gender: "male",
      occupation: "farmer",
      state: "Karnataka",
      district: "Mandya",
      preferredLanguage: "kn",
      selectedCategory: "farmer",
      profileComplete: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid partial update preserving userId and createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedCategory: "business",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / role escalation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ fullName: "Hijack" }));
  await assertFails(aliceDb.collection("users").get());
});

test("Saved schemes and chat messages subcollections isolated per user", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedSchemes").doc("pmkisan").set({
      schemeId: "pmkisan",
      category: "farmer",
      title: "PM-KISAN Samman Nidhi",
      officialUrl: "https://pmkisan.gov.in",
      savedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("savedSchemes").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("savedSchemes").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chatMessages").doc("msg_1").set({
      category: "farmer",
      role: "user",
      text: "How to apply for PMKSY?",
      language: "en",
      createdAt: now,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("chatMessages").get());
});

test("Citizen inquiries enforce ownership, filtered queries, and admin reply approval", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext("admin_1", { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const unverifiedAdminDb = testEnv.authenticatedContext("spoof_1", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("inquiries").doc("inq_1").set({
      userId: ALICE_UID,
      userName: "Ramesh Gowda",
      category: "farmer",
      question: "What documents are needed for PM-KISAN?",
      status: "open",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered query matching Kotlin repository succeeds; unfiltered fails
  await assertSucceeds(aliceDb.collection("inquiries").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("inquiries").get());

  // Spoofed unverified admin email denied
  await assertFails(unverifiedAdminDb.collection("inquiries").get());
  await assertFails(
    unverifiedAdminDb.collection("inquiries").doc("inq_1").update({
      approvedReply: "Fake reply",
      status: "replied",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Verified admin can list and approve reply
  await assertSucceeds(adminDb.collection("inquiries").get());
  await assertSucceeds(
    adminDb.collection("inquiries").doc("inq_1").update({
      draftReply: "Aadhaar, land RTC, bank passbook.",
      approvedReply: "Please keep Aadhaar, land RTC, and bank passbook ready.",
      status: "replied",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Schemes, experts, notifications, updates and audit logs enforce admin write gate", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext("admin_1", { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    adminDb.collection("schemes").doc("pmkisan").set({
      category: "farmer",
      subCategory: "Crop Subsidies",
      title: "PM-KISAN Samman Nidhi",
      department: "Ministry of Agriculture & Farmers Welfare",
      description: "Income support to eligible landholding farmer families.",
      eligibility: "Eligible landholding farmer families.",
      benefits: "Direct Benefit Transfer per official scheme rules.",
      officialUrl: "https://pmkisan.gov.in",
      sourceDomain: "pmkisan.gov.in",
      status: "open",
      lastVerifiedDate: "2026-12-20",
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("schemes").get());
  await assertFails(
    aliceDb.collection("schemes").doc("fake").set({
      category: "farmer",
      subCategory: "Fake",
      title: "Fake",
      department: "Fake",
      description: "Fake",
      eligibility: "Fake",
      benefits: "Fake",
      officialUrl: "https://example.com",
      sourceDomain: "example.com",
      status: "open",
      lastVerifiedDate: "2026-12-20",
      updatedAt: now,
    })
  );

  // Admin AI update approval queue
  await assertFails(aliceDb.collection("schemeUpdates").get());
  await assertSucceeds(
    adminDb.collection("schemeUpdates").doc("upd_1").set({
      category: "farmer",
      schemeTitle: "PM-KISAN",
      summary: "New e-KYC verification advisory detected.",
      status: "pending",
      createdBy: "admin_1",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("schemeUpdates").doc("upd_1").update({
      status: "approved",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Audit logs immutable
  await assertSucceeds(
    adminDb.collection("auditLogs").doc("log_1").set({
      actorUid: "admin_1",
      actorEmail: ADMIN_EMAIL,
      action: "APPROVE_UPDATE",
      target: "upd_1",
      createdAt: now,
    })
  );
  await assertFails(adminDb.collection("auditLogs").doc("log_1").update({ action: "TAMPERED" }));
  await assertFails(adminDb.collection("auditLogs").doc("log_1").delete());
});
