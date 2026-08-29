
package com.sunrisedental.service;

import com.sunrisedental.dao.UserDAO;
import com.sunrisedental.model.User;

import java.sql.SQLException;
import java.util.List;

public interface UserService {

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

    class UserServiceImpl implements UserService {

        private final UserDAO.UserDAOImpl dao;


        // =====================================================
        // CONSTRUCTOR
        // =====================================================

        public UserServiceImpl() {

            dao = new UserDAO.UserDAOImpl();
        }


        // =====================================================
        // FIND ALL
        // =====================================================

        @Override
        public List<User> findAll()
                throws SQLException {

            return dao.findAll();
        }


        // =====================================================
        // FIND BY ID
        // =====================================================

        @Override
        public User findById(
                int userId
        ) throws SQLException {

            if (userId <= 0) {
                throw new IllegalArgumentException(
                        "Invalid user ID."
                );
            }

            return dao.findById(userId);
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

                throw new IllegalArgumentException(
                        "Username is required."
                );
            }

            return dao.findByUsername(
                    username.trim()
            );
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

            return dao.authenticate(
                    username.trim(),
                    password
            );
        }


        // =====================================================
        // SAVE
        // =====================================================

        @Override
        public boolean save(
                User user
        ) throws SQLException {

            if (user == null) {
                throw new IllegalArgumentException(
                        "User cannot be null."
                );
            }

            return dao.save(user);
        }


        // =====================================================
        // UPDATE
        // =====================================================

        @Override
        public boolean update(
                User user
        ) throws SQLException {

            if (user == null) {
                throw new IllegalArgumentException(
                        "User cannot be null."
                );
            }

            if (user.getUserId() <= 0) {
                throw new IllegalArgumentException(
                        "Invalid user ID."
                );
            }

            return dao.update(user);
        }


        // =====================================================
        // UPDATE STATUS
        // =====================================================

        @Override
        public boolean updateStatus(
                int userId,
                String status
        ) throws SQLException {

            if (userId <= 0) {
                throw new IllegalArgumentException(
                        "Invalid user ID."
                );
            }

            if (status == null
                    || status.trim().isEmpty()) {

                throw new IllegalArgumentException(
                        "Status is required."
                );
            }

            return dao.updateStatus(
                    userId,
                    status.trim().toUpperCase()
            );
        }


        @Override
        public boolean deleteIfUnused(int userId) throws SQLException {
            if (userId <= 0) {
                throw new IllegalArgumentException("Invalid user ID.");
            }
            return dao.deleteIfUnused(userId);
        }
    }
}

