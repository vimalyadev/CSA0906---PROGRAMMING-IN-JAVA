package com.simats.clinic.policy;

import com.simats.clinic.model.Appointment;
import com.simats.clinic.model.Doctor;
import com.simats.clinic.model.Patient;
import com.simats.clinic.model.PatientCategory;

public class SubsidisedFeePolicy implements FeePolicy {
    private final double subsidyRate;

    public SubsidisedFeePolicy(double subsidyRate) {
        if (subsidyRate < 0.0 || subsidyRate > 1.0) {
            throw new IllegalArgumentException("Subsidy rate must be between 0.0 and 1.0");
        }
        this.subsidyRate = subsidyRate;
    }

    @Override
    public double computeNetFee(Patient patient, Doctor doctor, Appointment appointment) {
        double base = doctor.getConsultationFee();
        double effective = patient.isSubsidyEligible() ? base * (1.0 - subsidyRate) : base;
        if (appointment != null && appointment.isTeleConsultation()) {
            effective = effective * 0.90;
        }
        if (patient.getCategory() == PatientCategory.EMERGENCY && !patient.isSubsidyEligible()) {
            effective += 250.00;
        }
        return Math.round(effective * 100.0) / 100.0;
    }

    @Override
    public String getPolicyName() {
        return "SUBSIDISED_POLICY(" + (int) (subsidyRate * 100) + "%)";
    }
}
