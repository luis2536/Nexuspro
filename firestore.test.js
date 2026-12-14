import { describe, it, before, after, beforeEach } from "node:test";
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { createRequire } from "node:module";

const require = createRequire(import.meta.url);
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("/usr/local/lib/node_modules/@firebase/rules-unit-testing");
const {
  doc,
  getDoc,
  setDoc,
  updateDoc,
  deleteDoc,
  collection,
  getDocs,
  serverTimestamp,
  Timestamp,
} = require("/usr/local/lib/node_modules/@firebase/rules-unit-testing/node_modules/firebase/firestore");

const PROJECT_ID = "demo-nexusops-test";
const RULES_PATH = "firestore.rules";

let testEnv;

function validUserProfile(uid, overrides = {}) {
  return {
    uid,
    email: "alcalde@nexusops.ve",
    displayName: "Carlos Mendoza",
    photoUrl: "",
    companyName: "Alcaldía de Chacao",
    roleLabel: "Alcalde / Gobernador",
    nicheCode: "RESTAURANT",
    activeGovLevel: "ALCALDE",
    activeStateId: "miranda",
    activeMunicipalityId: "chacao",
    exchangeRateBs: 45.5,
    proLicensed: false,
    licenseCode: "",
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
    ...overrides,
  };
}

function validSector(overrides = {}) {
  return {
    zoneCode: "SEC-01",
    name: "Casco Central",
    lat: 10.4958,
    lng: -66.8535,
    supervisorName: "Ing. Marcos Villalobos",
    totalWorkers: 19,
    activeWorkersNow: 16,
    wasteStatus: "EN_RUTA",
    wasteProgressPct: 75,
    householdsCensused: 420,
    activeWorksCount: 3,
    openFaultsCount: 1,
    latestReportTitle: "Operativo en curso",
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
    ...overrides,
  };
}

function validTask(overrides = {}) {
  return {
    category: "OBRA",
    sectorId: "sec_01",
    sectorName: "Casco Central",
    title: "Bacheo Av. Francisco de Miranda",
    description: "Reparación vial preventiva",
    priority: "ALTA",
    status: "EN_PROGRESO",
    progressPct: 45,
    budgetUsd: 1200.0,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
    ...overrides,
  };
}

function validTransaction(overrides = {}) {
  return {
    ticketNumber: "#NX-105",
    nicheCode: "RESTAURANT",
    customerName: "María Rojas",
    totalUsd: 18.5,
    totalBs: 841.75,
    exchangeRate: 45.5,
    paymentSummary: "Pago Móvil Ref 987654",
    createdAt: serverTimestamp(),
    ...overrides,
  };
}

function validCampaign(overrides = {}) {
  return {
    nicheCode: "RESTAURANT",
    title: "Promo 2x1 Fin de Semana",
    message: "Pide por Pago Móvil y recibe delivery gratis",
    discountBadge: "2x1",
    targetNetwork: "Instagram",
    activeCampaign: true,
    sharesCount: 4,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
    ...overrides,
  };
}

function validAiLog(overrides = {}) {
  return {
    mode: "CHAT",
    modelName: "gemini-3.8-flash",
    prompt: "Resume el estado del aseo en Chacao",
    responsePreview: "Cobertura del 75% en Casco Central.",
    createdAt: serverTimestamp(),
    ...overrides,
  };
}

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules: readFileSync(RULES_PATH, "utf8"),
      host: "127.0.0.1",
      port: 8085,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

