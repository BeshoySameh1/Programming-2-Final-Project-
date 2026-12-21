package com.careflow;

import static org.junit.jupiter.api.Assertions.*;

import com.careflow.data.FileManager;
import com.careflow.data.HospitalData;
import com.careflow.data.HospitalDataLoader;
import com.careflow.data.SampleData;
import com.careflow.exception.*;
import com.careflow.facade.HospitalFacade;
import com.careflow.manager.*;
import com.careflow.model.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class Member1Test {

    static final LocalDate DOB = LocalDate.of(1990, 5, 20);

    @Nested class Users {
        UserManager um;

        @BeforeEach void setUp() { um = new UserManager(new ArrayList<>(SampleData.create().getUsers())); }

        @Test void loginWithCorrectPassword() {
            User u = um.login("admin", "admin123");
            assertNotNull(u);
            assertEquals(Role.ADMIN, u.getRole());
            assertSame(u, um.getCurrentUser());
        }
        @Test void usernameIsNotCaseSensitive() { assertNotNull(um.login("ADMIN", "admin123")); }
        @Test void wrongPasswordOrUnknownUserReturnsNullNotException() {
            assertNull(um.login("admin", "wrong"));
            assertNull(um.login("nobody", "admin123"));
            assertNull(um.login(null, null));
            assertFalse(um.isLoggedIn());
        }
        @Test void inactiveUserCannotLogin() {
            um.setActive("U-002", false);
            assertNull(um.login("reception", "reception123"));
        }
        @Test void passwordIsNotStoredAsPlainText() throws Exception {
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            try (java.io.ObjectOutputStream o = new java.io.ObjectOutputStream(bos)) { o.writeObject(um.findByUsername("admin")); }
            assertFalse(bos.toString("ISO-8859-1").contains("admin123"));
        }
        @Test void checkAccessUsesTheRoleScreens() {
            um.login("reception", "reception123");
            assertDoesNotThrow(() -> um.checkAccess("Patients"));
            assertThrows(AccessDeniedException.class, () -> um.checkAccess("Pharmacy"));
        }
        @Test void checkAccessWithoutLoginIsDenied() {
            assertThrows(AccessDeniedException.class, () -> um.checkAccess("Overview"));
        }
        @Test void eachRoleHasItsOwnScreens() {
            assertTrue(um.findByUsername("admin").canAccess("Users & Settings"));
            assertFalse(um.findByUsername("pharmacist").canAccess("Billing"));
            assertTrue(um.findByUsername("accountant").canAccess("Reports"));
            assertTrue(um.findByUsername("dr.ahmed").canAccess("Consultations"));
        }
        @Test void factoryCreatesTheRightSubclass() {
            assertInstanceOf(Admin.class, UserFactory.createUser(Role.ADMIN, "1", "n", "uname", "secret1"));
            assertInstanceOf(Receptionist.class, UserFactory.createUser(Role.RECEPTIONIST, "2", "n", "uname", "secret1"));
            assertInstanceOf(Doctor.class, UserFactory.createUser(Role.DOCTOR, "3", "n", "uname", "secret1"));
            assertInstanceOf(Pharmacist.class, UserFactory.createUser(Role.PHARMACIST, "4", "n", "uname", "secret1"));
            assertInstanceOf(Accountant.class, UserFactory.createUser(Role.ACCOUNTANT, "5", "n", "uname", "secret1"));
            assertThrows(ValidationException.class, () -> UserFactory.createUser(null, "6", "n", "uname", "secret1"));
        }
        @Test void createUserGeneratesIdAndStoresIt() {
            User u = um.createUser(Role.PHARMACIST, "Nada", "nada.p", "secret12");
            assertEquals("U-005", u.getId());
            assertSame(u, um.findByUsername("nada.p"));
        }
        @Test void createUserRejectsBadInput() {
            assertThrows(ValidationException.class, () -> um.createUser(Role.ADMIN, "", "valid.name", "secret12"));
            assertThrows(ValidationException.class, () -> um.createUser(Role.ADMIN, "N", "ab", "secret12"));
            assertThrows(ValidationException.class, () -> um.createUser(Role.ADMIN, "N", "has space", "secret12"));
            assertThrows(ValidationException.class, () -> um.createUser(Role.ADMIN, "N", "valid.name", "123"));
            assertThrows(ValidationException.class, () -> um.createUser(Role.ADMIN, "N", "admin", "secret12"));
            assertThrows(ValidationException.class, () -> um.createUser(null, "N", "valid.name", "secret12"));
        }
        @Test void lastActiveAdminCannotBeDeactivated() {
            assertThrows(ValidationException.class, () -> um.setActive("U-001", false));
        }
        @Test void unknownUserIdIsNotFound() { assertThrows(NotFoundException.class, () -> um.getById("U-999")); }
        @Test void checkRoleAllowsOnlyListedRoles() {
            um.login("reception", "reception123");
            assertDoesNotThrow(() -> um.checkRole(Role.ADMIN, Role.RECEPTIONIST));
            assertThrows(AccessDeniedException.class, () -> um.checkRole(Role.PHARMACIST));
        }
    }

    @Nested class Patients {
        PatientManager pm;

        @BeforeEach void setUp() { pm = new PatientManager(new ArrayList<>()); }

        Patient add(String name, String phone) {
            return pm.register(name, phone, "Female", "Alexandria", DOB, "Ali", "01099999999");
        }

        @Test void registerGeneratesSequentialIds() {
            assertEquals("P-1001", add("Mona Hassan", "01012345678").getId());
            assertEquals("P-1002", add("Omar Ali", "01123456789").getId());
            assertEquals(2, pm.count());
        }
        @Test void searchByNameIdAndPhone() {
            add("Mona Hassan", "01012345678"); add("Omar Ali", "01123456789");
            assertEquals(1, pm.search("mona").size());
            assertEquals(1, pm.search("P-1002").size());
            assertEquals(1, pm.search("0112").size());
            assertEquals(2, pm.search("").size());
            assertEquals(0, pm.search("zzz").size());
        }
        @Test void invalidNameRejected() {
            assertThrows(ValidationException.class, () -> add("", "01012345678"));
            assertThrows(ValidationException.class, () -> add("A", "01012345678"));
            assertThrows(ValidationException.class, () -> add("Mona 123", "01012345678"));
            assertDoesNotThrow(() -> add("Al", "01012345678"));
        }
        @Test void invalidPhoneRejected() {
            assertThrows(ValidationException.class, () -> add("Mona", "0101234567"));
            assertThrows(ValidationException.class, () -> add("Mona", "010123456789"));
            assertThrows(ValidationException.class, () -> add("Mona", "02012345678"));
            assertThrows(ValidationException.class, () -> add("Mona", "01a12345678"));
            assertThrows(ValidationException.class, () -> add("Mona", null));
        }
        @Test void dateOfBirthRules() {
            assertThrows(ValidationException.class, () -> pm.register("Mona", "01012345678", "F", "Addr", LocalDate.now().plusDays(1), "Ali", "01099999999"));
            assertThrows(ValidationException.class, () -> pm.register("Mona", "01012345678", "F", "Addr", null, "Ali", "01099999999"));
            assertDoesNotThrow(() -> pm.register("Mona", "01012345678", "F", "Addr", LocalDate.now(), "Ali", "01099999999"));
        }
        @Test void addressAndEmergencyContactRequired() {
            assertThrows(ValidationException.class, () -> pm.register("Mona", "01012345678", "F", " ", DOB, "Ali", "01099999999"));
            assertThrows(ValidationException.class, () -> pm.register("Mona", "01012345678", "F", "Addr", DOB, "", "01099999999"));
            assertThrows(ValidationException.class, () -> pm.register("Mona", "01012345678", "F", "Addr", DOB, "Ali", "123"));
        }
        @Test void duplicateNameAndPhoneRejectedButSamePhoneDifferentNameAllowed() {
            add("Mona Hassan", "01012345678");
            assertThrows(ValidationException.class, () -> add("mona hassan", "01012345678"));
            assertDoesNotThrow(() -> add("Sara Hassan", "01012345678"));
            assertEquals(2, pm.count());
        }
        @Test void updateKeepsRulesAndAllowsSelf() {
            Patient p = add("Mona Hassan", "01012345678");
            p.setAddress("Cairo");
            assertDoesNotThrow(() -> pm.updatePatient(p));
            p.setPhone("bad");
            assertThrows(ValidationException.class, () -> pm.updatePatient(p));
        }
        @Test void updateCannotCreateDuplicate() {
            add("Mona Hassan", "01012345678");
            Patient other = add("Omar Ali", "01123456789");
            other.setName("Mona Hassan"); other.setPhone("01012345678");
            assertThrows(ValidationException.class, () -> pm.updatePatient(other));
        }
        @Test void updateUnknownPatientIsNotFound() {
            assertThrows(NotFoundException.class, () -> pm.updatePatient(new Patient("P-9999", "Ghost")));
        }
        @Test void findAndGetById() {
            Patient p = add("Mona Hassan", "01012345678");
            assertSame(p, pm.findById("P-1001"));
            assertNull(pm.findById("nope"));
            assertThrows(NotFoundException.class, () -> pm.getById("nope"));
        }
        @Test void ageIsComputedFromBirthDate() {
            Patient p = add("Mona Hassan", "01012345678");
            assertEquals(java.time.Period.between(DOB, LocalDate.now()).getYears(), p.getAge());
        }
    }

    @Nested class DoctorsAndDepartments {
        UserManager um; DoctorManager dm; Department cardio;

        @BeforeEach void setUp() {
            HospitalData d = SampleData.create();
            um = new UserManager(d.getUsers());
            dm = new DoctorManager(um, d.getDepartments());
            cardio = dm.findDepartmentByName("cardiology");
        }

        Doctor newDoctor(String username, double fee, LocalTime s, LocalTime e, int slot) {
            return dm.addDoctor("Dr Test", "01012345678", username, "secret12", cardio, "Heart", fee, s, e, slot);
        }

        @Test void isWorkingAtRespectsHoursAndSlotLength() {
            Doctor d = (Doctor) um.findById("D-001");
            LocalDate day = LocalDate.of(2027, 1, 10);
            assertTrue(d.isWorkingAt(day.atTime(9, 0)));
            assertTrue(d.isWorkingAt(day.atTime(16, 30)));
            assertFalse(d.isWorkingAt(day.atTime(16, 31)));
            assertFalse(d.isWorkingAt(day.atTime(8, 59)));
            assertFalse(d.isWorkingAt(day.atTime(17, 0)));
            assertFalse(d.isWorkingAt(null));
        }
        @Test void inactiveDoctorIsNeverWorking() {
            Doctor d = (Doctor) um.findById("D-001");
            dm.deactivateDoctor("D-001");
            assertFalse(d.isWorkingAt(LocalDate.of(2027, 1, 10).atTime(10, 0)));
            assertFalse(dm.getActiveDoctors().contains(d));
            dm.activateDoctor("D-001");
            assertTrue(dm.getActiveDoctors().contains(d));
        }
        @Test void addDoctorCreatesLoginAccountAndDoctor() {
            Doctor d = newDoctor("dr.new", 400, LocalTime.of(10, 0), LocalTime.of(14, 0), 20);
            assertSame(d, dm.findDoctor(d.getId()));
            assertNotNull(um.login("dr.new", "secret12"));
            assertEquals(3, dm.getDoctors().size());
        }
        @Test void addDoctorValidation() {
            assertThrows(ValidationException.class, () -> newDoctor("dr.a", 0, LocalTime.of(9, 0), LocalTime.of(17, 0), 30));
            assertThrows(ValidationException.class, () -> newDoctor("dr.b", 100, LocalTime.of(17, 0), LocalTime.of(9, 0), 30));
            assertThrows(ValidationException.class, () -> newDoctor("dr.c", 100, LocalTime.of(9, 0), LocalTime.of(9, 0), 30));
            assertThrows(ValidationException.class, () -> newDoctor("dr.d", 100, LocalTime.of(9, 0), LocalTime.of(17, 0), 4));
            assertThrows(ValidationException.class, () -> newDoctor("dr.e", 100, LocalTime.of(9, 0), LocalTime.of(9, 20), 30));
            assertThrows(ValidationException.class, () -> dm.addDoctor("Dr X", "", "dr.f", "secret12", null, "Heart", 100, LocalTime.of(9, 0), LocalTime.of(17, 0), 30));
            assertEquals(2, dm.getDoctors().size());
        }
        @Test void updateDoctorRechecksTheRules() {
            Doctor d = (Doctor) um.findById("D-001");
            d.setFee(-5);
            assertThrows(ValidationException.class, () -> dm.updateDoctor(d));
            d.setFee(450);
            assertDoesNotThrow(() -> dm.updateDoctor(d));
        }
        @Test void unknownDoctorIsNotFound() {
            assertNull(dm.findDoctor("D-999"));
            assertNull(dm.findDoctor("U-001"));
            assertThrows(NotFoundException.class, () -> dm.deactivateDoctor("D-999"));
        }
        @Test void addDepartmentWithoutChangingOtherCode() {
            int before = dm.getDepartments().size();
            Department oncology = dm.addDepartment("Oncology");
            assertEquals(before + 1, dm.getDepartments().size());
            assertEquals("DEP-08", oncology.getId());
            assertThrows(ValidationException.class, () -> dm.addDepartment("  oncology "));
            assertThrows(ValidationException.class, () -> dm.addDepartment(" "));
        }
        @Test void doctorsInDepartment() {
            assertEquals(1, dm.getDoctorsIn(cardio).size());
            assertEquals(0, dm.getDoctorsIn(dm.findDepartmentByName("Dentistry")).size());
        }
    }

    @Nested class Persistence {
        @TempDir Path tmp;
        FileManager<HospitalData> store;

        @BeforeEach void setUp() { store = new FileManager<>(tmp.resolve("data").resolve("com.careflow.dat"), HospitalData.class); }

        @Test void saveThenLoadKeepsDataAndObjectLinks() {
            HospitalData d = SampleData.create();
            Patient p = new Patient("P-1001", "Mona", "01012345678", "F", "Addr", DOB, "Ali", "01099999999");
            d.getPatients().add(p);
            Doctor doc = (Doctor) d.getUsers().get(4);
            d.getAppointments().add(new Appointment("A-1", p, doc, LocalDateTime.now()));
            store.save(d);

            HospitalData back = store.load();
            assertEquals(1, back.getPatients().size());
            assertEquals(d.getUsers().size(), back.getUsers().size());
            assertSame(back.getPatients().get(0), back.getAppointments().get(0).getPatient());
            assertTrue(new UserManager(back.getUsers()).login("admin", "admin123") != null);
        }
        @Test void loadingMissingFileThrowsDataException() {
            assertFalse(store.exists());
            assertThrows(DataException.class, () -> store.load());
        }
        @Test void loadingGarbageThrowsDataException() throws IOException {
            Files.createDirectories(store.getFile().getParent());
            Files.write(store.getFile(), "this is not a java object stream".getBytes(java.nio.charset.StandardCharsets.UTF_8));
            assertThrows(DataException.class, () -> store.load());
        }
        @Test void saveKeepsPreviousVersionAsBackup() {
            store.save(SampleData.create());
            HospitalData second = SampleData.create();
            second.getPatients().add(new Patient("P-1", "New"));
            store.save(second);
            assertTrue(store.backupExists());
            assertEquals(0, store.loadBackup().getPatients().size());
            assertEquals(1, store.load().getPatients().size());
        }
        @Test void saveFailureDoesNotDestroyExistingFile() throws IOException {
            store.save(SampleData.create());
            byte[] before = Files.readAllBytes(store.getFile());

            Files.createDirectory(store.getFile().resolveSibling("com.careflow.dat.tmp"));
            assertThrows(DataException.class, () -> store.save(SampleData.create()));
            assertArrayEquals(before, Files.readAllBytes(store.getFile()));
        }
        @Test void firstRunCreatesSampleDataAndFile() {
            HospitalDataLoader.Result r = HospitalDataLoader.loadOrCreate(store);
            assertFalse(r.hasWarning());
            assertTrue(store.exists());
            assertFalse(r.getData().getDepartments().isEmpty());
        }
        @Test void damagedFileWithBackupRestoresBackupAndWarns() throws IOException {
            HospitalData d = SampleData.create();
            d.getPatients().add(new Patient("P-1", "Kept"));
            store.save(d);
            store.save(d);
            Files.write(store.getFile(), "corrupt".getBytes(java.nio.charset.StandardCharsets.UTF_8));
            HospitalDataLoader.Result r = HospitalDataLoader.loadOrCreate(store);
            assertTrue(r.hasWarning());
            assertEquals(1, r.getData().getPatients().size());
            assertTrue(Files.exists(store.getFile().resolveSibling("com.careflow.dat.corrupt")));
        }
        @Test void damagedFileWithoutBackupStartsWithSampleDataAndKeepsTheBadFile() throws IOException {
            Files.createDirectories(store.getFile().getParent());
            Files.write(store.getFile(), "corrupt".getBytes(java.nio.charset.StandardCharsets.UTF_8));
            HospitalDataLoader.Result r = HospitalDataLoader.loadOrCreate(store);
            assertTrue(r.hasWarning());
            assertFalse(r.getData().getUsers().isEmpty());
            assertTrue(Files.exists(store.getFile().resolveSibling("com.careflow.dat.corrupt")));
        }
    }

    @Nested class FacadeAndReports {
        @TempDir Path tmp;
        FileManager<HospitalData> store;
        HospitalFacade f;

        @BeforeEach void setUp() {
            store = new FileManager<>(tmp.resolve("com.careflow.dat"), HospitalData.class);
            f = new HospitalFacade(store, SampleData.create());
            f.login("admin", "admin123");
        }

        Patient patient() { return f.registerPatient("Mona Hassan", "01012345678", "Female", "Alexandria", DOB, "Ali", "01099999999"); }
        Doctor ahmed() { return f.getDoctorManager().getDoctor("D-001"); }
        LocalDateTime tomorrow10() { return LocalDate.now().plusDays(1).atTime(10, 0); }

        @Test void unauthorizedOperationIsDeniedAndChangesNothing() {
            f.logout();
            f.login("pharmacist", "pharma123");
            assertThrows(AccessDeniedException.class, () -> f.registerPatient("Mona Hassan", "01012345678", "F", "Addr", DOB, "Ali", "01099999999"));
            assertThrows(AccessDeniedException.class, () -> f.createUser(Role.ADMIN, "X", "hacker1", "secret12"));
            assertEquals(0, f.getPatientManager().count());
        }
        @Test void operationsWithoutLoginAreDenied() {
            f.logout();
            assertThrows(AccessDeniedException.class, () -> f.registerPatient("Mona Hassan", "01012345678", "F", "Addr", DOB, "Ali", "01099999999"));
        }
        @Test void receptionistCannotTakePaymentsOrDispense() {
            f.logout(); f.login("reception", "reception123");
            assertThrows(AccessDeniedException.class, () -> f.recordPayment("INV-1", 10, "Cash"));
            assertThrows(AccessDeniedException.class, () -> f.dispense("RX-0001", new int[]{1}));
        }
        @Test void invalidPatientInformationIsRejectedAndNothingIsSaved() {
            assertThrows(ValidationException.class, () -> f.registerPatient("Mona", "123", "F", "Addr", DOB, "Ali", "01099999999"));
            assertEquals(0, f.getPatientManager().count());
            assertFalse(store.exists());
        }

        @Test void registeredPatientIsSavedToDisk() {
            Patient p = patient();
            assertEquals("P-1001", p.getId());
            assertEquals(1, store.load().getPatients().size());
        }
        @Test void bookingRejectsUnregisteredPatientWithoutAddingAppointment() {
            assertThrows(NotFoundException.class, () -> f.bookAppointment(
                    new Patient("P-9999", "Unknown"), ahmed(), tomorrow10()));
            assertTrue(f.getAppointmentManager().getAll().isEmpty());
        }
        @Test void bookingRejectsInactiveDoctorWithoutAddingAppointment() {
            Patient p = patient();
            f.setDoctorActive("D-001", false);
            assertThrows(InvalidOperationException.class, () -> f.bookAppointment(p, ahmed(), tomorrow10()));
            assertTrue(f.getAppointmentManager().getAll().isEmpty());
        }
        @Test void fullVisitThroughFacade() {
            Patient p = patient();
            Appointment a = f.bookAppointment(p, ahmed(), tomorrow10());
            QueueEntry e = f.checkIn(a.getId(), Priority.NORMAL);
            assertNotNull(e);
            f.callNext(ahmed());
            f.startConsultation(a.getId());
            Appointment live = f.getAppointmentManager().findById(a.getId());
            MedicalRecord r = new MedicalRecord(f.getRecordManager().nextRecordId(), live, "Cough", 37.5, "120/80", "Flu", "");
            Medicine para = f.getPharmacyManager().findById("M-001");
            PrescriptionBuilder b = new PrescriptionBuilder().addItem(new PrescriptionItem(para, "500mg", "3x daily", 5, 15));
            Invoice inv = f.completeConsultation(a.getId(), r, b);
            assertEquals(500, inv.getTotal());
            assertEquals("COMPLETED", f.getAppointmentManager().findById(a.getId()).getStatus());
            assertEquals(1, f.getRecordManager().getPending().size());

            f.logout(); f.login("pharmacist", "pharma123");
            Invoice withMeds = f.dispense("RX-0001", new int[]{15});
            assertEquals(620, withMeds.getTotal());
            assertEquals(105, f.getPharmacyManager().findById("M-001").getStock());

            f.logout(); f.login("accountant", "account123");
            f.applyDiscount(inv.getId(), 10);
            f.recordPayment(inv.getId(), 100, "Cash");
            assertEquals(InvoiceStatus.PARTIALLY_PAID, f.getBillingManager().findById(inv.getId()).getStatus());

            HospitalData saved = store.load();
            assertEquals(1, saved.getInvoices().size());
            assertEquals(105, saved.getMedicines().get(0).getStock());
        }

        @Test void operationFailingAfterSomeProcessingIsRolledBack() {
            Patient p = patient();
            Appointment a = f.bookAppointment(p, ahmed(), tomorrow10());
            f.checkIn(a.getId(), Priority.NORMAL);
            f.getAppointmentManager().findById(a.getId()).start();

            Appointment live = f.getAppointmentManager().findById(a.getId());
            MedicalRecord first = new MedicalRecord("MR-0001", live, "x", 37, "", "Dx", "");
            f.perform(() -> { f.getRecordManager().addRecord(first); return null; });
            MedicalRecord second = new MedicalRecord("MR-0002", f.getAppointmentManager().findById(a.getId()), "x", 37, "", "Dx2", "");

            assertThrows(ValidationException.class, () -> f.completeConsultation(a.getId(), second, new PrescriptionBuilder()));

            assertEquals("IN_PROGRESS", f.getAppointmentManager().findById(a.getId()).getStatus());
            assertEquals(1, f.getRecordManager().getRecords().size());
            assertEquals(0, f.getBillingManager().getAll().size());
            assertEquals(1, store.load().getRecords().size());
        }
        @Test void saveFailureUndoesTheChangeInMemory() {
            FileManager<HospitalData> failing = new FileManager<HospitalData>(tmp.resolve("x.dat"), HospitalData.class) {
                @Override public void save(HospitalData data) { throw new DataException("disk is full"); }
            };
            HospitalFacade g = new HospitalFacade(failing, SampleData.create());
            g.login("admin", "admin123");
            DataException ex = assertThrows(DataException.class,
                    () -> g.registerPatient("Mona Hassan", "01012345678", "F", "Addr", DOB, "Ali", "01099999999"));
            assertTrue(ex.getMessage().contains("disk is full"));
            assertEquals(0, g.getPatientManager().count());
            assertNotNull(g.getCurrentUser());
        }
        @Test void unexpectedBugInAnOperationIsAlsoRolledBackAndReported() {
            patient();
            HospitalException ex = assertThrows(HospitalException.class, () -> f.perform(() -> {
                f.getPatientManager().setActive("P-1001", false);
                throw new IllegalStateException("boom");
            }));
            assertTrue(ex.getMessage().contains("undone"));
            assertTrue(f.getPatientManager().findById("P-1001").isActive());
        }
        @Test void outOfStockDispenseChangesNothing() {
            Patient p = patient();
            Appointment a = f.bookAppointment(p, ahmed(), tomorrow10());
            f.checkIn(a.getId(), Priority.NORMAL);
            f.getAppointmentManager().findById(a.getId()).start();
            Medicine ibu = f.getPharmacyManager().findById("M-003");
            MedicalRecord r = new MedicalRecord("MR-0001", f.getAppointmentManager().findById(a.getId()), "x", 37, "", "Dx", "");
            f.completeConsultation(a.getId(), r, new PrescriptionBuilder().addItem(new PrescriptionItem(ibu, "400mg", "2x", 10, 30)));
            f.logout(); f.login("pharmacist", "pharma123");
            assertThrows(OutOfStockException.class, () -> f.dispense("RX-0001", new int[]{30}));
            assertEquals(18, f.getPharmacyManager().findById("M-003").getStock());
        }
        @Test void queueObserverSurvivesRollback() {
            int[] calls = {0};
            f.addQueueObserver(() -> calls[0]++);
            assertThrows(NotFoundException.class, () -> f.checkIn("A-404", Priority.NORMAL));
            assertTrue(calls[0] >= 1);
            int before = calls[0];
            Patient p = patient();
            Appointment a = f.bookAppointment(p, ahmed(), tomorrow10());
            f.checkIn(a.getId(), Priority.NORMAL);
            assertTrue(calls[0] > before);
        }
        @Test void queueRuleIsValidatedAndSaved() {
            f.setQueueRule("fifo");
            assertEquals("FIFO", store.load().getQueueRule());
            assertThrows(ValidationException.class, () -> f.setQueueRule("RANDOM"));
            assertEquals("FIFO", store.load().getQueueRule());
        }

        @Test void dashboardNumbersComeFromRealData() {
            DashboardStats empty = f.getReportManager().getDashboard(LocalDate.now());
            assertEquals(0, empty.getTotalPatients());
            assertEquals(0, empty.getAppointmentsToday());
            assertEquals(0, empty.getRevenueToday());
            assertEquals(1, empty.getLowStockCount());

            Patient p = patient();
            f.registerPatient("Omar Ali", "01123456789", "Male", "Alex", DOB, "Ali", "01099999999");
            Appointment a = f.bookAppointment(p, ahmed(), LocalDate.now().plusDays(1).atTime(9, 0));
            f.checkIn(a.getId(), Priority.NORMAL);
            DashboardStats s = f.getReportManager().getDashboard(LocalDate.now().plusDays(1));
            assertEquals(2, s.getTotalPatients());
            assertEquals(1, s.getAppointmentsToday());
            assertEquals(1, s.getWaitingNow());
        }
        @Test void weeklyChartHasSevenDaysOldestFirst() {
            Map<LocalDate, int[]> week = f.getReportManager().getWeeklyAppointments(LocalDate.of(2027, 1, 10));
            assertEquals(7, week.size());
            assertEquals(LocalDate.of(2027, 1, 4), week.keySet().iterator().next());
        }
        @Test void reportRangesAreValidated() {
            LocalDate d = LocalDate.of(2027, 1, 10);
            assertThrows(ValidationException.class, () -> f.getReportManager().getAppointmentsByStatus(d, d.minusDays(1)));
            assertThrows(ValidationException.class, () -> f.getReportManager().getAppointmentsPerDoctor(null, d));
            assertEquals(6, f.getReportManager().getAppointmentsByStatus(d, d).size());
        }
        @Test void recentActivityIsNewestFirst() {
            patient();
            f.registerPatient("Omar Ali", "01123456789", "Male", "Alex", DOB, "Ali", "01099999999");
            List<ActivityLog.Entry> recent = f.getRecentActivity(5);
            assertEquals(2, recent.size());
            assertTrue(recent.get(0).getText().contains("Omar"));
        }
    }
}
