import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Task 8 - Abstract Class, Multiple Interfaces, default & static Interface Methods.
 */
public class AbstractionInterfacesDemo {

    interface Payable {
        double calculateNetFee();
        String getBillingSummary();

        default String formatReceiptLine(String currencySymbol) {
            return String.format("%s -> Net Payable: %s%.2f",
                    getBillingSummary(), currencySymbol, calculateNetFee());
        }

        static boolean isValidFeeAmount(double amount) {
            return !Double.isNaN(amount) && !Double.isInfinite(amount) && amount >= 0.0;
        }
    }

    interface QueueEligible {
        int getQueuePriority();
        int getTokenNumber();
        String getDisplayLabel();
    }

    interface Notifiable {
        String getNotificationTarget();
        void sendNotification(String message);

        default void sendTokenAlert(int tokenNumber) {
            sendNotification("Token #" + tokenNumber + " is now ready at consultation desk.");
        }
    }

    static abstract class AbstractPatient implements Payable, QueueEligible {
        protected final String patientId;
        protected final String name;
        protected final int age;
        protected final int tokenNumber;
        protected final double baseFee;

        AbstractPatient(String patientId, String name, int age, int tokenNumber, double baseFee) {
            if (!Payable.isValidFeeAmount(baseFee)) {
                throw new IllegalArgumentException("Invalid base fee: " + baseFee);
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

        @Override
        public int getTokenNumber() {
            return tokenNumber;
        }

        @Override
        public String getDisplayLabel() {
            return String.format("[%s] %s (%s, age %d)", getVisitType(), name, patientId, age);
        }

        public abstract String getVisitType();
    }

    static class AppointmentPatient extends AbstractPatient implements Notifiable {
        private final String contact;
        private final String slotTime;

        AppointmentPatient(String id, String name, int age, int token, double baseFee, String contact, String slotTime) {
            super(id, name, age, token, baseFee);
            this.contact = contact.trim();
            this.slotTime = slotTime.trim();
        }

        @Override
        public String getVisitType() {
            return "APPOINTMENT@" + slotTime;
        }

        @Override
        public int getQueuePriority() {
            return isSeniorCitizen() ? 2 : 3;
        }

        @Override
        public double calculateNetFee() {
            return isSeniorCitizen() ? baseFee * 0.80 : baseFee * 0.95;
        }

        @Override
        public String getBillingSummary() {
            return "Patient " + patientId + " (" + getVisitType() + ")";
        }

        @Override
        public String getNotificationTarget() {
            return contact;
        }

        @Override
        public void sendNotification(String message) {
            System.out.println("  [SMS -> " + contact + "] " + message);
        }
    }

    static class EmergencyPatient extends AbstractPatient {
        private final double triageSurcharge;

        EmergencyPatient(String id, String name, int age, int token, double baseFee, double triageSurcharge) {
            super(id, name, age, token, baseFee);
            this.triageSurcharge = triageSurcharge;
        }

        @Override
        public String getVisitType() {
            return "EMERGENCY";
        }

        @Override
        public int getQueuePriority() {
            return 1;
        }

        @Override
        public double calculateNetFee() {
            return baseFee + triageSurcharge;
        }

        @Override
        public String getBillingSummary() {
            return "Emergency " + patientId + " (incl. triage)";
        }
    }

    static class DiagnosticLabOrder implements Payable, Notifiable {
        private final String orderId;
        private final String patientContact;
        private final double testCost;

        DiagnosticLabOrder(String orderId, String patientContact, double testCost) {
            if (!Payable.isValidFeeAmount(testCost)) {
                throw new IllegalArgumentException("Invalid test cost");
            }
            this.orderId = orderId;
            this.patientContact = patientContact;
            this.testCost = testCost;
        }

        @Override
        public double calculateNetFee() {
            return testCost;
        }

        @Override
        public String getBillingSummary() {
            return "LabOrder " + orderId;
        }

        @Override
        public String getNotificationTarget() {
            return patientContact;
        }

        @Override
        public void sendNotification(String message) {
            System.out.println("  [LAB-ALERT -> " + patientContact + "] " + message);
        }
    }

    public static void main(String[] args) {
        String inputPath = args.length > 0 ? args[0] : "input.txt";
        List<QueueEligible> queue = new ArrayList<QueueEligible>();
        List<Payable> payables = new ArrayList<Payable>();
        List<Notifiable> notifiables = new ArrayList<Notifiable>();

        int token = 1001;
        try (BufferedReader br = new BufferedReader(new FileReader(inputPath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split(",");
                String kind = parts[0].trim().toUpperCase();
                if ("APPOINTMENT".equals(kind)) {
                    AppointmentPatient ap = new AppointmentPatient(
                            parts[1], parts[2], Integer.parseInt(parts[3].trim()),
                            token++, Double.parseDouble(parts[4].trim()), parts[5], parts[6]);
                    queue.add(ap);
                    payables.add(ap);
                    notifiables.add(ap);
                } else if ("EMERGENCY".equals(kind)) {
                    EmergencyPatient ep = new EmergencyPatient(
                            parts[1], parts[2], Integer.parseInt(parts[3].trim()),
                            token++, Double.parseDouble(parts[4].trim()), Double.parseDouble(parts[5].trim()));
                    queue.add(ep);
                    payables.add(ep);
                } else if ("LAB".equals(kind)) {
                    DiagnosticLabOrder lab = new DiagnosticLabOrder(
                            parts[1].trim(), parts[2].trim(), Double.parseDouble(parts[3].trim()));
                    payables.add(lab);
                    notifiables.add(lab);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading input.txt: " + e.getMessage());
            return;
        }

        Collections.sort(queue, new Comparator<QueueEligible>() {
            @Override
            public int compare(QueueEligible a, QueueEligible b) {
                int pCmp = Integer.compare(a.getQueuePriority(), b.getQueuePriority());
                return (pCmp != 0) ? pCmp : Integer.compare(a.getTokenNumber(), b.getTokenNumber());
            }
        });

        System.out.println("=== TASK 8: QueueEligible Dispatch Order ===");
        for (QueueEligible q : queue) {
            System.out.println("  Priority " + q.getQueuePriority() + " | Token #" + q.getTokenNumber() + " -> " + q.getDisplayLabel());
        }

        System.out.println("\n=== Payable Receipts (using default formatReceiptLine) ===");
        for (Payable p : payables) {
            System.out.println("  " + p.formatReceiptLine("INR "));
        }

        System.out.println("\n=== Notifiable Alerts (using default sendTokenAlert & custom alert) ===");
        for (Notifiable n : notifiables) {
            if (n instanceof QueueEligible) {
                n.sendTokenAlert(((QueueEligible) n).getTokenNumber());
            } else {
                n.sendNotification("Diagnostic report billing confirmed.");
            }
        }
    }
}
