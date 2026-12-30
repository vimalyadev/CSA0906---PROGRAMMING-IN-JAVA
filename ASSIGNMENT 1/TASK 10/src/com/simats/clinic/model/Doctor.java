package com.simats.clinic.model;

public class Doctor {
    private final String doctorId;
    private final String name;
    private final String specialisation;
    private final double consultationFee;
    private final String[] slots;
    private final boolean[] booked;

    public Doctor(String doctorId, String name, String specialisation, double consultationFee, String[] slots) {
        if (doctorId == null || doctorId.trim().isEmpty()) {
            throw new IllegalArgumentException("Doctor ID cannot be blank");
        }
        if (consultationFee < 0.0) {
            throw new IllegalArgumentException("Consultation fee cannot be negative: " + consultationFee);
        }
        this.doctorId = doctorId.trim();
        this.name = name.trim();
        this.specialisation = specialisation.trim();
        this.consultationFee = consultationFee;
        this.slots = (slots == null) ? new String[0] : slots.clone();
        this.booked = new boolean[this.slots.length];
    }

    public String getDoctorId() { return doctorId; }
    public String getName() { return name; }
    public String getSpecialisation() { return specialisation; }
    public double getConsultationFee() { return consultationFee; }

    public int findSlotIndex(String slotTime) {
        for (int i = 0; i < slots.length; i++) {
            if (slots[i].equals(slotTime)) {
                return i;
            }
        }
        return -1;
    }

    public String bookPreferredOrNextSlot(String preferredSlot) {
        if (slots.length == 0) {
            return null;
        }
        int startIdx = 0;
        if (preferredSlot != null && !preferredSlot.trim().isEmpty()) {
            int exact = findSlotIndex(preferredSlot.trim());
            if (exact >= 0 && !booked[exact]) {
                booked[exact] = true;
                return slots[exact];
            }
            if (exact >= 0) {
                return null;
            }
        }
        for (int i = startIdx; i < slots.length; i++) {
            if (!booked[i]) {
                booked[i] = true;
                return slots[i];
            }
        }
        return null;
    }

    public String allocateNextAvailableSlot() {
        for (int i = 0; i < slots.length; i++) {
            if (!booked[i]) {
                booked[i] = true;
                return slots[i];
            }
        }
        return null;
    }
}
