package com.simats.clinic.model;

public class TeleConsultationAppointment extends Appointment {
    private final String meetingLink;

    public TeleConsultationAppointment(String appointmentId, Patient patient, Doctor doctor,
                                       String slotTime, String meetingLink) {
        super(appointmentId, patient, doctor, slotTime, true);
        if (meetingLink == null || !meetingLink.trim().startsWith("https://")) {
            throw new IllegalArgumentException("Tele-consultation requires a valid HTTPS meeting link");
        }
        this.meetingLink = meetingLink.trim();
    }

    public String getMeetingLink() {
        return meetingLink;
    }

    @Override
    public String toString() {
        return String.format("TeleConsultation[id=%s, patient=%s, doctor=%s, slot=%s, link=%s]",
                getAppointmentId(), getPatient().getPatientId(), getDoctor().getDoctorId(),
                getSlotTime(), meetingLink);
    }
}
