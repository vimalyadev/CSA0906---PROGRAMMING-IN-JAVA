package com.simats.clinic.model;

import java.util.Objects;

public class Patient {
    private final String patientId;
    private final String name;
    private final int age;
    private final PatientCategory category;
    private final boolean subsidyEligible;

    public Patient(String patientId, String name, int age, PatientCategory category, boolean subsidyEligible) {
        if (patientId == null || patientId.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient ID cannot be blank");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient name cannot be blank");
        }
        if (age <= 0 || age > 130) {
            throw new IllegalArgumentException("Age must be between 1 and 130: " + age);
        }
        if (category == null) {
            throw new IllegalArgumentException("Patient category cannot be null");
        }
        this.patientId = patientId.trim();
        this.name = name.trim();
        this.age = age;
        this.category = category;
        this.subsidyEligible = subsidyEligible;
    }

    public String getPatientId() { return patientId; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public PatientCategory getCategory() { return category; }
    public boolean isSubsidyEligible() { return subsidyEligible; }
    public boolean isSeniorCitizen() { return age >= 60; }

    public int calculatePriority() {
        if (category == PatientCategory.EMERGENCY) return 1;
        if (isSeniorCitizen()) return 2;
        if (category == PatientCategory.APPOINTMENT || category == PatientCategory.TELE_CONSULTATION) return 3;
        return 4;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Patient)) return false;
        return Objects.equals(patientId, ((Patient) o).patientId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(patientId);
    }

    @Override
    public String toString() {
        return String.format("Patient[id=%s, name=%s, age=%d, cat=%s, subsidy=%s, prio=%d]",
                patientId, name, age, category, subsidyEligible, calculatePriority());
    }
}
