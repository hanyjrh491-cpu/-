const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "hr_admin_uid";
const ADMIN_EMAIL = "hanyjrh491@gmail.com";
const MANAGER_UID = "manager_kitchen_uid";
const OTHER_UID = "other_user_uid";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofAdminContext() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("manager_requests").get());
  await assertFails(unauthDb.collection("employees").get());
  await assertFails(unauthDb.collection("hr_records").get());
  await assertFails(
    unauthDb.collection("manager_requests").doc(MANAGER_UID).set({
      uid: MANAGER_UID,
      fullName: "خالد الريمي",
      email: "khaled@example.com",
      branchName: "الفرع الرئيسي",
      departmentName: "قسم الإنتاج والمطبخ",
      status: "PENDING",
      permissions: [],
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Email spoofing with email_verified=false is rejected", async () => {
  const spoofDb = spoofAdminContext().firestore();
  await assertFails(spoofDb.collection("manager_requests").get());
  await assertFails(spoofDb.collection("employees").get());
});

test("Manager registration enforces PENDING + empty permissions and blocks self-escalation", async () => {
  const managerDb = testEnv.authenticatedContext(MANAGER_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Self-approving or assigning permissions on create must fail
  await assertFails(
    managerDb.collection("manager_requests").doc(MANAGER_UID).set({
      uid: MANAGER_UID,
      fullName: "أ. خالد الريمي",
      email: "khaled@example.com",
      branchName: "الفرع الرئيسي",
      departmentName: "قسم الإنتاج والمطبخ",
      status: "APPROVED",
      permissions: ["MANAGE_EMPLOYEES"],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Ghost field injection ("isAdmin") must fail
  await assertFails(
    managerDb.collection("manager_requests").doc(MANAGER_UID).set({
      uid: MANAGER_UID,
      fullName: "أ. خالد الريمي",
      email: "khaled@example.com",
      branchName: "الفرع الرئيسي",
      departmentName: "قسم الإنتاج والمطبخ",
      status: "PENDING",
      permissions: [],
      isAdmin: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid Kotlin-aligned registration payload succeeds
  await assertSucceeds(
    managerDb.collection("manager_requests").doc(MANAGER_UID).set({
      uid: MANAGER_UID,
      fullName: "أ. خالد الريمي",
      email: "khaled@example.com",
      branchName: "الفرع الرئيسي",
      departmentName: "قسم الإنتاج والمطبخ",
      notes: "مسؤول قسم الإنتاج",
      status: "PENDING",
      permissions: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Another user cannot read manager's PII request
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  await assertFails(otherDb.collection("manager_requests").doc(MANAGER_UID).get());
  await assertFails(otherDb.collection("manager_requests").get());

  // Manager cannot approve themselves on update
  await assertFails(
    managerDb.collection("manager_requests").doc(MANAGER_UID).update({
      status: "APPROVED",
      permissions: ["MANAGE_EMPLOYEES"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("HR Admin can list manager requests, approve with permissions, and manage employees", async () => {
  const now = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("manager_requests").doc(MANAGER_UID).set({
      uid: MANAGER_UID,
      fullName: "أ. خالد الريمي",
      email: "khaled@example.com",
      branchName: "الفرع الرئيسي",
      departmentName: "قسم الإنتاج والمطبخ",
      status: "PENDING",
      permissions: [],
      createdAt: now,
      updatedAt: now,
    });
  });

  const hrDb = adminContext().firestore();
  await assertSucceeds(hrDb.collection("manager_requests").get());

  await assertSucceeds(
    hrDb.collection("manager_requests").doc(MANAGER_UID).update({
      status: "APPROVED",
      permissions: ["VIEW_EMPLOYEES", "MANAGE_EMPLOYEES", "MANAGE_ATTENDANCE"],
      reviewedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // HR Admin creates employee
  await assertSucceeds(
    hrDb.collection("employees").doc("emp_01").set({
      fullName: "سالم محمد علي",
      jobTitle: "طاهي رئيسي",
      branchName: "الفرع الرئيسي",
      departmentName: "قسم الإنتاج والمطبخ",
      phone: "0501234567",
      monthlySalary: 4500,
      status: "ACTIVE",
      ownerUid: ADMIN_UID,
      authorizedUids: [ADMIN_UID, MANAGER_UID],
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Approved manager query alignment and cross-department isolation", async () => {
  const now = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("manager_requests").doc(MANAGER_UID).set({
      uid: MANAGER_UID,
      fullName: "أ. خالد الريمي",
      email: "khaled@example.com",
      branchName: "الفرع الرئيسي",
      departmentName: "قسم الإنتاج والمطبخ",
      status: "APPROVED",
      permissions: ["VIEW_EMPLOYEES", "MANAGE_EMPLOYEES", "APPROVE_LEAVES"],
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("employees").doc("emp_kitchen").set({
      fullName: "علي الحداد",
      jobTitle: "مساعد طاهي",
      branchName: "الفرع الرئيسي",
      departmentName: "قسم الإنتاج والمطبخ",
      monthlySalary: 3200,
      status: "ACTIVE",
      ownerUid: ADMIN_UID,
      authorizedUids: [ADMIN_UID, MANAGER_UID],
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("employees").doc("emp_accounting").set({
      fullName: "فهد السالم",
      jobTitle: "محاسب",
      branchName: "الفرع الرئيسي",
      departmentName: "قسم المحاسبة والمالية",
      monthlySalary: 5500,
      status: "ACTIVE",
      ownerUid: ADMIN_UID,
      authorizedUids: [ADMIN_UID],
      createdAt: now,
      updatedAt: now,
    });
  });

  const managerDb = testEnv.authenticatedContext(MANAGER_UID).firestore();

  // Filtered query matching authorizedUids succeeds
  await assertSucceeds(
    managerDb.collection("employees").where("authorizedUids", "array-contains", MANAGER_UID).get()
  );

  // Unfiltered query on top-level employees collection fails for non-admin
  await assertFails(managerDb.collection("employees").get());

  // Cross-department read fails
  await assertFails(managerDb.collection("employees").doc("emp_accounting").get());

  // Manager creating employee in another department fails
  await assertFails(
    managerDb.collection("employees").doc("emp_hack").set({
      fullName: "موظف غير مصرح",
      jobTitle: "محاسب",
      branchName: "الفرع الرئيسي",
      departmentName: "قسم المحاسبة والمالية",
      monthlySalary: 3000,
      status: "ACTIVE",
      ownerUid: MANAGER_UID,
      authorizedUids: [MANAGER_UID],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Manager creating employee in own department succeeds (NO id field)
  await assertSucceeds(
    managerDb.collection("employees").doc("emp_kitchen_2").set({
      fullName: "ياسر قاسم",
      jobTitle: "طباخ",
      branchName: "الفرع الرئيسي",
      departmentName: "قسم الإنتاج والمطبخ",
      monthlySalary: 3500,
      status: "ACTIVE",
      ownerUid: MANAGER_UID,
      authorizedUids: [MANAGER_UID],
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("HR records terminal state locking prevents manager re-editing approved leave", async () => {
  const now = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("manager_requests").doc(MANAGER_UID).set({
      uid: MANAGER_UID,
      fullName: "أ. خالد الريمي",
      email: "khaled@example.com",
      branchName: "الفرع الرئيسي",
      departmentName: "قسم الإنتاج والمطبخ",
      status: "APPROVED",
      permissions: ["APPROVE_LEAVES"],
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("hr_records").doc("rec_1").set({
      employeeId: "emp_1",
      employeeName: "علي الحداد",
      branchName: "الفرع الرئيسي",
      departmentName: "قسم الإنتاج والمطبخ",
      recordType: "LEAVE_REQUEST",
      dateLabel: "2026-12-01",
      status: "PENDING",
      ownerUid: MANAGER_UID,
      authorizedUids: [MANAGER_UID],
      createdAt: now,
      updatedAt: now,
    });
  });

  const managerDb = testEnv.authenticatedContext(MANAGER_UID).firestore();
  await assertSucceeds(
    managerDb.collection("hr_records").doc("rec_1").update({
      status: "APPROVED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Subsequent mutation after terminal state APPROVED must fail for non-admin
  await assertFails(
    managerDb.collection("hr_records").doc("rec_1").update({
      status: "REJECTED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin can still override/correct terminal state
  const hrDb = adminContext().firestore();
  await assertSucceeds(
    hrDb.collection("hr_records").doc("rec_1").update({
      status: "REJECTED",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});
