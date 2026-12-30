import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * Task 4 - Classes, Objects, Overloaded Constructors, 'this', 'super', and Invalid-State Prevention.
 */
public class ClinicEntitiesDemo {

    static class ClinicPerson {
        protected final String id;
        protected String name;
        protected int age;

        ClinicPerson(String id, String name, int age) {
            if (id == null || id.trim().isEmpty()) {
                throw new IllegalArgumentException("ID cannot be blank");
            }
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("Name cannot be blank");
            }
            if (age <= 0 || age > 130) {
                throw new IllegalArgumentException("Invalid age: " + age);
            }
            this.id = id.trim();
            this.name = name.trim();
            this.age = age;
        }
    }

    static class Patient extends ClinicPerson {
        private final String category;
        private final String phone;

        Patient(String id, String name, int age) {
            this(id, name, age, "WALK_IN", "N/A");
        }

        Patient(String id, String name, int age, String category, String phone) {
            super(id, name, age);
            if (category == null || category.trim().isEmpty()) {
                throw new IllegalArgumentException("Category cannot be blank");
            }
            this.category = category.trim().toUpperCase();
            this.phone = (phone == null || phone.trim().isEmpty()) ? "N/A" : phone.trim();
        }

        boolean isSeniorCitizen() {
            return this.age >= 60;
        }

        @Override
        public String toString() {
            return String.format("Patient[id=%s, name=%s, age=%d, category=%s, phone=%s]",
                    id, name, age, category, phone);
        }
    }

    static class Doctor extends ClinicPerson {
        private final String specialisation;
        private final double consultationFee;

        Doctor(String id, String name, int age, String specialisation, double consultationFee) {
            super(id, name, age);
            if (specialisation == null || specialisation.trim().isEmpty()) {
                throw new IllegalArgumentException("Specialisation cannot be blank");
            }
            if (consultationFee < 0) {
                throw new IllegalArgumentException("Consultation fee cannot be negative: " + consultationFee);
            }
            this.specialisation = specialisation.trim();
            this.consultationFee = consultationFee;
        }

        double getConsultationFee() {
            return this.consultationFee;
        }

        @Override
        public String toString() {
            return String.format("Doctor[id=%s, name=%s, spec=%s, fee=%.2f]",
                    id, name, specialisation, consultationFee);
        }
    }

    static class Appointment {
        private static int autoSeq = 1;
        private final String appointmentId;
        private final Patient patient;
        private final Doctor doctor;
        private final String slotTime;

        Appointment(Patient patient, Doctor doctor, String slotTime) {
            this("APT-" + (autoSeq++), patient, doctor, slotTime);
        }

        Appointment(String appointmentId, Patient patient, Doctor doctor, String slotTime) {
            if (appointmentId == null || appointmentId.trim().isEmpty()) {
                throw new IllegalArgumentException("Appointment ID cannot be blank");
            }
            if (patient == null || doctor == null) {
                throw new IllegalArgumentException("Appointment requires valid non-null Patient and Doctor");
            }
            if (slotTime == null || slotTime.trim().isEmpty()) {
                throw new IllegalArgumentException("Slot time cannot be blank");
            }
            this.appointmentId = appointmentId.trim();
            this.patient = patient;
            this.doctor = doctor;
            this.slotTime = slotTime.trim();
        }

        Doctor getDoctor() {
            return this.doctor;
        }

        Patient getPatient() {
            return this.patient;
        }

        @Override
        public String toString() {
            return String.format("Appointment[id=%s, patient=%s, doctor=%s, slot=%s]",
                    appointmentId, patient.id, doctor.id, slotTime);
        }
    }

    static class Bill {
        private final String billId;
        private final Appointment appointment;
        private final double baseFee;
        private final double discount;
        private final double netAmount;
        private String paymentStatus;

        Bill(String billId, Appointment appointment) {
            this(billId, appointment, 0.0);
        }

        Bill(String billId, Appointment appointment, double discount) {
            if (billId == null || billId.trim().isEmpty()) {
                throw new IllegalArgumentException("Bill ID cannot be blank");
            }
            if (appointment == null) {
                throw new IllegalArgumentException("Bill requires a non-null Appointment");
            }
            double fee = appointment.getDoctor().getConsultationFee();
            if (discount < 0 || discount > fee) {
                throw new IllegalArgumentException("Invalid discount " + discount + " for base fee " + fee);
            }
            this.billId = billId.trim();
            this.appointment = appointment;
            this.baseFee = fee;
            this.discount = discount;
            this.netAmount = fee - discount;
            this.paymentStatus = "PENDING";
        }

        void markPaid() {
            this.paymentStatus = "PAID";
        }

        @Override
        public String toString() {
            return String.format("Bill[id=%s, patient=%s, base=%.2f, discount=%.2f, net=%.2f, status=%s]",
                    billId, appointment.getPatient().id, baseFee, discount, netAmount, paymentStatus);
        }
    }

    public static void main(String[] args) {
        String inputPath = args.length > 0 ? args[0] : "input.txt";
        Doctor defaultDoctor = new Doctor("D01", "Dr. Kavitha", 42, "General Medicine", 400.00);
        System.out.println("=== TASK 4: Object Creation & Invalid-State Prevention ===");
        System.out.println("Created " + defaultDoctor);

        int billSeq = 1;
        try (BufferedReader br = new BufferedReader(new FileReader(inputPath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                try {
                    String pid = parts[0].trim();
                    String pname = parts[1].trim();
                    int age = Integer.parseInt(parts[2].trim());
                    String cat = parts[3].trim();
                    String slot = parts[4].trim();
                    double discount = Double.parseDouble(parts[5].trim());

                    Patient p = cat.isEmpty()
                            ? new Patient(pid, pname, age)
                            : new Patient(pid, pname, age, cat, "9876543210");
                    Appointment apt = new Appointment(p, defaultDoctor, slot);
                    Bill bill = (discount == 0.0)
                            ? new Bill("B-" + (billSeq++), apt)
                            : new Bill("B-" + (billSeq++), apt, discount);
                    bill.markPaid();

                    System.out.println("[CREATED] " + p);
                    System.out.println("          " + apt);
                    System.out.println("          " + bill);
                } catch (IllegalArgumentException ex) {
                    System.out.println("[PREVENTED INVALID STATE] Row '" + line + "' -> " + ex.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading input.txt: " + e.getMessage());
        }
    }
}
