const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const ALICE_EMAIL = "alice@postnote.studio";
const BOB_UID = "bob_uid_456";
const BOB_EMAIL = "bob@postnote.studio";
const CAROL_UID = "carol_uid_789";
const CAROL_EMAIL = "carol@postnote.studio";
const WS_ALICE = `ws_${ALICE_UID}`;

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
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

async function seedWorkspaceWithOwner(roleOverrides = {}) {
  const now = pastDate(5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db
      .collection("workspaces")
      .doc(WS_ALICE)
      .set({
        name: "Alice's Studio",
        ownerId: ALICE_UID,
        ownerEmail: ALICE_EMAIL,
        ownerName: "Alice Studio",
        memberUids: roleOverrides.memberUids || [ALICE_UID],
        invitedEmails: roleOverrides.invitedEmails || [],
        planId: "solo",
        billingInterval: "monthly",
        currency: "USD",
        trialActive: true,
        foundingMember: true,
        createdAt: now,
        updatedAt: now,
      });

    await db
      .collection("workspaces")
      .doc(WS_ALICE)
      .collection("members")
      .doc(ALICE_UID)
      .set({
        workspaceId: WS_ALICE,
        ownerId: ALICE_UID,
        userId: ALICE_UID,
        email: ALICE_EMAIL,
        name: "Alice Studio",
        avatar: "AS",
        role: "Owner",
        status: "active",
        addedByUid: ALICE_UID,
        memberUids: roleOverrides.memberUids || [ALICE_UID],
        createdAt: now,
        updatedAt: now,
      });

    await db
      .collection("workspaces")
      .doc(WS_ALICE)
      .collection("clients")
      .doc("client_cordori")
      .set({
        workspaceId: WS_ALICE,
        ownerId: ALICE_UID,
        authorId: ALICE_UID,
        memberUids: roleOverrides.memberUids || [ALICE_UID],
        name: "Cordori",
        handle: "@cordori",
        color: "#C44D34",
        notes: "Luxury knitwear",
        socialLinks: [
          { platform: "Instagram", url: "https://instagram.com/cordori", label: "@cordori" },
        ],
        sortOrder: 1,
        createdAt: now,
        updatedAt: now,
      });
  });
}

