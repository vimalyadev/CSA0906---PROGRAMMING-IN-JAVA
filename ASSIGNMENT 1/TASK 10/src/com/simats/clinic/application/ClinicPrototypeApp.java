package com.simats.clinic.application;

import com.simats.clinic.model.Bill;
import com.simats.clinic.model.Doctor;
import com.simats.clinic.model.PatientCategory;
import com.simats.clinic.service.HealthCentreEngine;
import com.simats.clinic.service.HealthCentreEngine.QueuedVisit;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ClinicPrototypeApp {

    private static int passed = 0;
    private static int failed = 0;

    private static void recordTest(String tcId, String desc, String expected, String actual, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.printf("| %-6s | %-38s | %-28s | %-28s | %-4s |%n",
                tcId, truncate(desc, 38), truncate(expected, 28), truncate(actual, 28), ok ? "PASS" : "FAIL");
    }

    private static String truncate(String s, int max) {
        return (s.length() <= max) ? s : s.substring(0, max - 3) + "...";
    }

    public static void main(String[] args) {
        String inputPath = args.length > 0 ? args[0] : "input.txt";
        long startNs = System.nanoTime();

        HealthCentreEngine engine = new HealthCentreEngine();
        engine.registerDoctor(new Doctor("D01", "Dr. Kavitha", "General Medicine", 400.00,
                new String[]{"09:00", "09:15", "09:30"}));
        engine.registerDoctor(new Doctor("D02", "Dr. Aravind", "Cardiology", 800.00,
                new String[]{"10:00", "10:15"}));

        System.out.println("=== TASK 10 PART A: Integrated Daily Workflow (from input.txt) ===");
        try (BufferedReader br = new BufferedReader(new FileReader(inputPath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] p = line.split(",", -1);
                String pid = p[0].trim();
                String name = p[1].trim();
                int age = Integer.parseInt(p[2].trim());
                PatientCategory cat = PatientCategory.valueOf(p[3].trim().toUpperCase());
                boolean subsidy = Boolean.parseBoolean(p[4].trim());
                String docId = p[5].trim();
                String slot = p[6].trim();
                String link = p.length > 7 ? p[7].trim() : "";

                try {
                    QueuedVisit v = engine.registerAndEnqueue(pid, name, age, cat, subsidy, docId, slot, link);
                    System.out.printf("  [ENQUEUED] Token #%d | %s | Doctor=%s | %s%n",
                            v.getTokenNumber(), v.getPatient(), v.getDoctor().getDoctorId(),
                            v.getAppointment() == null ? "QUEUE_ONLY" : v.getAppointment());
                } catch (RuntimeException ex) {
                    System.out.println("  [REJECTED] " + pid + " -> " + ex.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading input.txt: " + e.getMessage());
            return;
        }

        System.out.println("\n=== TASK 10 PART B: Priority Queue Dispatch & Billing ===");
        List<String> dispatchOrder = new ArrayList<String>();
        QueuedVisit next;
        while ((next = engine.dispatchNextPatient()) != null) {
            dispatchOrder.add(next.getPatient().getPatientId());
            Bill bill = engine.generateBill(next);
            bill.markPaid();
            System.out.printf("  [SERVED] Token #%d (prio=%d) %-18s -> %s%n",
                    next.getTokenNumber(), next.getPatient().calculatePriority(),
                    next.getPatient().getName(), bill);
        }
        System.out.println("Dispatch Sequence : " + dispatchOrder);
        System.out.println("End-of-Day Report : " + engine.generateDailySummary());

        System.out.println("\n=== TASK 10 PART C: Automated Test Suite (Normal, Boundary, Invalid & Extension) ===");
        System.out.println("+--------+----------------------------------------+------------------------------+------------------------------+------+");
        System.out.println("| TC-ID  | Test Scenario                          | Expected                     | Actual                       | Stat |");
        System.out.println("+--------+----------------------------------------+------------------------------+------------------------------+------+");

        HealthCentreEngine testEng = new HealthCentreEngine();
        testEng.registerDoctor(new Doctor("D01", "Dr. Test", "General", 500.00, new String[]{"09:00", "09:15"}));

        QueuedVisit v1 = testEng.registerAndEnqueue("T01", "Normal Apt", 30, PatientCategory.APPOINTMENT, false, "D01", "09:00", "");
        Bill b1 = testEng.generateBill(v1);
        recordTest("TC01", "Normal in-person appointment fee", "500.00", String.format("%.2f", b1.getNetAmount()),
                Math.abs(b1.getNetAmount() - 500.00) < 0.01);

        QueuedVisit v2 = testEng.registerAndEnqueue("T02", "Boundary Senior", 60, PatientCategory.WALK_IN, false, "D01", "", "");
        Bill b2 = testEng.generateBill(v2);
        recordTest("TC02", "Boundary age=60 senior 20% discount", "prio=2, fee=400.00",
                "prio=" + v2.getPatient().calculatePriority() + ", fee=" + String.format("%.2f", b2.getNetAmount()),
                v2.getPatient().calculatePriority() == 2 && Math.abs(b2.getNetAmount() - 400.00) < 0.01);

        QueuedVisit v3 = testEng.registerAndEnqueue("T03", "Max Valid Age", 130, PatientCategory.WALK_IN, false, "D01", "", "");
        recordTest("TC03", "Boundary max age=130 accepted", "Accepted (prio=2)",
                "Accepted (prio=" + v3.getPatient().calculatePriority() + ")", v3.getPatient().getAge() == 130);

        String tc04Actual = "NO_EXCEPTION";
        try {
            testEng.registerAndEnqueue("T04", "Too Old", 131, PatientCategory.WALK_IN, false, "D01", "", "");
        } catch (IllegalArgumentException ex) {
            tc04Actual = "REJECTED_AGE";
        }
        recordTest("TC04", "Invalid age=131 rejected", "REJECTED_AGE", tc04Actual, "REJECTED_AGE".equals(tc04Actual));

        String tc05Actual = "NO_EXCEPTION";
        try {
            testEng.registerAndEnqueue("  ", "Blank ID", 25, PatientCategory.WALK_IN, false, "D01", "", "");
        } catch (IllegalArgumentException ex) {
            tc05Actual = "REJECTED_BLANK_ID";
        }
        recordTest("TC05", "Invalid blank Patient ID rejected", "REJECTED_BLANK_ID", tc05Actual, "REJECTED_BLANK_ID".equals(tc05Actual));

        String tc06Actual = "NO_EXCEPTION";
        try {
            testEng.registerAndEnqueue("T06", "Conflict Apt", 25, PatientCategory.APPOINTMENT, false, "D01", "09:00", "");
        } catch (IllegalStateException ex) {
            tc06Actual = "REJECTED_CONFLICT";
        }
        recordTest("TC06", "Conflicting slot 09:00 rejected", "REJECTED_CONFLICT", tc06Actual, "REJECTED_CONFLICT".equals(tc06Actual));

        QueuedVisit v7 = testEng.registerAndEnqueue("T07", "Tele Standard", 35, PatientCategory.TELE_CONSULTATION, false, "D01", "09:15", "https://meet.clinic.org/t07");
        Bill b7 = testEng.generateBill(v7);
        recordTest("TC07", "Tele-Consult + Standard (10% off)", "450.00", String.format("%.2f", b7.getNetAmount()),
                v7.getAppointment().isTeleConsultation() && Math.abs(b7.getNetAmount() - 450.00) < 0.01);

        QueuedVisit v8 = testEng.registerAndEnqueue("T08", "Tele Subsidised", 40, PatientCategory.WALK_IN, true, "D01", "", "");
        Bill b8 = testEng.generateBill(v8);
        recordTest("TC08", "Walk-In Subsidised (50% off 500)", "250.00 (SUBSIDISED)",
                String.format("%.2f (%s)", b8.getNetAmount(), b8.getPaymentStatus()),
                Math.abs(b8.getNetAmount() - 250.00) < 0.01);

        String tc09Actual = "NO_EXCEPTION";
        try {
            testEng.registerDoctor(new Doctor("D03", "Dr. Tele", "ENT", 300.0, new String[]{"11:00"}));
            testEng.registerAndEnqueue("T09", "Bad Link", 28, PatientCategory.TELE_CONSULTATION, false, "D03", "11:00", "http://insecure.link");
        } catch (IllegalArgumentException ex) {
            tc09Actual = "REJECTED_HTTP_LINK";
        }
        recordTest("TC09", "Tele-Consult non-HTTPS URL rejected", "REJECTED_HTTP_LINK", tc09Actual, "REJECTED_HTTP_LINK".equals(tc09Actual));

        QueuedVisit v10 = testEng.registerAndEnqueue("T10", "Critical Case", 32, PatientCategory.EMERGENCY, false, "D01", "", "");
        QueuedVisit firstOut = testEng.dispatchNextPatient();
        recordTest("TC10", "Emergency preempts existing queue", "T10 first (prio=1)",
                firstOut.getPatient().getPatientId() + " (prio=" + firstOut.getPatient().calculatePriority() + ")",
                "T10".equals(firstOut.getPatient().getPatientId()));

        System.out.println("+--------+----------------------------------------+------------------------------+------------------------------+------+");
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
        System.out.printf("Test Summary: Total=%d, Passed=%d, Failed=%d, Elapsed=%d ms%n",
                (passed + failed), passed, failed, elapsedMs);
    }
}
