
package com.sunrisedental.dao;

import com.sunrisedental.model.Doctor;
import com.sunrisedental.pattern.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public interface DoctorDAO {

    List<Doctor> findAll()
            throws SQLException;

    List<Doctor> findActiveDoctors()
            throws SQLException;

    Doctor findById(int doctorId)
            throws SQLException;

    Doctor findByUserId(int userId)
            throws SQLException;

    Doctor findByDoctorNumber(String doctorNumber)
            throws SQLException;

    List<Doctor> search(String keyword)
            throws SQLException;

    boolean save(Doctor doctor)
            throws SQLException;

    boolean update(Doctor doctor)
            throws SQLException;

    boolean updateStatus(
            int doctorId,
            String status
    ) throws SQLException;


    // =========================================================
    // IMPLEMENTATION
    // =========================================================

    class DoctorDAOImpl implements DoctorDAO {


        // =====================================================
        // MAP RESULTSET → DOCTOR
        // =====================================================

        private Doctor map(ResultSet r)
                throws SQLException {

            Doctor doctor = new Doctor();

            doctor.setDoctorId(
                    r.getInt("doctor_id")
            );

            doctor.setUserId(
                    r.getInt("user_id")
            );

            doctor.setDoctorNumber(
                    r.getString("doctor_number")
            );

            doctor.setSpecialization(
                    r.getString("specialization")
            );

            doctor.setQualification(
                    r.getString("qualification")
            );

            doctor.setExperienceYears(
                    r.getInt("experience_years")
            );

            doctor.setStatus(
                    r.getString("status")
            );

            Timestamp timestamp =
                    r.getTimestamp("created_at");

            if (timestamp != null) {

                doctor.setCreatedAt(
                        timestamp.toLocalDateTime()
                );
            }

            return doctor;
        }


        // =====================================================
        // FIND ALL DOCTORS
        // =====================================================

        @Override
        public List<Doctor> findAll()
                throws SQLException {

            List<Doctor> doctors =
                    new ArrayList<>();

            String sql =
                    "SELECT * " +
                    "FROM doctors " +
                    "ORDER BY doctor_id DESC";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql);

                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                while (resultSet.next()) {

                    doctors.add(
                            map(resultSet)
                    );
                }
            }

            return doctors;
        }


        // =====================================================
        // FIND ACTIVE DOCTORS
        // =====================================================

        @Override
        public List<Doctor> findActiveDoctors()
                throws SQLException {

            List<Doctor> doctors =
                    new ArrayList<>();

            String sql =
                    "SELECT * " +
                    "FROM doctors " +
                    "WHERE status = 'ACTIVE' " +
                    "ORDER BY doctor_id";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql);

                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                while (resultSet.next()) {

                    doctors.add(
                            map(resultSet)
                    );
                }
            }

            return doctors;
        }


        // =====================================================
        // FIND BY DOCTOR ID
        // =====================================================

        @Override
        public Doctor findById(
                int doctorId
        ) throws SQLException {

            String sql =
                    "SELECT * " +
                    "FROM doctors " +
                    "WHERE doctor_id = ?";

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
                        ResultSet resultSet =
                                statement.executeQuery()
                ) {

                    if (resultSet.next()) {

                        return map(resultSet);
                    }
                }
            }

            return null;
        }


        // =====================================================
        // FIND BY USER ID
        //
        // IMPORTANT:
        // Logged-in doctor's session userId
        // → doctors.user_id
        // =====================================================

        @Override
        public Doctor findByUserId(
                int userId
        ) throws SQLException {

            String sql =
                    "SELECT * " +
                    "FROM doctors " +
                    "WHERE user_id = ?";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setInt(
                        1,
                        userId
                );

                try (
                        ResultSet resultSet =
                                statement.executeQuery()
                ) {

                    if (resultSet.next()) {

                        return map(resultSet);
                    }
                }
            }

            return null;
        }


        // =====================================================
        // FIND BY DOCTOR NUMBER
        // =====================================================

        @Override
        public Doctor findByDoctorNumber(
                String doctorNumber
        ) throws SQLException {

            if (
                    doctorNumber == null
                    ||
                    doctorNumber.trim().isEmpty()
            ) {

                return null;
            }

            String sql =
                    "SELECT * " +
                    "FROM doctors " +
                    "WHERE doctor_number = ?";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setString(
                        1,
                        doctorNumber.trim()
                );

                try (
                        ResultSet resultSet =
                                statement.executeQuery()
                ) {

                    if (resultSet.next()) {

                        return map(resultSet);
                    }
                }
            }

            return null;
        }


        // =====================================================
        // SEARCH DOCTORS
        //
        // Searches:
        // doctor number
        // specialization
        // qualification
        // user full name
        // =====================================================

        @Override
        public List<Doctor> search(
                String keyword
        ) throws SQLException {

            List<Doctor> doctors =
                    new ArrayList<>();

            if (
                    keyword == null
                    ||
                    keyword.trim().isEmpty()
            ) {

                return findAll();
            }

            String sql =
                    "SELECT d.* " +
                    "FROM doctors d " +
                    "INNER JOIN users u " +
                    "ON d.user_id = u.user_id " +
                    "WHERE d.doctor_number LIKE ? " +
                    "OR d.specialization LIKE ? " +
                    "OR d.qualification LIKE ? " +
                    "OR u.full_name LIKE ? " +
                    "ORDER BY u.full_name";

            String searchValue =
                    "%" + keyword.trim() + "%";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setString(
                        1,
                        searchValue
                );

                statement.setString(
                        2,
                        searchValue
                );

                statement.setString(
                        3,
                        searchValue
                );

                statement.setString(
                        4,
                        searchValue
                );

                try (
                        ResultSet resultSet =
                                statement.executeQuery()
                ) {

                    while (resultSet.next()) {

                        doctors.add(
                                map(resultSet)
                        );
                    }
                }
            }

            return doctors;
        }


        // =====================================================
        // SAVE DOCTOR
        // =====================================================

        @Override
        public boolean save(
                Doctor doctor
        ) throws SQLException {

            if (doctor == null) {

                throw new IllegalArgumentException(
                        "Doctor cannot be null."
                );
            }

            String status =
                    doctor.getStatus();

            if (
                    status == null
                    ||
                    status.trim().isEmpty()
            ) {

                status = "ACTIVE";
            }

            String sql =
                    "INSERT INTO doctors " +
                    "(user_id, doctor_number, " +
                    "specialization, qualification, " +
                    "experience_years, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setInt(
                        1,
                        doctor.getUserId()
                );

                statement.setString(
                        2,
                        doctor.getDoctorNumber()
                );

                statement.setString(
                        3,
                        doctor.getSpecialization()
                );

                statement.setString(
                        4,
                        doctor.getQualification()
                );

                statement.setInt(
                        5,
                        doctor.getExperienceYears()
                );

                statement.setString(
                        6,
                        status
                );

                return statement.executeUpdate() > 0;
            }
        }


        // =====================================================
        // UPDATE DOCTOR
        // =====================================================

        @Override
        public boolean update(
                Doctor doctor
        ) throws SQLException {

            if (doctor == null) {

                throw new IllegalArgumentException(
                        "Doctor cannot be null."
                );
            }

            if (doctor.getDoctorId() <= 0) {

                throw new IllegalArgumentException(
                        "Invalid doctor ID."
                );
            }

            String sql =
                    "UPDATE doctors SET " +
                    "user_id = ?, " +
                    "doctor_number = ?, " +
                    "specialization = ?, " +
                    "qualification = ?, " +
                    "experience_years = ?, " +
                    "status = ? " +
                    "WHERE doctor_id = ?";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setInt(
                        1,
                        doctor.getUserId()
                );

                statement.setString(
                        2,
                        doctor.getDoctorNumber()
                );

                statement.setString(
                        3,
                        doctor.getSpecialization()
                );

                statement.setString(
                        4,
                        doctor.getQualification()
                );

                statement.setInt(
                        5,
                        doctor.getExperienceYears()
                );

                statement.setString(
                        6,
                        doctor.getStatus()
                );

                statement.setInt(
                        7,
                        doctor.getDoctorId()
                );

                return statement.executeUpdate() > 0;
            }
        }


        // =====================================================
        // UPDATE STATUS
        // =====================================================

        @Override
        public boolean updateStatus(
                int doctorId,
                String status
        ) throws SQLException {

            if (doctorId <= 0) {

                throw new IllegalArgumentException(
                        "Invalid doctor ID."
                );
            }

            if (
                    status == null
                    ||
                    status.trim().isEmpty()
            ) {

                throw new IllegalArgumentException(
                        "Doctor status is required."
                );
            }

            String sql =
                    "UPDATE doctors " +
                    "SET status = ? " +
                    "WHERE doctor_id = ?";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setString(
                        1,
                        status.trim()
                );

                statement.setInt(
                        2,
                        doctorId
                );

                return statement.executeUpdate() > 0;
            }
        }
    }
}
