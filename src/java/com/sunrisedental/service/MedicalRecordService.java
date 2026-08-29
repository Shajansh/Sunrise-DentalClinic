package com.sunrisedental.service;

import com.sunrisedental.dao.MedicalRecordDAO;
import com.sunrisedental.dao.PatientDAO;
import com.sunrisedental.dao.AppointmentDAO;
import com.sunrisedental.model.MedicalRecord;
import com.sunrisedental.pattern.MedicalRecordMemento;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public interface MedicalRecordService {

    // =========================================================
    // BASIC MEDICAL RECORD OPERATIONS
    // =========================================================

    List<MedicalRecord> findAll()
            throws SQLException;

    MedicalRecord findById(
            int medicalRecordId
    ) throws SQLException;

    List<MedicalRecord> findByPatientId(
            int patientId
    ) throws SQLException;

    List<MedicalRecord> findByDoctorId(
            int doctorId
    ) throws SQLException;

    MedicalRecord findByAppointmentId(
            int appointmentId
    ) throws SQLException;


    // =========================================================
    // DOCTOR REVIEW
    // =========================================================

    List<MedicalRecord> findPendingForDoctor(
            int doctorId
    ) throws SQLException;


    // =========================================================
    // SAVE / UPDATE
    // =========================================================

    boolean save(
            MedicalRecord record
    ) throws SQLException;

    boolean update(
            MedicalRecord record
    ) throws SQLException;


    // =========================================================
    // APPROVE / REJECT
    // =========================================================

    boolean updateApprovalStatus(
            int medicalRecordId,
            String approvalStatus,
            String doctorComment
    ) throws SQLException;

    boolean restoreLastVersion(int medicalRecordId) throws SQLException;


    // =========================================================
    // IMPLEMENTATION
    // =========================================================

    class MedicalRecordServiceImpl
            implements MedicalRecordService {


        private final MedicalRecordDAO medicalRecordDAO;
        private final PatientDAO patientDAO;
        private final AppointmentDAO appointmentDAO;
        private final Map<Integer, MedicalRecordMemento> editHistory = new ConcurrentHashMap<>();


        // =====================================================
        // CONSTRUCTOR
        // =====================================================

        public MedicalRecordServiceImpl() {

            this.medicalRecordDAO =
                    new MedicalRecordDAO
                            .MedicalRecordDAOImpl();
            this.patientDAO = new PatientDAO.PatientDAOImpl();
            this.appointmentDAO = new AppointmentDAO.AppointmentDAOImpl();
        }


        // =====================================================
        // FIND ALL
        // =====================================================

        @Override
        public List<MedicalRecord> findAll()
                throws SQLException {

            List<MedicalRecord> records = medicalRecordDAO.findAll();
            enrich(records);
            return records;
        }


        // =====================================================
        // FIND BY ID
        // =====================================================

        @Override
        public MedicalRecord findById(
                int medicalRecordId
        ) throws SQLException {

            validateId(
                    medicalRecordId,
                    "Medical record ID"
            );

            MedicalRecord record = medicalRecordDAO.findById(
                    medicalRecordId
            );
            enrich(record);
            return record;
        }


        // =====================================================
        // FIND BY PATIENT
        // =====================================================

        @Override
        public List<MedicalRecord> findByPatientId(
                int patientId
        ) throws SQLException {

            validateId(
                    patientId,
                    "Patient ID"
            );

            List<MedicalRecord> records = medicalRecordDAO.findByPatientId(
                    patientId
            );
            enrich(records);
            return records;
        }


        // =====================================================
        // FIND BY DOCTOR
        // =====================================================

        @Override
        public List<MedicalRecord> findByDoctorId(
                int doctorId
        ) throws SQLException {

            validateId(
                    doctorId,
                    "Doctor ID"
            );

            List<MedicalRecord> records = medicalRecordDAO.findByDoctorId(
                    doctorId
            );
            enrich(records);
            return records;
        }


        // =====================================================
        // FIND BY APPOINTMENT
        // =====================================================

        @Override
        public MedicalRecord findByAppointmentId(
                int appointmentId
        ) throws SQLException {

            validateId(
                    appointmentId,
                    "Appointment ID"
            );

            MedicalRecord record = medicalRecordDAO.findByAppointmentId(
                    appointmentId
            );
            enrich(record);
            return record;
        }


        // =====================================================
        // FIND PENDING RECORDS FOR DOCTOR
        // =====================================================

        @Override
        public List<MedicalRecord> findPendingForDoctor(
                int doctorId
        ) throws SQLException {

            validateId(
                    doctorId,
                    "Doctor ID"
            );

            List<MedicalRecord> records = medicalRecordDAO.findPendingForDoctor(
                    doctorId
            );
            enrich(records);
            return records;
        }


        // =====================================================
        // SAVE
        // =====================================================

        @Override
        public boolean save(
                MedicalRecord record
        ) throws SQLException {

            validateRecord(
                    record
            );

            /*
             * Every newly created medical record should
             * normally wait for doctor review.
             */
            if (
                    record.getApprovalStatus() == null
                    ||
                    record.getApprovalStatus()
                            .trim()
                            .isEmpty()
            ) {

                record.setApprovalStatus(
                        "PENDING"
                );
            }

            normalizeApprovalStatus(
                    record
            );

            return medicalRecordDAO.save(
                    record
            );
        }


        // =====================================================
        // UPDATE
        // =====================================================

        @Override
        public boolean update(
                MedicalRecord record
        ) throws SQLException {

            validateRecord(
                    record
            );

            if (
                    record.getMedicalRecordId()
                    <= 0
            ) {

                throw new IllegalArgumentException(
                        "Invalid medical record ID."
                );
            }

            /*
             * Do not allow a normal update to accidentally
             * remove the approval status.
             */
            if (
                    record.getApprovalStatus() != null
                    &&
                    !record.getApprovalStatus()
                            .trim()
                            .isEmpty()
            ) {

                normalizeApprovalStatus(
                        record
                );
            }

            MedicalRecord existing = medicalRecordDAO.findById(record.getMedicalRecordId());
            if (existing != null) {
                editHistory.put(record.getMedicalRecordId(), MedicalRecordMemento.capture(existing));
            }

            return medicalRecordDAO.update(
                    record
            );
        }


        // =====================================================
        // APPROVE / REJECT
        // =====================================================

        @Override
        public boolean updateApprovalStatus(
                int medicalRecordId,
                String approvalStatus,
                String doctorComment
        ) throws SQLException {

            validateId(
                    medicalRecordId,
                    "Medical record ID"
            );


            // -------------------------------------------------
            // VALIDATE STATUS
            // -------------------------------------------------

            if (
                    approvalStatus == null
                    ||
                    approvalStatus.trim().isEmpty()
            ) {

                throw new IllegalArgumentException(
                        "Approval status is required."
                );
            }


            String status =
                    approvalStatus
                            .trim()
                            .toUpperCase();


            if (
                    !status.equals("PENDING")
                    &&
                    !status.equals("APPROVED")
                    &&
                    !status.equals("REJECTED")
                    &&
                    !status.equals("DRAFT")
            ) {

                throw new IllegalArgumentException(
                        "Invalid approval status. "
                        + "Allowed values: "
                        + "DRAFT, PENDING, APPROVED, REJECTED."
                );
            }


            // -------------------------------------------------
            // VALIDATE RECORD EXISTS
            // -------------------------------------------------

            MedicalRecord existing =
                    medicalRecordDAO.findById(
                            medicalRecordId
                    );


            if (existing == null) {

                return false;
            }


            // -------------------------------------------------
            // CLEAN COMMENT
            // -------------------------------------------------

            String comment =
                    clean(
                            doctorComment
                    );


            // -------------------------------------------------
            // REJECTION REQUIRES A COMMENT
            // -------------------------------------------------

            if (
                    "REJECTED".equals(status)
                    &&
                    (
                        comment == null
                        ||
                        comment.isEmpty()
                    )
            ) {

                throw new IllegalArgumentException(
                        "Doctor comment is required when rejecting a medical record."
                );
            }


            return medicalRecordDAO
                    .updateApprovalStatus(
                            medicalRecordId,
                            status,
                            comment
                    );
        }



        @Override
        public boolean restoreLastVersion(int medicalRecordId) throws SQLException {
            validateId(medicalRecordId, "Medical record ID");
            MedicalRecordMemento memento = editHistory.remove(medicalRecordId);
            if (memento == null) {
                return false;
            }
            return medicalRecordDAO.update(memento.restore());
        }

        // =====================================================
        // VALIDATE MEDICAL RECORD
        // =====================================================

        private void validateRecord(
                MedicalRecord record
        ) {

            if (record == null) {

                throw new IllegalArgumentException(
                        "Medical record cannot be null."
                );
            }


            if (
                    record.getAppointmentId()
                    <= 0
            ) {

                throw new IllegalArgumentException(
                        "Valid appointment is required."
                );
            }


            if (
                    record.getPatientId()
                    <= 0
            ) {

                throw new IllegalArgumentException(
                        "Valid patient is required."
                );
            }


            if (
                    record.getDoctorId()
                    <= 0
            ) {

                throw new IllegalArgumentException(
                        "Valid doctor is required."
                );
            }
        }


        // =====================================================
        // DISPLAY ENRICHMENT
        // =====================================================

        private void enrich(List<MedicalRecord> records) throws SQLException {
            if (records == null) return;
            for (MedicalRecord record : records) enrich(record);
        }

        private void enrich(MedicalRecord record) throws SQLException {
            if (record == null) return;
            if (record.getPatientId() > 0) {
                record.setPatient(patientDAO.findById(record.getPatientId()));
            }
            if (record.getAppointmentId() > 0) {
                record.setAppointment(appointmentDAO.findById(record.getAppointmentId()));
            }
        }

        // =====================================================
        // VALIDATE ID
        // =====================================================

        private void validateId(
                int id,
                String fieldName
        ) {

            if (id <= 0) {

                throw new IllegalArgumentException(
                        "Invalid " + fieldName + "."
                );
            }
        }


        // =====================================================
        // NORMALIZE APPROVAL STATUS
        // =====================================================

        private void normalizeApprovalStatus(
                MedicalRecord record
        ) {

            String status =
                    record.getApprovalStatus();

            if (
                    status == null
                    ||
                    status.trim().isEmpty()
            ) {

                return;
            }


            status =
                    status.trim()
                            .toUpperCase();


            if (
                    !status.equals("DRAFT")
                    &&
                    !status.equals("PENDING")
                    &&
                    !status.equals("APPROVED")
                    &&
                    !status.equals("REJECTED")
            ) {

                throw new IllegalArgumentException(
                        "Invalid medical record approval status."
                );
            }


            record.setApprovalStatus(
                    status
            );
        }


        // =====================================================
        // CLEAN STRING
        // =====================================================

        private String clean(
                String value
        ) {

            if (value == null) {

                return null;
            }

            value =
                    value.trim();

            return value.isEmpty()
                    ? null
                    : value;
        }
    }
}

