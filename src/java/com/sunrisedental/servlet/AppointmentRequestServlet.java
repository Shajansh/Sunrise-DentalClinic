package com.sunrisedental.servlet;

import com.sunrisedental.model.AppointmentRequest;
import com.sunrisedental.model.DoctorAvailabilitySlot;
import com.sunrisedental.model.DoctorOption;
import com.sunrisedental.model.Patient;
import com.sunrisedental.service.AppointmentRequestService;
import com.sunrisedental.service.PatientService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@WebServlet(
        urlPatterns = {
            "/patient/appointment-requests",
            "/receptionist/appointment-requests"
        }
)
public class AppointmentRequestServlet extends HttpServlet {

    private AppointmentRequestService requestService;
    private PatientService.PatientServiceImpl patientService;


    @Override
    public void init() {

        requestService =
                new AppointmentRequestService();

        patientService =
                new PatientService.PatientServiceImpl();
    }


    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        try {

            if (request.getServletPath().startsWith("/patient/")) {

                loadPatientView(
                        request,
                        response
                );

                return;
            }


            // Receptionist opens one request before making a scheduling decision.
            if ("review".equalsIgnoreCase(
                    request.getParameter("view")
            )) {

                loadReceptionistReview(
                        request,
                        response
                );

                return;
            }


            request.setAttribute(
                    "requests",
                    requestService.getAll()
            );

            request.getRequestDispatcher(
                    "/receptionist/appointment-requests.jsp"
            ).forward(
                    request,
                    response
            );

        } catch (IllegalArgumentException ex) {

            request.setAttribute(
                    "error",
                    ex.getMessage()
            );

            try {

                request.setAttribute(
                        "requests",
                        requestService.getAll()
                );

                request.getRequestDispatcher(
                        "/receptionist/appointment-requests.jsp"
                ).forward(
                        request,
                        response
                );

            } catch (SQLException sqlEx) {

                throw new ServletException(
                        "Database error while loading appointment requests.",
                        sqlEx
                );
            }

        } catch (SQLException ex) {

            throw new ServletException(
                    "Database error while loading appointment requests.",
                    ex
            );
        }
    }


    private void loadPatientView(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws SQLException, ServletException, IOException {

        Patient patient =
                currentPatient(request);

        if (patient == null) {

            response.sendError(
                    409,
                    "No patient profile is linked to this login. Please contact reception."
            );

            return;
        }


        request.setAttribute(
                "patient",
                patient
        );


        if ("new".equalsIgnoreCase(
                request.getParameter("view")
        )) {

            request.setAttribute(
                    "doctors",
                    requestService.getDoctors()
            );

            request.getRequestDispatcher(
                    "/patient/request-appointment.jsp"
            ).forward(
                    request,
                    response
            );

        } else {

            request.setAttribute(
                    "requests",
                    requestService.getForPatient(
                            patient.getPatientId()
                    )
            );

            request.getRequestDispatcher(
                    "/patient/appointment-requests.jsp"
            ).forward(
                    request,
                    response
            );
        }
    }


    private void loadReceptionistReview(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws SQLException, ServletException, IOException {

        int requestId =
                parsePositiveInt(
                        request.getParameter("requestId"),
                        "Invalid appointment request."
                );


        AppointmentRequest appointmentRequest =
                requestService.getById(requestId);

        if (appointmentRequest == null) {

            throw new IllegalArgumentException(
                    "Appointment request not found."
            );
        }


        List<DoctorOption> doctors =
                requestService.getDoctors();

        int doctorId =
                appointmentRequest.getPreferredDoctorId();


        if (request.getParameter("doctorId") != null
                && !request.getParameter("doctorId").trim().isEmpty()) {

            doctorId =
                    parsePositiveInt(
                            request.getParameter("doctorId"),
                            "Please select a doctor."
                    );
        }


        LocalDate date =
                appointmentRequest.getRequestedDate();

        String dateParameter =
                request.getParameter("date");


        if ((dateParameter == null
                || dateParameter.trim().isEmpty())
                && request.getParameter("scheduledDate") != null) {

            dateParameter =
                    request.getParameter("scheduledDate");
        }


        if (dateParameter != null
                && !dateParameter.trim().isEmpty()) {

            date =
                    LocalDate.parse(dateParameter);
        }


        if (date.isBefore(LocalDate.now())) {

            date =
                    LocalDate.now();
        }


        List<DoctorAvailabilitySlot> slots =
                requestService.getAvailabilitySlots(
                        doctorId,
                        date,
                        appointmentRequest.getRequestedTime()
                );


        boolean requestedAvailable = false;


        if (doctorId == appointmentRequest.getPreferredDoctorId()
                && date.equals(appointmentRequest.getRequestedDate())) {

            requestedAvailable =
                    requestService.isSchedulableSlot(
                            doctorId,
                            date,
                            appointmentRequest.getRequestedTime()
                    );
        }


        request.setAttribute(
                "appointmentRequest",
                appointmentRequest
        );

        request.setAttribute(
                "doctors",
                doctors
        );

        request.setAttribute(
                "selectedDoctorId",
                doctorId
        );

        request.setAttribute(
                "selectedDate",
                date
        );

        request.setAttribute(
                "slots",
                slots
        );

        request.setAttribute(
                "requestedAvailable",
                requestedAvailable
        );


        request.getRequestDispatcher(
                "/receptionist/review-appointment-request.jsp"
        ).forward(
                request,
                response
        );
    }


    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action =
                request.getParameter("action");


        try {

            if (request.getServletPath().startsWith("/patient/")
                    && "submit".equals(action)) {

                Patient patient =
                        currentPatient(request);

                if (patient == null) {

                    throw new IllegalArgumentException(
                            "No patient profile is linked to this login."
                    );
                }


                AppointmentRequest x =
                        new AppointmentRequest();

                x.setPatientId(
                        patient.getPatientId()
                );

                x.setPreferredDoctorId(
                        Integer.parseInt(
                                request.getParameter("doctorId")
                        )
                );

                x.setRequestedDate(
                        LocalDate.parse(
                                request.getParameter("requestedDate")
                        )
                );

                x.setRequestedTime(
                        LocalTime.parse(
                                request.getParameter("requestedTime")
                        )
                );

                x.setReason(
                        request.getParameter("reason")
                );


                requestService.submit(x);


                response.sendRedirect(
                        request.getContextPath()
                        + "/patient/appointment-requests?submitted=1"
                );

                return;
            }


            if (request.getServletPath().startsWith("/receptionist/")) {

                int id =
                        parsePositiveInt(
                                request.getParameter("requestId"),
                                "Invalid appointment request."
                        );

                String notes =
                        request.getParameter("notes");


                if ("approve".equals(action)) {

                    int doctorId =
                            parsePositiveInt(
                                    request.getParameter("doctorId"),
                                    "Please select a doctor."
                            );

                    LocalDate date =
                            LocalDate.parse(
                                    request.getParameter("scheduledDate")
                            );

                    LocalTime time =
                            LocalTime.parse(
                                    request.getParameter("scheduledTime")
                            );


                    if (!requestService.approve(
                            id,
                            doctorId,
                            date,
                            time,
                            notes
                    )) {

                        throw new IllegalStateException(
                                "Appointment request could not be approved."
                        );
                    }


                    response.sendRedirect(
                            request.getContextPath()
                            + "/receptionist/appointment-requests?approved=1"
                    );

                    return;
                }


                if ("reject".equals(action)) {

                    if (!requestService.reject(
                            id,
                            notes
                    )) {

                        throw new IllegalStateException(
                                "Request was already reviewed or not found."
                        );
                    }


                    response.sendRedirect(
                            request.getContextPath()
                            + "/receptionist/appointment-requests?rejected=1"
                    );

                    return;
                }
            }


            response.sendError(
                    400,
                    "Invalid appointment request action."
            );

        } catch (IllegalArgumentException | IllegalStateException ex) {

            request.setAttribute(
                    "error",
                    ex.getMessage()
            );


            try {

                if (request.getServletPath().startsWith("/patient/")) {

                    request.setAttribute(
                            "doctors",
                            requestService.getDoctors()
                    );

                    request.getRequestDispatcher(
                            "/patient/request-appointment.jsp"
                    ).forward(
                            request,
                            response
                    );

                } else if (request.getParameter("requestId") != null) {

                    // Return to availability review so the receptionist can immediately choose another slot.
                    request.setAttribute(
                            "view",
                            "review"
                    );

                    loadReceptionistReview(
                            request,
                            response
                    );

                } else {

                    doGet(
                            request,
                            response
                    );
                }

            } catch (SQLException sqlEx) {

                throw new ServletException(
                        "Database error while reloading appointment form.",
                        sqlEx
                );
            }

        } catch (SQLException ex) {

            throw new ServletException(
                    "Database error while processing appointment request.",
                    ex
            );
        }
    }


    private int parsePositiveInt(
            String value,
            String message
    ) {

        try {

            int parsed =
                    Integer.parseInt(value);

            if (parsed <= 0) {
                throw new NumberFormatException();
            }

            return parsed;

        } catch (Exception ex) {

            throw new IllegalArgumentException(
                    message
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


        Object value =
                session.getAttribute("userId");

        if (!(value instanceof Integer)) {
            return null;
        }


        return patientService.findByUserId(
                (Integer) value
        );
    }
}