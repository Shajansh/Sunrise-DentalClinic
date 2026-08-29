package com.sunrisedental.servlet;

import com.sunrisedental.model.Patient;
import com.sunrisedental.service.PatientService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet(
        urlPatterns = {
            "/medical-assistant/patients",
            "/medical-assistant/patient-view"
        }
)
public class MedicalAssistantPatientServlet extends HttpServlet {

    private final PatientService.PatientServiceImpl patientService =
            new PatientService.PatientServiceImpl();


    private boolean allowed(
            HttpSession s
    ) {

        Object r =
                s == null
                        ? null
                        : s.getAttribute("role");

        return r != null
                && "MEDICAL_ASSISTANT".equalsIgnoreCase(
                        r.toString().replace(' ', '_')
                );
    }


    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws ServletException, IOException {

        if (!allowed(
                req.getSession(false)
        )) {

            resp.sendError(
                    403,
                    "Medical Assistant access only."
            );

            return;
        }


        try {

            if ("/medical-assistant/patient-view".equals(
                    req.getServletPath()
            )) {

                int id =
                        Integer.parseInt(
                                req.getParameter("patientId")
                        );

                Patient p =
                        patientService.findById(
                                id
                        );

                if (p == null) {

                    resp.sendError(
                            404,
                            "Patient not found."
                    );

                    return;
                }


                req.setAttribute(
                        "patient",
                        p
                );

                req.getRequestDispatcher(
                        "/medical-assistant/patient-view.jsp"
                ).forward(
                        req,
                        resp
                );

                return;
            }


            String q =
                    req.getParameter("search");


            req.setAttribute(
                    "patients",
                    q == null || q.trim().isEmpty()
                            ? patientService.findAll()
                            : patientService.search(q)
            );


            req.getRequestDispatcher(
                    "/medical-assistant/patients.jsp"
            ).forward(
                    req,
                    resp
            );


        } catch (NumberFormatException e) {

            resp.sendError(
                    400,
                    "Invalid patient ID."
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to load patients.",
                    e
            );
        }
    }
}