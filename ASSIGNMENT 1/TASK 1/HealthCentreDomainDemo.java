import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Task 1 - Problem Analysis & Domain Entity Identification Demo.
 * Reads sample records from input.txt and prints entity mapping,
 * business rule verification, and daily summary counts.
 */
public class HealthCentreDomainDemo {

    static class PatientRecord {
        String id;
        String name;
        int age;
        String category;
        String doctorId;
        String requestedSlot;
        int token;

        PatientRecord(String id, String name, int age, String category, String doctorId, String requestedSlot, int token) {
            this.id = id;
            this.name = name;
            this.age = age;
            this.category = category;
            this.doctorId = doctorId;
            this.requestedSlot = requestedSlot;
            this.token = token;
        }

        int priorityRank() {
            if ("EMERGENCY".equalsIgnoreCase(category)) {
                return 1;
            }
            if (age >= 60) {
                return 2;
            }
            if ("APPOINTMENT".equalsIgnoreCase(category)) {
                return 3;
            }
            return 4;
        }
    }

    public static void main(String[] args) {
        String inputPath = args.length > 0 ? args[0] : "input.txt";
        List<PatientRecord> records = new ArrayList<PatientRecord>();
        List<String> bookedDoctorSlots = new ArrayList<String>();
        int nextToken = 1001;

        System.out.println("=== TASK 1: Health-Centre Domain Analysis Verification ===");
        try (BufferedReader br = new BufferedReader(new FileReader(inputPath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(",");
                String id = parts[0].trim();
                String name = parts[1].trim();
                int age = Integer.parseInt(parts[2].trim());
                String category = parts[3].trim();
                String doctorId = parts[4].trim();
                String slot = parts[5].trim();

                String slotKey = doctorId + "@" + slot;
                if ("APPOINTMENT".equalsIgnoreCase(category)) {
                    if (bookedDoctorSlots.contains(slotKey)) {
                        System.out.println("[CONFLICT] Slot " + slotKey + " already booked; cannot confirm for " + id + " (" + name + ").");
                        continue;
                    }
                    bookedDoctorSlots.add(slotKey);
                }

                PatientRecord rec = new PatientRecord(id, name, age, category, doctorId, slot, nextToken++);
                records.add(rec);
                System.out.printf("[REGISTERED] Token #%d | %-6s | %-18s | Age:%3d | %-11s | Priority:%d | Doctor:%s | Slot:%s%n",
                        rec.token, rec.id, rec.name, rec.age, rec.category, rec.priorityRank(), rec.doctorId, rec.requestedSlot);
            }
        } catch (IOException e) {
            System.err.println("Failed to read input file: " + e.getMessage());
            return;
        }

        System.out.println("\n--- Summary of Validated Domain Registrations ---");
        System.out.println("Total accepted registrations: " + records.size());
        System.out.println("Unique tokens issued: 1001 to " + (nextToken - 1));
    }
}
