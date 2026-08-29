package com.sunrisedental.service;

import com.sunrisedental.model.Doctor;
import com.sunrisedental.model.Staff;
import com.sunrisedental.pattern.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Coordinates creation/update of a clinic employee across users, staff and,
 * for doctors, doctors. The operation is transactional so partial staff
 * accounts are never left in the database.
 */
public class AdminStaffManagementService {

    public Staff createStaffAccount(
            String username,
            String password,
            String fullName,
            String email,
            String phone,
            int roleId,
            String employeeNumber,
            String specialization,
            String department,
            String qualification,
            String status,
            String doctorNumber,
            int experienceYears
    ) throws SQLException {

        validateCommon(
                username,
                password,
                fullName,
                roleId,
                employeeNumber
        );

        status = normalizeStatus(status);

        Connection con =
                DatabaseConnection.getConnection();

        boolean previousAutoCommit =
                con.getAutoCommit();

        con.setAutoCommit(false);

        try {

            if (usernameExists(con, username, 0)) {
                throw new IllegalArgumentException(
                        "Username already exists."
                );
            }

            if (employeeNumberExists(con, employeeNumber, 0)) {
                throw new IllegalArgumentException(
                        "Employee number already exists."
                );
            }

            int userId =
                    insertUser(
                            con,
                            username,
                            password,
                            fullName,
                            email,
                            phone,
                            roleId,
                            status
                    );

            int staffId =
                    insertStaff(
                            con,
                            userId,
                            employeeNumber,
                            specialization,
                            department,
                            qualification,
                            status
                    );

            if (roleId == 3) {

                if (doctorNumber == null
                        || doctorNumber.trim().isEmpty()) {

                    throw new IllegalArgumentException(
                            "Doctor number is required for a doctor."
                    );
                }

                if (doctorNumberExists(con, doctorNumber, 0)) {
                    throw new IllegalArgumentException(
                            "Doctor number already exists."
                    );
                }

                insertDoctor(
                        con,
                        userId,
                        doctorNumber,
                        specialization,
                        qualification,
                        experienceYears,
                        status
                );
            }

            con.commit();

            Staff created =
                    new Staff();

            created.setStaffId(
                    staffId
            );

            created.setUserId(
                    userId
            );

            return created;

        } catch (SQLException | RuntimeException ex) {

            try {
                con.rollback();
            } catch (SQLException ignored) {
            }

            throw ex;

        } finally {

            try {
                con.setAutoCommit(previousAutoCommit);
            } catch (SQLException ignored) {
            }
        }
    }


    public void updateStaffAccount(
            int staffId,
            String fullName,
            String email,
            String phone,
            String employeeNumber,
            String specialization,
            String department,
            String qualification,
            String status,
            String doctorNumber,
            int experienceYears
    ) throws SQLException {

        if (staffId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid staff ID."
            );
        }

