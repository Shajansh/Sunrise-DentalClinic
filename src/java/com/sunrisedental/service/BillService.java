package com.sunrisedental.service;

import com.sunrisedental.dao.BillDAO;
import com.sunrisedental.dao.MedicalRecordDAO;
import com.sunrisedental.dao.MedicalRecordTreatmentDAO;
import com.sunrisedental.dao.TreatmentDAO;
import com.sunrisedental.model.Bill;
import com.sunrisedental.model.BillItem;
import com.sunrisedental.model.MedicalRecord;
import com.sunrisedental.model.MedicalRecordTreatment;
import com.sunrisedental.model.Treatment;
import com.sunrisedental.pattern.BillBuilder;
import com.sunrisedental.pattern.MedicalRecordDecorator;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Bill Service
 *
 * Handles business logic for billing.
 *
 * Design Pattern:
 * - Builder Pattern is used when creating a Bill.
 * - DAO Pattern is used for database operations.
 */
public interface BillService {

    List<Bill> findAll() throws SQLException;

    Bill findById(int billId) throws SQLException;

    Bill findByPatientId(int patientId) throws SQLException;

    Bill findByAppointmentId(int appointmentId) throws SQLException;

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

    Bill createBill(
            int patientId,
            int appointmentId,
            List<BillItem> items,
            BigDecimal discount
    ) throws SQLException;

    Bill createFromApprovedMedicalRecord(int medicalRecordId, BigDecimal discount) throws SQLException;


    // =========================================================
    // IMPLEMENTATION
    // =========================================================

    class BillServiceImpl implements BillService {

        private final BillDAO.BillDAOImpl dao;

        public BillServiceImpl() {
            this.dao = new BillDAO.BillDAOImpl();
        }


        // =====================================================
        // FIND ALL
        // =====================================================

        @Override
        public List<Bill> findAll() throws SQLException {
            return dao.findAll();
        }


        // =====================================================
        // FIND BY ID
        // =====================================================

        @Override
        public Bill findById(int billId) throws SQLException {
            return dao.findById(billId);
        }


        // =====================================================
        // FIND BY PATIENT
        // =====================================================

        @Override
        public Bill findByPatientId(int patientId)
                throws SQLException {

            return dao.findByPatientId(patientId);
        }


        // =====================================================
        // FIND BY APPOINTMENT
        // =====================================================

        @Override
        public Bill findByAppointmentId(int appointmentId)
                throws SQLException {

            return dao.findByAppointmentId(appointmentId);
        }


        // =====================================================
        // SAVE
        // =====================================================

        @Override
        public boolean save(Bill bill)
                throws SQLException {

            if (bill == null) {
                return false;
            }

            return dao.save(bill);
        }


        // =====================================================
        // UPDATE
        // =====================================================

        @Override
        public boolean update(Bill bill)
                throws SQLException {

            if (bill == null) {
                return false;
            }

            return dao.update(bill);
        }


        // =====================================================
        // UPDATE PAYMENT STATUS
        // =====================================================

        @Override
        public boolean updatePaymentStatus(
                int billId,
                String paymentStatus)
                throws SQLException {

            if (paymentStatus == null
                    || paymentStatus.trim().isEmpty()) {

                return false;
            }

            return dao.updatePaymentStatus(
                    billId,
                    paymentStatus.trim()
            );
        }


        // =====================================================
        // UPDATE BILL STATUS
        // =====================================================

        @Override
        public boolean updateBillStatus(
                int billId,
                String billStatus)
                throws SQLException {

            if (billStatus == null
                    || billStatus.trim().isEmpty()) {

                return false;
            }

            return dao.updateBillStatus(
                    billId,
                    billStatus.trim()
            );
        }


        // =====================================================
        // CREATE BILL
        // =====================================================

