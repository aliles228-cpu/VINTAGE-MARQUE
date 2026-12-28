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

function validMoviePayload(uid, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    userId: uid,
    title: "JAWS",
    releaseYear: "1975",
    retroEditionLabel: "FEATURE PRESENTATION",
    genre: "Thriller",
    rating: "PG",
    runtime: "124 min",
    director: "Steven Spielberg",
    tagline: "Don't go in the water.",
    synopsis: "A giant shark terrorizes Amity Island.",
    posterUrl: "https://is1-ssl.mzstatic.com/image/thumb/Video60/600x900bb.jpg",
    trailerUrl: "https://video-ssl.itunes.apple.com/itunes-assets/jaws.m4v",
    reelCode: "LIST 01",
    createdAt: past,
    updatedAt: past,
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

test("Unauthenticated user cannot read, list, or write customMovies", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("customMovies").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("customMovies").doc("m1").set(
      validMoviePayload(ALICE_UID)
    )
  );
});

test("Owner can create, read, list, update, and delete valid customMovies", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("customMovies");

  // Empty list query succeeds without referencing existing()
  await assertSucceeds(col.get());

  // Full payload with HTTPS poster & trailer URLs
  await assertSucceeds(col.doc("jaws_1975").set(validMoviePayload(ALICE_UID)));

  // Payload omitting optional posterUrl & trailerUrl
  const minimal = validMoviePayload(ALICE_UID, { title: "ALIENS" });
  delete minimal.posterUrl;
  delete minimal.trailerUrl;
  await assertSucceeds(col.doc("aliens_1986").set(minimal));

  // Read & list ordered by createdAt matches Kotlin query
  await assertSucceeds(col.doc("jaws_1975").get());
  await assertSucceeds(col.orderBy("createdAt", "desc").get());

  // Partial update preserves userId & createdAt
  await assertSucceeds(
    col.doc("jaws_1975").update({
      title: "JAWS (1975)",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(col.doc("jaws_1975").delete());
});

test("Cross-user access to another user's customMovies is denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("customMovies")
      .doc("bob_movie")
      .set(validMoviePayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobCol = aliceDb.collection("users").doc(BOB_UID).collection("customMovies");

  await assertFails(bobCol.get());
  await assertFails(bobCol.doc("bob_movie").get());
  await assertFails(bobCol.doc("bob_movie").update({ title: "Hijacked" }));
  await assertFails(bobCol.doc("bob_movie").delete());
  await assertFails(bobCol.doc("spoof").set(validMoviePayload(ALICE_UID)));
});

test("Schema validation rejects ghost fields, @DocumentId id, future timestamps, and non-HTTPS URLs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("customMovies");

  // Unexpected @DocumentId `id` field
  await assertFails(
    col.doc("bad_id_field").set(validMoviePayload(ALICE_UID, { id: "bad_id_field" }))
  );

  // Unexpected ghost field
  await assertFails(
    col.doc("ghost").set(validMoviePayload(ALICE_UID, { isAdmin: true }))
  );

  // Spoofed userId
  await assertFails(
    col.doc("spoof_uid").set(validMoviePayload(BOB_UID))
  );

  // Non-HTTPS URL rejected
  await assertFails(
    col.doc("http_poster").set(validMoviePayload(ALICE_UID, { posterUrl: "http://example.com/p.jpg" }))
  );
  await assertFails(
    col.doc("http_trailer").set(validMoviePayload(ALICE_UID, { trailerUrl: "http://example.com/t.mp4" }))
  );

  // Future timestamp rejected
  await assertFails(
    col.doc("future_ts").set(
      validMoviePayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) })
    )
  );

  // Immutable createdAt mutation rejected
  await assertSucceeds(col.doc("immut_test").set(validMoviePayload(ALICE_UID)));
  await assertFails(
    col.doc("immut_test").update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Empty title rejected
  await assertFails(
    col.doc("empty_title").set(validMoviePayload(ALICE_UID, { title: "" }))
  );

  // Oversized title rejected
  await assertFails(
    col.doc("long_title").set(validMoviePayload(ALICE_UID, { title: "A".repeat(121) }))
  );
});