        if (fullName == null
                || fullName.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Full name is required."
            );
        }

        if (employeeNumber == null
                || employeeNumber.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Employee number is required."
            );
        }

        status = normalizeStatus(status);

        Connection con =
                DatabaseConnection.getConnection();

        boolean previousAutoCommit =
                con.getAutoCommit();

        con.setAutoCommit(false);

        try {

            StaffIdentity identity =
                    findIdentity(con, staffId);

            if (identity == null) {
                throw new IllegalArgumentException(
                        "Staff member not found."
                );
            }

            if (employeeNumberExists(
                    con,
                    employeeNumber,
                    staffId
            )) {

                throw new IllegalArgumentException(
                        "Employee number already exists."
                );
            }

            try (
                    PreparedStatement ps =
                            con.prepareStatement(
                                    "UPDATE users SET full_name=?, email=?, phone=?, status=? WHERE user_id=?"
                            )
            ) {

                ps.setString(
                        1,
                        fullName.trim()
                );

                ps.setString(
                        2,
                        emptyToNull(email)
                );

                ps.setString(
                        3,
                        emptyToNull(phone)
                );

                ps.setString(
                        4,
                        status
                );

                ps.setInt(
                        5,
                        identity.userId
                );

                ps.executeUpdate();
            }

            try (
                    PreparedStatement ps =
                            con.prepareStatement(
                                    "UPDATE staff SET employee_number=?, specialization=?, department=?, qualification=?, status=? WHERE staff_id=?"
                            )
            ) {

                ps.setString(
                        1,
                        employeeNumber.trim()
                );

                ps.setString(
                        2,
                        emptyToNull(specialization)
                );

                ps.setString(
                        3,
                        emptyToNull(department)
                );

                ps.setString(
                        4,
                        emptyToNull(qualification)
                );

                ps.setString(
                        5,
                        status
                );

                ps.setInt(
                        6,
                        staffId
                );

                ps.executeUpdate();
            }

            if (identity.roleId == 3) {

                if (doctorNumber == null
                        || doctorNumber.trim().isEmpty()) {

                    throw new IllegalArgumentException(
                            "Doctor number is required for a doctor."
                    );
                }

                if (doctorNumberExists(
                        con,
                        doctorNumber,
                        identity.userId
                )) {

                    throw new IllegalArgumentException(
                            "Doctor number already exists."
                    );
                }

                int updated;

                try (
                        PreparedStatement ps =
                                con.prepareStatement(
                                        "UPDATE doctors SET doctor_number=?, specialization=?, qualification=?, experience_years=?, status=? WHERE user_id=?"
                                )
                ) {

                    ps.setString(
                            1,
                            doctorNumber.trim()
                    );

                    ps.setString(
                            2,
                            emptyToNull(specialization)
                    );

                    ps.setString(
                            3,
                            emptyToNull(qualification)
                    );

                    ps.setInt(
                            4,
                            Math.max(0, experienceYears)
                    );

                    ps.setString(
                            5,
                            status
                    );

                    ps.setInt(
                            6,
                            identity.userId
                    );

                    updated =
                            ps.executeUpdate();
                }

                if (updated == 0) {

                    insertDoctor(
                            con,
                            identity.userId,
                            doctorNumber,
                            specialization,
                            qualification,
                            experienceYears,
                            status
                    );
                }
            }

            con.commit();

        } catch (SQLException | RuntimeException ex) {

            try {
                con.rollback();
            } catch (SQLException ignored) {
            }

            throw ex;

        } finally {

            try {
                con.setAutoCommit(previousAutoCommit);
            } catch (SQLException ignored) {
            }
        }
    }


    public Doctor findDoctorByUserId(int userId)
            throws SQLException {

        String sql =
                "SELECT * FROM doctors WHERE user_id=?";

        try (
                Connection con =
                        DatabaseConnection.getConnection();

                PreparedStatement ps =
                        con.prepareStatement(sql)
        ) {

            ps.setInt(
                    1,
                    userId
            );

            try (
                    ResultSet rs =
                            ps.executeQuery()
            ) {

                if (!rs.next()) {
                    return null;
                }

                Doctor d =
                        new Doctor();

                d.setDoctorId(
                        rs.getInt("doctor_id")
                );

                d.setUserId(
                        rs.getInt("user_id")
                );

                d.setDoctorNumber(
                        rs.getString("doctor_number")
                );

                d.setSpecialization(
                        rs.getString("specialization")
                );

                d.setQualification(
                        rs.getString("qualification")
                );

                d.setExperienceYears(
                        rs.getInt("experience_years")
                );

                d.setStatus(
                        rs.getString("status")
                );

                if (rs.getTimestamp("created_at") != null) {

                    d.setCreatedAt(
                            rs.getTimestamp("created_at")
                                    .toLocalDateTime()
                    );
                }

                return d;
            }
        }
    }


    private void validateCommon(
            String username,
            String password,
            String fullName,
            int roleId,
            String employeeNumber
    ) {

        if (username == null
                || username.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Username is required."
            );
        }

        if (password == null
                || password.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Password is required."
            );
        }

        if (fullName == null
                || fullName.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Full name is required."
            );
        }

        if (employeeNumber == null
                || employeeNumber.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Employee number is required."
            );
        }

        if (roleId < 2 || roleId > 5) {

            throw new IllegalArgumentException(
                    "Select Receptionist, Doctor, Medical Assistant or Cashier."
            );
        }
    }


    private int insertUser(
            Connection con,
            String username,
            String password,
            String fullName,
            String email,
            String phone,
            int roleId,
            String status
    ) throws SQLException {

        String sql =
                "INSERT INTO users(username,password,full_name,email,phone,role_id,status) VALUES(?,?,?,?,?,?,?)";

        try (
                PreparedStatement ps =
                        con.prepareStatement(
                                sql,
                                Statement.RETURN_GENERATED_KEYS
                        )
        ) {

            ps.setString(
                    1,
                    username.trim()
            );

            ps.setString(
                    2,
                    password
            );

            ps.setString(
                    3,
                    fullName.trim()
            );

            ps.setString(
                    4,
                    emptyToNull(email)
            );

            ps.setString(
                    5,
                    emptyToNull(phone)
            );

            ps.setInt(
                    6,
                    roleId
            );

            ps.setString(
                    7,
                    status
            );

            ps.executeUpdate();

            try (
                    ResultSet rs =
                            ps.getGeneratedKeys()
            ) {

                if (!rs.next()) {
                    throw new SQLException(
                            "User created but generated user ID was not returned."
                    );
                }

                return rs.getInt(1);
            }
        }
    }


    private int insertStaff(
            Connection con,
            int userId,
            String employeeNumber,
            String specialization,
            String department,
            String qualification,
            String status
    ) throws SQLException {

        String sql =
                "INSERT INTO staff(user_id,employee_number,specialization,department,status,qualification) VALUES(?,?,?,?,?,?)";

        try (
                PreparedStatement ps =
                        con.prepareStatement(
                                sql,
                                Statement.RETURN_GENERATED_KEYS
                        )
        ) {

            ps.setInt(
                    1,
                    userId
            );

            ps.setString(
                    2,
                    employeeNumber.trim()
            );

            ps.setString(
                    3,
                    emptyToNull(specialization)
            );

            ps.setString(
                    4,
                    emptyToNull(department)
            );

            ps.setString(
                    5,
                    status
            );

            ps.setString(
                    6,
                    emptyToNull(qualification)
            );

            ps.executeUpdate();

            try (
                    ResultSet rs =
                            ps.getGeneratedKeys()
            ) {

                if (!rs.next()) {
                    throw new SQLException(
                            "Staff created but generated staff ID was not returned."
                    );
                }

                return rs.getInt(1);
            }
        }
    }


    private void insertDoctor(
            Connection con,
            int userId,
            String doctorNumber,
            String specialization,
            String qualification,
            int experienceYears,
            String status
    ) throws SQLException {

        String sql =
                "INSERT INTO doctors(user_id,doctor_number,specialization,qualification,experience_years,status) VALUES(?,?,?,?,?,?)";

        try (
                PreparedStatement ps =
                        con.prepareStatement(sql)
        ) {

            ps.setInt(
                    1,
                    userId
            );

            ps.setString(
                    2,
                    doctorNumber.trim()
            );

            ps.setString(
                    3,
                    emptyToNull(specialization)
            );

            ps.setString(
                    4,
                    emptyToNull(qualification)
            );

            ps.setInt(
                    5,
                    Math.max(0, experienceYears)
            );

            ps.setString(
                    6,
                    status
            );

            ps.executeUpdate();
        }
    }


    private boolean usernameExists(
            Connection con,
            String username,
            int excludeUserId
    ) throws SQLException {

        String sql =
                excludeUserId > 0
                        ? "SELECT 1 FROM users WHERE username=? AND user_id<>?"
                        : "SELECT 1 FROM users WHERE username=?";

        try (
                PreparedStatement ps =
                        con.prepareStatement(sql)
        ) {

            ps.setString(
                    1,
                    username.trim()
            );

            if (excludeUserId > 0) {
                ps.setInt(
                        2,
                        excludeUserId
                );
            }

            try (
                    ResultSet rs =
                            ps.executeQuery()
            ) {

                return rs.next();
            }
        }
    }


    private boolean employeeNumberExists(
            Connection con,
            String value,
            int excludeStaffId
    ) throws SQLException {

        String sql =
                excludeStaffId > 0
                        ? "SELECT 1 FROM staff WHERE employee_number=? AND staff_id<>?"
                        : "SELECT 1 FROM staff WHERE employee_number=?";

        try (
                PreparedStatement ps =
                        con.prepareStatement(sql)
        ) {

            ps.setString(
                    1,
                    value.trim()
            );

            if (excludeStaffId > 0) {
                ps.setInt(
                        2,
                        excludeStaffId
                );
            }

            try (
                    ResultSet rs =
                            ps.executeQuery()
            ) {

                return rs.next();
            }
        }
    }


    // excludeUserId is used because doctors.user_id is unique and is the stable identity during edit.
    private boolean doctorNumberExists(
            Connection con,
            String value,
            int excludeUserId
    ) throws SQLException {

        String sql =
                excludeUserId > 0
                        ? "SELECT 1 FROM doctors WHERE doctor_number=? AND user_id<>?"
                        : "SELECT 1 FROM doctors WHERE doctor_number=?";

        try (
                PreparedStatement ps =
                        con.prepareStatement(sql)
        ) {

            ps.setString(
                    1,
                    value.trim()
            );

            if (excludeUserId > 0) {
                ps.setInt(
                        2,
                        excludeUserId
                );
            }

            try (
                    ResultSet rs =
                            ps.executeQuery()
            ) {

                return rs.next();
            }
        }
    }


    private StaffIdentity findIdentity(
            Connection con,
            int staffId
    ) throws SQLException {

        String sql =
                "SELECT s.user_id,u.role_id FROM staff s JOIN users u ON u.user_id=s.user_id WHERE s.staff_id=?";

        try (
                PreparedStatement ps =
                        con.prepareStatement(sql)
        ) {

            ps.setInt(
                    1,
                    staffId
            );

            try (
                    ResultSet rs =
                            ps.executeQuery()
            ) {

                if (!rs.next()) {
                    return null;
                }

                return new StaffIdentity(
                        rs.getInt("user_id"),
                        rs.getInt("role_id")
                );
            }
        }
    }


    private String normalizeStatus(String status) {

        return "INACTIVE".equalsIgnoreCase(status)
                ? "INACTIVE"
                : "ACTIVE";
    }


    private String emptyToNull(String value) {

        return value == null
                || value.trim().isEmpty()
                ? null
                : value.trim();
    }


    private static class StaffIdentity {

        final int userId;
        final int roleId;


        StaffIdentity(
                int userId,
                int roleId
        ) {

            this.userId = userId;
            this.roleId = roleId;
        }
    }
}