import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Arrays;

/**
 * Task 2 - Data Types, Jagged Arrays, Validation, Precision & Overflow Demo.
 */
public class DataRepresentationDemo {

    public enum PaymentStatus {
        PENDING, PAID, SUBSIDISED, WAIVED, REFUNDED
    }

    public static void main(String[] args) {
        String inputPath = args.length > 0 ? args[0] : "input.txt";

        String[] doctorIds = {"D01", "D02", "D03"};
        String[][] doctorSlots = {
            {"09:00", "09:15", "09:30", "09:45"},
            {"10:00", "10:30", "11:00"},
            {"14:00", "14:15", "14:30", "14:45", "15:00"}
        };
        boolean[][] slotBooked = new boolean[doctorIds.length][];
        for (int i = 0; i < doctorIds.length; i++) {
            slotBooked[i] = new boolean[doctorSlots[i].length];
        }
        slotBooked[0][0] = true;
        slotBooked[0][3] = true;
        slotBooked[1][1] = true;

        String[][] waitingLists = {
            {"T1003(P103)"},
            {"T1002(P102)", "T1006(P106)"},
            {"T1001(P101)"},
            {"T1005(P105)"}
        };

        System.out.println("=== TASK 2: Jagged Arrays for Doctor Slots & Waiting Lists ===");
        for (int i = 0; i < doctorIds.length; i++) {
            System.out.print(doctorIds[i] + " (" + doctorSlots[i].length + " slots): ");
            for (int j = 0; j < doctorSlots[i].length; j++) {
                System.out.print(doctorSlots[i][j] + (slotBooked[i][j] ? "[BOOKED] " : "[FREE] "));
            }
            System.out.println();
        }
        System.out.println("Waiting Lists (Jagged): " + Arrays.deepToString(waitingLists));

        System.out.println("\n=== Input Parsing & Type Validation (from input.txt) ===");
        BigDecimal totalFeesExact = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        double totalFeesDouble = 0.0;

        try (BufferedReader br = new BufferedReader(new FileReader(inputPath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(",");
                try {
                    String patientId = parts[0].trim();
                    if (patientId.isEmpty()) {
                        throw new IllegalArgumentException("Blank Patient ID");
                    }
                    int age = Integer.parseInt(parts[1].trim());
                    if (age < 0 || age > 130) {
                        throw new IllegalArgumentException("Age out of valid range (0..130): " + age);
                    }
                    LocalDateTime apptTime = LocalDateTime.parse(parts[2].trim());
                    int tokenNumber = Integer.parseInt(parts[3].trim());
                    if (tokenNumber <= 0) {
                        throw new IllegalArgumentException("Token must be positive: " + tokenNumber);
                    }
                    BigDecimal fee = new BigDecimal(parts[4].trim()).setScale(2, RoundingMode.HALF_UP);
                    if (fee.compareTo(BigDecimal.ZERO) < 0) {
                        throw new IllegalArgumentException("Fee cannot be negative: " + fee);
                    }
                    PaymentStatus status = PaymentStatus.valueOf(parts[5].trim().toUpperCase());

                    totalFeesExact = totalFeesExact.add(fee);
                    totalFeesDouble += Double.parseDouble(parts[4].trim());

                    System.out.printf("[VALID] ID=%s | Age=%d | Time=%s | Token=%d | Fee=%s | Status=%s%n",
                            patientId, age, apptTime, tokenNumber, fee, status);
                } catch (DateTimeParseException | IllegalArgumentException ex) {
                    System.out.println("[REJECTED] Row '" + line + "' -> " + ex.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading input file: " + e.getMessage());
        }

        System.out.println("\n=== Precision & Overflow Risk Demonstration ===");
        double d1 = 500.10;
        double d2 = 250.20;
        System.out.println("double (0.10 + 0.20)         = " + (0.10 + 0.20));
        System.out.println("BigDecimal (0.10 + 0.20)     = " + new BigDecimal("0.10").add(new BigDecimal("0.20")));
        System.out.println("double (500.10 + 250.20)     = " + (d1 + d2));
        System.out.println("BigDecimal (500.10 + 250.20) = " + new BigDecimal("500.10").add(new BigDecimal("250.20")));
        System.out.println("Parsed total (double)        = " + totalFeesDouble);
        System.out.println("Parsed total (BigDecimal)    = " + totalFeesExact);

        byte smallToken = 127;
        smallToken++;
        System.out.println("byte token overflow (127 + 1) = " + smallToken + " (int avoids this up to 2,147,483,647)");
    }
}
