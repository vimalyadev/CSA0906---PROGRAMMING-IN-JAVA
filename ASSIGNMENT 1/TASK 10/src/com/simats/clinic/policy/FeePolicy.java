package com.simats.clinic.policy;

import com.simats.clinic.model.Appointment;
import com.simats.clinic.model.Doctor;
import com.simats.clinic.model.Patient;

public interface FeePolicy {
    double computeNetFee(Patient patient, Doctor doctor, Appointment appointment);
    String getPolicyName();
}
