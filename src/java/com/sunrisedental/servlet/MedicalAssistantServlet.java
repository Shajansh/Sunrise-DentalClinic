package com.sunrisedental.servlet;

import com.sunrisedental.model.MedicalRecord;
import com.sunrisedental.model.MedicalRecordTreatment;
import com.sunrisedental.model.Staff;
import com.sunrisedental.service.MedicalRecordService;
import com.sunrisedental.service.MedicalRecordTreatmentService;
import com.sunrisedental.service.StaffService;
import com.sunrisedental.service.TreatmentService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet(
        name = "MedicalAssistantServlet",
        urlPatterns = {
            "/medical-assistant/dashboard",
            "/medical-assistant/reports",
            "/medical-assistant/report"
        }
)
public class MedicalAssistantServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /**
     * Database role ID for Medical Assistant.
     *
     * Existing application role mapping:
     *
     * 1 = ADMIN
     * 2 = RECEPTIONIST
     * 3 = DOCTOR
     * 4 = MEDICAL ASSISTANT
     * 5 = CASHIER
     * 6 = PATIENT
     */
    private static final int MEDICAL_ASSISTANT_ROLE_ID = 4;

    // =========================================================
    // SERVICES
    // =========================================================

    private final StaffService staffService =
            new StaffService.StaffServiceImpl();

    private final MedicalRecordService medicalRecordService =
            new MedicalRecordService.MedicalRecordServiceImpl();

    private final TreatmentService treatmentService =
            new TreatmentService.TreatmentServiceImpl();

    private final MedicalRecordTreatmentService
            medicalRecordTreatmentService =
            new MedicalRecordTreatmentService
                    .MedicalRecordTreatmentServiceImpl();

    // =========================================================
    // GET
    // =========================================================

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        System.out.println();
        System.out.println("==========================================");
        System.out.println("MEDICAL ASSISTANT SERVLET - GET");
        System.out.println("Servlet Path : " + request.getServletPath());
        System.out.println("Request URI  : " + request.getRequestURI());
        System.out.println("==========================================");

        // -----------------------------------------------------
        // AUTHENTICATION
        // -----------------------------------------------------

        HttpSession session =
                request.getSession(false);

        if (session == null) {

            System.out.println(
                    "MEDICAL ASSISTANT: SESSION IS NULL"
            );

            redirectToLogin(
                    request,
                    response
            );

            return;
        }

        // -----------------------------------------------------
        // USER ID
        // -----------------------------------------------------

        Integer userId =
                getSessionInteger(
                        session,
                        "userId"
                );

        if (userId == null || userId <= 0) {

            System.out.println(
                    "MEDICAL ASSISTANT: INVALID USER ID"
            );

            session.invalidate();

            redirectToLogin(
                    request,
                    response
            );

            return;
        }

        // -----------------------------------------------------
        // ROLE
        // -----------------------------------------------------

        if (!isMedicalAssistant(session)) {

            System.out.println(
                    "MEDICAL ASSISTANT: ACCESS DENIED"
            );

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Medical Assistant access only."
            );

            return;
        }

        System.out.println(
                "Medical Assistant User ID = " + userId
        );

        System.out.println(
                "Medical Assistant role = "
                + session.getAttribute("role")
        );

        System.out.println(
                "Medical Assistant roleId = "
                + session.getAttribute("roleId")
        );

        // -----------------------------------------------------
        // PATH
        // -----------------------------------------------------

        String path =
                request.getServletPath();

        if ("/medical-assistant/dashboard".equals(path)) {

            loadDashboard(
                    request,
                    response,
                    userId
            );

            return;
        }

        if ("/medical-assistant/reports".equals(path)) {

            loadReports(
                    request,
                    response
            );

            return;
        }

        if ("/medical-assistant/report".equals(path)) {

            loadReport(
                    request,
                    response
            );

            return;
        }

        response.sendError(
                HttpServletResponse.SC_NOT_FOUND,
                "Medical Assistant page not found."
        );
    }

    // =========================================================
    // AUTHORIZATION
    // =========================================================

    private boolean isMedicalAssistant(
            HttpSession session
    ) {

        // -----------------------------------------------------
        // FIRST CHECK ROLE ID
        // -----------------------------------------------------

        Integer roleId =
                getSessionInteger(
                        session,
                        "roleId"
                );

        if (roleId != null
                && roleId == MEDICAL_ASSISTANT_ROLE_ID) {

            return true;
        }

        // -----------------------------------------------------
        // SECOND CHECK ROLE NAME
        // -----------------------------------------------------

        Object roleObject =
                session.getAttribute("role");

        if (roleObject == null) {
            return false;
        }

        String role =
                roleObject.toString()
                        .trim()
                        .replace("-", "_")
                        .replace(" ", "_")
                        .toUpperCase();

        return "MEDICAL_ASSISTANT".equals(role)
                || "ROLE_MEDICAL_ASSISTANT".equals(role)
                || "DOCTOR_ASSISTANT".equals(role)
                || "ROLE_DOCTOR_ASSISTANT".equals(role);
    }

    // =========================================================
    // DASHBOARD
    // =========================================================

    private void loadDashboard(
            HttpServletRequest request,
            HttpServletResponse response,
            int userId
    ) throws ServletException, IOException {

        try {

            // -------------------------------------------------
            // FIND STAFF
            // -------------------------------------------------

            Staff medicalAssistant =
                    staffService.findByUserId(userId);

            if (medicalAssistant == null) {

                System.out.println(
                        "No Staff record found for userId = "
                        + userId
                );

                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Medical Assistant staff record not found."
                );

                return;
            }

            // -------------------------------------------------
            // LOAD MEDICAL RECORDS
            // -------------------------------------------------

            List<MedicalRecord> records =
                    medicalRecordService.findAll();

            if (records == null) {
                records = new java.util.ArrayList<>();
            }

            // -------------------------------------------------
            // SEND DATA TO JSP
            // -------------------------------------------------

            request.setAttribute(
                    "medicalAssistant",
                    medicalAssistant
            );

            request.setAttribute(
                    "medicalRecords",
                    records
            );

            request.setAttribute(
                    "reportCount",
                    records.size()
            );

            // -------------------------------------------------
            // DEBUG
            // -------------------------------------------------

            System.out.println(
                    "=========================================="
            );

            System.out.println(
                    "MEDICAL ASSISTANT DASHBOARD"
            );

            System.out.println(
                    "User ID = " + userId
            );

            System.out.println(
                    "Staff ID = "
                    + medicalAssistant.getStaffId()
            );

            System.out.println(
                    "Employee Number = "
                    + medicalAssistant.getEmployeeNumber()
            );

            System.out.println(
                    "Department = "
                    + medicalAssistant.getDepartment()
            );

            System.out.println(
                    "Specialization = "
                    + medicalAssistant.getSpecialization()
            );

            if (medicalAssistant.getUser() != null) {

                System.out.println(
                        "Username = "
                        + medicalAssistant
                                .getUser()
                                .getUsername()
                );

                System.out.println(
                        "Full Name = "
                        + medicalAssistant
                                .getUser()
                                .getFullName()
                );

                System.out.println(
                        "Email = "
                        + medicalAssistant
                                .getUser()
                                .getEmail()
                );

                System.out.println(
                        "Phone = "
                        + medicalAssistant
                                .getUser()
                                .getPhone()
                );
            }

            System.out.println(
                    "Medical Record Count = "
                    + records.size()
            );

            System.out.println(
                    "=========================================="
            );

            // -------------------------------------------------
            // FORWARD
            // -------------------------------------------------

            request.getRequestDispatcher(
                    "/medical-assistant/dashboard.jsp"
            ).forward(
                    request,
                    response
            );

        } catch (Exception e) {

            System.out.println(
                    "MEDICAL ASSISTANT DASHBOARD ERROR"
            );

            e.printStackTrace();

            throw new ServletException(
                    "Unable to load Medical Assistant dashboard.",
                    e
            );
        }
    }

    // =========================================================
    // REPORT LIST
    // =========================================================

    private void loadReports(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        try {

            List<MedicalRecord> records =
                    medicalRecordService.findAll();

            if (records == null) {
                records = new java.util.ArrayList<>();
            }

            request.setAttribute(
                    "medicalRecords",
                    records
            );

            java.util.List<MedicalRecord> needsActionRecords =
                    new java.util.ArrayList<>();

            java.util.List<MedicalRecord> pendingReviewRecords =
                    new java.util.ArrayList<>();

            java.util.List<MedicalRecord> approvedRecords =
                    new java.util.ArrayList<>();

            java.util.Map<Integer, Integer> treatmentCounts =
                    new java.util.HashMap<>();

            for (MedicalRecord r : records) {

                int count =
                        medicalRecordTreatmentService
                                .findByMedicalRecordId(
                                        r.getMedicalRecordId()
                                ).size();

                treatmentCounts.put(
                        r.getMedicalRecordId(),
                        count
                );

                String status =
                        r.getApprovalStatus() == null
                                ? "DRAFT"
                                : r.getApprovalStatus()
                                        .trim()
                                        .toUpperCase();

                if ("DRAFT".equals(status)
                        || "REJECTED".equals(status)) {

                    needsActionRecords.add(r);

                } else if ("PENDING".equals(status)) {

                    pendingReviewRecords.add(r);

                } else if ("APPROVED".equals(status)) {

                    approvedRecords.add(r);
                }
            }

            request.setAttribute(
                    "needsActionRecords",
                    needsActionRecords
            );

            request.setAttribute(
                    "pendingReviewRecords",
                    pendingReviewRecords
            );

            request.setAttribute(
                    "approvedRecords",
                    approvedRecords
            );

            request.setAttribute(
                    "treatmentCounts",
                    treatmentCounts
            );

            request.setAttribute(
                    "needsActionCount",
                    needsActionRecords.size()
            );

            request.setAttribute(
                    "pendingReviewCount",
                    pendingReviewRecords.size()
            );

            request.setAttribute(
                    "approvedCount",
                    approvedRecords.size()
            );

            request.setAttribute(
                    "reportCount",
                    records.size()
            );

            request.getRequestDispatcher(
                    "/medical-assistant/reports.jsp"
            ).forward(
                    request,
                    response
            );

        } catch (Exception e) {

            e.printStackTrace();

            throw new ServletException(
                    "Unable to load medical reports.",
                    e
            );
        }
    }

    // =========================================================
    // SINGLE REPORT
    // =========================================================

    private void loadReport(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        String idParameter =
                request.getParameter("id");

        if (idParameter == null
                || idParameter.trim().isEmpty()) {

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
                            idParameter.trim()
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

        try {

            MedicalRecord record =
                    medicalRecordService.findById(
                            medicalRecordId
                    );

            if (record == null) {

                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Medical record not found."
                );

                return;
            }

            List<MedicalRecordTreatment> treatments =
                    medicalRecordTreatmentService
                            .findByMedicalRecordId(
                                    medicalRecordId
                            );

            if (treatments == null) {

                treatments =
                        new java.util.ArrayList<>();
            }

            for (MedicalRecordTreatment item : treatments) {

                try {

                    item.setTreatment(
                            treatmentService.findById(
                                    item.getTreatmentId()
                            )
                    );

                } catch (Exception ignored) {
                }
            }

            request.setAttribute(
                    "medicalRecord",
                    record
            );

            request.setAttribute(
                    "medicalRecordTreatments",
                    treatments
            );

            request.setAttribute(
                    "availableTreatments",
                    treatmentService.findAll()
            );

            request.getRequestDispatcher(
                    "/medical-assistant/report.jsp"
            ).forward(
                    request,
                    response
            );

        } catch (Exception e) {

            e.printStackTrace();

            throw new ServletException(
                    "Unable to load medical report.",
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

        HttpSession session =
                request.getSession(false);

        if (session == null) {

            redirectToLogin(
                    request,
                    response
            );

            return;
        }

        if (!isMedicalAssistant(session)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Medical Assistant access only."
            );

            return;
        }

        String action =
                request.getParameter("action");

        if (action == null) {
            action = "";
        }

        action =
                action.trim().toLowerCase();

        System.out.println(
                "Medical Assistant POST action = "
                + action
        );

        switch (action) {

            case "save":

                saveMedicalRecord(
                        request,
                        response
                );

                break;

            case "update":

                updateMedicalRecord(
                        request,
                        response
                );

                break;

            case "add-treatment":

                saveTreatment(
                        request,
                        response
                );

                break;

            case "update-treatment":

                updateTreatment(
                        request,
                        response
                );

                break;

            case "submit":

                submitToDoctor(
                        request,
                        response
                );

                break;

            case "delete-treatment":

                deleteTreatment(
                        request,
                        response
                );

                break;

            default:

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Unknown Medical Assistant action."
                );
        }
    }

    // =========================================================
    // SAVE MEDICAL RECORD
    // =========================================================

    private void saveMedicalRecord(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        try {

            MedicalRecord record =
                    new MedicalRecord();

            record.setAppointmentId(
                    parsePositiveInt(
                            request,
                            "appointmentId"
                    )
            );

            record.setPatientId(
                    parsePositiveInt(
                            request,
                            "patientId"
                    )
            );

            record.setDoctorId(
                    parsePositiveInt(
                            request,
                            "doctorId"
                    )
            );

            record.setDiagnosis(
                    clean(
                            request.getParameter("diagnosis")
                    )
            );

            record.setSymptoms(
                    clean(
                            request.getParameter("symptoms")
                    )
            );

            record.setClinicalNotes(
                    clean(
                            request.getParameter(
                                    "clinicalNotes"
                            )
                    )
            );

            record.setTreatmentPlan(
                    clean(
                            request.getParameter(
                                    "treatmentPlan"
                            )
                    )
            );

            boolean saved =
                    medicalRecordService.save(
                            record
                    );

            if (!saved) {

                throw new ServletException(
                        "Medical record could not be saved."
                );
            }

            response.sendRedirect(
                    request.getContextPath()
                    + "/medical-assistant/reports"
            );

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (Exception e) {

            throw new ServletException(
                    "Unable to save medical record.",
                    e
            );
        }
    }

    // =========================================================
    // UPDATE MEDICAL RECORD
    // =========================================================

    private void updateMedicalRecord(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        try {

            MedicalRecord record =
                    new MedicalRecord();

            record.setMedicalRecordId(
                    parsePositiveInt(
                            request,
                            "medicalRecordId"
                    )
            );

            record.setAppointmentId(
                    parsePositiveInt(
                            request,
                            "appointmentId"
                    )
            );

            record.setPatientId(
                    parsePositiveInt(
                            request,
                            "patientId"
                    )
            );

            record.setDoctorId(
                    parsePositiveInt(
                            request,
                            "doctorId"
                    )
            );

            record.setDiagnosis(
                    clean(
                            request.getParameter("diagnosis")
                    )
            );

            record.setSymptoms(
                    clean(
                            request.getParameter("symptoms")
                    )
            );

            record.setClinicalNotes(
                    clean(
                            request.getParameter(
                                    "clinicalNotes"
                            )
                    )
            );

            record.setTreatmentPlan(
                    clean(
                            request.getParameter(
                                    "treatmentPlan"
                            )
                    )
            );

            boolean updated =
                    medicalRecordService.update(
                            record
                    );

            if (!updated) {

                throw new ServletException(
                        "Medical record could not be updated."
                );
            }

            response.sendRedirect(
                    request.getContextPath()
                    + "/medical-assistant/report?id="
                    + record.getMedicalRecordId()
            );

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (Exception e) {

            throw new ServletException(
                    "Unable to update medical record.",
                    e
            );
        }
    }

    // =========================================================
    // SAVE TREATMENT
    // =========================================================

    private void saveTreatment(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        try {

            MedicalRecordTreatment item =
                    new MedicalRecordTreatment();

            item.setMedicalRecordId(
                    parsePositiveInt(
                            request,
                            "medicalRecordId"
                    )
            );

            item.setTreatmentId(
                    parsePositiveInt(
                            request,
                            "treatmentId"
                    )
            );

            item.setQuantity(
                    parsePositiveInt(
                            request,
                            "quantity"
                    )
            );

            item.setUnitPrice(
                    parseDecimal(
                            request,
                            "unitPrice"
                    )
            );

            item.setNotes(
                    clean(
                            request.getParameter("notes")
                    )
            );

            boolean saved =
                    medicalRecordTreatmentService.save(
                            item
                    );

            if (!saved) {

                throw new ServletException(
                        "Treatment could not be added."
                );
            }

            response.sendRedirect(
                    request.getContextPath()
                    + "/medical-assistant/report?id="
                    + item.getMedicalRecordId()
            );

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (Exception e) {

            throw new ServletException(
                    "Unable to add treatment.",
                    e
            );
        }
    }

    // =========================================================
    // UPDATE TREATMENT
    // =========================================================

    private void updateTreatment(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        try {

            MedicalRecordTreatment item =
                    new MedicalRecordTreatment();

            item.setRecordTreatmentId(
                    parsePositiveInt(
                            request,
                            "recordTreatmentId"
                    )
            );

            item.setMedicalRecordId(
                    parsePositiveInt(
                            request,
                            "medicalRecordId"
                    )
            );

            item.setTreatmentId(
                    parsePositiveInt(
                            request,
                            "treatmentId"
                    )
            );

            item.setQuantity(
                    parsePositiveInt(
                            request,
                            "quantity"
                    )
            );

            item.setUnitPrice(
                    parseDecimal(
                            request,
                            "unitPrice"
                    )
            );

            item.setNotes(
                    clean(
                            request.getParameter("notes")
                    )
            );

            boolean updated =
                    medicalRecordTreatmentService.update(
                            item
                    );

            if (!updated) {

                throw new ServletException(
                        "Treatment could not be updated."
                );
            }

            response.sendRedirect(
                    request.getContextPath()
                    + "/medical-assistant/report?id="
                    + item.getMedicalRecordId()
            );

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (Exception e) {

            throw new ServletException(
                    "Unable to update treatment.",
                    e
            );
        }
    }

    // =========================================================
    // DELETE TREATMENT
    // =========================================================

    private void deleteTreatment(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        try {

            int recordTreatmentId =
                    parsePositiveInt(
                            request,
                            "recordTreatmentId"
                    );

            int medicalRecordId =
                    parsePositiveInt(
                            request,
                            "medicalRecordId"
                    );

            boolean deleted =
                    medicalRecordTreatmentService.delete(
                            recordTreatmentId
                    );

            if (!deleted) {

                throw new ServletException(
                        "Treatment could not be deleted."
                );
            }

            response.sendRedirect(
                    request.getContextPath()
                    + "/medical-assistant/report?id="
                    + medicalRecordId
            );

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (Exception e) {

            throw new ServletException(
                    "Unable to delete treatment.",
                    e
            );
        }
    }


    private void submitToDoctor(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        try {

            int id =
                    parsePositiveInt(
                            request,
                            "medicalRecordId"
                    );

            MedicalRecord r =
                    medicalRecordService.findById(id);

            if (r == null) {

                response.sendError(
                        404,
                        "Medical record not found."
                );

                return;
            }

            if (!"DRAFT".equalsIgnoreCase(r.getApprovalStatus())
                    && !"REJECTED".equalsIgnoreCase(
                            r.getApprovalStatus()
                    )) {

                response.sendError(
                        400,
                        "Only draft or rejected records can be submitted."
                );

                return;
            }

            if (!medicalRecordService.updateApprovalStatus(
                    id,
                    "PENDING",
                    null
            )) {

                throw new ServletException(
                        "Could not submit medical record."
                );
            }

            response.sendRedirect(
                    request.getContextPath()
                    + "/medical-assistant/report?id="
                    + id
            );

        } catch (Exception e) {

            if (e instanceof ServletException) {
                throw (ServletException) e;
            }

            throw new ServletException(
                    "Unable to submit medical record.",
                    e
            );
        }
    }

    // =========================================================
    // HELPER - SESSION INTEGER
    // =========================================================

    private Integer getSessionInteger(
            HttpSession session,
            String attributeName
    ) {

        Object value =
                session.getAttribute(attributeName);

        if (value == null) {
            return null;
        }

        if (value instanceof Integer) {
            return (Integer) value;
        }

        try {

            return Integer.parseInt(
                    value.toString().trim()
            );

        } catch (NumberFormatException e) {

            return null;
        }
    }

    // =========================================================
    // HELPER - POSITIVE INTEGER
    // =========================================================

    private int parsePositiveInt(
            HttpServletRequest request,
            String parameterName
    ) {

        String value =
                request.getParameter(parameterName);

        if (value == null
                || value.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    parameterName
                    + " is required."
            );
        }

        try {

            int number =
                    Integer.parseInt(
                            value.trim()
                    );

            if (number <= 0) {

                throw new IllegalArgumentException(
                        parameterName
                        + " must be greater than zero."
                );
            }

            return number;

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Invalid " + parameterName + "."
            );
        }
    }

    // =========================================================
    // HELPER - DECIMAL
    // =========================================================

    private BigDecimal parseDecimal(
            HttpServletRequest request,
            String parameterName
    ) {

        String value =
                request.getParameter(parameterName);

        if (value == null
                || value.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    parameterName
                    + " is required."
            );
        }

        try {

            BigDecimal decimal =
                    new BigDecimal(
                            value.trim()
                    );

            if (decimal.compareTo(BigDecimal.ZERO) < 0) {

                throw new IllegalArgumentException(
                        parameterName
                        + " cannot be negative."
                );
            }

            return decimal;

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Invalid " + parameterName + "."
            );
        }
    }

    // =========================================================
    // HELPER - CLEAN STRING
    // =========================================================

    private String clean(
            String value
    ) {

        if (value == null) {
            return null;
        }

        value = value.trim();

        return value.isEmpty()
                ? null
                : value;
    }

    // =========================================================
    // HELPER - LOGIN REDIRECT
    // =========================================================

    private void redirectToLogin(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.sendRedirect(
                request.getContextPath()
                + "/login.jsp"
        );
    }
}