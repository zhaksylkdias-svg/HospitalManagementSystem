package hospital;

import java.math.BigDecimal;
import java.util.Locale;

public class Patient extends Person implements Billable {
    private String diagnosis;
    private double outstandingBalance;

    public Patient() {
        super();
        diagnosis = "Not assigned";
        outstandingBalance = 0;
    }

    public Patient(String name, int age, String diagnosis, double outstandingBalance) {
        super(name, age);
        this.diagnosis = hasText(diagnosis) ? diagnosis.strip() : "Not assigned";
        this.outstandingBalance = Double.isFinite(outstandingBalance) && outstandingBalance >= 0
                ? outstandingBalance : 0;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public boolean setDiagnosis(String diagnosis) {
        if (!hasText(diagnosis)) {
            return false;
        }
        this.diagnosis = diagnosis.strip();
        return true;
    }

    public double getOutstandingBalance() {
        return outstandingBalance;
    }

    private static boolean isValidAmount(double amount) {
        return Double.isFinite(amount) && amount > 0;
    }

    @Override
    public boolean addCharge(double amount) {
        if (!isValidAmount(amount)) {
            return false;
        }
        // Calculate in decimal so common amounts such as 0.10 + 0.20 settle exactly.
        double total = BigDecimal.valueOf(outstandingBalance).add(BigDecimal.valueOf(amount)).doubleValue();
        if (!Double.isFinite(total)) {
            return false;
        }
        outstandingBalance = total;
        return true;
    }

    @Override
    public boolean payBill(double amount) {
        if (!isValidAmount(amount) || amount > outstandingBalance) {
            return false;
        }
        outstandingBalance = BigDecimal.valueOf(outstandingBalance).subtract(BigDecimal.valueOf(amount)).doubleValue();
        return true;
    }

    @Override
    public void displayInfo() {
        System.out.println("Patient " + this);
    }

    @Override
    public String toString() {
        return super.toString() + " | Diagnosis: " + diagnosis
                + String.format(Locale.ROOT, " | Balance: %.2f KZT", outstandingBalance);
    }
}
