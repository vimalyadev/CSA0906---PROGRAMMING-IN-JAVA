package com.simats.clinic.model;

public class Bill {
    private final String billId;
    private final Patient patient;
    private final double grossFee;
    private final double discount;
    private final double netAmount;
    private PaymentStatus paymentStatus;

    public Bill(String billId, Patient patient, double grossFee, double discount) {
        if (billId == null || billId.trim().isEmpty()) {
            throw new IllegalArgumentException("Bill ID cannot be blank.");
        }
        if (patient == null) {
            throw new IllegalArgumentException("Bill requires a valid patient.");
        }
        if (grossFee < 0.0 || discount < 0.0 || discount > grossFee) {
            throw new IllegalArgumentException("Invalid fee/discount values: gross=" + grossFee + ", discount=" + discount);
        }
        this.billId = billId.trim();
        this.patient = patient;
        this.grossFee = grossFee;
        this.discount = discount;
        this.netAmount = grossFee - discount;
        this.paymentStatus = (netAmount == 0.0) ? PaymentStatus.WAIVED : PaymentStatus.PENDING;
    }

    public String getBillId() { return billId; }
    public double getGrossFee() { return grossFee; }
    public double getDiscount() { return discount; }
    public double getNetAmount() { return netAmount; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }

    public void markPaid() {
        if (paymentStatus == PaymentStatus.WAIVED) {
            throw new IllegalStateException("Waived bill does not require payment.");
        }
        this.paymentStatus = PaymentStatus.PAID;
    }

    @Override
    public String toString() {
        return String.format("Bill[id=%s, patient=%s, gross=%.2f, discount=%.2f, net=%.2f, status=%s]",
                billId, patient.getPatientId(), grossFee, discount, netAmount, paymentStatus);
    }
}
