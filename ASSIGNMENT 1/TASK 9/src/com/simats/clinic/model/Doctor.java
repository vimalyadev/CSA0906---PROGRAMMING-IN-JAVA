package com.simats.clinic.model;

public class Doctor {
    private final String doctorId;
    private String name;
    private String specialisation;
    private double consultationFee;

    public Doctor(String doctorId, String name, String specialisation, double consultationFee) {
        if (doctorId == null || doctorId.trim().isEmpty()) {
            throw new IllegalArgumentException("Doctor ID cannot be blank.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Doctor name cannot be blank.");
        }
        if (specialisation == null || specialisation.trim().isEmpty()) {
            throw new IllegalArgumentException("Specialisation cannot be blank.");
        }
        this.doctorId = doctorId.trim();
        this.name = name.trim();
        this.specialisation = specialisation.trim();
        setConsultationFee(consultationFee);
    }

    public String getDoctorId() { return doctorId; }
    public String getName() { return name; }
    public String getSpecialisation() { return specialisation; }
    public double getConsultationFee() { return consultationFee; }

    public final void setConsultationFee(double consultationFee) {
        if (Double.isNaN(consultationFee) || consultationFee < 0.0) {
            throw new IllegalArgumentException("Consultation fee cannot be negative: " + consultationFee);
        }
        this.consultationFee = consultationFee;
    }

    @Override
    public String toString() {
        return String.format("Doctor[id=%s, name=%s, spec=%s, fee=%.2f]", doctorId, name, specialisation, consultationFee);
    }
}
