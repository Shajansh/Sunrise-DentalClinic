package com.sunrisedental.servlet;

import com.sunrisedental.dao.BillDAO;
import com.sunrisedental.dao.BillingQueueDAO;
import com.sunrisedental.dao.PaymentDAO;
import com.sunrisedental.model.Bill;
import com.sunrisedental.model.BillingReadyRecord;
import com.sunrisedental.model.Payment;
import com.sunrisedental.model.Staff;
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

@WebServlet(
        urlPatterns = {
            "/cashier/dashboard",
            "/cashier/bills",
            "/cashier/pending-payments",
            "/cashier/ready-for-billing"
        }
)
public class CashierPortalServlet extends HttpServlet {

    private BillDAO billDAO;
    private PaymentDAO paymentDAO;
    private BillingQueueDAO billingQueueDAO;
    private CashierProfileService cashierProfileService;


    @Override
    public void init() {

        billDAO =
                new BillDAO.BillDAOImpl();

        paymentDAO =
                new PaymentDAO.PaymentDAOImpl();

        billingQueueDAO =
                new BillingQueueDAO();

        cashierProfileService =
                new CashierProfileService();
    }


    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        try {

            Integer userId =
                    (Integer) request.getSession()
                            .getAttribute("userId");

            Staff cashier =
                    userId == null
                            ? null
                            : cashierProfileService
                                    .resolveOrCreateCashierStaff(userId);

            request.setAttribute(
                    "cashierStaff",
                    cashier
            );


            String path =
                    request.getServletPath();


            if ("/cashier/ready-for-billing".equals(path)) {

                List<BillingReadyRecord> ready =
                        billingQueueDAO.findReadyForBilling();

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

                return;
            }


            List<Bill> bills =
                    billDAO.findAll();


            if ("/cashier/pending-payments".equals(path)) {

                List<Bill> filtered =
                        new ArrayList<>();

                for (Bill bill : bills) {

                    if (bill != null
                            && !"PAID".equalsIgnoreCase(
                                    bill.getPaymentStatus()
                            )) {

                        filtered.add(bill);
                    }
                }


                request.setAttribute(
                        "bills",
                        filtered
                );

                request.setAttribute(
                        "pageTitle",
                        "Pending Payments"
                );

                request.getRequestDispatcher(
                        "/cashier/bills.jsp"
                ).forward(
                        request,
                        response
                );

                return;
            }


            if ("/cashier/bills".equals(path)) {

                request.setAttribute(
                        "bills",
                        bills
                );

                request.setAttribute(
                        "pageTitle",
                        "All Bills"
                );

                request.getRequestDispatcher(
                        "/cashier/bills.jsp"
                ).forward(
                        request,
                        response
                );

                return;
            }


            List<BillingReadyRecord> ready =
                    billingQueueDAO.findReadyForBilling();

            List<Payment> payments =
                    paymentDAO.findAll();


            BigDecimal collected =
                    BigDecimal.ZERO;

            for (Payment payment : payments) {

                if (payment.getAmount() != null) {

                    collected =
                            collected.add(
                                    payment.getAmount()
                            );
                }
            }


            request.setAttribute(
                    "bills",
                    bills
            );

            request.setAttribute(
                    "readyRecords",
                    ready
            );

            request.setAttribute(
                    "recentPayments",
                    payments
            );

            request.setAttribute(
                    "collectedAmount",
                    collected
            );


            request.getRequestDispatcher(
                    "/cashier/dashboard.jsp"
            ).forward(
                    request,
                    response
            );


        } catch (SQLException ex) {

            throw new ServletException(
                    "Database error while loading cashier portal.",
                    ex
            );
        }
    }
}