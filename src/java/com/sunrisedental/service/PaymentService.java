package com.sunrisedental.service;

import com.sunrisedental.dao.PaymentDAO;
import com.sunrisedental.model.Payment;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public interface PaymentService {

    List<Payment> findAll() throws SQLException;

    Payment findById(int paymentId) throws SQLException;

    List<Payment> findByBillId(int billId) throws SQLException;

    boolean save(Payment payment) throws SQLException;

    boolean update(Payment payment) throws SQLException;

    BigDecimal getCompletedTotalByBillId(int billId) throws SQLException;

    class PaymentServiceImpl implements PaymentService {

        private final PaymentDAO.PaymentDAOImpl dao;

        public PaymentServiceImpl() {
            this.dao = new PaymentDAO.PaymentDAOImpl();
        }

        @Override
        public List<Payment> findAll() throws SQLException {
            return dao.findAll();
        }

        @Override
        public Payment findById(int paymentId) throws SQLException {
            return dao.findById(paymentId);
        }

        @Override
        public List<Payment> findByBillId(int billId) throws SQLException {
            return dao.findByBillId(billId);
        }

        @Override
        public boolean save(Payment payment) throws SQLException {
            if (payment == null
                    || payment.getBillId() <= 0
                    || payment.getAmount() == null
                    || payment.getAmount().compareTo(BigDecimal.ZERO) <= 0
                    || payment.getPaymentMethod() == null
                    || payment.getPaymentMethod().trim().isEmpty()) {
                return false;
            }

            if (payment.getCashierId() <= 0) {
                return false;
            }
            return dao.save(payment);
        }

        @Override
        public boolean update(Payment payment) throws SQLException {
            if (payment == null || payment.getPaymentId() <= 0) {
                return false;
            }
            return dao.update(payment);
        }

        @Override
        public BigDecimal getCompletedTotalByBillId(int billId)
                throws SQLException {

            BigDecimal total = BigDecimal.ZERO;

            for (Payment payment : dao.findByBillId(billId)) {
                if (payment != null
                        && payment.getAmount() != null) {
                    total = total.add(payment.getAmount());
                }
            }

            return total;
        }
    }
}
