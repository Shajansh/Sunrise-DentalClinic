package com.sunrisedental.dao;

import com.sunrisedental.model.Treatment;
import com.sunrisedental.pattern.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public interface TreatmentDAO {

    List<Treatment> findAll() throws SQLException;

    Treatment findById(int treatmentId) throws SQLException;

    boolean save(Treatment treatment) throws SQLException;

    boolean update(Treatment treatment) throws SQLException;

    boolean updateStatus(int treatmentId, String status)
            throws SQLException;


    class TreatmentDAOImpl implements TreatmentDAO {

        private Treatment map(ResultSet rs)
                throws SQLException {

            Treatment treatment = new Treatment();

            treatment.setTreatmentId(
                    rs.getInt("treatment_id")
            );

            treatment.setTreatmentName(
                    rs.getString("treatment_name")
            );

            treatment.setDescription(
                    rs.getString("description")
            );

            treatment.setCategory(
                    rs.getString("category")
            );

            treatment.setStatus(
                    rs.getString("status")
            );

            Timestamp createdAt =
                    rs.getTimestamp("created_at");

            if (createdAt != null) {
                treatment.setCreatedAt(
                        createdAt.toLocalDateTime()
                );
            }

            treatment.setPrice(
                    rs.getBigDecimal("price")
            );

            return treatment;
        }


        @Override
        public List<Treatment> findAll()
                throws SQLException {

            List<Treatment> list =
                    new ArrayList<>();

            String sql =
                    "SELECT treatment_id, " +
                    "treatment_name, description, " +
                    "category, status, created_at, price " +
                    "FROM treatments " +
                    "ORDER BY treatment_id";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql);

                    ResultSet rs =
                            statement.executeQuery()
            ) {

                while (rs.next()) {
                    list.add(map(rs));
                }
            }

            return list;
        }


        @Override
        public Treatment findById(int treatmentId)
                throws SQLException {

            String sql =
                    "SELECT treatment_id, " +
                    "treatment_name, description, " +
                    "category, status, created_at, price " +
                    "FROM treatments " +
                    "WHERE treatment_id = ?";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setInt(1, treatmentId);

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


        @Override
        public boolean save(Treatment treatment)
                throws SQLException {

            String sql =
                    "INSERT INTO treatments " +
                    "(treatment_name, description, " +
                    "category, status, price) " +
                    "VALUES (?, ?, ?, ?, ?)";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setString(
                        1,
                        treatment.getTreatmentName()
                );

                statement.setString(
                        2,
                        treatment.getDescription()
                );

                statement.setString(
                        3,
                        treatment.getCategory()
                );

                statement.setString(
                        4,
                        treatment.getStatus()
                );

                statement.setBigDecimal(
                        5,
                        treatment.getPrice()
                );

                return statement.executeUpdate() > 0;
            }
        }


        @Override
        public boolean update(Treatment treatment)
                throws SQLException {

            String sql =
                    "UPDATE treatments SET " +
                    "treatment_name = ?, " +
                    "description = ?, " +
                    "category = ?, " +
                    "status = ?, " +
                    "price = ? " +
                    "WHERE treatment_id = ?";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setString(
                        1,
                        treatment.getTreatmentName()
                );

                statement.setString(
                        2,
                        treatment.getDescription()
                );

                statement.setString(
                        3,
                        treatment.getCategory()
                );

                statement.setString(
                        4,
                        treatment.getStatus()
                );

                statement.setBigDecimal(
                        5,
                        treatment.getPrice()
                );

                statement.setInt(
                        6,
                        treatment.getTreatmentId()
                );

                return statement.executeUpdate() > 0;
            }
        }


        @Override
        public boolean updateStatus(
                int treatmentId,
                String status)
                throws SQLException {

            String sql =
                    "UPDATE treatments " +
                    "SET status = ? " +
                    "WHERE treatment_id = ?";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setString(1, status);

                statement.setInt(2, treatmentId);

                return statement.executeUpdate() > 0;
            }
        }
    }
}