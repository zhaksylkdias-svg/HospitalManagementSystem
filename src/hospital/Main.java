package hospital;

import java.util.Locale;
import java.util.Scanner;

public class Main {
    private final Scanner input;
    private final Person[] people;
    private final Department[] departments;
    private final Appointment[] appointments;

    private Main(Scanner input) {
        this.input = input;

        Patient aida = new Patient("Aida Nurken", 32, "Migraine", 5000);
        Patient marat = new Patient("Marat Asanov", 48, "Hypertension", 8500);
        Patient dana = new Patient();
        dana.setName("Dana Serik");
        dana.setAge(26);
        dana.setDiagnosis("Seasonal allergies");

        Doctor arman = new Doctor("Arman Sapar", 41, "Neurology", 640000);
        Doctor leila = new Doctor("Leila Akhmet", 39, "Cardiology", 680000);
        Doctor timur = new Doctor();
        timur.setName("Timur Bekov");
        timur.setAge(35);
        timur.setSpecialization("Family medicine");
        timur.setSalary(510000);

        people = new Person[] {aida, marat, dana, arman, leila, timur};
        departments = new Department[] {
                new Department("Specialist clinic", arman, leila),
                new Department("Primary care", timur)
        };
        appointments = new Appointment[] {
                new Appointment(aida, arman, "2027-02-08", "09:30", "204", "Headache follow-up"),
                new Appointment(marat, leila, "2027-02-08", "11:00", "206", "Blood pressure review"),
                new Appointment(dana, timur, "2027-02-09", "14:15", "105", "Allergy consultation")
        };
    }

    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            new Main(input).run();
        }
    }

    private void run() {
        System.out.println("Hospital Management System");
        for (Person person : people) {
            person.displayInfo();
        }

        while (true) {
            System.out.println("""

                    1  Display all patients
                    2  Display all doctors
                    3  Display departments and their doctors
                    4  Display appointments and their details
                    5  Find a person by ID
                    6  Add a patient charge
                    7  Pay a patient bill
                    8  Update a doctor's specialization
                    0  Exit""");
            System.out.print("Choose an option: ");
            if (!input.hasNextLine()) {
                return;
            }
            Integer choice = parseInteger(input.nextLine());
            if (choice == null || choice < 0 || choice > 8) {
                System.out.println("Invalid option. Enter a number from 0 to 8.");
                continue;
            }
            switch (choice) {
                case 0 -> {
                    System.out.println("Goodbye.");
                    return;
                }
                case 1, 2 -> {
                    for (Person person : people) {
                        if ((choice == 1 && person instanceof Patient)
                                || (choice == 2 && person instanceof Doctor)) {
                            person.displayInfo();
                        }
                    }
                }
                case 3 -> {
                    for (Department department : departments) {
                        department.displayInfo();
                    }
                }
                case 4 -> {
                    for (Appointment appointment : appointments) {
                        appointment.displayInfo();
                    }
                }
                case 5 -> {
                    Person person = findPerson();
                    if (person != null) {
                        person.displayInfo();
                    }
                }
                case 6 -> handleBill(true);
                case 7 -> handleBill(false);
                case 8 -> updateSpecialization();
            }
        }
    }

    // Parse one whole line so stray tokens cannot be used as the next menu choice.
    private static Integer parseInteger(String line) {
        try (Scanner tokens = new Scanner(line).useLocale(Locale.ROOT)) {
            if (!tokens.hasNextInt()) {
                return null;
            }
            int value = tokens.nextInt();
            return tokens.hasNext() ? null : value;
        }
    }

    private Person findPerson() {
        System.out.print("Person ID: ");
        if (!input.hasNextLine()) {
            return null;
        }
        Integer id = parseInteger(input.nextLine());
        if (id == null) {
            System.out.println("Invalid ID. Enter a whole number.");
            return null;
        }
        for (Person person : people) {
            if (person.getId() == id) {
                return person;
            }
        }
        System.out.println("No person found with ID " + id + ".");
        return null;
    }

    private void handleBill(boolean charge) {
        Person person = findPerson();
        if (person == null) {
            return;
        }
        if (!(person instanceof Patient patient)) {
            System.out.println("This ID belongs to a doctor. Enter a patient ID.");
            return;
        }

        System.out.print(charge ? "Charge (KZT): " : "Payment (KZT): ");
        if (!input.hasNextLine()) {
            return;
        }
        double amount;
        try (Scanner tokens = new Scanner(input.nextLine()).useLocale(Locale.ROOT)) {
            if (!tokens.hasNextDouble()) {
                System.out.println("Invalid amount. Enter a number.");
                return;
            }
            amount = tokens.nextDouble();
            if (tokens.hasNext()) {
                System.out.println("Invalid amount. Enter a single number.");
                return;
            }
        }

        Billable bill = patient;
        boolean success = charge ? bill.addCharge(amount) : bill.payBill(amount);
        if (success) {
            System.out.println(charge ? "Charge added." : "Payment accepted.");
        } else {
            System.out.println(charge
                    ? "Charge rejected. Enter a positive, finite amount that keeps the balance finite."
                    : "Payment rejected. Enter a positive amount up to the outstanding balance.");
        }
        System.out.printf(Locale.ROOT, "Balance: %.2f KZT%n", patient.getOutstandingBalance());
    }

    private void updateSpecialization() {
        Person person = findPerson();
        if (person == null) {
            return;
        }
        if (!(person instanceof Doctor doctor)) {
            System.out.println("This ID belongs to a patient. Enter a doctor ID.");
            return;
        }

        System.out.print("New specialization: ");
        if (!input.hasNextLine()) {
            return;
        }
        if (doctor.setSpecialization(input.nextLine())) {
            System.out.println("Specialization updated. " + doctor.appointmentLabel());
        } else {
            System.out.println("Specialization cannot be blank. No change made.");
        }
    }
}
