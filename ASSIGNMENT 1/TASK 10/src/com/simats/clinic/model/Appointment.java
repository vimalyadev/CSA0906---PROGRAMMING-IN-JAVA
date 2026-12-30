package com.simats.clinic.model;

public class Appointment {
    private final String appointmentId;
    private final Patient patient;
    private final Doctor doctor;
    private final String slotTime;
    private final boolean teleConsultation;

    public Appointment(String appointmentId, Patient patient, Doctor doctor, String slotTime) {
        this(appointmentId, patient, doctor, slotTime, false);
    }

    protected Appointment(String appointmentId, Patient patient, Doctor doctor, String slotTime, boolean teleConsultation) {
        if (appointmentId == null || appointmentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Appointment ID cannot be blank");
        }
        if (patient == null || doctor == null) {
            throw new IllegalArgumentException("Appointment requires valid Patient and Doctor");
        }
        if (slotTime == null || slotTime.trim().isEmpty()) {
            throw new IllegalArgumentException("Slot time cannot be blank");
        }
        this.appointmentId = appointmentId.trim();
        this.patient = patient;
        this.doctor = doctor;
        this.slotTime = slotTime.trim();
        this.teleConsultation = teleConsultation;
    }

    public String getAppointmentId() { return appointmentId; }
    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }
    public String getSlotTime() { return slotTime; }
    public boolean isTeleConsultation() { return teleConsultation; }

    @Override
    public String toString() {
        return String.format("Appointment[id=%s, patient=%s, doctor=%s, slot=%s, mode=%s]",
                appointmentId, patient.getPatientId(), doctor.getDoctorId(), slotTime,
                teleConsultation ? "TELE" : "IN_PERSON");
    }
}
