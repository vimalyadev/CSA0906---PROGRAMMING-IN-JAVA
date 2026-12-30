package com.simats.clinic.model;

public class Patient {
    private final String patientId;
    private String name;
    private int age;
    private String category;

    public Patient(String patientId, String name, int age, String category) {
        if (patientId == null || patientId.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient ID cannot be blank.");
        }
        this.patientId = patientId.trim();
        setName(name);
        setAge(age);
        setCategory(category);
    }

    public String getPatientId() { return patientId; }
    public String getName() { return name; }

    public final void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient name cannot be blank.");
        }
        this.name = name.trim();
    }

    public int getAge() { return age; }

    public final void setAge(int age) {
        if (age <= 0 || age > 130) {
            throw new IllegalArgumentException("Invalid age (" + age + "). Must be between 1 and 130.");
        }
        this.age = age;
    }

    public String getCategory() { return category; }

    public final void setCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient category cannot be blank.");
        }
        this.category = category.trim().toUpperCase();
    }

    public boolean isSeniorCitizen() { return age >= 60; }

    @Override
    public String toString() {
        return String.format("Patient[id=%s, name=%s, age=%d, category=%s]", patientId, name, age, category);
    }
}
