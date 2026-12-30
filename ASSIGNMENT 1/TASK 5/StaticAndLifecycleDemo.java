import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Task 5 - Static Members, Multi-Branch Limitations, and Object Lifecycle / GC Eligibility Demo.
 */
public class StaticAndLifecycleDemo {

    static class PatientRecord {
        public static final int MAX_DAILY_TOKENS = 500;
        private static int tokenSequence = 1000;
        private static int registeredPatientCount = 0;

        private final String patientId;
        private final String name;
        private final int tokenNumber;

        PatientRecord(String patientId, String name) {
            if (registeredPatientCount >= MAX_DAILY_TOKENS) {
                throw new IllegalStateException("Daily token limit reached: " + MAX_DAILY_TOKENS);
            }
            this.patientId = patientId;
            this.name = name;
            this.tokenNumber = allocateNextToken();
            registeredPatientCount++;
        }

        public static synchronized int allocateNextToken() {
            return ++tokenSequence;
        }

        public static int getRegisteredPatientCount() {
            return registeredPatientCount;
        }

        public static int peekNextToken() {
            return tokenSequence + 1;
        }

        @Override
        protected void finalize() throws Throwable {
            System.out.println("  [GC-FINALIZE] Reclaiming temporary PatientRecord: " + patientId + " (Token #" + tokenNumber + ")");
            super.finalize();
        }

        @Override
        public String toString() {
            return "PatientRecord[id=" + patientId + ", name=" + name + ", token=" + tokenNumber + "]";
        }
    }

    static class ClinicBranch {
        private final String branchCode;
        private int localTokenSeq = 1000;
        private int localCount = 0;

        ClinicBranch(String branchCode) {
            this.branchCode = branchCode;
        }

        public synchronized String issueBranchToken(String patientId) {
            localCount++;
            return branchCode + "-" + (++localTokenSeq) + " (" + patientId + ")";
        }

        public int getLocalCount() {
            return localCount;
        }
    }

    private static void createTransientPatient() {
        PatientRecord temp = new PatientRecord("P-TEMP", "Transient WalkIn");
        System.out.println("Inside method created: " + temp + " -> local ref will die on return.");
    }

    public static void main(String[] args) throws InterruptedException {
        String inputPath = args.length > 0 ? args[0] : "input.txt";
        List<PatientRecord> activeRegistry = new ArrayList<PatientRecord>();

        System.out.println("=== TASK 5: Static Members & Shared Counter Demo ===");
        System.out.println("Before registrations -> count=" + PatientRecord.getRegisteredPatientCount()
                + ", nextToken=" + PatientRecord.peekNextToken());

        try (BufferedReader br = new BufferedReader(new FileReader(inputPath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(",");
                PatientRecord rec = new PatientRecord(parts[0].trim(), parts[1].trim());
                activeRegistry.add(rec);
                System.out.println("Registered: " + rec + " | Total static count=" + PatientRecord.getRegisteredPatientCount());
            }
        } catch (IOException e) {
            System.err.println("Error reading input.txt: " + e.getMessage());
        }

        System.out.println("\n=== Multi-Branch Limitation vs Instance-Scoped Branch Counters ===");
        ClinicBranch mainBranch = new ClinicBranch("BR-MAIN");
        ClinicBranch northBranch = new ClinicBranch("BR-NORTH");
        System.out.println("Main Branch issued : " + mainBranch.issueBranchToken("P201"));
        System.out.println("North Branch issued: " + northBranch.issueBranchToken("P301"));
        System.out.println("Main Branch issued : " + mainBranch.issueBranchToken("P202"));
        System.out.println("Independent branch counts -> MAIN=" + mainBranch.getLocalCount()
                + ", NORTH=" + northBranch.getLocalCount());

        System.out.println("\n=== Object Lifetime & GC Eligibility Demo ===");
        PatientRecord refA = new PatientRecord("P-NULL", "Nullified Object");
        PatientRecord refB = new PatientRecord("P-REASSIGN", "Old Reassigned Object");
        System.out.println("Live refs: " + refA + ", " + refB);

        refA = null;
        refB = new PatientRecord("P-NEW", "New Reassigned Object");
        createTransientPatient();

        System.out.println("Requesting GC hint (System.gc()) for unreachable objects...");
        System.gc();
        Thread.sleep(200);
        System.out.println("Active registry retained size (still reachable): " + activeRegistry.size());
        System.out.println("Final static registeredPatientCount: " + PatientRecord.getRegisteredPatientCount());
    }
}
