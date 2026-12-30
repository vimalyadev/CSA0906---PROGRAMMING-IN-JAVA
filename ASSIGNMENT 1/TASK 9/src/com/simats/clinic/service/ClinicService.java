package com.simats.clinic.service;

import com.simats.clinic.model.Appointment;
import com.simats.clinic.model.Bill;
import com.simats.clinic.model.Doctor;
import com.simats.clinic.model.Patient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClinicService {
    private final Map<String, Patient> patients = new HashMap<String, Patient>();
    private final Map<String, Doctor> doctors = new HashMap<String, Doctor>();
    private final List<Appointment> appointments = new ArrayList<Appointment>();
    private final List<Bill> bills = new ArrayList<Bill>();
    private int appointmentSeq = 1;
    private int billSeq = 1;

    public void addDoctor(Doctor doctor) {
        if (doctor == null) {
            throw new IllegalArgumentException("Doctor cannot be null.");
        }
        doctors.put(doctor.getDoctorId(), doctor);
    }

    public Patient registerPatient(String id, String name, int age, String category) {
        if (patients.containsKey(id == null ? "" : id.trim())) {
            throw new IllegalArgumentException("Duplicate Patient ID: " + id);
        }
        Patient p = new Patient(id, name, age, category);
        patients.put(p.getPatientId(), p);
        return p;
    }

    public Appointment bookAppointment(String patientId, String doctorId, String slotTime) {
        Patient p = patients.get(patientId);
        Doctor d = doctors.get(doctorId);
        if (p == null) {
            throw new IllegalArgumentException("Unknown patient ID: " + patientId);
        }
        if (d == null) {
            throw new IllegalArgumentException("Unknown doctor ID: " + doctorId);
        }
        for (Appointment existing : appointments) {
            if (existing.getStatus() == Appointment.Status.BOOKED
                    && existing.getDoctor().getDoctorId().equals(doctorId)
                    && existing.getSlotTime().equalsIgnoreCase(slotTime.trim())) {
                throw new IllegalStateException("Conflicting appointment: Doctor " + doctorId + " is already booked at " + slotTime);
            }
        }
        Appointment apt = new Appointment("APT-" + (appointmentSeq++), p, d, slotTime);
        appointments.add(apt);
        return apt;
    }

    public Bill generateBill(Appointment apt) {
        double fee = apt.getDoctor().getConsultationFee();
        double discount = apt.getPatient().isSeniorCitizen() ? fee * 0.20 : 0.0;
        Bill bill = new Bill("BILL-" + (billSeq++), apt.getPatient(), fee, discount);
        bills.add(bill);
        return bill;
    }

    public List<Appointment> getAppointmentsReadOnly() {
        return Collections.unmodifiableList(appointments);
    }

    public List<Bill> getBillsReadOnly() {
        return Collections.unmodifiableList(bills);
    }
}
