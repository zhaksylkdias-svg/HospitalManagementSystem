package hospital;

import java.util.Locale;

public class Doctor extends Person {
    private String specialization;
    private double salary;

    public Doctor() {
        super();
        specialization = "Not assigned";
        salary = 0;
    }

    public Doctor(String name, int age, String specialization, double salary) {
        super(name, age);
        this.specialization = hasText(specialization) ? specialization.strip() : "Not assigned";
        this.salary = isValidSalary(salary) ? salary : 0;
    }

    public String getSpecialization() {
        return specialization;
    }

    public boolean setSpecialization(String specialization) {
        if (!hasText(specialization)) {
            return false;
        }
        this.specialization = specialization.strip();
        return true;
    }

    private static boolean isValidSalary(double salary) {
        return Double.isFinite(salary) && salary >= 0;
    }

    public double getSalary() {
        return salary;
    }

    public boolean setSalary(double salary) {
        if (!isValidSalary(salary)) {
            return false;
        }
        this.salary = salary;
        return true;
    }

    String appointmentLabel() {
        return "#" + id + " " + getName() + " (" + specialization + ")";
    }

    @Override
    public void displayInfo() {
        System.out.println("Doctor " + this);
    }

    @Override
    public String toString() {
        return super.toString() + " | Specialization: " + specialization
                + String.format(Locale.ROOT, " | Salary: %.2f KZT", salary);
    }
}
