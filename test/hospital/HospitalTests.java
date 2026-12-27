package hospital;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** Run in a fresh JVM. Standard output is the Markdown test report. */
public class HospitalTests {
    private static int passed;

    public static void main(String[] args) {
        System.out.println("# HospitalManagementSystem test results");
        System.out.println("\nRun with Java " + Runtime.version().feature()
                + ". The menu runs first, so the six sample people have IDs 1 to 6.");
        testMenu();
        testPeople();
        testBilling();
        testRelationships();
        System.out.println("\n**" + passed + " checks passed.**");
    }

    private static void section(String title) {
        System.out.println("\n## " + title + "\n");
        System.out.println("| Input or action | Expected | Actual | Result |");
        System.out.println("| --- | --- | --- | --- |");
    }

    private static void check(String input, Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError(input + " expected [" + expected + "] but got [" + actual + "]");
        }
        System.out.println("| " + input + " | " + expected + " | " + actual + " | Pass |");
        passed++;
    }

    private static String capture(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PrintStream output = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(output);
            action.run();
        } finally {
            System.setOut(original);
        }
        return bytes.toString(StandardCharsets.UTF_8);
    }

    private static String[] runMenu(String entries) {
        InputStream original = System.in;
        try {
            System.setIn(new ByteArrayInputStream(entries.getBytes(StandardCharsets.UTF_8)));
            String transcript = capture(() -> Main.main(new String[0]));
            return transcript.split("Choose an option: ", -1);
        } finally {
            System.setIn(original);
        }
    }

    private static long countLines(String output, String text) {
        return output.lines().filter(line -> line.contains(text)).count();
    }

    private static void testMenu() {
        section("One menu session in order (commas separate input lines)");
        String[] out = runMenu("1\n2\n3\n4\n5\n2\n5\n999\n5\nbad\n"
                + "6\n3\n1250.75\n7\n3\n1300\n7\n3\n250.75\n"
                + "6\n4\n8\n1\n8\n4\n   \n8\n4\nPediatric neurology\n4\n"
                + "6\n3\nabc\n7\n3\n10 20\n6\n3\nNaN\n5\n3\n"
                + "q\n9\n\n1 2\n0\n");
        check("Startup, count patient and doctor rows", "3 and 3",
                countLines(out[0], "Patient #") + " and " + countLines(out[0], "Doctor #"));
        check("1, count patients and doctors", "3 and 0",
                countLines(out[1], "Patient #") + " and " + countLines(out[1], "Doctor #"));
        check("2, count patients and doctors", "0 and 3",
                countLines(out[2], "Patient #") + " and " + countLines(out[2], "Doctor #"));
        check("3, count departments and doctors", "2 and 3",
                countLines(out[3], "Doctors:") + " and " + countLines(out[3], "Doctor #"));
        check("4, count appointment rooms and patient/doctor pairs", "3 and 3",
                countLines(out[4], "Room ") + " and " + countLines(out[4], "Patient #"));
        check("4, appointment includes doctor #4 in Neurology", true,
                out[4].contains("Doctor #4 Arman Sapar (Neurology)"));
        check("5, 2 finds Marat", true, out[5].contains("Patient #2 Marat Asanov"));
        check("5, 999 reports missing person", true, out[6].contains("No person found with ID 999."));
        check("5, bad reports invalid ID", true, out[7].contains("Invalid ID."));
        check("6, 3, 1250.75 adds a charge", true,
                out[8].contains("Charge added.") && out[8].contains("Balance: 1250.75 KZT"));
        check("7, 3, 1300 rejects overpayment and preserves 1250.75", true,
                out[9].contains("Payment rejected.") && out[9].contains("Balance: 1250.75 KZT"));
        check("7, 3, 250.75 accepts payment and leaves 1000", true,
                out[10].contains("Payment accepted.") && out[10].contains("Balance: 1000.00 KZT"));
        check("6, 4 requests a patient ID", true, out[11].contains("Enter a patient ID."));
        check("8, 1 requests a doctor ID", true, out[12].contains("Enter a doctor ID."));
        check("8, 4, spaces rejects blank specialization", true, out[13].contains("No change made."));
        check("8, 4, Pediatric neurology succeeds", true, out[14].contains("Specialization updated."));
        check("4 shows the updated doctor on the same appointment", true,
                out[15].contains("Doctor #4 Arman Sapar (Pediatric neurology)"));
        check("6, 3, abc reports invalid amount", true, out[16].contains("Invalid amount."));
        check("7, 3, 10 20 rejects extra tokens", true, out[17].contains("Invalid amount."));
        check("6, 3, NaN rejects nonfinite charge", true, out[18].contains("Charge rejected."));
        check("5, 3 still shows 1000", true, out[19].contains("Balance: 1000.00 KZT"));
        check("q, 9, blank line, 1 2 each report an invalid option", 4L,
                Arrays.stream(out, 20, 24).filter(s -> s.contains("Invalid option.")).count());
        check("0 exits", "Goodbye.", out[24].strip());
        check("New session ends during ID prompt without exception", true,
                runMenu("5\n")[1].startsWith("Person ID: "));
    }

    private static void testPeople() {
        section("Construction, IDs and setters");
        Person first = new Person();
        Person second = new Person("   ", -1);
        Patient patient = new Patient();
        Doctor doctor = new Doctor();
        check("Consecutive IDs across Person, Person, Patient, Doctor", true,
                second.getId() == first.getId() + 1 && patient.getId() == first.getId() + 2
                        && doctor.getId() == first.getId() + 3);
        check("Person() and Person(spaces, -1)", "Unknown 0, Unknown 0",
                first.getName() + " " + first.getAge() + ", " + second.getName() + " " + second.getAge());
        check("Patient() diagnosis and balance", "Not assigned 0.0",
                patient.getDiagnosis() + " " + patient.getOutstandingBalance());
        check("Doctor() specialization and salary", "Not assigned 0.0",
                doctor.getSpecialization() + " " + doctor.getSalary());
        patient = new Patient(null, 121, " ", Double.NaN);
        check("Patient(null, 121, spaces, NaN)", "Unknown 0 Not assigned 0.0",
                patient.getName() + " " + patient.getAge() + " " + patient.getDiagnosis()
                        + " " + patient.getOutstandingBalance());
        doctor = new Doctor("Nuri", 37, null, Double.POSITIVE_INFINITY);
        check("Doctor(Nuri, 37, null, Infinity)", "Nuri 37 Not assigned 0.0",
                doctor.getName() + " " + doctor.getAge() + " " + doctor.getSpecialization()
                        + " " + doctor.getSalary());
        check("Negative initial balance and salary", "0.0, 0.0",
                new Patient("Zara", 22, "Flu", -5).getOutstandingBalance() + ", "
                        + new Doctor("Bek", 43, "Surgery", -2).getSalary());
        check("Accept age boundaries 0 and 120", true,
                first.setAge(0) && first.getAge() == 0 && first.setAge(120) && first.getAge() == 120);
        first.setName("  Mira  ");
        check("Set Mira, then reject null, spaces, ages -1 and 121", "false false false false Mira 120",
                first.setName(null) + " " + first.setName("  ") + " " + first.setAge(-1) + " "
                        + first.setAge(121) + " " + first.getName() + " " + first.getAge());
        patient.setDiagnosis("Flu");
        check("Set Flu, then reject null and blank diagnoses", "false false Flu",
                patient.setDiagnosis(null) + " " + patient.setDiagnosis(" ") + " " + patient.getDiagnosis());
        doctor.setSpecialization("Radiology");
        check("Set Radiology, then reject null and blank specializations", "false false Radiology",
                doctor.setSpecialization(null) + " " + doctor.setSpecialization(" ") + " " + doctor.getSpecialization());
        doctor.setSalary(500000);
        for (double invalid : new double[] {-1, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            check("Set salary to " + invalid + " after 500000", "false 500000.0",
                    doctor.setSalary(invalid) + " " + doctor.getSalary());
        }
        check("Accept salary 0", "true 0.0", doctor.setSalary(0) + " " + doctor.getSalary());
    }

    private static void testBilling() {
        section("Assignment billing sequence, starting balance 5000 KZT");
        Patient aida = new Patient("Aida", 32, "Migraine", 5000);
        check("Charge 2000 to 5000", "true 7000.0",
                aida.addCharge(2000) + " " + aida.getOutstandingBalance());
        check("Pay 3000 from 7000", "true 4000.0",
                aida.payBill(3000) + " " + aida.getOutstandingBalance());
        check("Pay 5000 from 4000", "false 4000.0",
                aida.payBill(5000) + " " + aida.getOutstandingBalance());

        section("Billable reference, starting balance 100 KZT");
        Patient patient = new Patient("Mira", 29, "Migraine", 100);
        Billable bill = patient;
        for (double invalid : new double[] {0, -1, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            check("Charge " + invalid + ", then pay " + invalid + ", check balance", "false false 100.0",
                    bill.addCharge(invalid) + " " + bill.payBill(invalid) + " " + patient.getOutstandingBalance());
        }
        check("Charge 25.50", "true 125.5", bill.addCharge(25.50) + " " + patient.getOutstandingBalance());
        check("Pay 125.51", "false 125.5", bill.payBill(125.51) + " " + patient.getOutstandingBalance());
        check("Pay full 125.50", "true 0.0", bill.payBill(125.50) + " " + patient.getOutstandingBalance());
        check("Charge 0.10 and 0.20, pay 0.30", "true true true 0.0",
                bill.addCharge(0.10) + " " + bill.addCharge(0.20) + " " + bill.payBill(0.30)
                        + " " + patient.getOutstandingBalance());
        Patient full = new Patient("Mira", 29, "Migraine", Double.MAX_VALUE);
        check("Charge Double.MAX_VALUE on top of Double.MAX_VALUE", "false " + Double.MAX_VALUE,
                full.addCharge(Double.MAX_VALUE) + " " + full.getOutstandingBalance());
    }

    private static void testRelationships() {
        section("Object references and display");
        Patient patient = new Patient("Aida", 32, "Migraine", 50);
        Doctor doctor = new Doctor("Arman", 41, "Neurology", 600000);
        Doctor[] source = {doctor};
        Department department = new Department("Clinic", source);
        source[0] = null;
        department.getDoctors()[0] = null;
        check("Change both incoming and returned arrays, original doctor still present", true,
                department.getDoctors()[0] == doctor);
        Appointment visit = new Appointment(patient, doctor, "2027-02-08", "09:30", "204", "Review");
        Appointment other = new Appointment(patient, doctor, "2027-02-10", "09:30", "204", "Review");
        check("Two appointments reuse people and own different details", true,
                visit.getDoctor() == doctor && visit.getPatient() == patient
                        && other.getDoctor() == doctor && other.getPatient() == patient
                        && visit.getDetails() != other.getDetails());
        AppointmentDetails details = visit.getDetails();
        check("Read date, time, room and reason", "2027-02-08 09:30 204 Review",
                details.getDate() + " " + details.getTime() + " " + details.getRoom() + " " + details.getReason());
        check("Blank date rejected", true, rejectsDetails(" ", "09:30", "204", "Review"));
        check("Null time rejected", true, rejectsDetails("2027-02-08", null, "204", "Review"));
        check("Empty room rejected", true, rejectsDetails("2027-02-08", "09:30", "", "Review"));
        check("Blank reason rejected", true, rejectsDetails("2027-02-08", "09:30", "204", " "));
        doctor.setSpecialization("Neurophysiology");
        check("Update one doctor and display both appointments and department", 3L,
                countLines(capture(() -> {
                    visit.displayInfo();
                    other.displayInfo();
                    department.displayInfo();
                }), "Neurophysiology"));
        Object reference = patient;
        check("Object.toString dispatch includes inherited and patient fields", true,
                reference.toString().contains("Aida") && reference.toString().contains("Migraine"));
    }

    private static boolean rejectsDetails(String date, String time, String room, String reason) {
        try {
            new AppointmentDetails(date, time, room, reason);
            return false;
        } catch (IllegalArgumentException expected) {
            return true;
        }
    }
}
