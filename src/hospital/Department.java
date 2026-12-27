package hospital;

import java.util.Objects;

public class Department {
    private final String name;
    private final Doctor[] doctors;

    public Department(String name, Doctor... doctors) {
        if (!Person.hasText(name)) {
            throw new IllegalArgumentException("A department needs a name.");
        }
        this.name = name.strip();
        this.doctors = doctors.clone();
        for (Doctor doctor : this.doctors) {
            Objects.requireNonNull(doctor, "A department cannot list a null doctor.");
        }
    }

    public String getName() {
        return name;
    }

    public Doctor[] getDoctors() {
        return doctors.clone();
    }

    public void displayInfo() {
        System.out.println(name + " | Doctors: " + doctors.length);
        for (Doctor doctor : doctors) {
            System.out.print("  ");
            doctor.displayInfo();
        }
    }
}
