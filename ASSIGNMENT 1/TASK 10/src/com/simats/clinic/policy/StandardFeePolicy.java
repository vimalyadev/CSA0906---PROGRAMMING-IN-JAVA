package com.simats.clinic.policy;

import com.simats.clinic.model.Appointment;
import com.simats.clinic.model.Doctor;
import com.simats.clinic.model.Patient;
import com.simats.clinic.model.PatientCategory;

public class StandardFeePolicy implements FeePolicy {
    private static final double EMERGENCY_SURCHARGE = 250.00;
    private static final double SENIOR_DISCOUNT_RATE = 0.20;
    private static final double TELE_REBATE_RATE = 0.10;

    @Override
    public double computeNetFee(Patient patient, Doctor doctor, Appointment appointment) {
        double fee = doctor.getConsultationFee();
        if (patient.getCategory() == PatientCategory.EMERGENCY) {
            return fee + EMERGENCY_SURCHARGE;
        }
        if (patient.isSeniorCitizen()) {
            fee = fee * (1.0 - SENIOR_DISCOUNT_RATE);
        }
        if (appointment != null && appointment.isTeleConsultation()) {
            fee = fee * (1.0 - TELE_REBATE_RATE);
        }
        return Math.round(fee * 100.0) / 100.0;
    }

    @Override
    public String getPolicyName() {
        return "STANDARD_POLICY";
    }
}
