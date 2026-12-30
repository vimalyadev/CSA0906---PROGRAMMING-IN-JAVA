import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;

/**
 * Task 3 - Decision and Iteration Logic Verification.
 * Implements AllocateNextAvailableSlot and SelectNextPatient.
 */
public class QueueAndSlotLogicDemo {

    public static int allocateNextAvailableSlot(boolean[][] slotBooked, String[][] slotTimes,
                                                  int doctorIndex, int preferredStartIndex) {
        if (doctorIndex < 0 || doctorIndex >= slotBooked.length) {
            System.out.println("  [SLOT] Error: Invalid doctor index " + doctorIndex);
            return -1;
        }
        int totalSlots = slotBooked[doctorIndex].length;
        if (totalSlots == 0) {
            System.out.println("  [SLOT] No slots configured for doctor #" + doctorIndex + "; redirect to waitlist.");
            return -1;
        }
        if (preferredStartIndex < 0) {
            preferredStartIndex = 0;
        }
        if (preferredStartIndex >= totalSlots) {
            System.out.println("  [SLOT] Preferred index " + preferredStartIndex + " past shift end; redirect to waitlist.");
            return -1;
        }

        for (int s = preferredStartIndex; s < totalSlots; s++) {
            if (slotBooked[doctorIndex][s]) {
                continue;
            }
            slotBooked[doctorIndex][s] = true;
            System.out.println("  [SLOT] Allocated Doctor #" + doctorIndex + " slot " + slotTimes[doctorIndex][s] + " (index " + s + ")");
            return s;
        }

        System.out.println("  [SLOT] All remaining slots full for Doctor #" + doctorIndex + ". Action: Offer Walk-In Waitlist or Alternate Doctor.");
        return -1;
    }

    public static String selectNextPatient(String[][] waitingQueues, int[] queueCounts) {
        String selectedPatientId = "NONE";
        int tier = 0;

        while (tier < waitingQueues.length) {
            if (queueCounts[tier] == 0) {
                tier++;
                continue;
            }

            selectedPatientId = waitingQueues[tier][0];
            for (int i = 0; i < queueCounts[tier] - 1; i++) {
                waitingQueues[tier][i] = waitingQueues[tier][i + 1];
            }
            waitingQueues[tier][queueCounts[tier] - 1] = null;
            queueCounts[tier]--;

            switch (tier) {
                case 0:
                    System.out.println("  [DISPATCH] EMERGENCY priority: " + selectedPatientId);
                    break;
                case 1:
                    System.out.println("  [DISPATCH] SENIOR CITIZEN priority: " + selectedPatientId);
                    break;
                case 2:
                    System.out.println("  [DISPATCH] APPOINTMENT priority: " + selectedPatientId);
                    break;
                default:
                    System.out.println("  [DISPATCH] WALK-IN priority: " + selectedPatientId);
                    break;
            }
            break;
        }

        if ("NONE".equals(selectedPatientId)) {
            System.out.println("  [DISPATCH] All waiting queues are empty.");
        }
        return selectedPatientId;
    }

    public static void main(String[] args) {
        String inputPath = args.length > 0 ? args[0] : "input.txt";

        String[][] slotTimes = {
            {"09:00", "09:15", "09:30"},
            {"10:00", "10:15"},
            {}
        };
        boolean[][] slotBooked = {
            {true, false, false},
            {true, true},
            {}
        };

        String[][] waitingQueues = new String[4][10];
        int[] queueCounts = new int[4];

        System.out.println("=== TASK 3: Slot Allocation Requests (from input.txt) ===");
        try (BufferedReader br = new BufferedReader(new FileReader(inputPath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(",");
                String cmd = parts[0].trim();
                if ("SLOT".equalsIgnoreCase(cmd)) {
                    int docIdx = Integer.parseInt(parts[1].trim());
                    int prefIdx = Integer.parseInt(parts[2].trim());
                    allocateNextAvailableSlot(slotBooked, slotTimes, docIdx, prefIdx);
                } else if ("QUEUE".equalsIgnoreCase(cmd)) {
                    String pid = parts[1].trim();
                    int age = Integer.parseInt(parts[2].trim());
                    String cat = parts[3].trim();
                    int tier;
                    if ("EMERGENCY".equalsIgnoreCase(cat)) {
                        tier = 0;
                    } else if (age >= 60) {
                        tier = 1;
                    } else if ("APPOINTMENT".equalsIgnoreCase(cat)) {
                        tier = 2;
                    } else {
                        tier = 3;
                    }
                    waitingQueues[tier][queueCounts[tier]++] = pid + "(age=" + age + "," + cat + ")";
                }
            }
        } catch (IOException e) {
            System.err.println("Failed reading input: " + e.getMessage());
            return;
        }

        System.out.println("\n=== TASK 3: Priority Queue Dispatch Sequence ===");
        System.out.println("Initial tier counts: " + Arrays.toString(queueCounts));
        while (true) {
            String next = selectNextPatient(waitingQueues, queueCounts);
            if ("NONE".equals(next)) {
                break;
            }
        }
    }
}
