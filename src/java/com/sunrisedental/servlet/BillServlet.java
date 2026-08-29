/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.sunrisedental.servlet;

import com.sunrisedental.model.Bill;
import com.sunrisedental.model.BillItem;
import com.sunrisedental.model.Payment;
import com.sunrisedental.model.BillingReadyRecord;
import com.sunrisedental.model.Staff;
import com.sunrisedental.dao.BillingQueueDAO;
import com.sunrisedental.dao.StaffDAO;
import com.sunrisedental.dao.PatientDAO;
import com.sunrisedental.dao.AppointmentDAO;
import com.sunrisedental.model.Appointment;
import com.sunrisedental.dao.NotificationDAO;
import com.sunrisedental.model.Patient;
import com.sunrisedental.service.BillService;
import com.sunrisedental.service.PaymentService;
import com.sunrisedental.service.CashierProfileService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

/**
 * BillServlet
 *
 * Controller for billing operations.
 *
 * Flow:
 *
 * Cashier JSP
 *      ↓
 * BillServlet
 *      ↓
 * BillService
 *      ↓
 * BillDAO
 *      ↓
 * MySQL
 */
@WebServlet("/BillServlet")
public class BillServlet extends HttpServlet {

    private final NotificationDAO notificationDAO =
            new NotificationDAO();

    private final PatientDAO patientDAO =
            new PatientDAO.PatientDAOImpl();

    private final AppointmentDAO appointmentDAO =
            new AppointmentDAO.AppointmentDAOImpl();

    private static final long serialVersionUID = 1L;

    private BillService billService;
    private PaymentService paymentService;


    // =========================================================
    // INITIALIZATION
    // =========================================================

    @Override
    public void init() throws ServletException {

        billService =
                new BillService.BillServiceImpl();

        paymentService =
                new PaymentService.PaymentServiceImpl();
    }


    // =========================================================
    // GET
    // =========================================================

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        String action =
                request.getParameter("action");

        if (action == null
                || action.trim().isEmpty()) {

            action = "list";
        }