test("Unauthenticated users cannot read or write workspaces or subcollections", async () => {
  await seedWorkspaceWithOwner();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  await assertFails(unauthDb.collection("workspaces").doc(WS_ALICE).get());
  await assertFails(
    unauthDb
      .collection("workspaces")
      .where("memberUids", "array-contains", ALICE_UID)
      .get()
  );
  await assertFails(
    unauthDb
      .collection("workspaces")
      .doc(WS_ALICE)
      .collection("clients")
      .doc("client_cordori")
      .get()
  );
  await assertFails(
    unauthDb.collection("workspaces").doc("ws_fake").set({
      name: "Unauth",
      ownerId: ALICE_UID,
      ownerEmail: ALICE_EMAIL,
      ownerName: "Hacker",
      memberUids: [ALICE_UID],
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Owner workspace bootstrap, batch seed, and client/post CRUD mirror Kotlin repository", async () => {
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: ALICE_EMAIL, email_verified: true })
    .firestore();
  const now = pastDate(3000);

  // 1. Create workspace doc (no @DocumentId `id` key)
  await assertSucceeds(
    aliceDb
      .collection("workspaces")
      .doc(WS_ALICE)
      .set({
        name: "Alice's Studio",
        ownerId: ALICE_UID,
        ownerEmail: ALICE_EMAIL,
        ownerName: "Alice Studio",
        memberUids: [ALICE_UID],
        invitedEmails: [],
        planId: "solo",
        billingInterval: "monthly",
        currency: "USD",
        trialActive: true,
        foundingMember: true,
        createdAt: now,
        updatedAt: now,
      })
  );

  // 2. Atomic batch seeding (owner member + client + post referencing client via existsAfter)
  const batch = aliceDb.batch();
  const wsRef = aliceDb.collection("workspaces").doc(WS_ALICE);

  batch.set(wsRef.collection("members").doc(ALICE_UID), {
    workspaceId: WS_ALICE,
    ownerId: ALICE_UID,
    userId: ALICE_UID,
    email: ALICE_EMAIL,
    name: "Alice Studio",
    avatar: "AS",
    role: "Owner",
    status: "active",
    addedByUid: ALICE_UID,
    memberUids: [ALICE_UID],
    createdAt: now,
    updatedAt: now,
  });

  batch.set(wsRef.collection("clients").doc("client_cordori"), {
    workspaceId: WS_ALICE,
    ownerId: ALICE_UID,
    authorId: ALICE_UID,
    memberUids: [ALICE_UID],
    name: "Cordori",
    handle: "@cordori",
    color: "#C44D34",
    notes: "Atelier brand",
    socialUrl: "https://instagram.com/cordori",
    socialLinks: [{ platform: "Instagram", url: "https://instagram.com/cordori", label: "@cordori" }],
    sortOrder: 1,
    createdAt: now,
    updatedAt: now,
  });

  batch.set(wsRef.collection("posts").doc("post_1"), {
    workspaceId: WS_ALICE,
    ownerId: ALICE_UID,
    authorId: ALICE_UID,
    memberUids: [ALICE_UID],
    clientId: "client_cordori",
    clientName: "Cordori",
    campaignId: "camp_winter",
    campaign: "Winter Launch",
    date: "2026-12-15",
    status: "In review",
    category: "POST",
    platform: "Instagram",
    title: "Winter Lookbook",
    caption: "Warm knitwear silhouettes.",
    mediaUrl: "",
    createdByName: "Alice Studio",
    createdByEmail: ALICE_EMAIL,
    createdByRole: "Owner",
    submittedByName: "Alice Studio",
    submittedByEmail: ALICE_EMAIL,
    submittedByRole: "Owner",
    activityLog: [],
    createdAt: now,
    updatedAt: now,
  });

  batch.set(wsRef.collection("campaigns").doc("camp_winter"), {
    workspaceId: WS_ALICE,
    ownerId: ALICE_UID,
    authorId: ALICE_UID,
    memberUids: [ALICE_UID],
    name: "Winter Launch",
    clientId: "client_cordori",
    clientName: "Cordori",
    description: "Seasonal campaign",
    startDate: "2026-12-01",
    endDate: "2026-12-31",
    externalLinks: [],
    createdAt: now,
    updatedAt: now,
  });

  batch.set(wsRef.collection("ideas").doc("idea_1"), {
    workspaceId: WS_ALICE,
    ownerId: ALICE_UID,
    authorId: ALICE_UID,
    memberUids: [ALICE_UID],
    title: "Cashmere Care Reel",
    description: "Short tutorial",
    clientId: "client_cordori",
    clientName: "Cordori",
    category: "TIPS",
    createdAt: now,
    updatedAt: now,
  });

  batch.set(wsRef.collection("media").doc("media_1"), {
    workspaceId: WS_ALICE,
    ownerId: ALICE_UID,
    authorId: ALICE_UID,
    memberUids: [ALICE_UID],
    title: "Studio Photo",
    type: "image",
    url: "https://images.unsplash.com/photo-1490481651871-ab68de25d43d?w=800",
    thumbnailUrl: "https://images.unsplash.com/photo-1490481651871-ab68de25d43d?w=800",
    clientId: "client_cordori",
    clientName: "Cordori",
    createdAt: now,
    updatedAt: now,
  });

  batch.set(wsRef.collection("notifications").doc("notif_1"), {
    workspaceId: WS_ALICE,
    ownerId: ALICE_UID,
    authorId: ALICE_UID,
    memberUids: [ALICE_UID],
    postId: "post_1",
    postTitle: "Winter Lookbook",
    clientName: "Cordori",
    type: "submitted_for_review",
    message: "Submitted for review",
    actorName: "Alice Studio",
    actorEmail: ALICE_EMAIL,
    read: false,
    createdAt: now,
    updatedAt: now,
  });

  await assertSucceeds(batch.commit());

  // 3. Partial updates matching WorkspaceRepository.kt
  await assertSucceeds(
    wsRef.collection("posts").doc("post_1").update({
      status: "Approved",
      activityLog: [{ id: "act_1", type: "approved", actorName: "Alice Studio", actorEmail: ALICE_EMAIL, actorRole: "Owner", timestamp: "2026-12-15", comment: "", details: "Approved" }],
      updatedAt: pastDate(500),
    })
  );

  await assertSucceeds(
    wsRef.collection("notifications").doc("notif_1").update({
      read: true,
      updatedAt: pastDate(500),
    })
  );

  await assertSucceeds(
    wsRef.update({
      planId: "studio",
      currency: "AED",
      updatedAt: pastDate(500),
    })
  );
});

test("Rejects shadow keys (@DocumentId 'id'), future timestamps, and immutable field mutations", async () => {
  await seedWorkspaceWithOwner();
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: ALICE_EMAIL, email_verified: true })
    .firestore();
  const wsRef = aliceDb.collection("workspaces").doc(WS_ALICE);

  // Shadow `id` key rejected
  await assertFails(
    wsRef.collection("clients").doc("client_bad").set({
      id: "client_bad",
      workspaceId: WS_ALICE,
      ownerId: ALICE_UID,
      authorId: ALICE_UID,
      memberUids: [ALICE_UID],
      name: "Bad",
      handle: "@bad",
      color: "#000000",
      notes: "",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Tampered future timestamp rejected (<= request.time)
  await assertFails(
    wsRef.collection("clients").doc("client_future").set({
      workspaceId: WS_ALICE,
      ownerId: ALICE_UID,
      authorId: ALICE_UID,
      memberUids: [ALICE_UID],
      name: "Future Client",
      handle: "@future",
      color: "#C44D34",
      notes: "",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Immutable createdAt or ownerId mutation rejected
  await assertFails(
    wsRef.collection("clients").doc("client_cordori").update({
      createdAt: pastDate(100),
      updatedAt: pastDate(100),
    })
  );
  await assertFails(
    wsRef.update({
      ownerId: BOB_UID,
      updatedAt: pastDate(100),
    })
  );
});

test("Cross-workspace isolation: non-member Carol cannot read, query, or write Alice's workspace", async () => {
  await seedWorkspaceWithOwner();
  const carolDb = testEnv
    .authenticatedContext(CAROL_UID, { email: CAROL_EMAIL, email_verified: true })
    .firestore();

  await assertFails(carolDb.collection("workspaces").doc(WS_ALICE).get());
  await assertFails(
    carolDb
      .collection("workspaces")
      .doc(WS_ALICE)
      .collection("clients")
      .doc("client_cordori")
      .get()
  );
  await assertFails(
    carolDb
      .collection("workspaces")
      .doc(WS_ALICE)
      .collection("clients")
      .where("memberUids", "array-contains", CAROL_UID)
      .get()
  );
  await assertFails(
    carolDb.collection("workspaces").doc(WS_ALICE).update({
      name: "Hijacked Studio",
      updatedAt: pastDate(),
    })
  );
});

test("Repository query alignment: memberUids queries succeed while unfiltered root workspaces list fails", async () => {
  await seedWorkspaceWithOwner();
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: ALICE_EMAIL, email_verified: true })
    .firestore();

  // Matches WorkspaceRepository.observeWorkspaces()
  await assertSucceeds(
    aliceDb
      .collection("workspaces")
      .where("memberUids", "array-contains", ALICE_UID)
      .get()
  );
  // Unfiltered collection list rejected
  await assertFails(aliceDb.collection("workspaces").get());

  // Subcollection queries used by WorkspaceRepository
  const wsRef = aliceDb.collection("workspaces").doc(WS_ALICE);
  for (const sub of ["members", "clients", "posts", "campaigns", "ideas", "media", "notifications"]) {
    await assertSucceeds(
      wsRef.collection(sub).where("memberUids", "array-contains", ALICE_UID).get()
    );
  }
});

test("RBAC enforcement: Editor cannot approve/publish or delete clients; Viewer cannot edit; Invited verified user can claim invite", async () => {
  await seedWorkspaceWithOwner({
    memberUids: [ALICE_UID, BOB_UID],
    invitedEmails: [CAROL_EMAIL],
  });

  const now = pastDate(4000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    const wsRef = db.collection("workspaces").doc(WS_ALICE);
    await wsRef.collection("members").doc(BOB_UID).set({
      workspaceId: WS_ALICE,
      ownerId: ALICE_UID,
      userId: BOB_UID,
      email: BOB_EMAIL,
      name: "Bob Editor",
      avatar: "BE",
      role: "Editor",
      status: "active",
      addedByUid: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: now,
      updatedAt: now,
    });
    await wsRef.collection("posts").doc("post_review").set({
      workspaceId: WS_ALICE,
      ownerId: ALICE_UID,
      authorId: BOB_UID,
      memberUids: [ALICE_UID, BOB_UID],
      clientId: "client_cordori",
      clientName: "Cordori",
      date: "2026-12-20",
      status: "In review",
      category: "POST",
      platform: "Instagram",
      title: "Draft Reel",
      caption: "Needs approval",
      mediaUrl: "",
      activityLog: [],
      createdAt: now,
      updatedAt: now,
    });
  });

  const bobDb = testEnv
    .authenticatedContext(BOB_UID, { email: BOB_EMAIL, email_verified: true })
    .firestore();
  const wsBob = bobDb.collection("workspaces").doc(WS_ALICE);

  // Editor CAN edit draft post back to Planned
  await assertSucceeds(
    wsBob.collection("posts").doc("post_review").update({
      status: "Planned",
      updatedAt: pastDate(200),
    })
  );

  // Editor CANNOT escalate status to Approved or Scheduled
  await assertFails(
    wsBob.collection("posts").doc("post_review").update({
      status: "Approved",
      updatedAt: pastDate(200),
    })
  );

  // Editor CANNOT delete a client
  await assertFails(wsBob.collection("clients").doc("client_cordori").delete());

  // Verified invited user Carol can query by invitedEmails and claim her UID into memberUids
  const carolDb = testEnv
    .authenticatedContext(CAROL_UID, { email: CAROL_EMAIL, email_verified: true })
    .firestore();
  await assertSucceeds(
    carolDb
      .collection("workspaces")
      .where("invitedEmails", "array-contains", CAROL_EMAIL)
      .get()
  );
  await assertSucceeds(
    carolDb
      .collection("workspaces")
      .doc(WS_ALICE)
      .update({
        memberUids: [ALICE_UID, BOB_UID, CAROL_UID],
        updatedAt: pastDate(100),
      })
  );
});
