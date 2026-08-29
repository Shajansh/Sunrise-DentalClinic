package com.sunrisedental.dao;

import com.sunrisedental.model.MedicalRecord;
import com.sunrisedental.pattern.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public interface MedicalRecordDAO {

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

    /*
     * Doctor side:
     * Find records waiting for doctor review.
     */
    List<MedicalRecord> findPendingForDoctor(
            int doctorId
    ) throws SQLException;

    boolean save(
            MedicalRecord record
    ) throws SQLException;

    boolean update(
            MedicalRecord record
    ) throws SQLException;

    /*
     * Doctor approval / rejection.
     */
    boolean updateApprovalStatus(
            int medicalRecordId,
            String approvalStatus,
            String doctorComment
    ) throws SQLException;


    // =========================================================
    // IMPLEMENTATION
    // =========================================================

    class MedicalRecordDAOImpl
            implements MedicalRecordDAO {


        // =====================================================
        // MAP RESULT SET
        // =====================================================

        private MedicalRecord mapRecord(
                ResultSet rs
        ) throws SQLException {

            MedicalRecord record =
                    new MedicalRecord();

            record.setMedicalRecordId(
                    rs.getInt("medical_record_id")
            );

            record.setAppointmentId(
                    rs.getInt("appointment_id")
            );

            record.setPatientId(
                    rs.getInt("patient_id")
            );

            record.setDoctorId(
                    rs.getInt("doctor_id")
            );

            record.setDiagnosis(
                    rs.getString("diagnosis")
            );

            record.setSymptoms(
                    rs.getString("symptoms")
            );

            record.setClinicalNotes(
                    rs.getString("clinical_notes")
            );

            record.setTreatmentPlan(
                    rs.getString("treatment_plan")
            );

            // =================================================
            // APPROVAL INFORMATION
            // =================================================

            record.setApprovalStatus(
                    rs.getString("approval_status")
            );

            record.setDoctorComment(
                    rs.getString("doctor_comment")
            );

            // =================================================
            // CREATED AT
            // =================================================

            Timestamp createdAt =
                    rs.getTimestamp("created_at");

            if (createdAt != null) {

                record.setCreatedAt(
                        createdAt.toLocalDateTime()
                );
            }

            // =================================================
            // UPDATED AT
            // =================================================

            Timestamp updatedAt =
                    rs.getTimestamp("updated_at");

            if (updatedAt != null) {

                record.setUpdatedAt(
                        updatedAt.toLocalDateTime()
                );
            }

            return record;
        }


        // =====================================================
        // FIND ALL
        // =====================================================

        @Override
        public List<MedicalRecord> findAll()
                throws SQLException {

            List<MedicalRecord> records =
                    new ArrayList<>();

            String sql =
                    "SELECT "
                    + "medical_record_id, "
                    + "appointment_id, "
                    + "patient_id, "
                    + "doctor_id, "
                    + "diagnosis, "
                    + "symptoms, "
                    + "clinical_notes, "
                    + "treatment_plan, "
                    + "approval_status, "
                    + "doctor_comment, "
                    + "created_at, "
                    + "updated_at "
                    + "FROM medical_records "
                    + "ORDER BY medical_record_id DESC";

            try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet rs =
                        statement.executeQuery()
            ) {

                while (rs.next()) {

                    records.add(
                            mapRecord(rs)
                    );
                }
            }

            return records;
        }


        // =====================================================
        // FIND BY ID
        // =====================================================

        @Override
        public MedicalRecord findById(
                int medicalRecordId
        ) throws SQLException {

            String sql =
                    "SELECT "
                    + "medical_record_id, "
                    + "appointment_id, "
                    + "patient_id, "
                    + "doctor_id, "
                    + "diagnosis, "
                    + "symptoms, "
                    + "clinical_notes, "
                    + "treatment_plan, "
                    + "approval_status, "
                    + "doctor_comment, "
                    + "created_at, "
                    + "updated_at "
                    + "FROM medical_records "
                    + "WHERE medical_record_id = ?";

            try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
            ) {

                statement.setInt(
                        1,
                        medicalRecordId
                );

                try (
                    ResultSet rs =
                            statement.executeQuery()
                ) {

                    if (rs.next()) {

                        return mapRecord(rs);
                    }
                }
            }

            return null;
        }


        // =====================================================
        // FIND BY PATIENT
        // =====================================================

        @Override
        public List<MedicalRecord> findByPatientId(
                int patientId
        ) throws SQLException {

            List<MedicalRecord> records =
                    new ArrayList<>();

            String sql =
                    "SELECT "
                    + "medical_record_id, "
                    + "appointment_id, "
                    + "patient_id, "
                    + "doctor_id, "
                    + "diagnosis, "
                    + "symptoms, "
                    + "clinical_notes, "
                    + "treatment_plan, "
                    + "approval_status, "
                    + "doctor_comment, "
                    + "created_at, "
                    + "updated_at "
                    + "FROM medical_records "
                    + "WHERE patient_id = ? "
                    + "ORDER BY medical_record_id DESC";

            try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
            ) {

                statement.setInt(
                        1,
                        patientId
                );

                try (
                    ResultSet rs =
                            statement.executeQuery()
                ) {

                    while (rs.next()) {

                        records.add(
                                mapRecord(rs)
                        );
                    }
                }
            }

            return records;
        }


        // =====================================================
        // FIND BY DOCTOR
        // =====================================================

        @Override
        public List<MedicalRecord> findByDoctorId(
                int doctorId
        ) throws SQLException {

            List<MedicalRecord> records =
                    new ArrayList<>();

            String sql =
                    "SELECT "
                    + "medical_record_id, "
                    + "appointment_id, "
                    + "patient_id, "
                    + "doctor_id, "
                    + "diagnosis, "
                    + "symptoms, "
                    + "clinical_notes, "
                    + "treatment_plan, "
                    + "approval_status, "
                    + "doctor_comment, "
                    + "created_at, "
                    + "updated_at "
                    + "FROM medical_records "
                    + "WHERE doctor_id = ? "
                    + "ORDER BY medical_record_id DESC";

            try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
            ) {

                statement.setInt(
                        1,
                        doctorId
                );

                try (
                    ResultSet rs =
                            statement.executeQuery()
                ) {

                    while (rs.next()) {

                        records.add(
                                mapRecord(rs)
                        );
                    }
                }
            }

            return records;
        }


        // =====================================================
        // FIND PENDING FOR DOCTOR
        // =====================================================

        @Override
        public List<MedicalRecord> findPendingForDoctor(
                int doctorId
        ) throws SQLException {

            List<MedicalRecord> records =
                    new ArrayList<>();

            String sql =
                    "SELECT "
                    + "medical_record_id, "
                    + "appointment_id, "
                    + "patient_id, "
                    + "doctor_id, "
                    + "diagnosis, "
                    + "symptoms, "
                    + "clinical_notes, "
                    + "treatment_plan, "
                    + "approval_status, "
                    + "doctor_comment, "
                    + "created_at, "
                    + "updated_at "
                    + "FROM medical_records "
                    + "WHERE doctor_id = ? "
                    + "AND approval_status = 'PENDING' "
                    + "ORDER BY medical_record_id DESC";

            try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
            ) {

                statement.setInt(
                        1,
                        doctorId
                );

                try (
                    ResultSet rs =
                            statement.executeQuery()
                ) {

                    while (rs.next()) {

                        records.add(
                                mapRecord(rs)
                        );
                    }
                }
            }

            return records;
        }


        // =====================================================
        // FIND BY APPOINTMENT
        // =====================================================

        @Override
        public MedicalRecord findByAppointmentId(
                int appointmentId
        ) throws SQLException {

            String sql =
                    "SELECT "
                    + "medical_record_id, "
                    + "appointment_id, "
                    + "patient_id, "
                    + "doctor_id, "
                    + "diagnosis, "
                    + "symptoms, "
                    + "clinical_notes, "
                    + "treatment_plan, "
                    + "approval_status, "
                    + "doctor_comment, "
                    + "created_at, "
                    + "updated_at "
                    + "FROM medical_records "
                    + "WHERE appointment_id = ? "
                    + "ORDER BY medical_record_id DESC "
                    + "LIMIT 1";

            try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
            ) {

                statement.setInt(
                        1,
                        appointmentId
                );

                try (
                    ResultSet rs =
                            statement.executeQuery()
                ) {

                    if (rs.next()) {

                        return mapRecord(rs);
                    }
                }
            }

            return null;
        }


        // =====================================================
        // SAVE
        // =====================================================

        @Override
        public boolean save(
                MedicalRecord record
        ) throws SQLException {

            String sql =
                    "INSERT INTO medical_records "
                    + "("
                    + "appointment_id, "
                    + "patient_id, "
                    + "doctor_id, "
                    + "diagnosis, "
                    + "symptoms, "
                    + "clinical_notes, "
                    + "treatment_plan, "
                    + "approval_status"
                    + ") "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

            try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)
            ) {

                statement.setInt(
                        1,
                        record.getAppointmentId()
                );

                statement.setInt(
                        2,
                        record.getPatientId()
                );

                statement.setInt(
                        3,
                        record.getDoctorId()
                );

                statement.setString(
                        4,
                        record.getDiagnosis()
                );

                statement.setString(
                        5,
                        record.getSymptoms()
                );

                statement.setString(
                        6,
                        record.getClinicalNotes()
                );

                statement.setString(
                        7,
                        record.getTreatmentPlan()
                );

                /*
                 * If no status is supplied,
                 * create the record as PENDING.
                 */
                String status =
                        record.getApprovalStatus();

                if (status == null
                        || status.trim().isEmpty()) {

                    status = "PENDING";
                }

                statement.setString(
                        8,
                        status
                );

                int affected = statement.executeUpdate();
                if (affected > 0) {
                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (keys.next()) record.setMedicalRecordId(keys.getInt(1));
                    }
                    return true;
                }
                return false;
            }
        }


        // =====================================================
        // UPDATE
        // =====================================================

        @Override
        public boolean update(
                MedicalRecord record
        ) throws SQLException {

            String sql =
                    "UPDATE medical_records SET "
                    + "appointment_id = ?, "
                    + "patient_id = ?, "
                    + "doctor_id = ?, "
                    + "diagnosis = ?, "
                    + "symptoms = ?, "
                    + "clinical_notes = ?, "
                    + "treatment_plan = ? "
                    + "WHERE medical_record_id = ?";

            try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
            ) {

                statement.setInt(
                        1,
                        record.getAppointmentId()
                );

                statement.setInt(
                        2,
                        record.getPatientId()
                );

                statement.setInt(
                        3,
                        record.getDoctorId()
                );

                statement.setString(
                        4,
                        record.getDiagnosis()
                );

                statement.setString(
                        5,
                        record.getSymptoms()
                );

                statement.setString(
                        6,
                        record.getClinicalNotes()
                );

                statement.setString(
                        7,
                        record.getTreatmentPlan()
                );

                statement.setInt(
                        8,
                        record.getMedicalRecordId()
                );

                return statement.executeUpdate() > 0;
            }
        }


        // =====================================================
        // DOCTOR APPROVE / REJECT
        // =====================================================

        @Override
        public boolean updateApprovalStatus(
                int medicalRecordId,
                String approvalStatus,
                String doctorComment
        ) throws SQLException {

            String sql =
                    "UPDATE medical_records SET "
                    + "approval_status = ?, "
                    + "doctor_comment = ? "
                    + "WHERE medical_record_id = ?";

            try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
            ) {

                statement.setString(
                        1,
                        approvalStatus
                );

                statement.setString(
                        2,
                        doctorComment
                );

                statement.setInt(
                        3,
                        medicalRecordId
                );

                return statement.executeUpdate() > 0;
            }
        }
    }
}
