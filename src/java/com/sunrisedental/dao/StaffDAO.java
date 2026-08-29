package com.sunrisedental.dao;

import com.sunrisedental.model.Staff;
import com.sunrisedental.model.User;
import com.sunrisedental.pattern.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public interface StaffDAO {

    List<Staff> findAll() throws SQLException;

    Staff findById(int staffId) throws SQLException;

    Staff findByUserId(int userId) throws SQLException;

    List<Staff> findByDepartment(String department) throws SQLException;

    boolean save(Staff staff) throws SQLException;

    boolean update(Staff staff) throws SQLException;


    // =========================================================
    // IMPLEMENTATION
    // =========================================================

    class StaffDAOImpl implements StaffDAO {


        // =====================================================
        // MAP RESULTSET -> STAFF + USER
        // =====================================================

        private Staff map(ResultSet rs) throws SQLException {

            Staff staff = new Staff();

            staff.setStaffId(
                    rs.getInt("staff_id")
            );

            staff.setUserId(
                    rs.getInt("user_id")
            );

            staff.setEmployeeNumber(
                    rs.getString("employee_number")
            );

            staff.setSpecialization(
                    rs.getString("specialization")
            );

            staff.setDepartment(
                    rs.getString("department")
            );

            staff.setQualification(
                    rs.getString("qualification")
            );

            staff.setStatus(
                    rs.getString("status")
            );


            Timestamp createdAt =
                    rs.getTimestamp("staff_created_at");

            if (createdAt != null) {

                staff.setCreatedAt(
                        createdAt.toLocalDateTime()
                );
            }


            // =================================================
            // USER INFORMATION
            // =================================================

            User user = new User();

            user.setUserId(
                    rs.getInt("u_user_id")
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


            Timestamp userCreatedAt =
                    rs.getTimestamp("user_created_at");

            if (userCreatedAt != null) {

                user.setCreatedAt(
                        userCreatedAt.toLocalDateTime()
                );
            }


            staff.setUser(user);

            return staff;
        }


        // =====================================================
        // BASE SELECT
        // =====================================================

        private static final String BASE_SELECT =

                "SELECT " +

                "s.staff_id, " +
                "s.user_id, " +
                "s.employee_number, " +
                "s.specialization, " +
                "s.department, " +
                "s.qualification, " +
                "s.status, " +
                "s.created_at AS staff_created_at, " +

                "u.user_id AS u_user_id, " +
                "u.username, " +
                "u.password, " +
                "u.full_name, " +
                "u.email, " +
                "u.phone, " +
                "u.role_id, " +
                "u.status AS user_status, " +
                "u.created_at AS user_created_at " +

                "FROM staff s " +

                "INNER JOIN users u " +
                "ON s.user_id = u.user_id ";


        // =====================================================
        // FIND ALL STAFF
        // =====================================================

        @Override
        public List<Staff> findAll()
                throws SQLException {

            List<Staff> staffList =
                    new ArrayList<>();

            String sql =
                    BASE_SELECT
                    + "ORDER BY s.staff_id";


            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql);

                    ResultSet rs =
                            statement.executeQuery()
            ) {

                while (rs.next()) {

                    staffList.add(
                            map(rs)
                    );
                }
            }

            return staffList;
        }


        // =====================================================
        // FIND STAFF BY STAFF ID
        // =====================================================

        @Override
        public Staff findById(int staffId)
                throws SQLException {

            String sql =
                    BASE_SELECT
                    + "WHERE s.staff_id = ?";


            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setInt(
                        1,
                        staffId
                );


                try (
                        ResultSet rs =
                                statement.executeQuery()
                ) {

                    if (rs.next()) {

                        return map(rs);
                    }
                }
            }

            return null;
        }


        // =====================================================
        // FIND STAFF BY USER ID
        // =====================================================

        @Override
        public Staff findByUserId(int userId)
                throws SQLException {

            String sql =
                    BASE_SELECT
                    + "WHERE s.user_id = ?";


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
                        ResultSet rs =
                                statement.executeQuery()
                ) {

                    if (rs.next()) {

                        return map(rs);
                    }
                }
            }

            return null;
        }


        // =====================================================
        // FIND STAFF BY DEPARTMENT
        // =====================================================

        @Override
        public List<Staff> findByDepartment(
                String department)
                throws SQLException {

            List<Staff> staffList =
                    new ArrayList<>();


            String sql =
                    BASE_SELECT
                    + "WHERE s.department = ? "
                    + "AND s.status = 'ACTIVE' "
                    + "ORDER BY s.staff_id";


            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setString(
                        1,
                        department
                );


                try (
                        ResultSet rs =
                                statement.executeQuery()
                ) {

                    while (rs.next()) {

                        staffList.add(
                                map(rs)
                        );
                    }
                }
            }

            return staffList;
        }


        // =====================================================
        // SAVE STAFF
        // =====================================================

        @Override
        public boolean save(Staff staff)
                throws SQLException {

            String sql =

                    "INSERT INTO staff " +

                    "(user_id, " +
                    "employee_number, " +
                    "specialization, " +
                    "department, " +
                    "qualification, " +
                    "status) " +

                    "VALUES (?, ?, ?, ?, ?, ?)";


            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setInt(
                        1,
                        staff.getUserId()
                );

                statement.setString(
                        2,
                        staff.getEmployeeNumber()
                );

                statement.setString(
                        3,
                        staff.getSpecialization()
                );

                statement.setString(
                        4,
                        staff.getDepartment()
                );

                statement.setString(
                        5,
                        staff.getQualification()
                );

                statement.setString(
                        6,
                        staff.getStatus()
                );


                return statement.executeUpdate() > 0;
            }
        }


        // =====================================================
        // UPDATE STAFF
        // =====================================================

        @Override
        public boolean update(Staff staff)
                throws SQLException {

            String sql =

                    "UPDATE staff SET " +

                    "user_id = ?, " +
                    "employee_number = ?, " +
                    "specialization = ?, " +
                    "department = ?, " +
                    "qualification = ?, " +
                    "status = ? " +

                    "WHERE staff_id = ?";


            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setInt(
                        1,
                        staff.getUserId()
                );

                statement.setString(
                        2,
                        staff.getEmployeeNumber()
                );

                statement.setString(
                        3,
                        staff.getSpecialization()
                );

                statement.setString(
                        4,
                        staff.getDepartment()
                );

                statement.setString(
                        5,
                        staff.getQualification()
                );

                statement.setString(
                        6,
                        staff.getStatus()
                );

                statement.setInt(
                        7,
                        staff.getStaffId()
                );


                return statement.executeUpdate() > 0;
            }
        }
    }
}