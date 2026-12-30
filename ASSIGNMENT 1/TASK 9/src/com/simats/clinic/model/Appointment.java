package com.simats.clinic.model;

public class Appointment {
    public enum Status {
        BOOKED, COMPLETED, CANCELLED
    }

    private final String appointmentId;
    private final Patient patient;
    private final Doctor doctor;
    private String slotTime;
    private Status status;

    public Appointment(String appointmentId, Patient patient, Doctor doctor, String slotTime) {
        if (appointmentId == null || appointmentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Appointment ID cannot be blank.");
        }
        if (patient == null || doctor == null) {
            throw new IllegalArgumentException("Patient and Doctor must not be null.");
        }
        if (slotTime == null || slotTime.trim().isEmpty()) {
            throw new IllegalArgumentException("Appointment slot time cannot be blank.");
        }
        this.appointmentId = appointmentId.trim();
        this.patient = patient;
        this.doctor = doctor;
        this.slotTime = slotTime.trim();
        this.status = Status.BOOKED;
    }

    public String getAppointmentId() { return appointmentId; }
    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }
    public String getSlotTime() { return slotTime; }
    public Status getStatus() { return status; }

    public void reschedule(String newSlotTime) {
        if (status != Status.BOOKED) {
            throw new IllegalStateException("Only BOOKED appointments can be rescheduled.");
        }
        if (newSlotTime == null || newSlotTime.trim().isEmpty()) {
            throw new IllegalArgumentException("New slot time cannot be blank.");
        }
        this.slotTime = newSlotTime.trim();
    }

    public void cancel() {
        if (status == Status.COMPLETED) {
            throw new IllegalStateException("Completed appointment cannot be cancelled.");
        }
        this.status = Status.CANCELLED;
    }

    public void complete() {
        if (status != Status.BOOKED) {
            throw new IllegalStateException("Only BOOKED appointments can be completed.");
        }
        this.status = Status.COMPLETED;
    }

    @Override
    public String toString() {
        return String.format("Appointment[id=%s, patient=%s, doctor=%s, slot=%s, status=%s]",
                appointmentId, patient.getPatientId(), doctor.getDoctorId(), slotTime, status);
    }
}