describe("Nexus Ops Pro Firestore Security Rules", () => {
  it("denies all unauthenticated reads and writes", async () => {
    const unauthDb = testEnv.unauthenticatedContext().firestore();
    await assertFails(getDoc(doc(unauthDb, "users", "user_1")));
    await assertFails(setDoc(doc(unauthDb, "users", "user_1"), validUserProfile("user_1")));
    await assertFails(getDocs(collection(unauthDb, "users", "user_1", "sectors")));
    await assertFails(getDoc(doc(unauthDb, "unknown", "doc1")));
  });

  it("allows owner to create, read, and update their profile while blocking privilege/field abuses", async () => {
    const ownerDb = testEnv.authenticatedContext("user_1", { email: "alcalde@nexusops.ve", email_verified: true }).firestore();
    const otherDb = testEnv.authenticatedContext("user_2", { email: "other@nexusops.ve", email_verified: true }).firestore();

    // Reject @DocumentId 'id' injected field
    await assertFails(setDoc(doc(ownerDb, "users", "user_1"), validUserProfile("user_1", { id: "user_1" })));

    // Reject mismatched uid
    await assertFails(setDoc(doc(ownerDb, "users", "user_1"), validUserProfile("user_2")));

    // Reject future timestamp
    const futureTs = Timestamp.fromMillis(Date.now() + 3600 * 1000);
    await assertFails(setDoc(doc(ownerDb, "users", "user_1"), validUserProfile("user_1", { createdAt: futureTs })));

    // Reject invalid nicheCode enum
    await assertFails(setDoc(doc(ownerDb, "users", "user_1"), validUserProfile("user_1", { nicheCode: "CRYPTO_MINING" })));

    // Valid create
    await assertSucceeds(setDoc(doc(ownerDb, "users", "user_1"), validUserProfile("user_1")));

    // Cross-user read & write blocked
    await assertFails(getDoc(doc(otherDb, "users", "user_1")));
    await assertFails(updateDoc(doc(otherDb, "users", "user_1"), { displayName: "Hacker", updatedAt: serverTimestamp() }));

    // Mutating createdAt blocked
    await assertFails(updateDoc(doc(ownerDb, "users", "user_1"), {
      createdAt: Timestamp.fromMillis(1000),
      updatedAt: serverTimestamp(),
    }));

    // Valid update
    await assertSucceeds(updateDoc(doc(ownerDb, "users", "user_1"), {
      proLicensed: true,
      licenseCode: "25813887",
      updatedAt: serverTimestamp(),
    }));

    // Owner cannot self-delete profile
    await assertFails(deleteDoc(doc(ownerDb, "users", "user_1")));
  });

  it("protects sectors, tasks, transactions, campaigns, and aiLogs per user", async () => {
    const u1 = testEnv.authenticatedContext("u1", { email: "u1@test.com", email_verified: true }).firestore();
    const u2 = testEnv.authenticatedContext("u2", { email: "u2@test.com", email_verified: true }).firestore();

    // Sectors CRUD
    await assertSucceeds(setDoc(doc(u1, "users", "u1", "sectors", "sec_01"), validSector()));
    await assertFails(setDoc(doc(u1, "users", "u1", "sectors", "sec_bad"), validSector({ wasteProgressPct: 120 })));
    await assertFails(getDoc(doc(u2, "users", "u1", "sectors", "sec_01")));
    await assertSucceeds(updateDoc(doc(u1, "users", "u1", "sectors", "sec_01"), {
      wasteProgressPct: 95,
      wasteStatus: "COMPLETADO",
      updatedAt: serverTimestamp(),
    }));

    // Tasks CRUD
    await assertSucceeds(setDoc(doc(u1, "users", "u1", "tasks", "tsk_01"), validTask()));
    await assertFails(setDoc(doc(u1, "users", "u1", "tasks", "tsk_bad"), validTask({ category: "INVALID" })));
    await assertFails(setDoc(doc(u2, "users", "u1", "tasks", "tsk_02"), validTask()));

    // Transactions create-only (immutable audit log for non-admin)
    await assertSucceeds(setDoc(doc(u1, "users", "u1", "transactions", "tx_01"), validTransaction()));
    await assertFails(updateDoc(doc(u1, "users", "u1", "transactions", "tx_01"), { totalUsd: 0.01 }));
    await assertFails(deleteDoc(doc(u1, "users", "u1", "transactions", "tx_01")));

    // Campaigns CRUD
    await assertSucceeds(setDoc(doc(u1, "users", "u1", "campaigns", "camp_01"), validCampaign()));
    await assertFails(setDoc(doc(u1, "users", "u1", "campaigns", "camp_bad"), validCampaign({ activeCampaign: "yes" })));

    // AI logs create + delete
    await assertSucceeds(setDoc(doc(u1, "users", "u1", "aiLogs", "log_01"), validAiLog()));
    await assertFails(setDoc(doc(u1, "users", "u1", "aiLogs", "log_bad"), validAiLog({ mode: "VIDEO" })));
    await assertSucceeds(deleteDoc(doc(u1, "users", "u1", "aiLogs", "log_01")));
  });

  it("enforces email_verified == true on bootstrapped admin override", async () => {
    const u1 = testEnv.authenticatedContext("u1", { email: "u1@test.com", email_verified: true }).firestore();
    await assertSucceeds(setDoc(doc(u1, "users", "u1"), validUserProfile("u1")));

    const spoofedAdmin = testEnv.authenticatedContext("spoof", {
      email: "ramossilvaluisgerardo@gmail.com",
      email_verified: false,
    }).firestore();
    await assertFails(getDoc(doc(spoofedAdmin, "users", "u1")));
    await assertFails(getDocs(collection(spoofedAdmin, "users")));

    const verifiedAdmin = testEnv.authenticatedContext("admin_uid", {
      email: "ramossilvaluisgerardo@gmail.com",
      email_verified: true,
    }).firestore();
    await assertSucceeds(getDoc(doc(verifiedAdmin, "users", "u1")));
    await assertSucceeds(deleteDoc(doc(verifiedAdmin, "users", "u1")));
  });
});
