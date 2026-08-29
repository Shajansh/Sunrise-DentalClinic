
package com.sunrisedental.dao;

import com.sunrisedental.model.User;
import com.sunrisedental.pattern.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public interface UserDAO {

    List<User> findAll() throws SQLException;

    User findById(int userId) throws SQLException;

    User findByUsername(String username) throws SQLException;

    User authenticate(
            String username,
            String password
    ) throws SQLException;

    boolean save(User user) throws SQLException;

    boolean update(User user) throws SQLException;

    boolean updateStatus(
            int userId,
            String status
    ) throws SQLException;

    boolean deleteIfUnused(int userId) throws SQLException;


    // =========================================================
    // IMPLEMENTATION
    // =========================================================

    class UserDAOImpl implements UserDAO {


        // =====================================================
        // RESULT SET → USER
        // =====================================================

        private User map(ResultSet rs)
                throws SQLException {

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
                    rs.getString("status")
            );

            Timestamp createdAt =
                    rs.getTimestamp("created_at");

            if (createdAt != null) {

                user.setCreatedAt(
                        createdAt.toLocalDateTime()
                );
            }

            return user;
        }


        // =====================================================
        // FIND ALL
        // =====================================================

        @Override
        public List<User> findAll()
                throws SQLException {

            List<User> users =
                    new ArrayList<>();

            String sql =
                    "SELECT user_id, username, password, "
                    + "full_name, email, phone, role_id, "
                    + "status, created_at "
                    + "FROM users "
                    + "ORDER BY user_id";

            try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet rs =
                        statement.executeQuery()
            ) {

                while (rs.next()) {

                    users.add(
                            map(rs)
                    );
                }
            }

            return users;
        }


        // =====================================================
        // FIND BY ID
        // =====================================================

        @Override
        public User findById(
                int userId
        ) throws SQLException {

            String sql =
                    "SELECT user_id, username, password, "
                    + "full_name, email, phone, role_id, "
                    + "status, created_at "
                    + "FROM users "
                    + "WHERE user_id=?";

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
        // FIND BY USERNAME
        // =====================================================

        @Override
        public User findByUsername(
                String username
        ) throws SQLException {

            if (username == null
                    || username.trim().isEmpty()) {

                return null;
            }

            String sql =
                    "SELECT user_id, username, password, "
                    + "full_name, email, phone, role_id, "
                    + "status, created_at "
                    + "FROM users "
                    + "WHERE username=?";

            try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
            ) {

                statement.setString(
                        1,
                        username.trim()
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
        // AUTHENTICATE
        // =====================================================

        @Override
        public User authenticate(
                String username,
                String password
        ) throws SQLException {

            if (username == null
                    || username.trim().isEmpty()) {

                return null;
            }

            if (password == null
                    || password.isEmpty()) {

                return null;
            }

            String sql =
                    "SELECT user_id, username, password, "
                    + "full_name, email, phone, role_id, "
                    + "status, created_at "
                    + "FROM users "
                    + "WHERE username=? "
                    + "AND password=? "
                    + "AND status='ACTIVE'";

            try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
            ) {

                statement.setString(
                        1,
                        username.trim()
                );

                statement.setString(
                        2,
                        password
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
        // SAVE
        // =====================================================

        @Override
        public boolean save(
                User user
        ) throws SQLException {

            String sql =
                    "INSERT INTO users "
                    + "(username, password, full_name, "
                    + "email, phone, role_id, status) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";

            try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
            ) {

                statement.setString(
                        1,
                        user.getUsername()
                );

                statement.setString(
                        2,
                        user.getPassword()
                );

                statement.setString(
                        3,
                        user.getFullName()
                );

                statement.setString(
                        4,
                        user.getEmail()
                );

                statement.setString(
                        5,
                        user.getPhone()
                );

                statement.setInt(
                        6,
                        user.getRoleId()
                );

                String status =
                        user.getStatus();

                if (status == null
                        || status.trim().isEmpty()) {

                    status = "ACTIVE";
                }

                statement.setString(
                        7,
                        status
                );

                return statement.executeUpdate() > 0;
            }
        }


        // =====================================================
        // UPDATE
        // =====================================================

        @Override
        public boolean update(
                User user
        ) throws SQLException {

            String sql =
                    "UPDATE users SET "
                    + "username=?, "
                    + "password=?, "
                    + "full_name=?, "
                    + "email=?, "
                    + "phone=?, "
                    + "role_id=?, "
                    + "status=? "
                    + "WHERE user_id=?";

            try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
            ) {

                statement.setString(
                        1,
                        user.getUsername()
                );

                statement.setString(
                        2,
                        user.getPassword()
                );

                statement.setString(
                        3,
                        user.getFullName()
                );

                statement.setString(
                        4,
                        user.getEmail()
                );

                statement.setString(
                        5,
                        user.getPhone()
                );

                statement.setInt(
                        6,
                        user.getRoleId()
                );

                statement.setString(
                        7,
                        user.getStatus()
                );

                statement.setInt(
                        8,
                        user.getUserId()
                );

                return statement.executeUpdate() > 0;
            }
        }


        // =====================================================
        // UPDATE STATUS
        // =====================================================

        @Override
        public boolean updateStatus(
                int userId,
                String status
        ) throws SQLException {

            String sql =
                    "UPDATE users "
                    + "SET status=? "
                    + "WHERE user_id=?";

            try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
            ) {

                statement.setString(
                        1,
                        status
                );

                statement.setInt(
                        2,
                        userId
                );

                return statement.executeUpdate() > 0;
            }
        }


        // =====================================================
        // DELETE UNUSED ACCOUNT ONLY
        // =====================================================

        @Override
        public boolean deleteIfUnused(int userId) throws SQLException {
            String checkSql =
                    "SELECT "
                    + "(SELECT COUNT(*) FROM patients WHERE user_id=?) AS patient_count, "
                    + "(SELECT COUNT(*) FROM staff WHERE user_id=?) AS staff_count, "
                    + "(SELECT COUNT(*) FROM doctors WHERE user_id=?) AS doctor_count";

            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement check = connection.prepareStatement(checkSql)) {
                check.setInt(1, userId);
                check.setInt(2, userId);
                check.setInt(3, userId);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next() && (rs.getInt("patient_count") > 0
                            || rs.getInt("staff_count") > 0
                            || rs.getInt("doctor_count") > 0)) {
                        return false;
                    }
                }
            }

            String deleteSql = "DELETE FROM users WHERE user_id=? AND role_id<>1";
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(deleteSql)) {
                statement.setInt(1, userId);
                return statement.executeUpdate() > 0;
            }
        }
    }
}

