package com.simats.clinic.application;

import com.simats.clinic.model.Appointment;
import com.simats.clinic.model.Bill;
import com.simats.clinic.model.Doctor;
import com.simats.clinic.model.Patient;
import com.simats.clinic.service.ClinicService;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class ClinicApp {
    public static void main(String[] args) {
        String inputPath = args.length > 0 ? args[0] : "input.txt";
        ClinicService service = new ClinicService();

        System.out.println("=== TASK 9: Encapsulation, Packages & Validation Verification ===");
        service.addDoctor(new Doctor("D01", "Dr. Kavitha", "General Medicine", 400.00));
        service.addDoctor(new Doctor("D02", "Dr. Aravind", "Cardiology", 700.00));

        try {
            new Doctor("D99", "Dr. Invalid", "ENT", -250.00);
        } catch (IllegalArgumentException ex) {
            System.out.println("[BLOCKED NEGATIVE FEE] " + ex.getMessage());
        }

        try (BufferedReader br = new BufferedReader(new FileReader(inputPath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split(",", -1);
                String pid = parts[0].trim();
                String name = parts[1].trim();
                int age = Integer.parseInt(parts[2].trim());
                String cat = parts[3].trim();
                String docId = parts[4].trim();
                String slot = parts[5].trim();

                try {
                    Patient p = service.registerPatient(pid, name, age, cat);
                    Appointment apt = service.bookAppointment(p.getPatientId(), docId, slot);
                    Bill b = service.generateBill(apt);
                    b.markPaid();
                    System.out.println("[ACCEPTED] " + p + " -> " + apt + " -> " + b);
                } catch (RuntimeException ex) {
                    System.out.println("[REJECTED] Row '" + line + "' -> " + ex.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading input.txt: " + e.getMessage());
        }

        try {
            Patient pValid = new Patient("P900", "Test User", 30, "WALK_IN");
            pValid.setAge(-5);
        } catch (IllegalArgumentException ex) {
            System.out.println("[BLOCKED INVALID SETTER] " + ex.getMessage());
        }
    }
}
