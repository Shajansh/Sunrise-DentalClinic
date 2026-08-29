
package com.sunrisedental.dao;

import com.sunrisedental.model.Appointment;
import com.sunrisedental.pattern.DatabaseConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public interface AppointmentDAO {

    List<Appointment> findAll() throws SQLException;

    Appointment findById(int appointmentId) throws SQLException;

    List<Appointment> findByPatientId(int patientId)
            throws SQLException;

    List<Appointment> findByDoctorId(int doctorId)
            throws SQLException;

    List<Appointment> findByDate(Date date)
            throws SQLException;

    List<Appointment> findPending()
            throws SQLException;

    boolean isDoctorAvailable(
            int doctorId,
            Date appointmentDate,
            Time appointmentTime
    ) throws SQLException;

    boolean save(Appointment appointment)
            throws SQLException;

    boolean update(Appointment appointment)
            throws SQLException;

    boolean updateStatus(
            int appointmentId,
            String status
    ) throws SQLException;


    // =====================================================
    // IMPLEMENTATION
    // =====================================================

    class AppointmentDAOImpl implements AppointmentDAO {


        // =================================================
        // MAP RESULTSET
        // =================================================

        private Appointment map(ResultSet r)
                throws SQLException {

            Appointment x = new Appointment();

            x.setAppointmentId(
                    r.getInt("appointment_id")
            );

            x.setPatientId(
                    r.getInt("patient_id")
            );

            x.setDoctorId(
                    r.getInt("doctor_id")
            );


            Date appointmentDate =
                    r.getDate("appointment_date");

            if (appointmentDate != null) {
                x.setAppointmentDate(
                        appointmentDate.toLocalDate()
                );
            }


            Time appointmentTime =
                    r.getTime("appointment_time");

            if (appointmentTime != null) {
                x.setAppointmentTime(
                        appointmentTime.toLocalTime()
                );
            }


            x.setReason(
                    r.getString("reason")
            );

            x.setStatus(
                    r.getString("status")
            );

            x.setNotes(
                    r.getString("notes")
            );


            Timestamp createdAt =
                    r.getTimestamp("created_at");

            if (createdAt != null) {
                x.setCreatedAt(
                        createdAt.toLocalDateTime()
                );
            }


            /*
             * These fields are optional display fields.
             *
             * They are loaded only when the SELECT query
             * contains the corresponding columns.
             */

            try {
                x.setPatientName(
                        r.getString("patient_name")
                );
            } catch (SQLException ignored) {
            }

            try {
                x.setPatientNumber(
                        r.getString("patient_number")
                );
            } catch (SQLException ignored) {
            }

            try {
                x.setDoctorName(
                        r.getString("doctor_name")
                );
            } catch (SQLException ignored) {
            }

            try {
                x.setDoctorNumber(
                        r.getString("doctor_number")
                );
            } catch (SQLException ignored) {
            }

            try {
                x.setSpecialization(
                        r.getString("specialization")
                );
            } catch (SQLException ignored) {
            }


            return x;
        }


        // =================================================
        // COMMON JOIN QUERY
        // =================================================

        private String baseQuery() {

            return
                    "SELECT " +
                    "a.appointment_id, " +
                    "a.patient_id, " +
                    "a.doctor_id, " +
                    "a.appointment_date, " +
                    "a.appointment_time, " +
                    "a.reason, " +
                    "a.status, " +
                    "a.notes, " +
                    "a.created_at, " +

                    "pu.full_name AS patient_name, " +
                    "p.patient_number AS patient_number, " +

                    "du.full_name AS doctor_name, " +
                    "d.doctor_number AS doctor_number, " +
                    "d.specialization AS specialization " +

                    "FROM appointments a " +

                    "INNER JOIN patients p " +
                    "ON a.patient_id = p.patient_id " +

                    "INNER JOIN users pu " +
                    "ON p.user_id = pu.user_id " +

                    "INNER JOIN staff s " +
                    "ON a.doctor_id = s.staff_id " +

                    "INNER JOIN users du " +
                    "ON s.user_id = du.user_id " +

                    "LEFT JOIN doctors d " +
                    "ON d.user_id = s.user_id ";
        }


        // =================================================
        // FIND ALL
        // =================================================

        @Override
        public List<Appointment> findAll()
                throws SQLException {

            List<Appointment> list =
                    new ArrayList<>();


            String sql =
                    baseQuery() +
                    "ORDER BY " +
                    "a.appointment_date DESC, " +
                    "a.appointment_time DESC";


            try (
                    Connection c =
                            DatabaseConnection.getConnection();

                    PreparedStatement p =
                            c.prepareStatement(sql);

                    ResultSet r =
                            p.executeQuery()
            ) {

                while (r.next()) {
                    list.add(map(r));
                }
            }


            return list;
        }


        // =================================================
        // FIND BY ID
        // =================================================

        @Override
        public Appointment findById(
                int appointmentId
        ) throws SQLException {

            String sql =
                    baseQuery() +
                    "WHERE a.appointment_id=?";


            try (
                    Connection c =
                            DatabaseConnection.getConnection();

                    PreparedStatement p =
                            c.prepareStatement(sql)
            ) {

                p.setInt(
                        1,
                        appointmentId
                );


                try (ResultSet r =
                             p.executeQuery()) {

                    if (r.next()) {
                        return map(r);
                    }
                }
            }


            return null;
        }


        // =================================================
        // FIND BY PATIENT
        // =================================================

        @Override
        public List<Appointment> findByPatientId(
                int patientId
        ) throws SQLException {

            List<Appointment> list =
                    new ArrayList<>();


            String sql =
                    baseQuery() +
                    "WHERE a.patient_id=? " +
                    "ORDER BY " +
                    "a.appointment_date DESC, " +
                    "a.appointment_time DESC";


            try (
                    Connection c =
                            DatabaseConnection.getConnection();

                    PreparedStatement p =
                            c.prepareStatement(sql)
            ) {

                p.setInt(
                        1,
                        patientId
                );


                try (ResultSet r =
                             p.executeQuery()) {

                    while (r.next()) {
                        list.add(map(r));
                    }
                }
            }


            return list;
        }


        // =================================================
        // FIND BY DOCTOR
        // =================================================

        @Override
        public List<Appointment> findByDoctorId(
                int doctorId
        ) throws SQLException {

            List<Appointment> list =
                    new ArrayList<>();


            String sql =
                    baseQuery() +
                    "WHERE a.doctor_id=? " +
                    "ORDER BY " +
                    "a.appointment_date ASC, " +
                    "a.appointment_time ASC";


            try (
                    Connection c =
                            DatabaseConnection.getConnection();

                    PreparedStatement p =
                            c.prepareStatement(sql)
            ) {

                p.setInt(
                        1,
                        doctorId
                );


                try (ResultSet r =
                             p.executeQuery()) {

                    while (r.next()) {
                        list.add(map(r));
                    }
                }
            }


            return list;
        }


        // =================================================
        // FIND BY DATE
        // =================================================

        @Override
        public List<Appointment> findByDate(
                Date date
        ) throws SQLException {

            List<Appointment> list =
                    new ArrayList<>();


            String sql =
                    baseQuery() +
                    "WHERE a.appointment_date=? " +
                    "ORDER BY a.appointment_time ASC";


            try (
                    Connection c =
                            DatabaseConnection.getConnection();

                    PreparedStatement p =
                            c.prepareStatement(sql)
            ) {

                p.setDate(
                        1,
                        date
                );


                try (ResultSet r =
                             p.executeQuery()) {

                    while (r.next()) {
                        list.add(map(r));
                    }
                }
            }


            return list;
        }


        // =================================================
        // FIND PENDING
        // =================================================

        @Override
        public List<Appointment> findPending()
                throws SQLException {

            List<Appointment> list =
                    new ArrayList<>();


            String sql =
                    baseQuery() +
                    "WHERE a.status='PENDING' " +
                    "ORDER BY " +
                    "a.appointment_date ASC, " +
                    "a.appointment_time ASC";


            try (
                    Connection c =
                            DatabaseConnection.getConnection();

                    PreparedStatement p =
                            c.prepareStatement(sql);

                    ResultSet r =
                            p.executeQuery()
            ) {

                while (r.next()) {
                    list.add(map(r));
                }
            }


            return list;
        }


        // =================================================
        // DOCTOR AVAILABILITY
        // =================================================

        @Override
        public boolean isDoctorAvailable(
                int doctorId,
                Date appointmentDate,
                Time appointmentTime
        ) throws SQLException {


            String sql =
                    "SELECT COUNT(*) " +
                    "FROM appointments " +
                    "WHERE doctor_id=? " +
                    "AND appointment_date=? " +
                    "AND appointment_time=? " +
                    "AND status IN " +
                    "('PENDING','APPROVED','SCHEDULED')";


            try (
                    Connection c =
                            DatabaseConnection.getConnection();

                    PreparedStatement p =
                            c.prepareStatement(sql)
            ) {

                p.setInt(
                        1,
                        doctorId
                );

                p.setDate(
                        2,
                        appointmentDate
                );

                p.setTime(
                        3,
                        appointmentTime
                );


                try (ResultSet r =
                             p.executeQuery()) {

                    if (r.next()) {

                        int count =
                                r.getInt(1);

                        return count == 0;
                    }
                }
            }


            return false;
        }


        // =================================================
        // SAVE
        // =================================================

        @Override
        public boolean save(
                Appointment x
        ) throws SQLException {


            String sql =
                    "INSERT INTO appointments " +
                    "(patient_id, doctor_id, " +
                    "appointment_date, appointment_time, " +
                    "reason, status, notes) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";


            try (
                    Connection c =
                            DatabaseConnection.getConnection();

                    PreparedStatement p =
                            c.prepareStatement(sql)
            ) {


                p.setInt(
                        1,
                        x.getPatientId()
                );

                p.setInt(
                        2,
                        x.getDoctorId()
                );


                if (x.getAppointmentDate() != null) {

                    p.setDate(
                            3,
                            Date.valueOf(
                                    x.getAppointmentDate()
                            )
                    );

                } else {

                    p.setNull(
                            3,
                            Types.DATE
                    );
                }


                if (x.getAppointmentTime() != null) {

                    p.setTime(
                            4,
                            Time.valueOf(
                                    x.getAppointmentTime()
                            )
                    );

                } else {

                    p.setNull(
                            4,
                            Types.TIME
                    );
                }


                p.setString(
                        5,
                        x.getReason()
                );


                String status =
                        x.getStatus();


                if (
                        status == null ||
                        status.trim().isEmpty()
                ) {

                    status = "PENDING";
                }


                p.setString(
                        6,
                        status
                );


                p.setString(
                        7,
                        x.getNotes()
                );


                return p.executeUpdate() > 0;
            }
        }


        // =================================================
        // UPDATE
        // =================================================

        @Override
        public boolean update(
                Appointment x
        ) throws SQLException {


            String sql =
                    "UPDATE appointments SET " +
                    "patient_id=?, " +
                    "doctor_id=?, " +
                    "appointment_date=?, " +
                    "appointment_time=?, " +
                    "reason=?, " +
                    "status=?, " +
                    "notes=? " +
                    "WHERE appointment_id=?";


            try (
                    Connection c =
                            DatabaseConnection.getConnection();

                    PreparedStatement p =
                            c.prepareStatement(sql)
            ) {


                p.setInt(
                        1,
                        x.getPatientId()
                );

                p.setInt(
                        2,
                        x.getDoctorId()
                );


                if (x.getAppointmentDate() != null) {

                    p.setDate(
                            3,
                            Date.valueOf(
                                    x.getAppointmentDate()
                            )
                    );

                } else {

                    p.setNull(
                            3,
                            Types.DATE
                    );
                }


                if (x.getAppointmentTime() != null) {

                    p.setTime(
                            4,
                            Time.valueOf(
                                    x.getAppointmentTime()
                            )
                    );

                } else {

                    p.setNull(
                            4,
                            Types.TIME
                    );
                }


                p.setString(
                        5,
                        x.getReason()
                );

                p.setString(
                        6,
                        x.getStatus()
                );

                p.setString(
                        7,
                        x.getNotes()
                );

                p.setInt(
                        8,
                        x.getAppointmentId()
                );


                return p.executeUpdate() > 0;
            }
        }


        // =================================================
        // UPDATE STATUS
        // =================================================

        @Override
        public boolean updateStatus(
                int appointmentId,
                String status
        ) throws SQLException {


            String sql =
                    "UPDATE appointments " +
                    "SET status=? " +
                    "WHERE appointment_id=?";


            try (
                    Connection c =
                            DatabaseConnection.getConnection();

                    PreparedStatement p =
                            c.prepareStatement(sql)
            ) {

                p.setString(
                        1,
                        status
                );

                p.setInt(
                        2,
                        appointmentId
                );


                return p.executeUpdate() > 0;
            }
        }
    }
}

