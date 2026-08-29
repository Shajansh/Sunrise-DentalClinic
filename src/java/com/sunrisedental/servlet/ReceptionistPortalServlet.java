package com.sunrisedental.servlet;

import com.sunrisedental.dao.AppointmentDAO;
import com.sunrisedental.dao.PatientDAO;
import com.sunrisedental.dao.NotificationDAO;
import com.sunrisedental.model.Appointment;
import com.sunrisedental.model.DoctorOption;
import com.sunrisedental.model.Patient;
import com.sunrisedental.service.AppointmentRequestService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@WebServlet(
        urlPatterns = {
            "/receptionist/dashboard",
            "/receptionist/appointments",
            "/receptionist/doctors",
            "/receptionist/today",
            "/receptionist/book-appointment"
        }
)
public class ReceptionistPortalServlet extends HttpServlet {

    private AppointmentDAO appointmentDAO;
    private PatientDAO patientDAO;
    private AppointmentRequestService requestService;
    private NotificationDAO notificationDAO;


    @Override
    public void init() {

        appointmentDAO =
                new AppointmentDAO.AppointmentDAOImpl();

        patientDAO =
                new PatientDAO.PatientDAOImpl();

        requestService =
                new AppointmentRequestService();

        notificationDAO =
                new NotificationDAO();
    }


    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        try {

            String path =
                    request.getServletPath();


            if ("/receptionist/appointments".equals(path)) {

                request.setAttribute(
                        "appointments",
                        appointmentDAO.findAll()
                );

                request.getRequestDispatcher(
                        "/receptionist/appointments.jsp"
                ).forward(
                        request,
                        response
                );

                return;
            }


            if ("/receptionist/doctors".equals(path)) {

                request.setAttribute(
                        "doctors",
                        requestService.getDoctors()
                );

                request.getRequestDispatcher(
                        "/receptionist/doctors.jsp"
                ).forward(
                        request,
                        response
                );

                return;
            }


            if ("/receptionist/today".equals(path)) {

                request.setAttribute(
                        "appointments",
                        appointmentDAO.findByDate(
                                Date.valueOf(
                                        LocalDate.now()
                                )
                        )
                );

                request.getRequestDispatcher(
                        "/receptionist/today.jsp"
                ).forward(
                        request,
                        response
                );

                return;
            }


            if ("/receptionist/book-appointment".equals(path)) {

                request.setAttribute(
                        "patients",
                        patientDAO.findAll()
                );

                request.setAttribute(
                        "doctors",
                        requestService.getDoctors()
                );

                request.getRequestDispatcher(
                        "/receptionist/book-appointment.jsp"
                ).forward(
                        request,
                        response
                );

                return;
            }


            List<Appointment> allAppointments =
                    appointmentDAO.findAll();

            int todayCount = 0;
            int scheduledCount = 0;


            for (Appointment a : allAppointments) {

                if (a.getAppointmentDate() != null
                        && a.getAppointmentDate().equals(
                                LocalDate.now()
                        )) {

                    todayCount++;
                }

                if ("SCHEDULED".equalsIgnoreCase(
                        a.getStatus()
                )) {

                    scheduledCount++;
                }
            }


            request.setAttribute(
                    "patientCount",
                    patientDAO.findAll().size()
            );

            request.setAttribute(
                    "appointmentCount",
                    allAppointments.size()
            );

            request.setAttribute(
                    "todayCount",
                    todayCount
            );

            request.setAttribute(
                    "scheduledCount",
                    scheduledCount
            );


            int pendingRequestCount = 0;


            for (com.sunrisedental.model.AppointmentRequest ar
                    : requestService.getAll()) {

                if ("PENDING".equalsIgnoreCase(
                        ar.getStatus()
                )) {

                    pendingRequestCount++;
                }
            }


            request.setAttribute(
                    "pendingRequestCount",
                    pendingRequestCount
            );

            request.setAttribute(
                    "doctorCount",
                    requestService.getDoctors().size()
            );

            request.getRequestDispatcher(
                    "/receptionist/dashboard.jsp"
            ).forward(
                    request,
                    response
            );


        } catch (SQLException ex) {

            throw new ServletException(
                    "Database error while loading receptionist portal.",
                    ex
            );
        }
    }


    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding(
                "UTF-8"
        );


        if (!"/receptionist/book-appointment".equals(
                request.getServletPath()
        )) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST
            );

            return;
        }


        try {

            int patientId =
                    Integer.parseInt(
                            request.getParameter("patientId")
                    );

            int doctorId =
                    Integer.parseInt(
                            request.getParameter("doctorId")
                    );

            LocalDate date =
                    LocalDate.parse(
                            request.getParameter("appointmentDate")
                    );

            LocalTime time =
                    LocalTime.parse(
                            request.getParameter("appointmentTime")
                    );


            if (date.isBefore(LocalDate.now())
                    || (date.equals(LocalDate.now())
                    && time.isBefore(LocalTime.now()))) {

                throw new IllegalArgumentException(
                        "Appointment date/time cannot be in the past."
                );
            }


            Patient patient =
                    patientDAO.findById(
                            patientId
                    );

            if (patient == null) {

                throw new IllegalArgumentException(
                        "Patient not found."
                );
            }


            if (!appointmentDAO.isDoctorAvailable(
                    doctorId,
                    Date.valueOf(date),
                    Time.valueOf(time)
            )) {

                throw new IllegalArgumentException(
                        "Doctor is not available at the selected date and time."
                );
            }


            Appointment a =
                    new Appointment();

            a.setPatientId(
                    patientId
            );

            a.setDoctorId(
                    doctorId
            );

            a.setAppointmentDate(
                    date
            );

            a.setAppointmentTime(
                    time
            );

            a.setReason(
                    clean(
                            request.getParameter("reason")
                    )
            );

            a.setNotes(
                    clean(
                            request.getParameter("notes")
                    )
            );

            a.setStatus(
                    "SCHEDULED"
            );


            boolean saved =
                    appointmentDAO.save(
                            a
                    );


            if (!saved) {

                throw new SQLException(
                        "Appointment could not be saved."
                );
            }


            try {

                notificationDAO.createForUser(
                        patient.getUserId(),
                        "Appointment Scheduled",
                        "Your appointment has been scheduled for "
                        + date
                        + " at "
                        + time
                        + ".",
                        "APPOINTMENT"
                );

            } catch (SQLException ignored) {

                // Appointment must remain valid even if notification storage fails.
            }


            response.sendRedirect(
                    request.getContextPath()
                    + "/receptionist/appointments?created=1"
            );


        } catch (IllegalArgumentException | SQLException ex) {

            try {

                request.setAttribute(
                        "error",
                        ex.getMessage()
                );

                request.setAttribute(
                        "patients",
                        patientDAO.findAll()
                );

                request.setAttribute(
                        "doctors",
                        requestService.getDoctors()
                );

                request.getRequestDispatcher(
                        "/receptionist/book-appointment.jsp"
                ).forward(
                        request,
                        response
                );

            } catch (SQLException sqlEx) {

                throw new ServletException(
                        "Database error while booking appointment.",
                        sqlEx
                );
            }
        }
    }


    private String clean(
            String s
    ) {

        return s == null
                || s.trim().isEmpty()
                ? null
                : s.trim();
    }
}