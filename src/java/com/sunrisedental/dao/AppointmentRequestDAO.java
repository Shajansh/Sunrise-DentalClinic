package com.sunrisedental.dao;

import com.sunrisedental.model.Appointment;
import com.sunrisedental.model.AppointmentRequest;
import com.sunrisedental.model.DoctorOption;
import com.sunrisedental.pattern.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AppointmentRequestDAO {

    private static final String BASE =
            "SELECT ar.request_id, ar.patient_id, ar.preferred_doctor_id, ar.requested_date, "
            + "ar.requested_time, ar.reason, ar.status, ar.receptionist_notes, ar.created_at, ar.reviewed_at, "
            + "pu.full_name AS patient_name, p.patient_number, du.full_name AS doctor_name, "
            + "COALESCE(d.specialization, s.specialization) AS specialization "
            + "FROM appointment_requests ar "
            + "JOIN patients p ON ar.patient_id=p.patient_id "
            + "JOIN users pu ON p.user_id=pu.user_id "
            + "JOIN staff s ON ar.preferred_doctor_id=s.staff_id "
            + "JOIN users du ON s.user_id=du.user_id "
            + "LEFT JOIN doctors d ON d.user_id=s.user_id ";

    public boolean save(AppointmentRequest x) throws SQLException {

        String sql =
                "INSERT INTO appointment_requests "
                + "(patient_id, preferred_doctor_id, requested_date, requested_time, reason, status) "
                + "VALUES (?,?,?,?,?,'PENDING')";

        try (
                Connection c = DatabaseConnection.getConnection();
                PreparedStatement p =
                        c.prepareStatement(
                                sql,
                                Statement.RETURN_GENERATED_KEYS
                        )
        ) {

            p.setInt(1, x.getPatientId());
            p.setInt(2, x.getPreferredDoctorId());
            p.setDate(3, Date.valueOf(x.getRequestedDate()));
            p.setTime(4, Time.valueOf(x.getRequestedTime()));
            p.setString(5, x.getReason());

            int changed = p.executeUpdate();

            if (changed > 0) {

                try (ResultSet r = p.getGeneratedKeys()) {

                    if (r.next()) {
                        x.setRequestId(r.getInt(1));
                    }
                }
            }

            return changed > 0;
        }
    }

    public AppointmentRequest findById(int id) throws SQLException {

        try (
                Connection c = DatabaseConnection.getConnection();
                PreparedStatement p =
                        c.prepareStatement(
                                BASE + "WHERE ar.request_id=?"
                        )
        ) {

            p.setInt(1, id);

            try (ResultSet r = p.executeQuery()) {
                return r.next() ? map(r) : null;
            }
        }
    }

    public List<AppointmentRequest> findByPatientId(int patientId)
            throws SQLException {

        return findList(
                BASE
                + "WHERE ar.patient_id=? "
                + "ORDER BY ar.created_at DESC",
                patientId
        );
    }

    public List<AppointmentRequest> findAll() throws SQLException {

        List<AppointmentRequest> list =
                new ArrayList<>();

        try (
                Connection c = DatabaseConnection.getConnection();
                PreparedStatement p =
                        c.prepareStatement(
                                BASE
                                + "ORDER BY FIELD(ar.status,'PENDING','APPROVED','REJECTED'), "
                                + "ar.created_at DESC"
                        );
                ResultSet r = p.executeQuery()
        ) {

            while (r.next()) {
                list.add(map(r));
            }
        }

        return list;
    }

    public List<DoctorOption> findActiveDoctorOptions()
            throws SQLException {

        String sql =
                "SELECT s.staff_id, u.full_name, d.doctor_number, "
                + "COALESCE(d.specialization,s.specialization) AS specialization "
                + "FROM staff s JOIN users u ON s.user_id=u.user_id "
                + "JOIN roles r ON u.role_id=r.role_id "
                + "LEFT JOIN doctors d ON d.user_id=u.user_id "
                + "WHERE UPPER(r.role_name)='DOCTOR' "
                + "AND s.status='ACTIVE' "
                + "AND u.status='ACTIVE' "
                + "ORDER BY u.full_name";

        List<DoctorOption> list =
                new ArrayList<>();

        try (
                Connection c = DatabaseConnection.getConnection();
                PreparedStatement p =
                        c.prepareStatement(sql);
                ResultSet r =
                        p.executeQuery()
        ) {

            while (r.next()) {

                DoctorOption d =
                        new DoctorOption();

                d.setStaffId(
                        r.getInt("staff_id")
                );

                d.setDoctorName(
                        r.getString("full_name")
                );

                d.setDoctorNumber(
                        r.getString("doctor_number")
                );

                d.setSpecialization(
                        r.getString("specialization")
                );

                list.add(d);
            }
        }

        return list;
    }

    public boolean approveAndCreateAppointment(
            int requestId,
            int doctorStaffId,
            java.time.LocalDate scheduledDate,
            java.time.LocalTime scheduledTime,
            String notes
    ) throws SQLException {

        Connection c =
                DatabaseConnection.getConnection();

        boolean oldAuto =
                c.getAutoCommit();

        try {

            c.setAutoCommit(false);

            AppointmentRequest req;

            String lockSql =
                    "SELECT patient_id, preferred_doctor_id, requested_date, requested_time, reason, status "
                    + "FROM appointment_requests "
                    + "WHERE request_id=? "
                    + "FOR UPDATE";

            try (
                    PreparedStatement p =
                            c.prepareStatement(lockSql)
            ) {

                p.setInt(1, requestId);

                try (ResultSet r = p.executeQuery()) {

                    if (!r.next()) {
                        throw new IllegalArgumentException(
                                "Appointment request not found."
                        );
                    }

                    if (!"PENDING".equalsIgnoreCase(r.getString("status"))) {
                        throw new IllegalStateException(
                                "This request has already been reviewed."
                        );
                    }

                    req =
                            new AppointmentRequest();

                    req.setPatientId(
                            r.getInt("patient_id")
                    );

                    req.setPreferredDoctorId(
                            r.getInt("preferred_doctor_id")
                    );

                    req.setRequestedDate(
                            r.getDate("requested_date").toLocalDate()
                    );

                    req.setRequestedTime(
                            r.getTime("requested_time").toLocalTime()
                    );

                    req.setReason(
                            r.getString("reason")
                    );
                }
            }

            // Lock the selected doctor row while checking/creating the appointment.
            // This serializes concurrent scheduling attempts for the same doctor.
            String doctorSql =
                    "SELECT s.staff_id "
                    + "FROM staff s "
                    + "JOIN users u ON s.user_id=u.user_id "
                    + "JOIN roles r ON u.role_id=r.role_id "
                    + "WHERE s.staff_id=? "
                    + "AND UPPER(r.role_name)='DOCTOR' "
                    + "AND s.status='ACTIVE' "
                    + "AND u.status='ACTIVE' "
                    + "FOR UPDATE";

            try (
                    PreparedStatement p =
                            c.prepareStatement(doctorSql)
            ) {

                p.setInt(1, doctorStaffId);

                try (ResultSet r = p.executeQuery()) {

                    if (!r.next()) {
                        throw new IllegalArgumentException(
                                "Selected doctor is not active or could not be found."
                        );
                    }
                }
            }

            // Final conflict check is performed inside the same transaction,
            // so an availability screen can never create a double booking.
            String conflictSql =
                    "SELECT COUNT(*) "
                    + "FROM appointments "
                    + "WHERE doctor_id=? "
                    + "AND appointment_date=? "
                    + "AND appointment_time=? "
                    + "AND status IN ('PENDING','APPROVED','SCHEDULED')";

            try (
                    PreparedStatement p =
                            c.prepareStatement(conflictSql)
            ) {

                p.setInt(1, doctorStaffId);
                p.setDate(2, Date.valueOf(scheduledDate));
                p.setTime(3, Time.valueOf(scheduledTime));

                try (ResultSet r = p.executeQuery()) {

                    r.next();

                    if (r.getInt(1) > 0) {
                        throw new IllegalStateException(
                                "Doctor is no longer available at the selected date and time."
                        );
                    }
                }
            }

            String insert =
                    "INSERT INTO appointments "
                    + "(patient_id,doctor_id,appointment_date,appointment_time,reason,status,notes) "
                    + "VALUES (?,?,?,?,?,'SCHEDULED',?)";

            try (
                    PreparedStatement p =
                            c.prepareStatement(insert)
            ) {

                p.setInt(1, req.getPatientId());
                p.setInt(2, doctorStaffId);
                p.setDate(3, Date.valueOf(scheduledDate));
                p.setTime(4, Time.valueOf(scheduledTime));
                p.setString(5, req.getReason());
                p.setString(6, clean(notes));

                if (p.executeUpdate() != 1) {
                    throw new SQLException(
                            "Appointment could not be created."
                    );
                }
            }

            try (
                    PreparedStatement p =
                            c.prepareStatement(
                                    "UPDATE appointment_requests "
                                    + "SET status='APPROVED', "
                                    + "receptionist_notes=?, "
                                    + "reviewed_at=CURRENT_TIMESTAMP "
                                    + "WHERE request_id=?"
                            )
            ) {

                p.setString(1, clean(notes));
                p.setInt(2, requestId);

                if (p.executeUpdate() != 1) {
                    throw new SQLException(
                            "Appointment request could not be updated."
                    );
                }
            }

            c.commit();

            return true;

        } catch (SQLException | RuntimeException ex) {

            c.rollback();
            throw ex;

        } finally {

            c.setAutoCommit(oldAuto);
            c.close();
        }
    }

    /** Backward-compatible approval of the originally requested slot. */
    public boolean approveAndCreateAppointment(
            int requestId,
            String notes
    ) throws SQLException {

        AppointmentRequest req =
                findById(requestId);

        if (req == null) {
            throw new IllegalArgumentException(
                    "Appointment request not found."
            );
        }

        return approveAndCreateAppointment(
                requestId,
                req.getPreferredDoctorId(),
                req.getRequestedDate(),
                req.getRequestedTime(),
                notes
        );
    }

    public boolean reject(
            int requestId,
            String notes
    ) throws SQLException {

        String sql =
                "UPDATE appointment_requests "
                + "SET status='REJECTED', "
                + "receptionist_notes=?, "
                + "reviewed_at=CURRENT_TIMESTAMP "
                + "WHERE request_id=? "
                + "AND status='PENDING'";

        try (
                Connection c = DatabaseConnection.getConnection();
                PreparedStatement p =
                        c.prepareStatement(sql)
        ) {

            p.setString(1, clean(notes));
            p.setInt(2, requestId);

            return p.executeUpdate() > 0;
        }
    }

    private List<AppointmentRequest> findList(
            String sql,
            int id
    ) throws SQLException {

        List<AppointmentRequest> list =
                new ArrayList<>();

        try (
                Connection c = DatabaseConnection.getConnection();
                PreparedStatement p =
                        c.prepareStatement(sql)
        ) {

            p.setInt(1, id);

            try (ResultSet r = p.executeQuery()) {

                while (r.next()) {
                    list.add(map(r));
                }
            }
        }

        return list;
    }

    private AppointmentRequest map(ResultSet r)
            throws SQLException {

        AppointmentRequest x =
                new AppointmentRequest();

        x.setRequestId(
                r.getInt("request_id")
        );

        x.setPatientId(
                r.getInt("patient_id")
        );

        x.setPreferredDoctorId(
                r.getInt("preferred_doctor_id")
        );

        x.setRequestedDate(
                r.getDate("requested_date").toLocalDate()
        );

        x.setRequestedTime(
                r.getTime("requested_time").toLocalTime()
        );

        x.setReason(
                r.getString("reason")
        );

        x.setStatus(
                r.getString("status")
        );

        x.setReceptionistNotes(
                r.getString("receptionist_notes")
        );

        Timestamp ca =
                r.getTimestamp("created_at");

        if (ca != null) {
            x.setCreatedAt(
                    ca.toLocalDateTime()
            );
        }

        Timestamp ra =
                r.getTimestamp("reviewed_at");

        if (ra != null) {
            x.setReviewedAt(
                    ra.toLocalDateTime()
            );
        }

        x.setPatientName(
                r.getString("patient_name")
        );

        x.setPatientNumber(
                r.getString("patient_number")
        );

        x.setDoctorName(
                r.getString("doctor_name")
        );

        x.setSpecialization(
                r.getString("specialization")
        );

        return x;
    }

    private String clean(String v) {

        return v == null || v.trim().isEmpty()
                ? null
                : v.trim();
    }
}