package com.simats.clinic.model;

public class Bill {
    private final String billId;
    private final Patient patient;
    private final double grossFee;
    private final double netAmount;
    private final String policyApplied;
    private PaymentStatus paymentStatus;

    public Bill(String billId, Patient patient, double grossFee, double netAmount, String policyApplied) {
        if (netAmount < 0.0) {
            throw new IllegalArgumentException("Net bill amount cannot be negative");
        }
        this.billId = billId;
        this.patient = patient;
        this.grossFee = grossFee;
        this.netAmount = netAmount;
        this.policyApplied = policyApplied;
        if (netAmount == 0.0) {
            this.paymentStatus = PaymentStatus.WAIVED;
        } else if (patient.isSubsidyEligible()) {
            this.paymentStatus = PaymentStatus.SUBSIDISED;
        } else {
            this.paymentStatus = PaymentStatus.PENDING;
        }
    }

    public String getBillId() { return billId; }
    public double getNetAmount() { return netAmount; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }

    public void markPaid() {
        if (paymentStatus != PaymentStatus.WAIVED) {
            this.paymentStatus = PaymentStatus.PAID;
        }
    }

    @Override
    public String toString() {
        return String.format("Bill[id=%s, patient=%s, gross=%.2f, net=%.2f, policy=%s, status=%s]",
                billId, patient.getPatientId(), grossFee, netAmount, policyApplied, paymentStatus);
    }
}