        try {

            switch (action) {

                case "list":
                    listBills(request, response);
                    break;

                case "view":
                    viewBill(request, response);
                    break;

                case "patient":
                    findByPatient(request, response);
                    break;

                case "appointment":
                    findByAppointment(request, response);
                    break;

                case "ready":
                    listReadyForBilling(request, response);
                    break;

                default:
                    response.sendError(
                            HttpServletResponse.SC_BAD_REQUEST,
                            "Invalid bill action."
                    );
            }

        } catch (SQLException e) {

            throw new ServletException(
                    "Database error while processing bill request.",
                    e
            );
        }
    }


    // =========================================================
    // POST
    // =========================================================

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        String action =
                request.getParameter("action");

        if (action == null
                || action.trim().isEmpty()) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Bill action is required."
            );

            return;
        }

        try {

            switch (action) {

                case "create":
                    createBill(request, response);
                    break;

                case "createFromMedicalRecord":
                    createFromMedicalRecord(request, response);
                    break;

                case "recordPayment":
                    recordPayment(
                            request,
                            response
                    );
                    break;

                case "updatePaymentStatus":
                    updatePaymentStatus(
                            request,
                            response
                    );
                    break;

                case "updateBillStatus":
                    updateBillStatus(
                            request,
                            response
                    );
                    break;

                case "update":
                    updateBill(
                            request,
                            response
                    );
                    break;

                default:
                    response.sendError(
                            HttpServletResponse.SC_BAD_REQUEST,
                            "Invalid bill action."
                    );
            }

        } catch (SQLException e) {

            throw new ServletException(
                    "Database error while processing bill request.",
                    e
            );
        }
    }


    // =========================================================
    // LIST BILLS
    // =========================================================

    private void listBills(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws SQLException, ServletException, IOException {

        List<Bill> bills =
                billService.findAll();

        request.setAttribute(
                "bills",
                bills
        );

        /*
         * Change this JSP path later if your
         * existing cashier page has another name.
         */
        request.getRequestDispatcher(
                "/cashier/bills.jsp"
        ).forward(
                request,
                response
        );
    }


    // =========================================================
    // VIEW BILL
    // =========================================================

    private void viewBill(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws SQLException, ServletException, IOException {

        int billId =
                parseIntParameter(
                        request,
                        "billId"
                );

        if (billId <= 0) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid bill ID."
            );

            return;
        }

        Bill bill =
                billService.findById(
                        billId
                );

        if (bill == null) {

            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Bill not found."
            );

            return;
        }

        request.setAttribute(
                "bill",
                bill
        );

        Patient invoicePatient =
                patientDAO.findById(
                        bill.getPatientId()
                );

        Appointment invoiceAppointment =
                bill.getAppointmentId() > 0
                        ? appointmentDAO.findById(
                                bill.getAppointmentId()
                        )
                        : null;

        request.setAttribute(
                "patient",
                invoicePatient
        );

        request.setAttribute(
                "appointment",
                invoiceAppointment
        );

        List<Payment> payments =
                paymentService.findByBillId(
                        billId
                );

        BigDecimal totalPaid =
                paymentService.getCompletedTotalByBillId(
                        billId
                );

        BigDecimal billTotal =
                bill.getTotalAmount() == null
                        ? BigDecimal.ZERO
                        : bill.getTotalAmount();

        BigDecimal remaining =
                billTotal.subtract(totalPaid);

        if (remaining.compareTo(BigDecimal.ZERO) < 0) {
            remaining = BigDecimal.ZERO;
        }

        request.setAttribute(
                "payments",
                payments
        );

        request.setAttribute(
                "totalPaid",
                totalPaid
        );

        request.setAttribute(
                "remaining",
                remaining
        );

        request.getRequestDispatcher(
                "/cashier/bill-view.jsp"
        ).forward(
                request,
                response
        );
    }


    // =========================================================
    // FIND BILL BY PATIENT
    // =========================================================

    private void findByPatient(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws SQLException, ServletException, IOException {

        int patientId =
                parseIntParameter(
                        request,
                        "patientId"
                );

        if (patientId <= 0) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid patient ID."
            );

            return;
        }

        Bill bill =
                billService.findByPatientId(
                        patientId
                );

        request.setAttribute(
                "bill",
                bill
        );

        request.getRequestDispatcher(
                "/cashier/bill-view.jsp"
        ).forward(
                request,
                response
        );
    }


    // =========================================================
    // FIND BILL BY APPOINTMENT
    // =========================================================

    private void findByAppointment(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws SQLException, ServletException, IOException {

        int appointmentId =
                parseIntParameter(
                        request,
                        "appointmentId"
                );

        if (appointmentId <= 0) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid appointment ID."
            );

            return;
        }

        Bill bill =
                billService.findByAppointmentId(
                        appointmentId
                );

        request.setAttribute(
                "bill",
                bill
        );

        request.getRequestDispatcher(
                "/cashier/bill-view.jsp"
        ).forward(
                request,
                response
        );
    }


    private void listReadyForBilling(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws SQLException, ServletException, IOException {

        List<BillingReadyRecord> ready =
                new BillingQueueDAO()
                        .findReadyForBilling();

        request.setAttribute(
                "readyRecords",
                ready
        );

        request.getRequestDispatcher(
                "/cashier/ready-for-billing.jsp"
        ).forward(
                request,
                response
        );
    }


    private void createFromMedicalRecord(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws SQLException, IOException {

        int medicalRecordId =
                parseIntParameter(
                        request,
                        "medicalRecordId"
                );

        BigDecimal discount =
                parseBigDecimal(
                        request.getParameter("discount")
                );

        if (discount == null) {
            discount = BigDecimal.ZERO;
        }

        Bill bill =
                billService.createFromApprovedMedicalRecord(
                        medicalRecordId,
                        discount
                );

        if (bill == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/cashier/ready-for-billing?error=Unable+to+create+bill"
            );

            return;
        }

        notifyPatient(
                bill.getPatientId(),
                "New Bill Available",
                "A bill has been created for your approved treatment. Please check Bills & Payments in your patient portal.",
                "BILLING"
        );

        response.sendRedirect(
                request.getContextPath()
                + "/BillServlet?action=view&billId="
                + bill.getBillId()
        );
    }


    // =========================================================
    // CREATE BILL
    // =========================================================

    private void createBill(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws SQLException, ServletException, IOException {

        int patientId =
                parseIntParameter(
                        request,
                        "patientId"
                );

        int appointmentId =
                parseIntParameter(
                        request,
                        "appointmentId"
                );

        if (patientId <= 0
                || appointmentId <= 0) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Patient ID and appointment ID are required."
            );

            return;
        }


        // -----------------------------------------------------
        // DISCOUNT
        // -----------------------------------------------------

        BigDecimal discount =
                parseBigDecimal(
                        request.getParameter(
                                "discount"
                        )
                );

        if (discount == null) {

            discount =
                    BigDecimal.ZERO;
        }


        // -----------------------------------------------------
        // BILL ITEMS
        // -----------------------------------------------------

        List<BillItem> items =
                readBillItems(request);


        // -----------------------------------------------------
        // CREATE BILL THROUGH SERVICE
        // -----------------------------------------------------

        Bill bill =
                billService.createBill(
                        patientId,
                        appointmentId,
                        items,
                        discount
                );

        if (bill == null) {

            request.setAttribute(
                    "error",
                    "Unable to create bill."
            );

            request.getRequestDispatcher(
                    "/cashier/create-bill.jsp"
            ).forward(
                    request,
                    response
            );

            return;
        }


        // -----------------------------------------------------
        // SUCCESS
        // -----------------------------------------------------

        response.sendRedirect(
                request.getContextPath()
                + "/BillServlet?action=view&billId="
                + bill.getBillId()
        );
    }


    // =========================================================
    // RECORD PAYMENT
    // =========================================================

    private void recordPayment(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws SQLException, IOException {

        int billId =
                parseIntParameter(
                        request,
                        "billId"
                );

        BigDecimal amount =
                parseBigDecimal(
                        request.getParameter("amount")
                );

        String paymentMethod =
                request.getParameter("paymentMethod");

        String paymentReference =
                request.getParameter("paymentReference");

        String notes =
                request.getParameter("notes");

        if (billId <= 0
                || amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0
                || paymentMethod == null
                || paymentMethod.trim().isEmpty()) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Bill ID, payment amount and payment method are required."
            );

            return;
        }

        Bill bill =
                billService.findById(
                        billId
                );

        if (bill == null) {

            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Bill not found."
            );

            return;
        }

        if ("CANCELLED".equalsIgnoreCase(
                bill.getBillStatus()
        )) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Payment cannot be recorded for a cancelled bill."
            );

            return;
        }

        BigDecimal total =
                bill.getTotalAmount() == null
                        ? BigDecimal.ZERO
                        : bill.getTotalAmount();

        BigDecimal alreadyPaid =
                paymentService.getCompletedTotalByBillId(
                        billId
                );

        BigDecimal remaining =
                total.subtract(alreadyPaid);

        if (remaining.compareTo(BigDecimal.ZERO) <= 0) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "This bill is already fully paid."
            );

            return;
        }

        if (amount.compareTo(remaining) > 0) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Payment amount cannot be greater than the remaining balance."
            );

            return;
        }

        Integer userId =
                (Integer) request.getSession()
                        .getAttribute("userId");

        Staff cashier =
                userId == null
                        ? null
                        : new CashierProfileService()
                                .resolveOrCreateCashierStaff(userId);

        if (cashier == null
                || cashier.getStaffId() <= 0) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Logged-in cashier does not have a staff record."
            );

            return;
        }

        Payment payment =
                new Payment();

        payment.setBillId(
                billId
        );

        payment.setCashierId(
                cashier.getStaffId()
        );

        payment.setAmount(
                amount
        );

        payment.setPaymentMethod(
                paymentMethod.trim()
        );

        payment.setReferenceNumber(
                paymentReference == null
                        ? null
                        : paymentReference.trim()
        );

        payment.setPaymentDate(
                LocalDateTime.now()
        );

        payment.setNotes(
                notes == null
                        ? null
                        : notes.trim()
        );

        if (!paymentService.save(payment)) {

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to save payment."
            );

            return;
        }

        BigDecimal newPaidTotal =
                alreadyPaid.add(amount);

        String newPaymentStatus =
                newPaidTotal.compareTo(total) >= 0
                        ? "PAID"
                        : "PARTIAL";

        if (!billService.updatePaymentStatus(
                billId,
                newPaymentStatus
        )) {

            throw new SQLException(
                    "Payment was saved but bill payment status could not be updated."
            );
        }

        if ("PAID".equals(newPaymentStatus)) {

            billService.updateBillStatus(
                    billId,
                    "COMPLETED"
            );
        }

        notifyPatient(
                bill.getPatientId(),
                "Payment Recorded",
                "A payment of Rs. "
                + amount
                + " was recorded. Current payment status: "
                + newPaymentStatus
                + ".",
                "PAYMENT"
        );

        response.sendRedirect(
                request.getContextPath()
                + "/BillServlet?action=view&billId="
                + billId
                + "&message=payment-recorded"
        );
    }


    // =========================================================
    // UPDATE PAYMENT STATUS
    // =========================================================

    private void updatePaymentStatus(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws SQLException, IOException {

        int billId =
                parseIntParameter(
                        request,
                        "billId"
                );

        String paymentStatus =
                request.getParameter(
                        "paymentStatus"
                );

        if (billId <= 0
                || paymentStatus == null
                || paymentStatus.trim().isEmpty()) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Bill ID and payment status are required."
            );

            return;
        }

        boolean updated =
                billService.updatePaymentStatus(
                        billId,
                        paymentStatus.trim()
                );

        if (!updated) {

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to update payment status."
            );

            return;
        }

        response.sendRedirect(
                request.getContextPath()
                + "/BillServlet?action=view&billId="
                + billId
        );
    }


    // =========================================================
    // UPDATE BILL STATUS
    // =========================================================

    private void updateBillStatus(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws SQLException, IOException {

        int billId =
                parseIntParameter(
                        request,
                        "billId"
                );

        String billStatus =
                request.getParameter(
                        "billStatus"
                );

        if (billId <= 0
                || billStatus == null
                || billStatus.trim().isEmpty()) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Bill ID and bill status are required."
            );

            return;
        }

        boolean updated =
                billService.updateBillStatus(
                        billId,
                        billStatus.trim()
                );

        if (!updated) {

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to update bill status."
            );

            return;
        }

        response.sendRedirect(
                request.getContextPath()
                + "/BillServlet?action=view&billId="
                + billId
        );
    }


    // =========================================================
    // UPDATE BILL
    // =========================================================

    private void updateBill(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws SQLException, IOException {

        int billId =
                parseIntParameter(
                        request,
                        "billId"
                );

        int patientId =
                parseIntParameter(
                        request,
                        "patientId"
                );

        int appointmentId =
                parseIntParameter(
                        request,
                        "appointmentId"
                );

        if (billId <= 0
                || patientId <= 0
                || appointmentId <= 0) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid bill information."
            );

            return;
        }

        Bill bill =
                billService.findById(
                        billId
                );

        if (bill == null) {

            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Bill not found."
            );

            return;
        }

        bill.setPatientId(
                patientId
        );

        bill.setAppointmentId(
                appointmentId
        );

        BigDecimal discount =
                parseBigDecimal(
                        request.getParameter(
                                "discount"
                        )
                );

        if (discount == null) {

            discount =
                    BigDecimal.ZERO;
        }

        bill.setDiscount(
                discount
        );

        boolean updated =
                billService.update(
                        bill
                );

        if (!updated) {

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to update bill."
            );

            return;
        }

        response.sendRedirect(
                request.getContextPath()
                + "/BillServlet?action=view&billId="
                + billId
        );
    }


    // =========================================================
    // READ BILL ITEMS
    // =========================================================

    private List<BillItem> readBillItems(
            HttpServletRequest request
    ) {

        List<BillItem> items =
                new ArrayList<>();

        /*
         * Expected request parameters:
         *
         * treatmentId[]
         * description[]
         * quantity[]
         * unitPrice[]
         */

        String[] treatmentIds =
                request.getParameterValues(
                        "treatmentId"
                );

        String[] descriptions =
                request.getParameterValues(
                        "description"
                );

        String[] quantities =
                request.getParameterValues(
                        "quantity"
                );

        String[] unitPrices =
                request.getParameterValues(
                        "unitPrice"
                );

        if (treatmentIds == null
                || descriptions == null
                || quantities == null
                || unitPrices == null) {

            return items;
        }

        int count =
                Math.min(
                        Math.min(
                                treatmentIds.length,
                                descriptions.length
                        ),
                        Math.min(
                                quantities.length,
                                unitPrices.length
                        )
                );

        for (int i = 0; i < count; i++) {

            try {

                int treatmentId =
                        Integer.parseInt(
                                treatmentIds[i]
                        );

                int quantity =
                        Integer.parseInt(
                                quantities[i]
                        );

                BigDecimal unitPrice =
                        new BigDecimal(
                                unitPrices[i]
                        );

                if (treatmentId <= 0
                        || quantity <= 0
                        || unitPrice.compareTo(
                                BigDecimal.ZERO
                        ) < 0) {

                    continue;
                }

                BillItem item =
                        new BillItem();

                item.setTreatmentId(
                        treatmentId
                );

                item.setDescription(
                        descriptions[i]
                );

                item.setQuantity(
                        quantity
                );

                item.setUnitPrice(
                        unitPrice
                );

                /*
                 * BillBuilder will calculate:
                 *
                 * amount =
                 * unitPrice × quantity
                 */

                items.add(item);

            } catch (NumberFormatException e) {

                /*
                 * Ignore invalid item rows.
                 */
            }
        }

        return items;
    }


    // =========================================================
    // INTEGER PARAMETER
    // =========================================================

    private void notifyPatient(
            int patientId,
            String title,
            String message,
            String type
    ) {

        try {

            Patient p =
                    patientDAO.findById(
                            patientId
                    );

            if (p != null) {

                notificationDAO.createForUser(
                        p.getUserId(),
                        title,
                        message,
                        type
                );
            }

        } catch (SQLException ignored) {
        }
    }


    private int parseIntParameter(
            HttpServletRequest request,
            String parameterName
    ) {

        String value =
                request.getParameter(
                        parameterName
                );

        if (value == null
                || value.trim().isEmpty()) {

            return 0;
        }

        try {

            return Integer.parseInt(
                    value.trim()
            );

        } catch (NumberFormatException e) {

            return 0;
        }
    }


    // =========================================================
    // BIG DECIMAL PARAMETER
    // =========================================================

    private BigDecimal parseBigDecimal(
            String value
    ) {

        if (value == null
                || value.trim().isEmpty()) {

            return BigDecimal.ZERO;
        }

        try {

            return new BigDecimal(
                    value.trim()
            );

        } catch (NumberFormatException e) {

            return BigDecimal.ZERO;
        }
    }
}