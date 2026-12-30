package com.simats.clinic.service;

import com.simats.clinic.model.Appointment;
import com.simats.clinic.model.Bill;
import com.simats.clinic.model.Doctor;
import com.simats.clinic.model.Patient;
import com.simats.clinic.model.PatientCategory;
import com.simats.clinic.model.TeleConsultationAppointment;
import com.simats.clinic.policy.FeePolicy;
import com.simats.clinic.policy.StandardFeePolicy;
import com.simats.clinic.policy.SubsidisedFeePolicy;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class HealthCentreEngine {

    public static class QueuedVisit {
        private final int tokenNumber;
        private final Patient patient;
        private final Doctor doctor;
        private final Appointment appointment;

        QueuedVisit(int tokenNumber, Patient patient, Doctor doctor, Appointment appointment) {
            this.tokenNumber = tokenNumber;
            this.patient = patient;
            this.doctor = doctor;
            this.appointment = appointment;
        }

        public int getTokenNumber() { return tokenNumber; }
        public Patient getPatient() { return patient; }
        public Doctor getDoctor() { return doctor; }
        public Appointment getAppointment() { return appointment; }
    }

    private int tokenSeq = 1000;
    private int aptSeq = 1;
    private int billSeq = 1;

    private final Map<String, Patient> patients = new HashMap<String, Patient>();
    private final Map<String, Doctor> doctors = new HashMap<String, Doctor>();
    private final List<Appointment> appointments = new ArrayList<Appointment>();
    private final List<Bill> bills = new ArrayList<Bill>();

    private final FeePolicy standardPolicy = new StandardFeePolicy();
    private final FeePolicy subsidisedPolicy = new SubsidisedFeePolicy(0.50);

    private final PriorityQueue<QueuedVisit> waitingQueue = new PriorityQueue<QueuedVisit>(
            new Comparator<QueuedVisit>() {
                @Override
                public int compare(QueuedVisit a, QueuedVisit b) {
                    int prioCmp = Integer.compare(a.getPatient().calculatePriority(), b.getPatient().calculatePriority());
                    return (prioCmp != 0) ? prioCmp : Integer.compare(a.getTokenNumber(), b.getTokenNumber());
                }
            }
    );

    public void registerDoctor(Doctor doctor) {
        if (doctor == null) throw new IllegalArgumentException("Doctor cannot be null");
        doctors.put(doctor.getDoctorId(), doctor);
    }

    public QueuedVisit registerAndEnqueue(String patientId, String name, int age,
                                          PatientCategory category, boolean subsidyEligible,
                                          String doctorId, String preferredSlot, String meetingLink) {
        if (patients.containsKey(patientId.trim())) {
            throw new IllegalArgumentException("Duplicate Patient ID: " + patientId);
        }
        Doctor doc = doctors.get(doctorId);
        if (doc == null) {
            throw new IllegalArgumentException("Unknown Doctor ID: " + doctorId);
        }

        Patient patient = new Patient(patientId, name, age, category, subsidyEligible);
        Appointment apt = null;

        if (category == PatientCategory.APPOINTMENT) {
            String allocated = doc.bookPreferredOrNextSlot(preferredSlot);
            if (allocated == null) {
                throw new IllegalStateException("Slot conflict or full schedule for Doctor " + doctorId + " at " + preferredSlot);
            }
            apt = new Appointment("APT-" + (aptSeq++), patient, doc, allocated);
            appointments.add(apt);
        } else if (category == PatientCategory.TELE_CONSULTATION) {
            String allocated = doc.bookPreferredOrNextSlot(preferredSlot);
            if (allocated == null) {
                throw new IllegalStateException("Tele-slot conflict or full schedule for Doctor " + doctorId + " at " + preferredSlot);
            }
            apt = new TeleConsultationAppointment("TELE-" + (aptSeq++), patient, doc, allocated, meetingLink);
            appointments.add(apt);
        }

        patients.put(patient.getPatientId(), patient);
        int token = ++tokenSeq;
        QueuedVisit visit = new QueuedVisit(token, patient, doc, apt);
        waitingQueue.offer(visit);
        return visit;
    }

    public QueuedVisit dispatchNextPatient() {
        return waitingQueue.poll();
    }

    public Bill generateBill(QueuedVisit visit) {
        FeePolicy policy = visit.getPatient().isSubsidyEligible() ? subsidisedPolicy : standardPolicy;
        double net = policy.computeNetFee(visit.getPatient(), visit.getDoctor(), visit.getAppointment());
        Bill bill = new Bill("BILL-" + (billSeq++), visit.getPatient(),
                visit.getDoctor().getConsultationFee(), net, policy.getPolicyName());
        bills.add(bill);
        return bill;
    }

    public String generateDailySummary() {
        int totalPatients = patients.size();
        int emergencyCount = 0;
        int teleCount = 0;
        int subsidisedCount = 0;
        double totalRevenue = 0.0;

        for (Patient p : patients.values()) {
            if (p.getCategory() == PatientCategory.EMERGENCY) emergencyCount++;
            if (p.getCategory() == PatientCategory.TELE_CONSULTATION) teleCount++;
            if (p.isSubsidyEligible()) subsidisedCount++;
        }
        for (Bill b : bills) {
            totalRevenue += b.getNetAmount();
        }
        return String.format(
                "DailySummary[registered=%d, appointments=%d, teleConsults=%d, emergencies=%d, subsidised=%d, billsIssued=%d, totalRevenue=%.2f]",
                totalPatients, appointments.size(), teleCount, emergencyCount, subsidisedCount, bills.size(), totalRevenue);
    }

    public int getPendingQueueSize() {
        return waitingQueue.size();
    }
}
