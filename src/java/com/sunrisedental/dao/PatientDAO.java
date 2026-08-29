package com.sunrisedental.dao;

import com.sunrisedental.model.Patient;
import com.sunrisedental.model.User;
import com.sunrisedental.pattern.DatabaseConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public interface PatientDAO {

    List<Patient> findAll() throws SQLException;

    Patient findById(int patientId) throws SQLException;

    Patient findByUserId(int userId) throws SQLException;

    Patient findByPatientNumber(String patientNumber) throws SQLException;

    Patient findByPhone(String phone) throws SQLException;

    List<Patient> search(String keyword) throws SQLException;

    List<Patient> findByDoctorId(int doctorId) throws SQLException;

    boolean save(Patient patient) throws SQLException;

    boolean update(Patient patient) throws SQLException;

    boolean updateStatus(int patientId, String status) throws SQLException;

    Patient registerPatient(User user, Patient patient) throws SQLException;


    class PatientDAOImpl implements PatientDAO {

        private static final String PATIENT_SELECT =
                "SELECT p.patient_id, p.user_id, p.patient_number, "
                + "p.date_of_birth, p.gender, p.address, "
                + "p.emergency_contact, p.emergency_phone, p.created_at, "
                + "u.username, u.password, u.full_name, u.email, u.phone, "
                + "u.role_id, u.status AS user_status, u.created_at AS user_created_at "
                + "FROM patients p INNER JOIN users u ON p.user_id = u.user_id ";


        private Patient map(ResultSet rs) throws SQLException {

            Patient patient = new Patient();

            patient.setPatientId(
                    rs.getInt("patient_id")
            );

            patient.setUserId(
                    rs.getInt("user_id")
            );

            patient.setPatientNumber(
                    rs.getString("patient_number")
            );


            Date dob = rs.getDate("date_of_birth");

            if (dob != null) {
                patient.setDateOfBirth(
                        dob.toLocalDate()
                );
            }


            patient.setGender(
                    rs.getString("gender")
            );

            patient.setAddress(
                    rs.getString("address")
            );

            patient.setEmergencyContactName(
                    rs.getString("emergency_contact")
            );

            patient.setEmergencyContactPhone(
                    rs.getString("emergency_phone")
            );

            patient.setStatus(
                    rs.getString("user_status")
            );


            Timestamp createdAt =
                    rs.getTimestamp("created_at");

            if (createdAt != null) {
                patient.setCreatedAt(
                        createdAt.toLocalDateTime()
                );
            }


            User user = new User();

            user.setUserId(
                    rs.getInt("user_id")
            );

            user.setUsername(
                    rs.getString("username")
            );

            user.setPassword(
                    rs.getString("password")
            );

            user.setFullName(
                    rs.getString("full_name")
            );

            user.setEmail(
                    rs.getString("email")
            );

            user.setPhone(
                    rs.getString("phone")
            );

            user.setRoleId(
                    rs.getInt("role_id")
            );

            user.setStatus(
                    rs.getString("user_status")
            );


            Timestamp userCreated =
                    rs.getTimestamp("user_created_at");

            if (userCreated != null) {
                user.setCreatedAt(
                        userCreated.toLocalDateTime()
                );
            }


            patient.setUser(user);

            return patient;
        }


        @Override
        public List<Patient> findAll() throws SQLException {

            List<Patient> patients =
                    new ArrayList<>();

            String sql =
                    PATIENT_SELECT
                    + "ORDER BY p.patient_id DESC";


            try (
                    Connection con =
                            DatabaseConnection.getConnection();

                    PreparedStatement ps =
                            con.prepareStatement(sql);

                    ResultSet rs =
                            ps.executeQuery()
            ) {

                while (rs.next()) {
                    patients.add(
                            map(rs)
                    );
                }
            }

            return patients;
        }


        @Override
        public Patient findById(int patientId) throws SQLException {

            return findOne(
                    PATIENT_SELECT
                    + "WHERE p.patient_id = ?",
                    patientId
            );
        }


        @Override
        public Patient findByUserId(int userId) throws SQLException {

            return findOne(
                    PATIENT_SELECT
                    + "WHERE p.user_id = ?",
                    userId
            );
        }


        private Patient findOne(String sql, int id) throws SQLException {

            try (
                    Connection con =
                            DatabaseConnection.getConnection();

                    PreparedStatement ps =
                            con.prepareStatement(sql)
            ) {

                ps.setInt(
                        1,
                        id
                );


                try (
                        ResultSet rs =
                                ps.executeQuery()
                ) {

                    return rs.next()
                            ? map(rs)
                            : null;
                }
            }
        }


        @Override
        public Patient findByPatientNumber(String patientNumber)
                throws SQLException {

            String sql =
                    PATIENT_SELECT
                    + "WHERE p.patient_number = ?";


            try (
                    Connection con =
                            DatabaseConnection.getConnection();

                    PreparedStatement ps =
                            con.prepareStatement(sql)
            ) {

                ps.setString(
                        1,
                        patientNumber
                );


                try (
                        ResultSet rs =
                                ps.executeQuery()
                ) {

                    return rs.next()
                            ? map(rs)
                            : null;
                }
            }
        }


        @Override
        public Patient findByPhone(String phone) throws SQLException {

            String sql =
                    PATIENT_SELECT
                    + "WHERE u.phone = ?";


            try (
                    Connection con =
                            DatabaseConnection.getConnection();

                    PreparedStatement ps =
                            con.prepareStatement(sql)
            ) {

                ps.setString(
                        1,
                        phone
                );


                try (
                        ResultSet rs =
                                ps.executeQuery()
                ) {

                    return rs.next()
                            ? map(rs)
                            : null;
                }
            }
        }


        @Override
        public List<Patient> search(String keyword) throws SQLException {

            List<Patient> patients =
                    new ArrayList<>();

            String sql =
                    PATIENT_SELECT
                    + "WHERE p.patient_number LIKE ? OR u.full_name LIKE ? "
                    + "OR u.phone LIKE ? OR u.email LIKE ? OR u.username LIKE ? "
                    + "ORDER BY u.full_name";

            String value =
                    "%"
                    + (keyword == null ? "" : keyword.trim())
                    + "%";


            try (
                    Connection con =
                            DatabaseConnection.getConnection();

                    PreparedStatement ps =
                            con.prepareStatement(sql)
            ) {

                for (int i = 1; i <= 5; i++) {
                    ps.setString(
                            i,
                            value
                    );
                }


                try (
                        ResultSet rs =
                                ps.executeQuery()
                ) {

                    while (rs.next()) {
                        patients.add(
                                map(rs)
                        );
                    }
                }
            }

            return patients;
        }


        @Override
        public List<Patient> findByDoctorId(int doctorId)
                throws SQLException {

            List<Patient> patients =
                    new ArrayList<>();

            String sql =
                    PATIENT_SELECT
                    + "INNER JOIN appointments a ON p.patient_id = a.patient_id "
                    + "WHERE a.doctor_id = ? "
                    + "GROUP BY p.patient_id "
                    + "ORDER BY p.patient_id DESC";


            try (
                    Connection con =
                            DatabaseConnection.getConnection();

                    PreparedStatement ps =
                            con.prepareStatement(sql)
            ) {

                ps.setInt(
                        1,
                        doctorId
                );


                try (
                        ResultSet rs =
                                ps.executeQuery()
                ) {

                    while (rs.next()) {
                        patients.add(
                                map(rs)
                        );
                    }
                }
            }

            return patients;
        }


        @Override
        public boolean save(Patient patient) throws SQLException {

            String sql =
                    "INSERT INTO patients "
                    + "(user_id, patient_number, date_of_birth, gender, address, emergency_contact, emergency_phone) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";


            try (
                    Connection con =
                            DatabaseConnection.getConnection();

                    PreparedStatement ps =
                            con.prepareStatement(sql)
            ) {

                setPatientParameters(
                        ps,
                        patient
                );

                return ps.executeUpdate() > 0;
            }
        }


        private void setPatientParameters(
                PreparedStatement ps,
                Patient patient
        ) throws SQLException {

            ps.setInt(
                    1,
                    patient.getUserId()
            );

            ps.setString(
                    2,
                    patient.getPatientNumber()
            );


            if (patient.getDateOfBirth() != null) {

                ps.setDate(
                        3,
                        Date.valueOf(patient.getDateOfBirth())
                );

            } else {

                ps.setNull(
                        3,
                        Types.DATE
                );
            }


            ps.setString(
                    4,
                    patient.getGender()
            );

            ps.setString(
                    5,
                    patient.getAddress()
            );

            ps.setString(
                    6,
                    patient.getEmergencyContactName()
            );

            ps.setString(
                    7,
                    patient.getEmergencyContactPhone()
            );
        }


        @Override
        public boolean update(Patient patient) throws SQLException {

            String sql =
                    "UPDATE patients "
                    + "SET patient_number=?, date_of_birth=?, gender=?, "
                    + "address=?, emergency_contact=?, emergency_phone=? "
                    + "WHERE patient_id=?";


            try (
                    Connection con =
                            DatabaseConnection.getConnection();

                    PreparedStatement ps =
                            con.prepareStatement(sql)
            ) {

                ps.setString(
                        1,
                        patient.getPatientNumber()
                );


                if (patient.getDateOfBirth() != null) {

                    ps.setDate(
                            2,
                            Date.valueOf(patient.getDateOfBirth())
                    );

                } else {

                    ps.setNull(
                            2,
                            Types.DATE
                    );
                }


                ps.setString(
                        3,
                        patient.getGender()
                );

                ps.setString(
                        4,
                        patient.getAddress()
                );

                ps.setString(
                        5,
                        patient.getEmergencyContactName()
                );

                ps.setString(
                        6,
                        patient.getEmergencyContactPhone()
                );

                ps.setInt(
                        7,
                        patient.getPatientId()
                );


                return ps.executeUpdate() > 0;
            }
        }


        @Override
        public boolean updateStatus(
                int patientId,
                String status
        ) throws SQLException {

            String sql =
                    "UPDATE users u "
                    + "INNER JOIN patients p ON u.user_id = p.user_id "
                    + "SET u.status = ? "
                    + "WHERE p.patient_id = ?";


            try (
                    Connection con =
                            DatabaseConnection.getConnection();

                    PreparedStatement ps =
                            con.prepareStatement(sql)
            ) {

                ps.setString(
                        1,
                        status
                );

                ps.setInt(
                        2,
                        patientId
                );


                return ps.executeUpdate() > 0;
            }
        }


        @Override
        public Patient registerPatient(
                User user,
                Patient patient
        ) throws SQLException {

            String userSql =
                    "INSERT INTO users "
                    + "(username, password, full_name, email, phone, role_id, status) "
                    + "VALUES (?, ?, ?, ?, ?, 6, 'ACTIVE')";

            String patientSql =
                    "INSERT INTO patients "
                    + "(user_id, patient_number, date_of_birth, gender, address, emergency_contact, emergency_phone) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";


            Connection con = null;


            try {

                con =
                        DatabaseConnection.getConnection();

                con.setAutoCommit(false);


                int userId;


                try (
                        PreparedStatement ps =
                                con.prepareStatement(
                                        userSql,
                                        Statement.RETURN_GENERATED_KEYS
                                )
                ) {

                    ps.setString(
                            1,
                            user.getUsername()
                    );

                    ps.setString(
                            2,
                            user.getPassword()
                    );

                    ps.setString(
                            3,
                            user.getFullName()
                    );

                    ps.setString(
                            4,
                            user.getEmail()
                    );

                    ps.setString(
                            5,
                            user.getPhone()
                    );


                    ps.executeUpdate();


                    try (
                            ResultSet keys =
                                    ps.getGeneratedKeys()
                    ) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "Patient user ID could not be generated."
                            );
                        }

                        userId =
                                keys.getInt(1);
                    }
                }


                String patientNumber =
                        String.format(
                                "PAT%05d",
                                userId
                        );


                patient.setUserId(
                        userId
                );

                patient.setPatientNumber(
                        patientNumber
                );


                int patientId;


                try (
                        PreparedStatement ps =
                                con.prepareStatement(
                                        patientSql,
                                        Statement.RETURN_GENERATED_KEYS
                                )
                ) {

                    setPatientParameters(
                            ps,
                            patient
                    );


                    ps.executeUpdate();


                    try (
                            ResultSet keys =
                                    ps.getGeneratedKeys()
                    ) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "Patient ID could not be generated."
                            );
                        }

                        patientId =
                                keys.getInt(1);
                    }
                }


                con.commit();


                user.setUserId(
                        userId
                );

                user.setRoleId(
                        6
                );

                user.setStatus(
                        "ACTIVE"
                );

                patient.setPatientId(
                        patientId
                );

                patient.setStatus(
                        "ACTIVE"
                );

                patient.setUser(
                        user
                );


                return patient;


            } catch (SQLException ex) {

                if (con != null) {

                    try {

                        con.rollback();

                    } catch (SQLException ignored) {
                    }
                }

                throw ex;


            } finally {

                if (con != null) {

                    try {

                        con.setAutoCommit(true);

                    } catch (SQLException ignored) {
                    }


                    try {

                        con.close();

                    } catch (SQLException ignored) {
                    }
                }
            }
        }
    }
}