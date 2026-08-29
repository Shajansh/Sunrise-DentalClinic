/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sunrisedental.servlet;

import com.sunrisedental.model.Doctor;
import com.sunrisedental.model.MedicalRecord;
import com.sunrisedental.model.Patient;
import com.sunrisedental.service.DoctorService;
import com.sunrisedental.service.MedicalRecordService;
import com.sunrisedental.service.PatientService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/MedicalRecordServlet")
public class MedicalRecordServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private MedicalRecordService medicalRecordService;
    private DoctorService doctorService;
    private PatientService patientService;

    @Override
    public void init() throws ServletException {

        medicalRecordService =
                new MedicalRecordService.MedicalRecordServiceImpl();

        doctorService =
                new DoctorService.DoctorServiceImpl();

        patientService =
                new PatientService.PatientServiceImpl();
    }

    // =========================================================
    // GET
    // =========================================================

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String action =
                request.getParameter("action");

        if (action == null
                || action.trim().isEmpty()) {

            action = "list";
        }

        try {

            switch (action) {

                case "list":
                    listRecords(request, response);
                    break;

                case "view":
                    viewRecord(request, response);
                    break;

                case "create":
                    showCreateForm(request, response);
                    break;

                default:

                    response.sendError(
                            HttpServletResponse.SC_BAD_REQUEST,
                            "Invalid medical record action."
                    );

                    break;
            }

        } catch (SQLException e) {

            e.printStackTrace();

            request.setAttribute(
                    "errorMessage",
                    "Database error: " + e.getMessage()
            );

            request.getRequestDispatcher(
                    "/error.jsp"
            ).forward(
                    request,
                    response
            );
        }
    }

    // =========================================================
    // POST
    // =========================================================

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String action =
                request.getParameter("action");

        if ("create".equalsIgnoreCase(action)) {

            try {

                createRecord(
                        request,
                        response
                );

            } catch (SQLException e) {

                e.printStackTrace();

                request.setAttribute(
                        "errorMessage",
                        "Database error: "
                        + e.getMessage()
                );

                request.getRequestDispatcher(
                        "/error.jsp"
                ).forward(
                        request,
                        response
                );
            }

        } else {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid POST action."
            );
        }
    }

    // =========================================================
    // SHOW CREATE FORM
    // =========================================================

    private void showCreateForm(
            HttpServletRequest request,
            HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        HttpSession session =
                request.getSession(false);

        if (session == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp"
            );

            return;
        }

        Object roleObject =
                session.getAttribute("role");

        if (roleObject == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp"
            );

            return;
        }

        String role =
                roleObject.toString();

        /*
         * Medical Assistant, Doctor and Admin
         * are allowed to access this page.
         */

        if (!"MEDICAL_ASSISTANT".equalsIgnoreCase(role)
                && !"DOCTOR".equalsIgnoreCase(role)
                && !"ADMIN".equalsIgnoreCase(role)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "You are not authorized to create medical records."
            );

            return;
        }

        // -----------------------------------------------------
        // LOAD PATIENTS
        // -----------------------------------------------------

        List<Patient> patients =
                patientService.findAll();

        request.setAttribute(
                "patients",
                patients
        );

        // -----------------------------------------------------
        // LOAD DOCTORS
        // -----------------------------------------------------

        List<Doctor> doctors =
                doctorService.getAllDoctors();

        request.setAttribute(
                "doctors",
                doctors
        );

        // -----------------------------------------------------
        // OPEN JSP
        // -----------------------------------------------------

        request.getRequestDispatcher(
                "/medical-assistant/create-medical-record.jsp"
        ).forward(
                request,
                response
        );
    }

    // =========================================================
    // CREATE MEDICAL RECORD
    // =========================================================

    private void createRecord(
            HttpServletRequest request,
            HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        HttpSession session =
                request.getSession(false);

        if (session == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp"
            );

            return;
        }

        Object roleObject =
                session.getAttribute("role");

        if (roleObject == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp"
            );

            return;
        }

        String role =
                roleObject.toString();

        if (!"MEDICAL_ASSISTANT".equalsIgnoreCase(role)
                && !"DOCTOR".equalsIgnoreCase(role)
                && !"ADMIN".equalsIgnoreCase(role)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "You are not authorized to create medical records."
            );

            return;
        }

        // -----------------------------------------------------
        // FORM VALUES
        // -----------------------------------------------------

        String appointmentIdParam =
                request.getParameter("appointment_id");

        String patientIdParam =
                request.getParameter("patient_id");

        String doctorIdParam =
                request.getParameter("doctor_id");

        String diagnosis =
                request.getParameter("diagnosis");

        String symptoms =
                request.getParameter("symptoms");

        String clinicalNotes =
                request.getParameter("clinical_notes");

        String treatmentPlan =
                request.getParameter("treatment_plan");

        // -----------------------------------------------------
        // REQUIRED VALUES
        // -----------------------------------------------------

        if (appointmentIdParam == null
                || patientIdParam == null
                || doctorIdParam == null
                || appointmentIdParam.trim().isEmpty()
                || patientIdParam.trim().isEmpty()
                || doctorIdParam.trim().isEmpty()) {

            request.setAttribute(
                    "errorMessage",
                    "Appointment, patient and doctor are required."
            );

            showCreateForm(
                    request,
                    response
            );

            return;
        }

        int appointmentId;
        int patientId;
        int doctorId;

        try {

            appointmentId =
                    Integer.parseInt(
                            appointmentIdParam
                    );

            patientId =
                    Integer.parseInt(
                            patientIdParam
                    );

            doctorId =
                    Integer.parseInt(
                            doctorIdParam
                    );

        } catch (NumberFormatException e) {

            request.setAttribute(
                    "errorMessage",
                    "Invalid appointment, patient or doctor ID."
            );

            showCreateForm(
                    request,
                    response
            );

            return;
        }

        // -----------------------------------------------------
        // VALIDATE IDs
        // -----------------------------------------------------

        if (appointmentId <= 0
                || patientId <= 0
                || doctorId <= 0) {

            request.setAttribute(
                    "errorMessage",
                    "Invalid appointment, patient or doctor ID."
            );

            showCreateForm(
                    request,
                    response
            );

            return;
        }

        // -----------------------------------------------------
        // CREATE MEDICAL RECORD OBJECT
        // -----------------------------------------------------

        MedicalRecord record =
                new MedicalRecord();

        record.setAppointmentId(
                appointmentId
        );

        record.setPatientId(
                patientId
        );

        record.setDoctorId(
                doctorId
        );

        record.setDiagnosis(
                diagnosis
        );

        record.setSymptoms(
                symptoms
        );

        record.setClinicalNotes(
                clinicalNotes
        );

        record.setTreatmentPlan(
                treatmentPlan
        );

        // -----------------------------------------------------
        // SAVE
        // -----------------------------------------------------

        boolean saved =
                medicalRecordService.save(
                        record
                );

        // -----------------------------------------------------
        // CHECK SAVE RESULT
        // -----------------------------------------------------

        if (!saved) {

            request.setAttribute(
                    "errorMessage",
                    "Medical record could not be saved."
            );

            showCreateForm(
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
                + "/MedicalRecordServlet?action=list&success=created"
        );
    }

    // =========================================================
    // VIEW ONE MEDICAL RECORD
    // =========================================================

    private void viewRecord(
            HttpServletRequest request,
            HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        String idParam =
                request.getParameter(
                        "medical_record_id"
                );

        if (idParam == null
                || idParam.trim().isEmpty()) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Medical record ID is required."
            );

            return;
        }

        int medicalRecordId;

        try {

            medicalRecordId =
                    Integer.parseInt(
                            idParam
                    );

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid medical record ID."
            );

            return;
        }

        if (medicalRecordId <= 0) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid medical record ID."
            );

            return;
        }

        MedicalRecord record =
                medicalRecordService.findById(
                        medicalRecordId
                );

        if (record == null) {

            request.setAttribute(
                    "errorMessage",
                    "Medical record not found."
            );

            request.getRequestDispatcher(
                    "/error.jsp"
            ).forward(
                    request,
                    response
            );

            return;
        }

        request.setAttribute(
                "medicalRecord",
                record
        );

        request.getRequestDispatcher(
                "/doctor/medical-record-view.jsp"
        ).forward(
                request,
                response
        );
    }

    // =========================================================
    // LIST MEDICAL RECORDS
    // =========================================================

    private void listRecords(
            HttpServletRequest request,
            HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        List<MedicalRecord> records =
                medicalRecordService.findAll();

        request.setAttribute(
                "medicalRecords",
                records
        );

        request.getRequestDispatcher(
                "/doctor/medical-records.jsp"
        ).forward(
                request,
                response
        );
    }
}