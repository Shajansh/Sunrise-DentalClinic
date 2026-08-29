package com.sunrisedental.servlet;

import com.sunrisedental.model.Patient;
import com.sunrisedental.model.User;
import com.sunrisedental.service.PatientService;
import com.sunrisedental.dao.UserDAO;
import com.sunrisedental.dao.NotificationDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@WebServlet(
        urlPatterns = {
            "/receptionist/patients",
            "/receptionist/patient-management"
        }
)
public class PatientServlet extends HttpServlet {

    private PatientService.PatientServiceImpl patientService;
    private UserDAO userDAO;
    private NotificationDAO notificationDAO;


    @Override
    public void init() {

        patientService =
                new PatientService.PatientServiceImpl();

        userDAO =
                new UserDAO.UserDAOImpl();

        notificationDAO =
                new NotificationDAO();
    }


    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        String servletPath =
                request.getServletPath();

        String action =
                request.getParameter("action");


        try {

            if ("/receptionist/patient-management".equals(servletPath)
                    || "new".equalsIgnoreCase(action)
                    || "create".equalsIgnoreCase(action)) {

                request.getRequestDispatcher(
                        "/receptionist/patient-form.jsp"
                ).forward(
                        request,
                        response
                );

                return;
            }


            if ("view".equalsIgnoreCase(action)) {

                int patientId =
                        parsePositiveInt(
                                request.getParameter("id"),
                                "Invalid patient ID."
                        );

                Patient patient =
                        patientService.findById(
                                patientId
                        );

                if (patient == null) {

                    response.sendError(
                            HttpServletResponse.SC_NOT_FOUND,
                            "Patient not found."
                    );

                    return;
                }


                request.setAttribute(
                        "patient",
                        patient
                );

                request.getRequestDispatcher(
                        "/receptionist/patient-view.jsp"
                ).forward(
                        request,
                        response
                );

                return;
            }


            String search =
                    request.getParameter("search");

            List<Patient> patients =
                    (search == null || search.trim().isEmpty())
                            ? patientService.findAll()
                            : patientService.search(search);


            request.setAttribute(
                    "patients",
                    patients
            );

            request.setAttribute(
                    "search",
                    search == null
                            ? ""
                            : search.trim()
            );

            request.getRequestDispatcher(
                    "/receptionist/patients.jsp"
            ).forward(
                    request,
                    response
            );


        } catch (IllegalArgumentException ex) {

            request.setAttribute(
                    "error",
                    ex.getMessage()
            );

            request.getRequestDispatcher(
                    "/receptionist/patients.jsp"
            ).forward(
                    request,
                    response
            );

        } catch (SQLException ex) {

            throw new ServletException(
                    "Database error while loading patient information.",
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

        String action =
                request.getParameter("action");


        if (!"create".equalsIgnoreCase(action)) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid patient action."
            );

            return;
        }


        User user =
                new User();

        Patient patient =
                new Patient();


        user.setFullName(
                request.getParameter("fullName")
        );

        user.setEmail(
                request.getParameter("email")
        );

        user.setPhone(
                request.getParameter("phone")
        );


        if (clean(user.getFullName()) == null
                || clean(user.getPhone()) == null) {

            forwardFormWithError(
                    request,
                    response,
                    "Full name and phone number are required."
            );

            return;
        }


        String username =
                clean(
                        request.getParameter("username")
                );

        String password =
                clean(
                        request.getParameter("password")
                );


        try {

            if (username == null) {

                username =
                        generateUniqueUsername(
                                user.getPhone()
                        );
            }

        } catch (SQLException ex) {

            throw new ServletException(
                    "Database error while generating patient username.",
                    ex
            );
        }


        if (password == null) {

            password =
                    generateTemporaryPassword(
                            user.getPhone()
                    );
        }


        user.setUsername(
                username
        );

        user.setPassword(
                password
        );


        patient.setGender(
                request.getParameter("gender")
        );

        patient.setAddress(
                request.getParameter("address")
        );

        patient.setEmergencyContactName(
                request.getParameter("emergencyContact")
        );

        patient.setEmergencyContactPhone(
                request.getParameter("emergencyPhone")
        );


        String dob =
                request.getParameter("dateOfBirth");

        if (dob != null
                && !dob.trim().isEmpty()) {

            try {

                patient.setDateOfBirth(
                        LocalDate.parse(dob)
                );

            } catch (DateTimeParseException ex) {

                forwardFormWithError(
                        request,
                        response,
                        "Invalid date of birth."
                );

                return;
            }
        }


        try {

            Patient created =
                    patientService.registerPatient(
                            user,
                            patient
                    );


            try {

                notificationDAO.createForUser(
                        created.getUserId(),
                        "Welcome to Sunrise Dental Clinic",
                        "Your patient profile "
                        + created.getPatientNumber()
                        + " has been created. You can now login and view appointments, medical records and bills.",
                        "ACCOUNT"
                );

            } catch (SQLException ignored) {

                // Registration must not fail just because a notification could not be written.
            }


            request.setAttribute(
                    "createdPatient",
                    created
            );

            request.setAttribute(
                    "temporaryUsername",
                    username
            );

            request.setAttribute(
                    "temporaryPassword",
                    password
            );

            request.getRequestDispatcher(
                    "/receptionist/patient-created.jsp"
            ).forward(
                    request,
                    response
            );


        } catch (IllegalArgumentException ex) {

            forwardFormWithError(
                    request,
                    response,
                    ex.getMessage()
            );

        } catch (SQLException ex) {

            String message =
                    ex.getMessage() == null
                            ? ""
                            : ex.getMessage().toLowerCase();


            if (ex.getErrorCode() == 1062
                    || message.contains("duplicate")) {

                forwardFormWithError(
                        request,
                        response,
                        "Username already exists. Please choose another username."
                );

            } else {

                throw new ServletException(
                        "Database error while creating patient.",
                        ex
                );
            }
        }
    }


    private void forwardFormWithError(
            HttpServletRequest request,
            HttpServletResponse response,
            String message
    ) throws ServletException, IOException {

        request.setAttribute(
                "error",
                message
        );

        request.getRequestDispatcher(
                "/receptionist/patient-form.jsp"
        ).forward(
                request,
                response
        );
    }


    private String clean(
            String value
    ) {

        return value == null
                || value.trim().isEmpty()
                ? null
                : value.trim();
    }


    private String generateUniqueUsername(
            String phone
    ) throws SQLException {

        String digits =
                phone == null
                        ? ""
                        : phone.replaceAll("\\D", "");

        String suffix =
                digits.length() >= 4
                        ? digits.substring(
                                digits.length() - 4
                        )
                        : String.valueOf(
                                System.currentTimeMillis() % 10000
                        );

        String base =
                "patient" + suffix;

        String candidate =
                base;

        int n = 1;


        while (userDAO.findByUsername(candidate) != null) {

            candidate =
                    base + n++;
        }


        return candidate;
    }


    private String generateTemporaryPassword(
            String phone
    ) {

        String digits =
                phone == null
                        ? ""
                        : phone.replaceAll("\\D", "");

        String suffix =
                digits.length() >= 4
                        ? digits.substring(
                                digits.length() - 4
                        )
                        : String.valueOf(
                                System.currentTimeMillis() % 10000
                        );

        return "Sun@" + suffix;
    }


    private int parsePositiveInt(
            String value,
            String message
    ) {

        try {

            int result =
                    Integer.parseInt(value);

            if (result <= 0) {
                throw new NumberFormatException();
            }

            return result;

        } catch (Exception ex) {

            throw new IllegalArgumentException(
                    message
            );
        }
    }
}