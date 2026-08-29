package com.sunrisedental.servlet;

import com.sunrisedental.dao.AppointmentDAO;
import com.sunrisedental.dao.BillDAO;
import com.sunrisedental.dao.MedicalRecordDAO;
import com.sunrisedental.dao.NotificationDAO;
import com.sunrisedental.model.Appointment;
import com.sunrisedental.model.Bill;
import com.sunrisedental.model.MedicalRecord;
import com.sunrisedental.model.Patient;
import com.sunrisedental.service.PatientService;
import com.sunrisedental.service.PaymentService;
import com.sunrisedental.model.Payment;

import java.math.BigDecimal;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(
        urlPatterns = {
            "/patient/dashboard",
            "/patient/appointments",
            "/patient/medical-records",
            "/patient/medical-record-view",
            "/patient/bills",
            "/patient/bill-view",
            "/patient/notifications"
        }
)
public class PatientPortalServlet extends HttpServlet {

    private PatientService.PatientServiceImpl patientService;
    private AppointmentDAO appointmentDAO;
    private MedicalRecordDAO medicalRecordDAO;
    private BillDAO billDAO;
    private NotificationDAO notificationDAO;
    private PaymentService paymentService;


    @Override
    public void init() {

        patientService =
                new PatientService.PatientServiceImpl();

        appointmentDAO =
                new AppointmentDAO.AppointmentDAOImpl();

        medicalRecordDAO =
                new MedicalRecordDAO.MedicalRecordDAOImpl();

        billDAO =
                new BillDAO.BillDAOImpl();

        notificationDAO =
                new NotificationDAO();

        paymentService =
                new PaymentService.PaymentServiceImpl();
    }


    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        try {

            Patient patient =
                    currentPatient(request);

            if (patient == null) {

                response.sendError(
                        HttpServletResponse.SC_CONFLICT,
                        "No patient profile is linked to this login. Please contact reception."
                );

                return;
            }


            request.setAttribute(
                    "patient",
                    patient
            );


            String path =
                    request.getServletPath();


            if ("/patient/appointments".equals(path)) {

                request.setAttribute(
                        "appointments",
                        appointmentDAO.findByPatientId(
                                patient.getPatientId()
                        )
                );

                request.getRequestDispatcher(
                        "/patient/appointments.jsp"
                ).forward(
                        request,
                        response
                );

                return;
            }


            if ("/patient/medical-records".equals(path)) {

                request.setAttribute(
                        "records",
                        medicalRecordDAO.findByPatientId(
                                patient.getPatientId()
                        )
                );

                request.getRequestDispatcher(
                        "/patient/medical-records.jsp"
                ).forward(
                        request,
                        response
                );

                return;
            }


            if ("/patient/medical-record-view".equals(path)) {

                int recordId =
                        parsePositiveInt(
                                request.getParameter("recordId")
                        );

                MedicalRecord record =
                        medicalRecordDAO.findById(
                                recordId
                        );

                if (record == null
                        || record.getPatientId() != patient.getPatientId()
                        || !"APPROVED".equalsIgnoreCase(
                                record.getApprovalStatus()
                        )) {

                    response.sendError(
                            HttpServletResponse.SC_NOT_FOUND,
                            "Medical record not found."
                    );

                    return;
                }


                request.setAttribute(
                        "record",
                        record
                );

                request.getRequestDispatcher(
                        "/patient/medical-record-view.jsp"
                ).forward(
                        request,
                        response
                );

                return;
            }


            if ("/patient/notifications".equals(path)) {

                request.setAttribute(
                        "notifications",
                        notificationDAO.findByUserId(
                                patient.getUserId()
                        )
                );

                request.getRequestDispatcher(
                        "/patient/notifications.jsp"
                ).forward(
                        request,
                        response
                );

                return;
            }


            if ("/patient/bills".equals(path)) {

                List<Bill> mine =
                        new ArrayList<>();

                for (Bill bill : billDAO.findAll()) {

                    if (bill != null
                            && bill.getPatientId() == patient.getPatientId()) {

                        mine.add(bill);
                    }
                }


                request.setAttribute(
                        "bills",
                        mine
                );

                request.getRequestDispatcher(
                        "/patient/bills.jsp"
                ).forward(
                        request,
                        response
                );

                return;
            }


            if ("/patient/bill-view".equals(path)) {

                int billId =
                        parsePositiveInt(
                                request.getParameter("billId")
                        );

                Bill bill =
                        billDAO.findById(
                                billId
                        );

                if (bill == null
                        || bill.getPatientId() != patient.getPatientId()) {

                    response.sendError(
                            HttpServletResponse.SC_NOT_FOUND,
                            "Bill not found."
                    );

                    return;
                }


                List<Payment> payments =
                        paymentService.findByBillId(
                                billId
                        );

                BigDecimal totalPaid =
                        paymentService.getCompletedTotalByBillId(
                                billId
                        );

                BigDecimal total =
                        bill.getTotalAmount() == null
                                ? BigDecimal.ZERO
                                : bill.getTotalAmount();

                BigDecimal remaining =
                        total.subtract(totalPaid);

                if (remaining.compareTo(BigDecimal.ZERO) < 0) {
                    remaining = BigDecimal.ZERO;
                }


                request.setAttribute(
                        "bill",
                        bill
                );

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

                request.setAttribute(
                        "autoDownload",
                        "1".equals(
                                request.getParameter("download")
                        )
                );

                request.getRequestDispatcher(
                        "/patient/bill-view.jsp"
                ).forward(
                        request,
                        response
                );

                return;
            }


            List<Appointment> appointments =
                    appointmentDAO.findByPatientId(
                            patient.getPatientId()
                    );

            List<MedicalRecord> records =
                    medicalRecordDAO.findByPatientId(
                            patient.getPatientId()
                    );


            int billCount = 0;

            for (Bill bill : billDAO.findAll()) {

                if (bill != null
                        && bill.getPatientId() == patient.getPatientId()) {

                    billCount++;
                }
            }


            request.setAttribute(
                    "appointmentCount",
                    appointments.size()
            );

            request.setAttribute(
                    "medicalRecordCount",
                    records.size()
            );

            request.setAttribute(
                    "billCount",
                    billCount
            );

            request.setAttribute(
                    "unreadNotificationCount",
                    notificationDAO.countUnread(
                            patient.getUserId()
                    )
            );

            request.setAttribute(
                    "recentNotifications",
                    notificationDAO.findRecentByUserId(
                            patient.getUserId(),
                            5
                    )
            );

            request.getRequestDispatcher(
                    "/patient/dashboard.jsp"
            ).forward(
                    request,
                    response
            );


        } catch (IllegalArgumentException ex) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    ex.getMessage()
            );

        } catch (SQLException ex) {

            throw new ServletException(
                    "Database error while loading patient portal.",
                    ex
            );
        }
    }


    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        if (!"/patient/notifications".equals(
                request.getServletPath()
        )) {

            response.sendError(
                    HttpServletResponse.SC_METHOD_NOT_ALLOWED
            );

            return;
        }


        try {

            Patient patient =
                    currentPatient(request);

            if (patient == null) {

                response.sendError(
                        HttpServletResponse.SC_CONFLICT,
                        "No patient profile is linked to this login."
                );

                return;
            }


            String action =
                    request.getParameter("action");


            if ("read".equals(action)) {

                int notificationId =
                        Integer.parseInt(
                                request.getParameter("notificationId")
                        );

                notificationDAO.markRead(
                        notificationId,
                        patient.getUserId()
                );

            } else if ("readAll".equals(action)) {

                notificationDAO.markAllRead(
                        patient.getUserId()
                );
            }


            response.sendRedirect(
                    request.getContextPath()
                    + "/patient/notifications"
            );


        } catch (NumberFormatException ex) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid notification id."
            );

        } catch (SQLException ex) {

            throw new ServletException(
                    "Database error while updating notifications.",
                    ex
            );
        }
    }


    private int parsePositiveInt(
            String value
    ) {

        try {

            int id =
                    Integer.parseInt(value);

            if (id <= 0) {
                throw new NumberFormatException();
            }

            return id;

        } catch (Exception ex) {

            throw new IllegalArgumentException(
                    "Invalid id."
            );
        }
    }


    private Patient currentPatient(
            HttpServletRequest request
    ) throws SQLException {

        HttpSession session =
                request.getSession(false);

        if (session == null) {
            return null;
        }


        Object id =
                session.getAttribute("userId");

        if (!(id instanceof Integer)) {
            return null;
        }


        return patientService.findByUserId(
                (Integer) id
        );
    }
}