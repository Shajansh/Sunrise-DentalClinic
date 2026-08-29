package com.sunrisedental.dao;

import com.sunrisedental.model.Bill;
import com.sunrisedental.model.BillItem;
import com.sunrisedental.pattern.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public interface BillDAO {

    List<Bill> findAll() throws SQLException;

    Bill findById(int billId) throws SQLException;

    Bill findByPatientId(int patientId) throws SQLException;

    Bill findByAppointmentId(int appointmentId) throws SQLException;

    Bill findByMedicalRecordId(int medicalRecordId) throws SQLException;

    boolean save(Bill bill) throws SQLException;

    boolean update(Bill bill) throws SQLException;

    boolean updatePaymentStatus(
            int billId,
            String paymentStatus
    ) throws SQLException;

    boolean updateBillStatus(
            int billId,
            String billStatus
    ) throws SQLException;

    boolean addItem(BillItem item) throws SQLException;

    boolean updateItem(BillItem item) throws SQLException;

    boolean deleteItem(int billItemId) throws SQLException;

    List<BillItem> findItemsByBillId(
            int billId
    ) throws SQLException;


    // =========================================================
    // IMPLEMENTATION
    // =========================================================

    class BillDAOImpl implements BillDAO {

        // =====================================================
        // MAP BILL
        // =====================================================

        private Bill mapBill(ResultSet rs)
                throws SQLException {

            Bill bill = new Bill();

            bill.setBillId(
                    rs.getInt("bill_id")
            );

            bill.setPatientId(
                    rs.getInt("patient_id")
            );

            bill.setAppointmentId(
                    rs.getInt("appointment_id")
            );

            int medicalRecordId =
                    rs.getInt("medical_record_id");

            if (rs.wasNull()) {
                medicalRecordId = 0;
            }

            bill.setMedicalRecordId(
                    medicalRecordId
            );

            bill.setSubtotal(
                    rs.getBigDecimal("subtotal")
            );

            bill.setDiscount(
                    rs.getBigDecimal("discount")
            );

            bill.setTotalAmount(
                    rs.getBigDecimal("total_amount")
            );

            bill.setPaymentStatus(
                    rs.getString("payment_status")
            );

            bill.setBillStatus(
                    rs.getString("bill_status")
            );

            Timestamp createdAt =
                    rs.getTimestamp("created_at");

            if (createdAt != null) {
                bill.setCreatedAt(
                        createdAt.toLocalDateTime()
                );
            }

            Timestamp updatedAt =
                    rs.getTimestamp("updated_at");

            if (updatedAt != null) {
                bill.setUpdatedAt(
                        updatedAt.toLocalDateTime()
                );
            }

            return bill;
        }


        // =====================================================
        // MAP BILL ITEM
        // =====================================================

        private BillItem mapBillItem(ResultSet rs)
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

            item.setAmount(
                    rs.getBigDecimal("amount")
            );

            return item;
        }


        // =====================================================
        // FIND ALL
        // =====================================================

        @Override
        public List<Bill> findAll()
                throws SQLException {

            List<Bill> bills =
                    new ArrayList<>();

            String sql =
                    "SELECT bill_id, patient_id, appointment_id, " +
                    "medical_record_id, subtotal, discount, " +
                    "total_amount, payment_status, bill_status, " +
                    "created_at, updated_at " +
                    "FROM bills " +
                    "ORDER BY bill_id DESC";

            // First read all bill rows completely. Do not execute nested
            // queries while this ResultSet is still open.
            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql);

                    ResultSet rs =
                            statement.executeQuery()
            ) {

                while (rs.next()) {
                    bills.add(mapBill(rs));
                }
            }

            // Load bill items only after the bill ResultSet is closed.
            for (Bill bill : bills) {
                bill.setItems(
                        findItemsByBillId(
                                bill.getBillId()
                        )
                );
            }

            return bills;
        }


        // =====================================================
        // FIND BY ID
        // =====================================================

        @Override
        public Bill findById(int billId)
                throws SQLException {

            String sql =
                    "SELECT bill_id, patient_id, appointment_id, " +
                    "medical_record_id, subtotal, discount, " +
                    "total_amount, payment_status, bill_status, " +
                    "created_at, updated_at " +
                    "FROM bills " +
                    "WHERE bill_id = ?";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setInt(1, billId);

                try (
                        ResultSet rs =
                                statement.executeQuery()
                ) {

                    if (rs.next()) {

                        Bill bill =
                                mapBill(rs);

                        bill.setItems(
                                findItemsByBillId(
                                        billId
                                )
                        );

                        return bill;
                    }
                }
            }

            return null;
        }


        // =====================================================
        // FIND BY PATIENT
        // =====================================================

        @Override
        public Bill findByPatientId(int patientId)
                throws SQLException {

            String sql =
                    "SELECT bill_id, patient_id, appointment_id, " +
                    "medical_record_id, subtotal, discount, " +
                    "total_amount, payment_status, bill_status, " +
                    "created_at, updated_at " +
                    "FROM bills " +
                    "WHERE patient_id = ? " +
                    "ORDER BY bill_id DESC " +
                    "LIMIT 1";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setInt(1, patientId);

                try (
                        ResultSet rs =
                                statement.executeQuery()
                ) {

                    if (rs.next()) {

                        Bill bill =
                                mapBill(rs);

                        bill.setItems(
                                findItemsByBillId(
                                        bill.getBillId()
                                )
                        );

                        return bill;
                    }
                }
            }

            return null;
        }


        // =====================================================
        // FIND BY APPOINTMENT
        // =====================================================

        @Override
        public Bill findByAppointmentId(
                int appointmentId)
                throws SQLException {

            String sql =
                    "SELECT bill_id, patient_id, appointment_id, " +
                    "medical_record_id, subtotal, discount, " +
                    "total_amount, payment_status, bill_status, " +
                    "created_at, updated_at " +
                    "FROM bills " +
                    "WHERE appointment_id = ? " +
                    "LIMIT 1";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setInt(1, appointmentId);

                try (
                        ResultSet rs =
                                statement.executeQuery()
                ) {

                    if (rs.next()) {

                        Bill bill =
                                mapBill(rs);

                        bill.setItems(
                                findItemsByBillId(
                                        bill.getBillId()
                                )
                        );

                        return bill;
                    }
                }
            }

            return null;
        }


        @Override
        public Bill findByMedicalRecordId(int medicalRecordId) throws SQLException {
            String sql = "SELECT bill_id, patient_id, appointment_id, medical_record_id, subtotal, discount, total_amount, payment_status, bill_status, created_at, updated_at FROM bills WHERE medical_record_id = ?";
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, medicalRecordId);
                try (ResultSet rs = statement.executeQuery()) {
                    if (rs.next()) {
                        Bill bill = mapBill(rs);
                        bill.setItems(findItemsByBillId(bill.getBillId()));
                        return bill;
                    }
                }
            }
            return null;
        }

        // =====================================================
        // SAVE
        // =====================================================

        @Override
        public boolean save(Bill bill)
                throws SQLException {

            String sql =
                    "INSERT INTO bills " +
                    "(patient_id, appointment_id, medical_record_id, " +
                    "subtotal, discount, total_amount, " +
                    "payment_status, bill_status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(
                                    sql,
                                    Statement.RETURN_GENERATED_KEYS
                            )
            ) {

                statement.setInt(
                        1,
                        bill.getPatientId()
                );

                statement.setInt(
                        2,
                        bill.getAppointmentId()
                );

                if (bill.getMedicalRecordId() > 0) {

                    statement.setInt(
                            3,
                            bill.getMedicalRecordId()
                    );

                } else {

                    statement.setNull(
                            3,
                            Types.INTEGER
                    );
                }

                statement.setBigDecimal(
                        4,
                        bill.getSubtotal() != null
                                ? bill.getSubtotal()
                                : java.math.BigDecimal.ZERO
                );

                statement.setBigDecimal(
                        5,
                        bill.getDiscount() != null
                                ? bill.getDiscount()
                                : java.math.BigDecimal.ZERO
                );

                statement.setBigDecimal(
                        6,
                        bill.getTotalAmount() != null
                                ? bill.getTotalAmount()
                                : java.math.BigDecimal.ZERO
                );

                String paymentStatus =
                        bill.getPaymentStatus();

                if (paymentStatus == null ||
                        paymentStatus.trim().isEmpty()) {

                    paymentStatus = "UNPAID";
                }

                statement.setString(
                        7,
                        paymentStatus
                );

                String billStatus =
                        bill.getBillStatus();

                if (billStatus == null ||
                        billStatus.trim().isEmpty()) {

                    billStatus = "PENDING";
                }

                statement.setString(
                        8,
                        billStatus
                );

                int rows = statement.executeUpdate();

                if (rows <= 0) {
                    return false;
                }

                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (keys.next()) {
                        bill.setBillId(keys.getInt(1));
                    }
                }

                return bill.getBillId() > 0;
            }
        }


        // =====================================================
        // UPDATE
        // =====================================================

        @Override
        public boolean update(Bill bill)
                throws SQLException {

            String sql =
                    "UPDATE bills SET " +
                    "patient_id = ?, " +
                    "appointment_id = ?, " +
                    "medical_record_id = ?, " +
                    "subtotal = ?, " +
                    "discount = ?, " +
                    "total_amount = ?, " +
                    "payment_status = ?, " +
                    "bill_status = ? " +
                    "WHERE bill_id = ?";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setInt(
                        1,
                        bill.getPatientId()
                );

                statement.setInt(
                        2,
                        bill.getAppointmentId()
                );

                if (bill.getMedicalRecordId() > 0) {

                    statement.setInt(
                            3,
                            bill.getMedicalRecordId()
                    );

                } else {

                    statement.setNull(
                            3,
                            Types.INTEGER
                    );
                }

                statement.setBigDecimal(
                        4,
                        bill.getSubtotal()
                );

                statement.setBigDecimal(
                        5,
                        bill.getDiscount()
                );

                statement.setBigDecimal(
                        6,
                        bill.getTotalAmount()
                );

                statement.setString(
                        7,
                        bill.getPaymentStatus()
                );

                statement.setString(
                        8,
                        bill.getBillStatus()
                );

                statement.setInt(
                        9,
                        bill.getBillId()
                );

                return statement.executeUpdate() > 0;
            }
        }


        // =====================================================
        // PAYMENT STATUS
        // =====================================================

        @Override
        public boolean updatePaymentStatus(
                int billId,
                String paymentStatus)
                throws SQLException {

            String sql =
                    "UPDATE bills " +
                    "SET payment_status = ? " +
                    "WHERE bill_id = ?";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setString(
                        1,
                        paymentStatus
                );

                statement.setInt(
                        2,
                        billId
                );

                return statement.executeUpdate() > 0;
            }
        }


        // =====================================================
        // BILL STATUS
        // =====================================================

        @Override
        public boolean updateBillStatus(
                int billId,
                String billStatus)
                throws SQLException {

            String sql =
                    "UPDATE bills " +
                    "SET bill_status = ? " +
                    "WHERE bill_id = ?";

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setString(
                        1,
                        billStatus
                );

                statement.setInt(
                        2,
                        billId
                );

                return statement.executeUpdate() > 0;
            }
        }


        // =====================================================
        // ADD ITEM
        // =====================================================

        @Override
        public boolean addItem(BillItem item)
                throws SQLException {

            String sql =
                    "INSERT INTO bill_items " +
                    "(bill_id, treatment_id, description, " +
                    "quantity, unit_price, amount) " +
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
                        item.getQuantity()
                );

                statement.setBigDecimal(
                        5,
                        item.getUnitPrice()
                );

                statement.setBigDecimal(
                        6,
                        item.getAmount()
                );

                return statement.executeUpdate() > 0;
            }
        }


        // =====================================================
        // UPDATE ITEM
        // =====================================================

        @Override
        public boolean updateItem(BillItem item)
                throws SQLException {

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
                        item.getQuantity()
                );

                statement.setBigDecimal(
                        5,
                        item.getUnitPrice()
                );

                statement.setBigDecimal(
                        6,
                        item.getAmount()
                );

                statement.setInt(
                        7,
                        item.getBillItemId()
                );

                return statement.executeUpdate() > 0;
            }
        }


        // =====================================================
        // DELETE ITEM
        // =====================================================

        @Override
        public boolean deleteItem(int billItemId)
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


        // =====================================================
        // FIND ITEMS
        // =====================================================

        @Override
        public List<BillItem> findItemsByBillId(
                int billId)
                throws SQLException {

            List<BillItem> items =
                    new ArrayList<>();

            String sql =
                    "SELECT bill_item_id, bill_id, treatment_id, " +
                    "description, quantity, unit_price, amount " +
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
                                mapBillItem(rs)
                        );
                    }
                }
            }

            return items;
        }
    }
}