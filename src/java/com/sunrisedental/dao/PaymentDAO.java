package com.sunrisedental.dao;

import com.sunrisedental.model.Payment;
import com.sunrisedental.pattern.DatabaseConnection;

import java.sql.*;
import java.util.*;

public interface PaymentDAO {

    List<Payment> findAll() throws SQLException;

    Payment findById(int paymentId) throws SQLException;

    List<Payment> findByBillId(int billId) throws SQLException;

    boolean save(Payment payment) throws SQLException;

    boolean update(Payment payment) throws SQLException;


    class PaymentDAOImpl implements PaymentDAO {

        private Payment map(ResultSet r) throws SQLException {

            Payment x = new Payment();

            x.setPaymentId(
                    r.getInt("payment_id")
            );

            x.setBillId(
                    r.getInt("bill_id")
            );

            x.setCashierId(
                    r.getInt("cashier_id")
            );

            x.setAmount(
                    r.getBigDecimal("amount")
            );

            x.setPaymentMethod(
                    r.getString("payment_method")
            );

            x.setReferenceNumber(
                    r.getString("reference_number")
            );


            Timestamp t =
                    r.getTimestamp("payment_date");

            if (t != null) {
                x.setPaymentDate(
                        t.toLocalDateTime()
                );
            }


            x.setNotes(
                    r.getString("notes")
            );

            return x;
        }


        private List<Payment> list(
                String s,
                Object... a
        ) throws SQLException {

            List<Payment> l =
                    new ArrayList<>();


            try (
                    Connection c =
                            DatabaseConnection.getConnection();

                    PreparedStatement p =
                            c.prepareStatement(s)
            ) {

                for (int i = 0; i < a.length; i++) {
                    p.setObject(
                            i + 1,
                            a[i]
                    );
                }


                try (
                        ResultSet r =
                                p.executeQuery()
                ) {

                    while (r.next()) {
                        l.add(
                                map(r)
                        );
                    }
                }
            }


            return l;
        }


        public List<Payment> findAll()
                throws SQLException {

            return list(
                    "SELECT payment_id,bill_id,cashier_id,amount,payment_method,"
                    + "payment_date,reference_number,notes "
                    + "FROM payments "
                    + "ORDER BY payment_date DESC"
            );
        }


        public Payment findById(int id)
                throws SQLException {

            List<Payment> l =
                    list(
                            "SELECT payment_id,bill_id,cashier_id,amount,payment_method,"
                            + "payment_date,reference_number,notes "
                            + "FROM payments "
                            + "WHERE payment_id=?",
                            id
                    );


            return l.isEmpty()
                    ? null
                    : l.get(0);
        }


        public List<Payment> findByBillId(int id)
                throws SQLException {

            return list(
                    "SELECT payment_id,bill_id,cashier_id,amount,payment_method,"
                    + "payment_date,reference_number,notes "
                    + "FROM payments "
                    + "WHERE bill_id=? "
                    + "ORDER BY payment_date DESC",
                    id
            );
        }


        public boolean save(Payment x)
                throws SQLException {

            String s =
                    "INSERT INTO payments"
                    + "(bill_id,cashier_id,amount,payment_method,payment_date,reference_number,notes) "
                    + "VALUES(?,?,?,?,?,?,?)";


            try (
                    Connection c =
                            DatabaseConnection.getConnection();

                    PreparedStatement p =
                            c.prepareStatement(s)
            ) {

                p.setInt(
                        1,
                        x.getBillId()
                );

                p.setInt(
                        2,
                        x.getCashierId()
                );

                p.setBigDecimal(
                        3,
                        x.getAmount()
                );

                p.setString(
                        4,
                        x.getPaymentMethod()
                );

                p.setTimestamp(
                        5,
                        x.getPaymentDate() != null
                        ? Timestamp.valueOf(x.getPaymentDate())
                        : new Timestamp(System.currentTimeMillis())
                );

                p.setString(
                        6,
                        x.getReferenceNumber()
                );

                p.setString(
                        7,
                        x.getNotes()
                );


                return p.executeUpdate() > 0;
            }
        }


        public boolean update(Payment x)
                throws SQLException {

            String s =
                    "UPDATE payments "
                    + "SET bill_id=?,cashier_id=?,amount=?,payment_method=?,"
                    + "payment_date=?,reference_number=?,notes=? "
                    + "WHERE payment_id=?";


            try (
                    Connection c =
                            DatabaseConnection.getConnection();

                    PreparedStatement p =
                            c.prepareStatement(s)
            ) {

                p.setInt(
                        1,
                        x.getBillId()
                );

                p.setInt(
                        2,
                        x.getCashierId()
                );

                p.setBigDecimal(
                        3,
                        x.getAmount()
                );

                p.setString(
                        4,
                        x.getPaymentMethod()
                );

                p.setTimestamp(
                        5,
                        Timestamp.valueOf(x.getPaymentDate())
                );

                p.setString(
                        6,
                        x.getReferenceNumber()
                );

                p.setString(
                        7,
                        x.getNotes()
                );

                p.setInt(
                        8,
                        x.getPaymentId()
                );


                return p.executeUpdate() > 0;
            }
        }
    }
}