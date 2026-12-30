import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Task 7 - Method Overriding, Compile-Time Overloading, Runtime Polymorphism,
 * Dynamic Dispatch, final, equals(), and hashCode().
 */
public class PolymorphismDemo {

    static class Patient {
        private final String patientId;
        protected final String name;
        protected final int age;
        protected final double baseFee;

        Patient(String patientId, String name, int age, double baseFee) {
            this.patientId = patientId.trim();
            this.name = name.trim();
            this.age = age;
            this.baseFee = baseFee;
        }

        public final String getPatientId() {
            return patientId;
        }

        public int calculatePriority() {
            return (age >= 60) ? 2 : 4;
        }

        public double calculateFee() {
            return baseFee;
        }

        public double calculateFee(double discountRate) {
            return calculateFee() * (1.0 - discountRate);
        }

        public double calculateFee(double discountRate, double labCharge) {
            return calculateFee(discountRate) + labCharge;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Patient)) return false;
            Patient other = (Patient) o;
            return Objects.equals(this.patientId, other.patientId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(patientId);
        }

        @Override
        public String toString() {
            return String.format("%s[id=%s, name=%s, age=%d, priority=%d, fee=%.2f]",
                    getClass().getSimpleName(), patientId, name, age, calculatePriority(), calculateFee());
        }
    }

    static class WalkInPatient extends Patient {
        WalkInPatient(String id, String name, int age, double baseFee) {
            super(id, name, age, baseFee);
        }

        @Override
        public int calculatePriority() {
            return (age >= 60) ? 2 : 4;
        }

        @Override
        public double calculateFee() {
            return (age >= 60) ? baseFee * 0.85 : baseFee;
        }
    }

    static class AppointmentPatient extends Patient {
        AppointmentPatient(String id, String name, int age, double baseFee) {
            super(id, name, age, baseFee);
        }

        @Override
        public int calculatePriority() {
            return (age >= 60) ? 2 : 3;
        }

        @Override
        public double calculateFee() {
            return (age >= 60) ? baseFee * 0.80 : baseFee * 0.95;
        }
    }

    static class EmergencyPatient extends Patient {
        private final double surcharge;

        EmergencyPatient(String id, String name, int age, double baseFee, double surcharge) {
            super(id, name, age, baseFee);
            this.surcharge = surcharge;
        }

        @Override
        public int calculatePriority() {
            return 1;
        }

        @Override
        public double calculateFee() {
            return super.calculateFee() + surcharge;
        }
    }

    public static void main(String[] args) {
        String inputPath = args.length > 0 ? args[0] : "input.txt";
        Patient[] patients = new Patient[5];
        int count = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(inputPath))) {
            String line;
            while ((line = br.readLine()) != null && count < patients.length) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split(",");
                String type = parts[0].trim().toUpperCase();
                String id = parts[1].trim();
                String name = parts[2].trim();
                int age = Integer.parseInt(parts[3].trim());
                double baseFee = Double.parseDouble(parts[4].trim());
                if ("EMERGENCY".equals(type)) {
                    patients[count++] = new EmergencyPatient(id, name, age, baseFee, Double.parseDouble(parts[5].trim()));
                } else if ("APPOINTMENT".equals(type)) {
                    patients[count++] = new AppointmentPatient(id, name, age, baseFee);
                } else {
                    patients[count++] = new WalkInPatient(id, name, age, baseFee);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading input.txt: " + e.getMessage());
            return;
        }

        System.out.println("=== TASK 7: Runtime Polymorphism via Parent-Type Array (Patient[]) ===");
        for (int i = 0; i < count; i++) {
            Patient p = patients[i];
            System.out.println(p);
        }

        System.out.println("\n=== Compile-Time Overloading Demonstration ===");
        Patient sample = patients[0];
        System.out.printf("calculateFee()             = %.2f%n", sample.calculateFee());
        System.out.printf("calculateFee(0.10)         = %.2f (10%% extra promo)%n", sample.calculateFee(0.10));
        System.out.printf("calculateFee(0.10, 150.00) = %.2f (10%% promo + 150 lab)%n", sample.calculateFee(0.10, 150.00));

        System.out.println("\n=== equals() & hashCode() Contract Verification ===");
        Patient duplicateLookup = new WalkInPatient("P103", "Duplicate Name", 41, 100.0);
        Set<Patient> patientSet = new HashSet<Patient>();
        for (int i = 0; i < count; i++) {
            patientSet.add(patients[i]);
        }
        System.out.println("Set contains duplicate ID P103? " + patientSet.contains(duplicateLookup));
        System.out.println("Adding duplicate P103 succeeded? " + patientSet.add(duplicateLookup) + " (Set size=" + patientSet.size() + ")");
    }
}
