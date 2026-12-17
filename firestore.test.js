const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";

const DIRECTOR_UID = "dir_uid";
const DIRECTOR_EMAIL = "sp16373518210@gmail.com";
const PRINCIPAL_UID = "prin_uid";
const PRINCIPAL_EMAIL = "principal@school.edu";
const TEACHER_A_UID = "teach_a_uid";
const TEACHER_A_EMAIL = "teachera@school.edu";
const TEACHER_B_UID = "teach_b_uid";
const TEACHER_B_EMAIL = "teacherb@school.edu";
const STUDENT_1_UID = "stud_1_uid";
const STUDENT_1_EMAIL = "student1@school.edu";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function authed(uid, email) {
  return testEnv
    .authenticatedContext(uid, { email, email_verified: true })
    .firestore();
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

async function seedRolesAndRecords() {
  const past = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("userRoles").doc(PRINCIPAL_EMAIL).set({
      email: PRINCIPAL_EMAIL,
      role: "principal",
      profileId: "prin_1",
      fullName: "Principal One",
      phone1: "9876500001",
      assignedClasses: [],
      status: "active",
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("userRoles").doc(TEACHER_A_EMAIL).set({
      email: TEACHER_A_EMAIL,
      role: "teacher",
      profileId: "teach_a",
      fullName: "Teacher A",
      phone1: "9876500002",
      assignedClasses: ["Class 9"],
      status: "active",
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("userRoles").doc(TEACHER_B_EMAIL).set({
      email: TEACHER_B_EMAIL,
      role: "teacher",
      profileId: "teach_b",
      fullName: "Teacher B",
      phone1: "9876500003",
      assignedClasses: ["Class 10"],
      status: "active",
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("userRoles").doc(STUDENT_1_EMAIL).set({
      email: STUDENT_1_EMAIL,
      role: "student",
      profileId: "stud_1",
      fullName: "Shashank Pandey",
      phone1: "9876500010",
      assignedClasses: ["Class 9"],
      status: "active",
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("directors").doc("dir_1").set({
      email: DIRECTOR_EMAIL,
      fullName: "Director Admin",
      title: "Director",
      phone1: "9876500000",
      status: "active",
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("teachers").doc("teach_a").set({
      email: TEACHER_A_EMAIL,
      empId: "EMP001",
      fullName: "Teacher A",
      phone1: "9876500002",
      assignedClasses: ["Class 9"],
      subjects: ["Math"],
      status: "active",
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("teachers").doc("teach_b").set({
      email: TEACHER_B_EMAIL,
      empId: "EMP002",
      fullName: "Teacher B",
      phone1: "9876500003",
      assignedClasses: ["Class 10"],
      subjects: ["Science"],
      status: "active",
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("students").doc("stud_1").set({
      admissionNo: "ADM-2026-0001",
      rollNo: 1,
      className: "Class 9",
      fullName: "Shashank Pandey",
      email: STUDENT_1_EMAIL,
      schoolPasswordHash: "9876500010",
      fatherName: "Rajesh Pandey",
      motherName: "Sunita Pandey",
      phone1: "9876500010",
      teacherEmails: [TEACHER_A_EMAIL],
      monthlyFee: 1500,
      annualFee: 5000,
      status: "active",
      createdAt: past,
      updatedAt: past,
    });
  });
}

test("Unauthenticated users cannot read or write any collection", async () => {
  await seedRolesAndRecords();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("settings").doc("school").get());
  await assertFails(unauthDb.collection("students").doc("stud_1").get());
  await assertFails(unauthDb.collection("directors").doc("dir_1").get());
});

test("4-Tier Hierarchy: Principal can view Teachers/Students, CANNOT view Director data", async () => {
  await seedRolesAndRecords();
  const principalDb = authed(PRINCIPAL_UID, PRINCIPAL_EMAIL);

  await assertSucceeds(principalDb.collection("teachers").doc("teach_a").get());
  await assertSucceeds(principalDb.collection("students").doc("stud_1").get());

  // Principal MUST NOT read or write Director records or school branding settings
  await assertFails(principalDb.collection("directors").doc("dir_1").get());
  await assertFails(principalDb.collection("directors").get());
  await assertFails(principalDb.collection("auditLogs").get());
  await assertFails(
    principalDb.collection("settings").doc("school").set({
      schoolName: "Hijacked School",
      tagline: "LEARN",
      primaryDirectorEmail: PRINCIPAL_EMAIL,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("4-Tier Hierarchy: Teacher can ONLY view assigned class Students, CANNOT view other Teachers, Principal, or Director", async () => {
  await seedRolesAndRecords();
  const teacherADb = authed(TEACHER_A_UID, TEACHER_A_EMAIL);
  const teacherBDb = authed(TEACHER_B_UID, TEACHER_B_EMAIL);

  // Teacher A reads assigned Class 9 student
  await assertSucceeds(teacherADb.collection("students").doc("stud_1").get());
  await assertSucceeds(
    teacherADb.collection("students").where("teacherEmails", "array-contains", TEACHER_A_EMAIL).get()
  );

  // Teacher B (Class 10) CANNOT read Class 9 student
  await assertFails(teacherBDb.collection("students").doc("stud_1").get());

  // Teacher A can read own profile, CANNOT read Teacher B, Principal, or Director
  await assertSucceeds(teacherADb.collection("teachers").doc("teach_a").get());
  await assertFails(teacherADb.collection("teachers").doc("teach_b").get());
  await assertFails(teacherADb.collection("teachers").get());
  await assertFails(teacherADb.collection("principals").get());
  await assertFails(teacherADb.collection("directors").get());
});

test("Director can read everyone's data and update school branding", async () => {
  await seedRolesAndRecords();
  const directorDb = authed(DIRECTOR_UID, DIRECTOR_EMAIL);

  await assertSucceeds(directorDb.collection("directors").doc("dir_1").get());
  await assertSucceeds(directorDb.collection("teachers").get());
  await assertSucceeds(directorDb.collection("students").get());
  await assertSucceeds(
    directorDb.collection("settings").doc("school").set({
      schoolName: "Knox Learning Academy",
      tagline: "LEARN • PRACTICE • GROW",
      primaryDirectorEmail: DIRECTOR_EMAIL,
      requireWhatsAppOtp: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Teacher 4-digit password reset code: student cannot read code, wrong code fails, matching code succeeds", async () => {
  await seedRolesAndRecords();
  const past = new Date(Date.now() - 5000);
  const teacherADb = authed(TEACHER_A_UID, TEACHER_A_EMAIL);
  const studentDb = authed(STUDENT_1_UID, STUDENT_1_EMAIL);

  await assertSucceeds(
    teacherADb.collection("passwordResets").doc("stud_1").set({
      studentId: "stud_1",
      studentEmail: STUDENT_1_EMAIL,
      code: "4829",
      expiresAtMillis: Date.now() + 600000,
      generatedByEmail: TEACHER_A_EMAIL,
      generatedByName: "Teacher A",
      used: false,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Student must NOT be able to read the secret code directly
  await assertFails(studentDb.collection("passwordResets").doc("stud_1").get());

  // Wrong 4-digit code must be rejected
  await assertFails(
    studentDb.collection("passwordResets").doc("stud_1").update({
      enteredCode: "0000",
      used: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Exact 4-digit code shown on Teacher's phone succeeds
  await assertSucceeds(
    studentDb.collection("passwordResets").doc("stud_1").update({
      enteredCode: "4829",
      used: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
