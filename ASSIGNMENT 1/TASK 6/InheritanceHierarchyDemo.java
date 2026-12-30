import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * Task 6 - Inheritance Hierarchy, Constructor Execution Order, and 'super' Demonstration.
 */
public class InheritanceHierarchyDemo {

    static class Patient {
        protected final String patientId;
        protected final String name;
        protected final int age;
        protected final int tokenNumber;
        protected final double baseFee;

        Patient(String patientId, String name, int age, int tokenNumber, double baseFee) {
            System.out.println("  [CTOR-1: Patient] Initializing shared fields for " + patientId);
            if (patientId == null || patientId.trim().isEmpty()) {
                throw new IllegalArgumentException("Blank Patient ID");
            }
            if (age <= 0 || age > 130) {
                throw new IllegalArgumentException("Invalid age: " + age);
            }
            this.patientId = patientId.trim();
            this.name = name.trim();
            this.age = age;
            this.tokenNumber = tokenNumber;
            this.baseFee = baseFee;
        }

        public boolean isSeniorCitizen() {
            return age >= 60;
        }

        public String getCategoryLabel() {
            return "GENERAL";
        }

        public int getPriorityLevel() {
            return isSeniorCitizen() ? 2 : 4;
        }

        public double calculateConsultationFee() {
            return baseFee;
        }

        @Override
        public String toString() {
            return String.format("%s[id=%s, name=%s, age=%d, token=%d, priority=%d, fee=%.2f]",
                    getCategoryLabel(), patientId, name, age, tokenNumber, getPriorityLevel(), calculateConsultationFee());
        }
    }

    static class WalkInPatient extends Patient {
        private final String arrivalWindow;

        WalkInPatient(String id, String name, int age, int tokenNumber, double baseFee, String arrivalWindow) {
            super(id, name, age, tokenNumber, baseFee);
            System.out.println("  [CTOR-2: WalkInPatient] Setting arrivalWindow=" + arrivalWindow);
            this.arrivalWindow = arrivalWindow;
        }

        @Override
        public String getCategoryLabel() {
            return "WALK_IN(" + arrivalWindow + ")";
        }

        @Override
        public int getPriorityLevel() {
            return super.isSeniorCitizen() ? 2 : 4;
        }
    }

    static class AppointmentPatient extends Patient {
        private final String appointmentId;
        private final String slotTime;

        AppointmentPatient(String id, String name, int age, int tokenNumber, double baseFee,
                           String appointmentId, String slotTime) {
            super(id, name, age, tokenNumber, baseFee);
            System.out.println("  [CTOR-2: AppointmentPatient] Setting appointmentId=" + appointmentId + ", slot=" + slotTime);
            this.appointmentId = appointmentId;
            this.slotTime = slotTime;
        }

        @Override
        public String getCategoryLabel() {
            return "APPOINTMENT(" + appointmentId + "@" + slotTime + ")";
        }

        @Override
        public int getPriorityLevel() {
            return super.isSeniorCitizen() ? 2 : 3;
        }
    }

    static class EmergencyPatient extends Patient {
        private final int severityCode;
        private final double emergencySurcharge;

        EmergencyPatient(String id, String name, int age, int tokenNumber, double baseFee,
                         int severityCode, double emergencySurcharge) {
            super(id, name, age, tokenNumber, baseFee);
            System.out.println("  [CTOR-2: EmergencyPatient] Setting severity=" + severityCode + ", surcharge=" + emergencySurcharge);
            if (severityCode < 1 || severityCode > 5) {
                throw new IllegalArgumentException("Severity code must be 1..5");
            }
            this.severityCode = severityCode;
            this.emergencySurcharge = emergencySurcharge;
        }

        @Override
        public String getCategoryLabel() {
            return "EMERGENCY(Sev-" + severityCode + ")";
        }

        @Override
        public int getPriorityLevel() {
            return 1;
        }

        @Override
        public double calculateConsultationFee() {
            return super.calculateConsultationFee() + emergencySurcharge;
        }
    }

    public static void main(String[] args) {
        String inputPath = args.length > 0 ? args[0] : "input.txt";
        System.out.println("=== TASK 6: Inheritance Hierarchy & Constructor Execution Order ===");
        int token = 1001;

        try (BufferedReader br = new BufferedReader(new FileReader(inputPath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(",");
                String type = parts[0].trim().toUpperCase();
                String id = parts[1].trim();
                String name = parts[2].trim();
                int age = Integer.parseInt(parts[3].trim());
                double baseFee = Double.parseDouble(parts[4].trim());

                System.out.println("\nCreating " + type + " for " + id + ":");
                Patient p;
                if ("WALK_IN".equals(type)) {
                    p = new WalkInPatient(id, name, age, token++, baseFee, parts[5].trim());
                } else if ("APPOINTMENT".equals(type)) {
                    p = new AppointmentPatient(id, name, age, token++, baseFee, parts[5].trim(), parts[6].trim());
                } else {
                    p = new EmergencyPatient(id, name, age, token++, baseFee,
                            Integer.parseInt(parts[5].trim()), Double.parseDouble(parts[6].trim()));
                }
                System.out.println("  -> Result: " + p);
            }
        } catch (IOException e) {
            System.err.println("Failed reading input.txt: " + e.getMessage());
        }
    }
}