        @Override
        public Bill createBill(
                int patientId,
                int appointmentId,
                List<BillItem> items,
                BigDecimal discount)
                throws SQLException {

            /*
             * Builder Pattern
             *
             * 1. Set patient
             * 2. Set appointment
             * 3. Add bill items
             * 4. Calculate item amounts
             * 5. Calculate subtotal
             * 6. Apply discount
             * 7. Calculate final total
             * 8. Set payment status
             * 9. Set bill status
             */

            BillBuilder builder =
                    new BillBuilder()
                            .patientId(patientId)
                            .appointmentId(appointmentId)
                            .items(items)
                            .discount(
                                    discount == null
                                            ? BigDecimal.ZERO
                                            : discount
                            )
                            .calculateItemAmounts()
                            .calculateSubtotal()
                            .paymentStatus("UNPAID")
                            .billStatus("PENDING");

            Bill bill = builder.build();
            bill.setTotalAmount(MedicalRecordDecorator.calculateFinalAmount(
                    bill.getSubtotal(), bill.getDiscount()));


            // =================================================
            // SAVE BILL
            // =================================================

            boolean saved = dao.save(bill);

            if (!saved) {
                return null;
            }


            // =================================================
            // SAVE BILL ITEMS
            // =================================================

            /*
             * The bill ID is generated by MySQL.
             *
             * Therefore the DAO.save() method should ideally
             * set the generated bill ID into the Bill object.
             *
             * If bill ID is available, save all items.
             */

            if (bill.getBillId() > 0
                    && bill.getItems() != null) {

                for (BillItem item : bill.getItems()) {

                    item.setBillId(
                            bill.getBillId()
                    );

                    dao.addItem(item);
                }
            }

            return bill;
        }

        @Override
        public Bill createFromApprovedMedicalRecord(int medicalRecordId, BigDecimal discount) throws SQLException {
            if (medicalRecordId <= 0) return null;

            Bill existing = dao.findByMedicalRecordId(medicalRecordId);
            if (existing != null) return existing;

            MedicalRecordDAO.MedicalRecordDAOImpl mrDao = new MedicalRecordDAO.MedicalRecordDAOImpl();
            MedicalRecord mr = mrDao.findById(medicalRecordId);
            if (mr == null || !"APPROVED".equalsIgnoreCase(mr.getApprovalStatus())) {
                return null;
            }

            MedicalRecordTreatmentDAO.MedicalRecordTreatmentDAOImpl mrtDao =
                    new MedicalRecordTreatmentDAO.MedicalRecordTreatmentDAOImpl();
            TreatmentDAO.TreatmentDAOImpl treatmentDao = new TreatmentDAO.TreatmentDAOImpl();
            List<MedicalRecordTreatment> treatments = mrtDao.findByMedicalRecordId(medicalRecordId);
            if (treatments == null || treatments.isEmpty()) return null;

            List<BillItem> items = new java.util.ArrayList<>();
            for (MedicalRecordTreatment mrt : treatments) {
                Treatment t = treatmentDao.findById(mrt.getTreatmentId());
                BillItem item = new BillItem();
                item.setTreatmentId(mrt.getTreatmentId());
                item.setDescription(t != null ? t.getTreatmentName() : "Treatment #" + mrt.getTreatmentId());
                item.setQuantity(mrt.getQuantity());
                item.setUnitPrice(mrt.getUnitPrice());
                items.add(item);
            }

            BillBuilder builder = new BillBuilder()
                    .patientId(mr.getPatientId())
                    .appointmentId(mr.getAppointmentId())
                    .medicalRecordId(medicalRecordId)
                    .items(items)
                    .discount(discount == null ? BigDecimal.ZERO : discount)
                    .calculateItemAmounts()
                    .calculateSubtotal()
                    .paymentStatus("UNPAID")
                    .billStatus("PENDING");

            Bill bill = builder.build();
            bill.setTotalAmount(MedicalRecordDecorator.calculateFinalAmount(
                    bill.getSubtotal(), bill.getDiscount()));
            if (!dao.save(bill)) return null;
            for (BillItem item : bill.getItems()) {
                item.setBillId(bill.getBillId());
                dao.addItem(item);
            }
            return bill;
        }
    }
}

