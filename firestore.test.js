const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID_1 = "7aFXbgvVxbXXusy6vRWcnl1otSa2";
const ADMIN_UID_2 = "VWxKPykS4jQfQvgYxhnxy9n8ciu1";
const ADMIN_EMAIL_1 = "arias.francisco.cv@gmail.com";
const ALICE_UID = "alice_client_123";
const BOB_UID = "bob_client_456";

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

// --- 1. Unauthenticated Denials ---
test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("cupones").where("activo", "==", true).get());
  await assertFails(unauthDb.collection("solicitudes").get());
  await assertFails(unauthDb.collection("configuracion").doc("whatsapp").get());
  await assertFails(
    unauthDb.collection("cupones").doc("c1").set({
      titulo: "Hack",
      descuento: "99%",
      codigo: "HACK",
      imagenUrl: "",
      activo: true,
      fechaCreacion: new Date(Date.now() - 1000),
    })
  );
});

// --- 2. cupones (Shared FMS Taller / Cliente Schema) ---
test("Admin can create, update, and delete cupones with exact schema", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID_1).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    adminDb.collection("cupones").doc("cupon_fms15").set({
      titulo: "15% en Servicio Mayor",
      descuento: "15%",
      codigo: "FMS15",
      imagenUrl: "",
      activo: true,
      fechaCreacion: created,
      fechaVencimiento: "31 dic 2026",
    })
  );

  // Also allow Timestamp for fechaVencimiento
  await assertSucceeds(
    adminDb.collection("cupones").doc("cupon_ts").set({
      titulo: "Alineación Gratis",
      descuento: "100%",
      codigo: "FREEALIN",
      imagenUrl: "https://example.com/banner.jpg",
      activo: false,
      fechaCreacion: created,
      fechaVencimiento: new Date(Date.now() + 86400000),
    })
  );

  // Partial update preserves fechaCreacion
  await assertSucceeds(
    adminDb.collection("cupones").doc("cupon_fms15").update({
      titulo: "20% en Servicio Mayor",
      descuento: "20%",
      activo: false,
    })
  );

  // Reject mutating immutable fechaCreacion
  await assertFails(
    adminDb.collection("cupones").doc("cupon_fms15").update({
      fechaCreacion: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    adminDb.collection("cupones").doc("cupon_ghost").set({
      titulo: "Ghost",
      descuento: "10%",
      codigo: "GHOST",
      imagenUrl: "",
      activo: true,
      fechaCreacion: created,
      extraField: "nope",
    })
  );

  // Reject future fechaCreacion
  await assertFails(
    adminDb.collection("cupones").doc("cupon_future").set({
      titulo: "Future",
      descuento: "10%",
      codigo: "FUT",
      imagenUrl: "",
      activo: true,
      fechaCreacion: new Date(Date.now() + 60000),
    })
  );

  await assertSucceeds(adminDb.collection("cupones").doc("cupon_fms15").delete());
});

test("Verified second admin UID and verified email work; spoofed unverified email is denied", async () => {
  const admin2Db = testEnv.authenticatedContext(ADMIN_UID_2).firestore();
  const verifiedEmailAdminDb = testEnv
    .authenticatedContext("other_uid_same_email", {
      email: ADMIN_EMAIL_1,
      email_verified: true,
    })
    .firestore();
  const spoofedDb = testEnv
    .authenticatedContext("attacker_uid", {
      email: ADMIN_EMAIL_1,
      email_verified: false,
    })
    .firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    admin2Db.collection("cupones").doc("c_admin2").set({
      titulo: "Promo Admin 2",
      descuento: "10%",
      codigo: "ADM2",
      imagenUrl: "",
      activo: true,
      fechaCreacion: created,
    })
  );

  await assertSucceeds(
    verifiedEmailAdminDb.collection("cupones").doc("c_email").set({
      titulo: "Promo Verified",
      descuento: "10%",
      codigo: "VER",
      imagenUrl: "",
      activo: true,
      fechaCreacion: created,
    })
  );

  await assertFails(
    spoofedDb.collection("cupones").doc("c_spoof").set({
      titulo: "Spoof",
      descuento: "90%",
      codigo: "SPOOF",
      imagenUrl: "",
      activo: true,
      fechaCreacion: created,
    })
  );
});

