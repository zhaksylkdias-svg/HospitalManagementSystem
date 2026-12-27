package hospital;

import java.util.Objects;

public class Appointment {
    private final Patient patient;
    private final Doctor doctor;
    private final AppointmentDetails details;

    public Appointment(Patient patient, Doctor doctor, String date, String time,
                       String room, String reason) {
        this.patient = Objects.requireNonNull(patient, "An appointment needs a patient.");
        this.doctor = Objects.requireNonNull(doctor, "An appointment needs a doctor.");
        this.details = new AppointmentDetails(date, time, room, reason);
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public AppointmentDetails getDetails() {
        return details;
    }

    public void displayInfo() {
        System.out.println(details);
        System.out.println("  Patient #" + patient.getId() + " " + patient.getName()
                + " | Doctor " + doctor.appointmentLabel());
    }
}
