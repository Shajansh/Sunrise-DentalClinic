package com.sunrisedental.pattern;

import com.sunrisedental.model.Appointment;
import com.sunrisedental.model.Bill;
import com.sunrisedental.model.BillItem;
import com.sunrisedental.model.Patient;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Builder Pattern
 *
 * Used to create Bill objects step by step.
 *
 * This version matches the current database structure:
 *
 * bills:
 *  - bill_id
 *  - patient_id
 *  - appointment_id
 *  - medical_record_id
 *  - subtotal
 *  - discount
 *  - total_amount
 *  - payment_status
 *  - bill_status
 *  - created_at
 *  - updated_at
 *
 * bill_items:
 *  - bill_item_id
 *  - bill_id
 *  - treatment_id
 *  - description
 *  - quantity
 *  - unit_price
 *  - amount
 */
public class BillBuilder {

    private final Bill bill;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public BillBuilder() {

        bill = new Bill();

        bill.setItems(new ArrayList<>());

        bill.setSubtotal(BigDecimal.ZERO);

        bill.setDiscount(BigDecimal.ZERO);

        bill.setTotalAmount(BigDecimal.ZERO);

        bill.setPaymentStatus("UNPAID");

        bill.setBillStatus("PENDING");
    }

    // =========================================================
    // BILL ID
    // =========================================================

    public BillBuilder billId(int billId) {

        bill.setBillId(billId);

        return this;
    }

    // =========================================================
    // PATIENT ID
    // =========================================================

    public BillBuilder patientId(int patientId) {

        bill.setPatientId(patientId);

        return this;
    }

    // =========================================================
    // APPOINTMENT ID
    // =========================================================

    public BillBuilder appointmentId(int appointmentId) {

        bill.setAppointmentId(appointmentId);

        return this;
    }

    // =========================================================
    // MEDICAL RECORD ID
    // =========================================================

    public BillBuilder medicalRecordId(int medicalRecordId) {

        bill.setMedicalRecordId(medicalRecordId);

        return this;
    }

    // =========================================================
    // PATIENT
    // =========================================================

    public BillBuilder patient(Patient patient) {

        bill.setPatient(patient);

        if (patient != null) {

            bill.setPatientId(
                    patient.getPatientId()
            );
        }

        return this;
    }

    // =========================================================
    // APPOINTMENT
    // =========================================================

    public BillBuilder appointment(
            Appointment appointment) {

        bill.setAppointment(appointment);

        if (appointment != null) {

            bill.setAppointmentId(
                    appointment.getAppointmentId()
            );
        }

        return this;
    }

    // =========================================================
    // SUBTOTAL
    // =========================================================

    public BillBuilder subtotal(
            BigDecimal subtotal) {

        if (subtotal == null) {

            bill.setSubtotal(
                    BigDecimal.ZERO
            );

        } else {

            bill.setSubtotal(
                    subtotal.max(BigDecimal.ZERO)
            );
        }

        return this;
    }

    // =========================================================
    // DISCOUNT
    // =========================================================

    public BillBuilder discount(
            BigDecimal discount) {

        if (discount == null) {

            bill.setDiscount(
                    BigDecimal.ZERO
            );

        } else {

            bill.setDiscount(
                    discount.max(BigDecimal.ZERO)
            );
        }

        return this;
    }

    // =========================================================
    // TOTAL AMOUNT
    // =========================================================

    public BillBuilder totalAmount(
            BigDecimal totalAmount) {

        if (totalAmount == null) {

            bill.setTotalAmount(
                    BigDecimal.ZERO
            );

        } else {

            bill.setTotalAmount(
                    totalAmount.max(BigDecimal.ZERO)
            );
        }

        return this;
    }

    // =========================================================
    // PAYMENT STATUS
    // =========================================================

    public BillBuilder paymentStatus(
            String paymentStatus) {

        if (paymentStatus != null
                && !paymentStatus.trim().isEmpty()) {

            bill.setPaymentStatus(
                    paymentStatus.trim()
            );
        }

        return this;
    }

    // =========================================================
    // BILL STATUS
    // =========================================================

    public BillBuilder billStatus(
            String billStatus) {

        if (billStatus != null
                && !billStatus.trim().isEmpty()) {

            bill.setBillStatus(
                    billStatus.trim()
            );
        }

        return this;
    }

    // =========================================================
    // CREATED AT
    // =========================================================