test("Client can list active cupones only and cannot read inactive or write cupones", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    const created = new Date(Date.now() - 5000);
    await db.collection("cupones").doc("active_1").set({
      titulo: "Activo",
      descuento: "15%",
      codigo: "ACT15",
      imagenUrl: "",
      activo: true,
      fechaCreacion: created,
    });
    await db.collection("cupones").doc("inactive_1").set({
      titulo: "Oculto",
      descuento: "50%",
      codigo: "HID50",
      imagenUrl: "",
      activo: false,
      fechaCreacion: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  // Exact query from CuponesRepository.observeCuponesActivos()
  await assertSucceeds(aliceDb.collection("cupones").where("activo", "==", true).get());
  await assertSucceeds(aliceDb.collection("cupones").doc("active_1").get());

  // Unfiltered query and inactive doc read must fail for non-admin
  await assertFails(aliceDb.collection("cupones").get());
  await assertFails(aliceDb.collection("cupones").doc("inactive_1").get());

  // Client cannot write cupones
  await assertFails(
    aliceDb.collection("cupones").doc("active_1").update({ titulo: "Hackeado" })
  );
  await assertFails(aliceDb.collection("cupones").doc("active_1").delete());
});

// --- 3. solicitudes (Ownership Isolation & Validation) ---
test("Client creates own cotizacion and diagnostico solicitudes; cross-user access denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID_1).firestore();
  const created = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("solicitudes").doc("FMS-123456").set({
      userId: ALICE_UID,
      folio: "FMS-123456",
      tipo: "cotizacion",
      cliente: "Alice Pérez",
      telefono: "4421234567",
      vehiculo: "SUV Nissan X-Trail 2024",
      items: [{ cat: "Frenos", pieza: "Balatas", nivel: "Delantero", notas: "" }],
      fecha: "2026-12-22 14:00:00",
      timestamp: Date.now(),
      createdAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("solicitudes").doc("FMS-DX-654321").set({
      userId: ALICE_UID,
      folio: "FMS-DX-654321",
      tipo: "diagnostico",
      cliente: "Alice Pérez",
      telefono: "4421234567",
      vehiculo: "SUV Nissan X-Trail 2024",
      sistemaAfectado: "Motor",
      cuandoOcurre: "Al encender en frío",
      descripcion: "Ruido metálico breve",
      fecha: "2026-12-22 14:05:00",
      timestamp: Date.now(),
      createdAt: created,
    })
  );

  // Reject mismatched folio vs docId
  await assertFails(
    aliceDb.collection("solicitudes").doc("FMS-999999").set({
      userId: ALICE_UID,
      folio: "FMS-WRONG",
      tipo: "cotizacion",
      cliente: "Alice",
      telefono: "4421234567",
      vehiculo: "Auto",
      fecha: "2026-12-22 14:00:00",
      timestamp: Date.now(),
      createdAt: created,
    })
  );

  // Reject cross-user read & unfiltered list
  await assertFails(bobDb.collection("solicitudes").doc("FMS-123456").get());
  await assertFails(bobDb.collection("solicitudes").get());
  await assertSucceeds(
    aliceDb.collection("solicitudes").where("userId", "==", ALICE_UID).get()
  );

  // Reject non-admin update/delete
  await assertFails(
    aliceDb.collection("solicitudes").doc("FMS-123456").update({ cliente: "Changed" })
  );
  await assertFails(aliceDb.collection("solicitudes").doc("FMS-123456").delete());

  // Admin can read list and update allowed fields
  await assertSucceeds(adminDb.collection("solicitudes").get());
  await assertSucceeds(
    adminDb.collection("solicitudes").doc("FMS-123456").update({ cliente: "Alice M. Pérez" })
  );
});

// --- 4. configuracion ---
test("Signed-in clients can get configuracion/whatsapp; only admin can list or write", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID_1).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertSucceeds(
    adminDb.collection("configuracion").doc("whatsapp").set({
      numeroActivo: "524420000000",
      nombreActivo: "FMS Matriz",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  await assertSucceeds(aliceDb.collection("configuracion").doc("whatsapp").get());
  await assertFails(aliceDb.collection("configuracion").get());
  await assertFails(
    aliceDb.collection("configuracion").doc("whatsapp").update({ numeroActivo: "529999999999" })
  );
  await assertFails(
    adminDb.collection("configuracion").doc("whatsapp").update({ numeroActivo: "" })
  );
});
