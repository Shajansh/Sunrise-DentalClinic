package com.sunrisedental.dao;

import com.sunrisedental.model.BillItem;
import com.sunrisedental.pattern.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public interface BillItemDAO {

    List<BillItem> findAll() throws SQLException;

    BillItem findById(int billItemId) throws SQLException;

    List<BillItem> findByBillId(int billId) throws SQLException;

    boolean save(BillItem item) throws SQLException;

    boolean update(BillItem item) throws SQLException;

    boolean delete(int billItemId) throws SQLException;


    // =========================================================
    // IMPLEMENTATION
    // =========================================================

    class BillItemDAOImpl implements BillItemDAO {

        // =====================================================
        // MAP RESULT SET TO BILL ITEM
        // =====================================================

        private BillItem map(ResultSet rs)
                throws SQLException {

            BillItem item = new BillItem();

            item.setBillItemId(
                    rs.getInt("bill_item_id")
            );

            item.setBillId(
                    rs.getInt("bill_id")
            );

            item.setTreatmentId(
                    rs.getInt("treatment_id")
            );

            item.setDescription(
                    rs.getString("description")
            );

            item.setQuantity(
                    rs.getInt("quantity")
            );

            item.setUnitPrice(
                    rs.getBigDecimal("unit_price")
            );

            /*
             * IMPORTANT:
             *
             * Database column = amount
             * Java property = amount
             *
             * NOT total_price
             * NOT totalPrice
             */
            item.setAmount(
                    rs.getBigDecimal("amount")
            );

            return item;
        }


        // =====================================================
        // FIND ALL
        // =====================================================

        @Override
        public List<BillItem> findAll()
                throws SQLException {

            List<BillItem> items =
                    new ArrayList<>();

            String sql =
                    "SELECT " +
                    "bill_item_id, " +
                    "bill_id, " +
                    "treatment_id, " +
                    "description, " +
                    "quantity, " +
                    "unit_price, " +
                    "amount " +
                    "FROM bill_items " +
                    "ORDER BY bill_item_id DESC";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql);

                    ResultSet rs =
                            statement.executeQuery()
            ) {

                while (rs.next()) {

                    items.add(
                            map(rs)
                    );
                }
            }

            return items;
        }


        // =====================================================
        // FIND BY ID
        // =====================================================

        @Override
        public BillItem findById(
                int billItemId)
                throws SQLException {

            String sql =
                    "SELECT " +
                    "bill_item_id, " +
                    "bill_id, " +
                    "treatment_id, " +
                    "description, " +
                    "quantity, " +
                    "unit_price, " +
                    "amount " +
                    "FROM bill_items " +
                    "WHERE bill_item_id = ?";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setInt(
                        1,
                        billItemId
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
        // FIND BY BILL ID
        // =====================================================

        @Override
        public List<BillItem> findByBillId(
                int billId)
                throws SQLException {

            List<BillItem> items =
                    new ArrayList<>();

            String sql =
                    "SELECT " +
                    "bill_item_id, " +
                    "bill_id, " +
                    "treatment_id, " +
                    "description, " +
                    "quantity, " +
                    "unit_price, " +
                    "amount " +
                    "FROM bill_items " +
                    "WHERE bill_id = ? " +
                    "ORDER BY bill_item_id";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setInt(
                        1,
                        billId
                );

                try (
                        ResultSet rs =
                                statement.executeQuery()
                ) {

                    while (rs.next()) {

                        items.add(
                                map(rs)
                        );
                    }
                }
            }

            return items;
        }


        // =====================================================
        // SAVE
        // =====================================================

        @Override
        public boolean save(
                BillItem item)
                throws SQLException {

            if (item == null) {

                return false;
            }

            /*
             * Calculate amount before saving.
             *
             * amount = unit_price * quantity
             */

            BigDecimal unitPrice =
                    item.getUnitPrice();

            if (unitPrice == null) {

                unitPrice =
                        BigDecimal.ZERO;
            }

            int quantity =
                    item.getQuantity();

            if (quantity < 0) {

                quantity = 0;
            }

            BigDecimal amount =
                    unitPrice.multiply(
                            BigDecimal.valueOf(quantity)
                    );

            item.setAmount(amount);

            String sql =
                    "INSERT INTO bill_items " +
                    "(bill_id, " +
                    "treatment_id, " +
                    "description, " +
                    "quantity, " +
                    "unit_price, " +
                    "amount) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setInt(
                        1,
                        item.getBillId()
                );

                statement.setInt(
                        2,
                        item.getTreatmentId()
                );

                statement.setString(
                        3,
                        item.getDescription()
                );

                statement.setInt(
                        4,
                        quantity
                );

                statement.setBigDecimal(
                        5,
                        unitPrice
                );

                statement.setBigDecimal(
                        6,
                        amount
                );

                return statement.executeUpdate() > 0;
            }
        }


        // =====================================================
        // UPDATE
        // =====================================================

        @Override
        public boolean update(
                BillItem item)
                throws SQLException {

            if (item == null) {

                return false;
            }

            /*
             * Recalculate amount.
             */

            BigDecimal unitPrice =
                    item.getUnitPrice();

            if (unitPrice == null) {

                unitPrice =
                        BigDecimal.ZERO;
            }

            int quantity =
                    item.getQuantity();

            if (quantity < 0) {

                quantity = 0;
            }

            BigDecimal amount =
                    unitPrice.multiply(
                            BigDecimal.valueOf(quantity)
                    );

            item.setAmount(amount);

            String sql =
                    "UPDATE bill_items SET " +
                    "bill_id = ?, " +
                    "treatment_id = ?, " +
                    "description = ?, " +
                    "quantity = ?, " +
                    "unit_price = ?, " +
                    "amount = ? " +
                    "WHERE bill_item_id = ?";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setInt(
                        1,
                        item.getBillId()
                );

                statement.setInt(
                        2,
                        item.getTreatmentId()
                );

                statement.setString(
                        3,
                        item.getDescription()
                );

                statement.setInt(
                        4,
                        quantity
                );

                statement.setBigDecimal(
                        5,
                        unitPrice
                );

                statement.setBigDecimal(
                        6,
                        amount
                );

                statement.setInt(
                        7,
                        item.getBillItemId()
                );

                return statement.executeUpdate() > 0;
            }
        }


        // =====================================================
        // DELETE
        // =====================================================

        @Override
        public boolean delete(
                int billItemId)
                throws SQLException {

            String sql =
                    "DELETE FROM bill_items " +
                    "WHERE bill_item_id = ?";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setInt(
                        1,
                        billItemId
                );

                return statement.executeUpdate() > 0;
            }
        }
    }
}

