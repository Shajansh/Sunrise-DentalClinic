package com.sunrisedental.servlet;

import com.sunrisedental.model.Appointment;
import com.sunrisedental.model.MedicalRecord;
import com.sunrisedental.service.AppointmentService;
import com.sunrisedental.service.MedicalRecordService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet(
        urlPatterns = {
            "/medical-assistant/appointments",
            "/medical-assistant/create-medical-record"
        }
)
public class MedicalAssistantClinicalServlet extends HttpServlet {

    private final AppointmentService appointmentService =
            new AppointmentService.AppointmentServiceImpl();

    private final MedicalRecordService medicalRecordService =
            new MedicalRecordService.MedicalRecordServiceImpl();


    private boolean allowed(
            HttpSession s
    ) {

        if (s == null) {
            return false;
        }

        Object r =
                s.getAttribute("role");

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

        HttpSession s =
                req.getSession(false);

        if (!allowed(s)) {

            resp.sendError(
                    403,
                    "Medical Assistant access only."
            );

            return;
        }


        try {

            if ("/medical-assistant/appointments".equals(
                    req.getServletPath()
            )) {

                List<Appointment> list =
                        appointmentService.getAllAppointments();

                req.setAttribute(
                        "appointments",
                        list
                );

                req.getRequestDispatcher(
                        "/medical-assistant/appointments.jsp"
                ).forward(
                        req,
                        resp
                );

                return;
            }


            int id =
                    Integer.parseInt(
                            req.getParameter("appointmentId")
                    );

            Appointment a =
                    appointmentService.getAppointmentById(
                            id
                    );

            if (a == null) {

                resp.sendError(
                        404,
                        "Appointment not found."
                );

                return;
            }


            MedicalRecord existing =
                    medicalRecordService.findByAppointmentId(
                            id
                    );

            if (existing != null) {

                resp.sendRedirect(
                        req.getContextPath()
                        + "/medical-assistant/report?id="
                        + existing.getMedicalRecordId()
                );

                return;
            }


            req.setAttribute(
                    "appointment",
                    a
            );

            req.getRequestDispatcher(
                    "/medical-assistant/create-medical-record.jsp"
            ).forward(
                    req,
                    resp
            );

        } catch (NumberFormatException e) {

            resp.sendError(
                    400,
                    "Valid appointment ID is required."
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Database error while loading clinical workflow.",
                    e
            );
        }
    }


    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws ServletException, IOException {

        HttpSession s =
                req.getSession(false);

        if (!allowed(s)) {

            resp.sendError(
                    403,
                    "Medical Assistant access only."
            );

            return;
        }


        try {

            int appointmentId =
                    Integer.parseInt(
                            req.getParameter("appointmentId")
                    );

            Appointment a =
                    appointmentService.getAppointmentById(
                            appointmentId
                    );

            if (a == null) {

                resp.sendError(
                        404,
                        "Appointment not found."
                );

                return;
            }


            if (medicalRecordService.findByAppointmentId(
                    appointmentId
            ) != null) {

                resp.sendError(
                        409,
                        "A medical record already exists for this appointment."
                );

                return;
            }


            MedicalRecord r =
                    new MedicalRecord();

            r.setAppointmentId(
                    a.getAppointmentId()
            );

            r.setPatientId(
                    a.getPatientId()
            );

            r.setDoctorId(
                    a.getDoctorId()
            );

            r.setDiagnosis(
                    clean(
                            req.getParameter("diagnosis")
                    )
            );

            r.setSymptoms(
                    clean(
                            req.getParameter("symptoms")
                    )
            );

            r.setClinicalNotes(
                    clean(
                            req.getParameter("clinicalNotes")
                    )
            );

            r.setTreatmentPlan(
                    clean(
                            req.getParameter("treatmentPlan")
                    )
            );

            r.setApprovalStatus(
                    "DRAFT"
            );


            if (!medicalRecordService.save(r)) {

                throw new ServletException(
                        "Medical record could not be saved."
                );
            }


            resp.sendRedirect(
                    req.getContextPath()
                    + "/medical-assistant/report?id="
                    + r.getMedicalRecordId()
            );

        } catch (NumberFormatException e) {

            resp.sendError(
                    400,
                    "Invalid appointment ID."
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Database error while saving medical record.",
                    e
            );
        }
    }


    private String clean(
            String v
    ) {

        if (v == null) {
            return null;
        }

        v = v.trim();

        return v.isEmpty()
                ? null
                : v;
    }
}