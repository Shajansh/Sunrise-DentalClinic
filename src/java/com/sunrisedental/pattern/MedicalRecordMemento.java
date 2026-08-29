package com.sunrisedental.pattern;

import com.sunrisedental.model.MedicalRecord;

import java.time.LocalDateTime;

/**
 * MEMENTO PATTERN
 * Immutable snapshot of a MedicalRecord before an edit.
 */
public final class MedicalRecordMemento {

    private final int medicalRecordId;
    private final int appointmentId;
    private final int patientId;
    private final int doctorId;

    private final String diagnosis;
    private final String symptoms;
    private final String clinicalNotes;
    private final String treatmentPlan;
    private final String approvalStatus;
    private final String doctorComment;

    private final LocalDateTime capturedAt;


    private MedicalRecordMemento(MedicalRecord record) {

        this.medicalRecordId =
                record.getMedicalRecordId();

        this.appointmentId =
                record.getAppointmentId();

        this.patientId =
                record.getPatientId();

        this.doctorId =
                record.getDoctorId();

        this.diagnosis =
                record.getDiagnosis();

        this.symptoms =
                record.getSymptoms();

        this.clinicalNotes =
                record.getClinicalNotes();

        this.treatmentPlan =
                record.getTreatmentPlan();

        this.approvalStatus =
                record.getApprovalStatus();

        this.doctorComment =
                record.getDoctorComment();

        this.capturedAt =
                LocalDateTime.now();
    }


    public static MedicalRecordMemento capture(
            MedicalRecord record
    ) {

        if (record == null) {
            throw new IllegalArgumentException(
                    "Medical record is required."
            );
        }

        return new MedicalRecordMemento(record);
    }


    public MedicalRecord restore() {

        MedicalRecord record =
                new MedicalRecord();

        record.setMedicalRecordId(
                medicalRecordId
        );

        record.setAppointmentId(
                appointmentId
        );

        record.setPatientId(
                patientId
        );

        record.setDoctorId(
                doctorId
        );

        record.setDiagnosis(
                diagnosis
        );

        record.setSymptoms(
                symptoms
        );

        record.setClinicalNotes(
                clinicalNotes
        );

        record.setTreatmentPlan(
                treatmentPlan
        );

        record.setApprovalStatus(
                approvalStatus
        );

        record.setDoctorComment(
                doctorComment
        );

        return record;
    }


    public LocalDateTime getCapturedAt() {
        return capturedAt;
    }
}