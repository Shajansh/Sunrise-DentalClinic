package com.sunrisedental.servlet;

import com.sunrisedental.pattern.DatabaseConnection;
import com.sunrisedental.dao.NotificationDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(
        name = "DoctorMedicalRecordServlet",
        urlPatterns = {
            "/doctor/medical-records",
            "/doctor/medical-record",
            "/doctor/medical-record/approve",
            "/doctor/medical-record/reject"
        }
)
public class DoctorMedicalRecordServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final NotificationDAO notificationDAO =
            new NotificationDAO();


    // =========================================================
    // GET
    // =========================================================

    @Override
    protected void doGet(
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


        Integer doctorId =
                resolveDoctorStaffId(
                        getSessionInteger(
                                session,
                                "userId"
                        )
                );

        if (doctorId == null || doctorId <= 0) {

            session.invalidate();

            redirectToLogin(
                    request,
                    response
            );

            return;
        }


        if (!isDoctor(session)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Doctor access only."
            );

            return;
        }


        String path =
                request.getServletPath();


        if ("/doctor/medical-records".equals(path)) {

            showMedicalRecords(
                    request,
                    response,
                    doctorId
            );

            return;
        }


        if ("/doctor/medical-record".equals(path)) {

            showMedicalRecord(
                    request,
                    response,
                    doctorId
            );

            return;
        }


        response.sendError(
                HttpServletResponse.SC_NOT_FOUND,
                "Medical record page not found."
        );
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


        Integer doctorId =
                resolveDoctorStaffId(
                        getSessionInteger(
                                session,
                                "userId"
                        )
                );

        if (doctorId == null || doctorId <= 0) {

            session.invalidate();

            redirectToLogin(
                    request,
                    response
            );

            return;
        }


        if (!isDoctor(session)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Doctor access only."
            );

            return;
        }


        String action =
                clean(
                        request.getParameter("action")
                );

        if (action == null) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Action is required."
            );

            return;
        }


        if ("approve".equalsIgnoreCase(action)) {

            approveRecord(
                    request,
                    response,
                    doctorId
            );

            return;
        }


        if ("reject".equalsIgnoreCase(action)) {

            rejectRecord(
                    request,
                    response,
                    doctorId
            );

            return;
        }


        response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Unknown action."
        );
    }


    // =========================================================
    // SHOW ALL RECORDS
    // =========================================================

    private void showMedicalRecords(
            HttpServletRequest request,
            HttpServletResponse response,
            int doctorId
    ) throws ServletException, IOException {

        try {

            List<Map<String, Object>> records =
                    findDoctorRecords(
                            doctorId,
                            false
                    );

            List<Map<String, Object>> pendingRecords =
                    findDoctorRecords(
                            doctorId,
                            true
                    );


            request.setAttribute(
                    "medicalRecords",
                    records
            );

            request.setAttribute(
                    "pendingRecords",
                    pendingRecords
            );

            request.setAttribute(
                    "recordCount",
                    records.size()
            );

            request.setAttribute(
                    "pendingCount",
                    pendingRecords.size()
            );


            request.getRequestDispatcher(
                    "/doctor/medical-records.jsp"
            ).forward(
                    request,
                    response
            );

        } catch (SQLException e) {

            e.printStackTrace();

            throw new ServletException(
                    "Unable to load medical records.",
                    e
            );
        }
    }


    // =========================================================
    // SHOW ONE RECORD
    // =========================================================

    private void showMedicalRecord(
            HttpServletRequest request,
            HttpServletResponse response,
            int doctorId
    ) throws ServletException, IOException {

        String value =
                request.getParameter("id");

        if (value == null
                || value.trim().isEmpty()) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Medical record ID is required."
            );

            return;
        }


        int recordId;

        try {

            recordId =
                    Integer.parseInt(
                            value.trim()
                    );

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid medical record ID."
            );

            return;
        }


        try {

            Map<String, Object> record =
                    findDoctorRecordById(
                            recordId,
                            doctorId
                    );

            if (record == null) {

                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Medical record not found."
                );

                return;
            }


            request.setAttribute(
                    "medicalRecord",
                    record
            );

            request.setAttribute(
                    "treatmentItems",
                    findTreatmentItems(recordId)
            );


            request.getRequestDispatcher(
                    "/doctor/medical-record-view.jsp"
            ).forward(
                    request,
                    response
            );

        } catch (SQLException e) {

            e.printStackTrace();

            throw new ServletException(
                    "Unable to load medical record.",
                    e
            );
        }
    }


    // =========================================================
    // APPROVE
    // =========================================================

    private void approveRecord(
            HttpServletRequest request,
            HttpServletResponse response,
            int doctorId
    ) throws ServletException, IOException {

        int recordId;

        try {

            recordId =
                    parsePositiveInt(
                            request,
                            "medicalRecordId"
                    );

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

            return;
        }


        String doctorComment =
                clean(
                        request.getParameter("doctorComment")
                );


        try {

            Map<String, Object> record =
                    findDoctorRecordById(
                            recordId,
                            doctorId
                    );

            if (record == null) {

                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Medical record not found."
                );

                return;
            }


            String status =
                    String.valueOf(
                            record.get("approvalStatus")
                    );

            if (!"PENDING".equalsIgnoreCase(status)) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Only pending records can be approved."
                );

                return;
            }


            boolean updated =
                    updateDoctorDecision(
                            recordId,
                            doctorId,
                            "APPROVED",
                            doctorComment
                    );

            if (!updated) {

                throw new ServletException(
                        "Medical record could not be approved."
                );
            }


            notifyPatient(
                    recordId,
                    "Medical Record Approved",
                    "Your treatment/medical record has been reviewed and approved by the doctor.",
                    "MEDICAL"
            );


            response.sendRedirect(
                    request.getContextPath()
                    + "/doctor/medical-records"
            );

        } catch (SQLException e) {

            e.printStackTrace();

            throw new ServletException(
                    "Unable to approve medical record.",
                    e
            );
        }
    }


    // =========================================================
    // REJECT
    // =========================================================

    private void rejectRecord(
            HttpServletRequest request,
            HttpServletResponse response,
            int doctorId
    ) throws ServletException, IOException {

        int recordId;

        try {

            recordId =
                    parsePositiveInt(
                            request,
                            "medicalRecordId"
                    );

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

            return;
        }


        String doctorComment =
                clean(
                        request.getParameter("doctorComment")
                );

        if (doctorComment == null) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Doctor comment is required when rejecting."
            );

            return;
        }


        try {

            Map<String, Object> record =
                    findDoctorRecordById(
                            recordId,
                            doctorId
                    );

            if (record == null) {

                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Medical record not found."
                );

                return;
            }


            String status =
                    String.valueOf(
                            record.get("approvalStatus")
                    );

            if (!"PENDING".equalsIgnoreCase(status)) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Only pending records can be rejected."
                );

                return;
            }


            boolean updated =
                    updateDoctorDecision(
                            recordId,
                            doctorId,
                            "REJECTED",
                            doctorComment
                    );

            if (!updated) {

                throw new ServletException(
                        "Medical record could not be rejected."
                );
            }


            notifyPatient(
                    recordId,
                    "Medical Record Needs Review",
                    "The doctor requested changes to your medical record. Reception/clinical staff will follow up if needed.",
                    "MEDICAL"
            );


            response.sendRedirect(
                    request.getContextPath()
                    + "/doctor/medical-records"
            );

        } catch (SQLException e) {

            e.printStackTrace();

            throw new ServletException(
                    "Unable to reject medical record.",
                    e
            );
        }
    }


    // =========================================================
    // FIND DOCTOR RECORDS
    // =========================================================

    private List<Map<String, Object>> findDoctorRecords(
            int doctorId,
            boolean pendingOnly
    ) throws SQLException {

        List<Map<String, Object>> records =
                new ArrayList<>();

        String sql =
                "SELECT mr.medical_record_id, mr.appointment_id, mr.patient_id, mr.doctor_id, "
                + "mr.diagnosis, mr.symptoms, mr.clinical_notes, mr.treatment_plan, "
                + "mr.created_at, mr.updated_at, mr.approval_status, mr.doctor_comment, "
                + "p.patient_number, u.full_name AS patient_name, u.phone AS patient_phone, "
                + "a.appointment_date, a.appointment_time, a.reason AS appointment_reason "
                + "FROM medical_records mr "
                + "JOIN patients p ON p.patient_id = mr.patient_id "
                + "JOIN users u ON u.user_id = p.user_id "
                + "LEFT JOIN appointments a ON a.appointment_id = mr.appointment_id "
                + "WHERE mr.doctor_id = ? ";

        if (pendingOnly) {

            sql +=
                    "AND mr.approval_status = 'PENDING' ";
        }

        sql +=
                "ORDER BY mr.updated_at DESC";


        try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    doctorId
            );

            try (
                    ResultSet rs =
                            statement.executeQuery()
            ) {

                while (rs.next()) {

                    records.add(
                            mapRecord(rs)
                    );
                }
            }
        }

        return records;
    }


    // =========================================================
    // FIND ONE
    // =========================================================

    private Map<String, Object> findDoctorRecordById(
            int recordId,
            int doctorId
    ) throws SQLException {

        String sql =
                "SELECT mr.medical_record_id, mr.appointment_id, mr.patient_id, mr.doctor_id, "
                + "mr.diagnosis, mr.symptoms, mr.clinical_notes, mr.treatment_plan, "
                + "mr.created_at, mr.updated_at, mr.approval_status, mr.doctor_comment, "
                + "p.patient_number, u.full_name AS patient_name, u.phone AS patient_phone, "
                + "a.appointment_date, a.appointment_time, a.reason AS appointment_reason "
                + "FROM medical_records mr "
                + "JOIN patients p ON p.patient_id = mr.patient_id "
                + "JOIN users u ON u.user_id = p.user_id "
                + "LEFT JOIN appointments a ON a.appointment_id = mr.appointment_id "
                + "WHERE mr.medical_record_id = ? AND mr.doctor_id = ?";


        try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    recordId
            );

            statement.setInt(
                    2,
                    doctorId
            );

            try (
                    ResultSet rs =
                            statement.executeQuery()
            ) {

                if (rs.next()) {
                    return mapRecord(rs);
                }
            }
        }

        return null;
    }


    // =========================================================
    // MAP
    // =========================================================

    private Map<String, Object> mapRecord(
            ResultSet rs
    ) throws SQLException {

        Map<String, Object> record =
                new HashMap<>();

        record.put(
                "medicalRecordId",
                rs.getInt("medical_record_id")
        );

        record.put(
                "appointmentId",
                rs.getInt("appointment_id")
        );

        record.put(
                "patientId",
                rs.getInt("patient_id")
        );

        record.put(
                "doctorId",
                rs.getInt("doctor_id")
        );

        record.put(
                "diagnosis",
                rs.getString("diagnosis")
        );

        record.put(
                "symptoms",
                rs.getString("symptoms")
        );

        record.put(
                "clinicalNotes",
                rs.getString("clinical_notes")
        );

        record.put(
                "treatmentPlan",
                rs.getString("treatment_plan")
        );

        record.put(
                "createdAt",
                rs.getTimestamp("created_at")
        );

        record.put(
                "updatedAt",
                rs.getTimestamp("updated_at")
        );

        record.put(
                "approvalStatus",
                rs.getString("approval_status")
        );

        record.put(
                "doctorComment",
                rs.getString("doctor_comment")
        );

        record.put(
                "patientName",
                rs.getString("patient_name")
        );

        record.put(
                "patientNumber",
                rs.getString("patient_number")
        );

        record.put(
                "patientPhone",
                rs.getString("patient_phone")
        );

        record.put(
                "appointmentDate",
                rs.getDate("appointment_date")
        );

        record.put(
                "appointmentTime",
                rs.getTime("appointment_time")
        );

        record.put(
                "appointmentReason",
                rs.getString("appointment_reason")
        );

        return record;
    }


    // =========================================================
    // TREATMENT ITEMS FOR DOCTOR REVIEW
    // =========================================================

    private List<Map<String, Object>> findTreatmentItems(
            int recordId
    ) throws SQLException {

        List<Map<String, Object>> items =
                new ArrayList<>();

        String sql =
                "SELECT mrt.record_treatment_id, mrt.treatment_id, t.treatment_name, "
                + "mrt.quantity, mrt.unit_price, mrt.notes "
                + "FROM medical_record_treatments mrt "
                + "LEFT JOIN treatments t ON t.treatment_id = mrt.treatment_id "
                + "WHERE mrt.medical_record_id = ? ORDER BY mrt.record_treatment_id";


        try (
                Connection c =
                        DatabaseConnection.getConnection();

                PreparedStatement ps =
                        c.prepareStatement(sql)
        ) {

            ps.setInt(
                    1,
                    recordId
            );

            try (
                    ResultSet rs =
                            ps.executeQuery()
            ) {

                while (rs.next()) {

                    Map<String, Object> item =
                            new HashMap<>();

                    item.put(
                            "id",
                            rs.getInt("record_treatment_id")
                    );

                    item.put(
                            "treatmentId",
                            rs.getInt("treatment_id")
                    );

                    item.put(
                            "treatmentName",
                            rs.getString("treatment_name")
                    );

                    item.put(
                            "quantity",
                            rs.getInt("quantity")
                    );

                    item.put(
                            "unitPrice",
                            rs.getBigDecimal("unit_price")
                    );

                    item.put(
                            "notes",
                            rs.getString("notes")
                    );

                    items.add(item);
                }
            }
        }

        return items;
    }


    // =========================================================
    // UPDATE APPROVAL
    // =========================================================

    private boolean updateDoctorDecision(
            int recordId,
            int doctorId,
            String status,
            String doctorComment
    ) throws SQLException {

        String sql =
                "UPDATE medical_records "
                + "SET approval_status = ?, "
                + "doctor_comment = ?, "
                + "updated_at = CURRENT_TIMESTAMP "
                + "WHERE medical_record_id = ? "
                + "AND doctor_id = ? "
                + "AND approval_status = 'PENDING'";


        try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(
                    1,
                    status
            );

            statement.setString(
                    2,
                    doctorComment
            );

            statement.setInt(
                    3,
                    recordId
            );

            statement.setInt(
                    4,
                    doctorId
            );

            return statement.executeUpdate() > 0;
        }
    }


    // =========================================================
    // DOCTOR ROLE
    // =========================================================

    private boolean isDoctor(
            HttpSession session
    ) {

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

        return "DOCTOR".equals(role)
                || "ROLE_DOCTOR".equals(role);
    }


    // =========================================================
    // SESSION INTEGER
    // =========================================================

    private Integer getSessionInteger(
            HttpSession session,
            String name
    ) {

        Object value =
                session.getAttribute(name);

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
    // PARSE INTEGER
    // =========================================================

    private void notifyPatient(
            int medicalRecordId,
            String title,
            String message,
            String type
    ) {

        String sql =
                "SELECT p.user_id FROM medical_records mr JOIN patients p ON mr.patient_id=p.patient_id WHERE mr.medical_record_id=?";


        try (
                Connection c =
                        DatabaseConnection.getConnection();

                PreparedStatement ps =
                        c.prepareStatement(sql)
        ) {

            ps.setInt(
                    1,
                    medicalRecordId
            );

            try (
                    ResultSet rs =
                            ps.executeQuery()
            ) {

                if (rs.next()) {

                    notificationDAO.createForUser(
                            rs.getInt(1),
                            title,
                            message,
                            type
                    );
                }
            }

        } catch (SQLException ignored) {
        }
    }


    private int parsePositiveInt(
            HttpServletRequest request,
            String parameterName
    ) {

        String value =
                request.getParameter(
                        parameterName
                );

        if (value == null
                || value.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    parameterName + " is required."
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
    // CLEAN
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
    // LOGIN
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


    private Integer resolveDoctorStaffId(
            Integer userId
    ) {

        if (userId == null || userId <= 0) {
            return null;
        }

        String sql =
                "SELECT s.staff_id FROM staff s JOIN users u ON u.user_id=s.user_id JOIN roles r ON r.role_id=u.role_id WHERE s.user_id=? AND UPPER(r.role_name)='DOCTOR' LIMIT 1";


        try (
                Connection c =
                        DatabaseConnection.getConnection();

                PreparedStatement p =
                        c.prepareStatement(sql)
        ) {

            p.setInt(
                    1,
                    userId
            );

            try (
                    ResultSet rs =
                            p.executeQuery()
            ) {

                return rs.next()
                        ? rs.getInt(1)
                        : null;
            }

        } catch (SQLException e) {

            return null;
        }
    }
}