    public BillBuilder createdAt(
            LocalDateTime createdAt) {

        if (createdAt != null) {

            bill.setCreatedAt(
                    createdAt
            );
        }

        return this;
    }

    // =========================================================
    // UPDATED AT
    // =========================================================

    public BillBuilder updatedAt(
            LocalDateTime updatedAt) {

        if (updatedAt != null) {

            bill.setUpdatedAt(
                    updatedAt
            );
        }

        return this;
    }

    // =========================================================
    // ITEMS
    // =========================================================

    public BillBuilder items(
            List<BillItem> items) {

        if (items == null) {

            bill.setItems(
                    new ArrayList<>()
            );

        } else {

            bill.setItems(
                    new ArrayList<>(items)
            );
        }

        return this;
    }

    // =========================================================
    // ADD ITEM
    // =========================================================

    public BillBuilder addItem(
            BillItem item) {

        if (item != null) {

            bill.addItem(item);
        }

        return this;
    }

    // =========================================================
    // CALCULATE ITEM AMOUNTS
    // =========================================================

    /**
     * Calculates:
     *
     * amount = unit_price * quantity
     *
     * The Java property is "amount".
     * The database column is also "amount".
     */
    public BillBuilder calculateItemAmounts() {

        List<BillItem> items =
                bill.getItems();

        if (items == null) {

            return this;
        }

        for (BillItem item : items) {

            if (item == null) {
                continue;
            }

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
        }

        return this;
    }

    // =========================================================
    // CALCULATE SUBTOTAL
    // =========================================================

    /**
     * Calculates:
     *
     * subtotal =
     * sum of all BillItem.amount values
     */
    public BillBuilder calculateSubtotal() {

        BigDecimal subtotal =
                BigDecimal.ZERO;

        List<BillItem> items =
                bill.getItems();

        if (items != null) {

            for (BillItem item : items) {

                if (item == null) {
                    continue;
                }

                BigDecimal amount =
                        item.getAmount();

                if (amount != null) {

                    subtotal =
                            subtotal.add(amount);
                }
            }
        }

        bill.setSubtotal(subtotal);

        return this;
    }

    // =========================================================
    // CALCULATE TOTAL
    // =========================================================

    /**
     * Calculates:
     *
     * total_amount =
     * subtotal - discount
     */
    public BillBuilder calculateTotal() {

        BigDecimal subtotal =
                bill.getSubtotal();

        BigDecimal discount =
                bill.getDiscount();

        if (subtotal == null) {

            subtotal =
                    BigDecimal.ZERO;
        }

        if (discount == null) {

            discount =
                    BigDecimal.ZERO;
        }

        BigDecimal total =
                subtotal.subtract(discount);

        if (total.compareTo(
                BigDecimal.ZERO) < 0) {

            total =
                    BigDecimal.ZERO;
        }

        bill.setTotalAmount(total);

        return this;
    }

    // =========================================================
    // BUILD
    // =========================================================

    /**
     * Returns the completed Bill object.
     */
    public Bill build() {

        // -----------------------------------------------------
        // Items
        // -----------------------------------------------------

        if (bill.getItems() == null) {

            bill.setItems(
                    new ArrayList<>()
            );
        }

        // -----------------------------------------------------
        // Subtotal
        // -----------------------------------------------------

        if (bill.getSubtotal() == null) {

            bill.setSubtotal(
                    BigDecimal.ZERO
            );
        }

        // -----------------------------------------------------
        // Discount
        // -----------------------------------------------------

        if (bill.getDiscount() == null) {

            bill.setDiscount(
                    BigDecimal.ZERO
            );
        }

        // -----------------------------------------------------
        // Total
        // -----------------------------------------------------

        if (bill.getTotalAmount() == null) {

            bill.setTotalAmount(
                    BigDecimal.ZERO
            );
        }

        // -----------------------------------------------------
        // Payment Status
        // -----------------------------------------------------

        if (bill.getPaymentStatus() == null
                || bill.getPaymentStatus()
                        .trim()
                        .isEmpty()) {

            bill.setPaymentStatus(
                    "UNPAID"
            );
        }

        // -----------------------------------------------------
        // Bill Status
        // -----------------------------------------------------

        if (bill.getBillStatus() == null
                || bill.getBillStatus()
                        .trim()
                        .isEmpty()) {

            bill.setBillStatus(
                    "PENDING"
            );
        }

        return bill;
    }
}

