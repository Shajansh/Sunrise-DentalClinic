<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.*" %>

<%
    Map<String, Object> r =
            (Map<String, Object>) request.getAttribute("medicalRecord");

    List<Map<String, Object>> items =
            (List<Map<String, Object>>) request.getAttribute("treatmentItems");

    if (items == null) {
        items = new ArrayList<>();
    }

    if (r == null) {
        response.sendRedirect(
                request.getContextPath() + "/doctor/medical-records"
        );
        return;
    }

    String patient = String.valueOf(r.get("patientName"));

    if (patient == null || "null".equals(patient)) {
        patient = "Patient #" + r.get("patientId");
    }

    String status = String.valueOf(r.get("approvalStatus"));

    if (status == null || "null".equals(status)) {
        status = "PENDING";
    }

    boolean pending =
            "PENDING".equalsIgnoreCase(status);

    String cp =
            request.getContextPath();
%>

<!DOCTYPE html>

<html>

<head>

    <meta charset="UTF-8">

    <meta
        name="viewport"
        content="width=device-width, initial-scale=1"
    >

    <title>
        Clinical Record Review | Sunrise Dental Clinic
    </title>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <div class="wrap">


        <!-- ========================================
             CLINICAL RECORD HEADER
             ======================================== -->

        <section class="clinic-hero-card">

            <h1>
                Clinical Record Review
            </h1>

            <p>
                Verify patient identity, clinical notes and assigned
                treatments before making a doctor decision.
            </p>

            <div class="clinic-hero-meta">

                <span>
                    Record #<%= r.get("medicalRecordId") %>
                </span>

                <span>
                    Appointment #<%= r.get("appointmentId") %>
                </span>

                <span>
                    <%= status %>
                </span>

            </div>

        </section>


        <!-- ========================================
             MAIN CLINICAL WORKSPACE
             ======================================== -->

        <div class="clinic-split clinic-section-gap">


            <!-- ====================================
                 LEFT CONTENT
                 ==================================== -->

            <section class="clinic-stack">


                <!-- =================================
                     PATIENT & APPOINTMENT
                     ================================= -->

                <div class="clinic-panel">

                    <div class="clinic-panel-head">

                        <div>

                            <h2>
                                Patient &amp; Appointment
                            </h2>

                            <p>
                                Clinical context for this record
                            </p>

                        </div>


                        <span
                            class="clinic-badge <%=
                                pending
                                ? "pending"
                                : "APPROVED".equalsIgnoreCase(status)
                                ? "approved"
                                : "rejected"
                            %>"
                        >
                            <%= status %>
                        </span>

                    </div>


                    <div class="clinic-panel-body">


                        <!-- PATIENT -->

                        <div class="clinical-patient">

                            <div class="clinical-patient-avatar">
                                <%= patient.substring(0, 1).toUpperCase() %>
                            </div>


                            <div>

                                <div class="clinical-patient-name">
                                    <%= patient %>
                                </div>

                                <div class="clinical-patient-meta">

                                    <%= r.get("patientNumber") %>

                                    ·

                                    <%=
                                        r.get("patientPhone") == null
                                        ? "No phone"
                                        : r.get("patientPhone")
                                    %>

                                </div>

                            </div>

                        </div>


                        <!-- APPOINTMENT DETAILS -->

                        <div class="clinical-grid clinic-section-gap">


                            <!-- DATE -->

                            <div class="clinical-field">

                                <div class="k">
                                    Appointment Date
                                </div>

                                <div class="v">

                                    <%=
                                        r.get("appointmentDate") == null
                                        ? "-"
                                        : r.get("appointmentDate")
                                    %>

                                </div>

                            </div>


                            <!-- TIME -->

                            <div class="clinical-field">

                                <div class="k">
                                    Appointment Time
                                </div>

                                <div class="v">

                                    <%=
                                        r.get("appointmentTime") == null
                                        ? "-"
                                        : r.get("appointmentTime")
                                    %>

                                </div>

                            </div>


                            <!-- VISIT REASON -->

                            <div class="clinical-field full">

                                <div class="k">
                                    Visit Reason
                                </div>

                                <div class="v">

                                    <%=
                                        r.get("appointmentReason") == null
                                        ? "General dental visit"
                                        : r.get("appointmentReason")
                                    %>

                                </div>

                            </div>

                        </div>

                    </div>

                </div>


                <!-- =================================
                     CLINICAL DOCUMENTATION
                     ================================= -->

                <div class="clinic-panel">

                    <div class="clinic-panel-head">

                        <div>

                            <h2>
                                Clinical Documentation
                            </h2>

                            <p>
                                Medical Assistant submission
                            </p>

                        </div>

                    </div>


                    <div class="clinic-panel-body">

                        <div class="clinical-grid">


                            <!-- DIAGNOSIS -->

                            <div class="clinical-field">

                                <div class="k">
                                    Diagnosis
                                </div>

                                <div class="v">

                                    <%=
                                        r.get("diagnosis") == null
                                        ? "Not recorded"
                                        : r.get("diagnosis")
                                    %>

                                </div>

                            </div>


                            <!-- SYMPTOMS -->

                            <div class="clinical-field">

                                <div class="k">
                                    Symptoms
                                </div>

                                <div class="v">

                                    <%=
                                        r.get("symptoms") == null
                                        ? "Not recorded"
                                        : r.get("symptoms")
                                    %>

                                </div>

                            </div>


                            <!-- CLINICAL NOTES -->

                            <div class="clinical-field full">

                                <div class="k">
                                    Clinical Notes
                                </div>

                                <div class="v">

                                    <%=
                                        r.get("clinicalNotes") == null
                                        ? "Not recorded"
                                        : r.get("clinicalNotes")
                                    %>

                                </div>

                            </div>


                            <!-- TREATMENT PLAN -->

                            <div class="clinical-field full">

                                <div class="k">
                                    Treatment Plan
                                </div>

                                <div class="v">

                                    <%=
                                        r.get("treatmentPlan") == null
                                        ? "Not recorded"
                                        : r.get("treatmentPlan")
                                    %>

                                </div>

                            </div>

                        </div>

                    </div>

                </div>


                <!-- =================================
                     ASSIGNED TREATMENTS
                     ================================= -->

                <div class="clinic-panel">

                    <div class="clinic-panel-head">

                        <div>

                            <h2>
                                Assigned Treatments
                            </h2>

                            <p>
                                Treatment items prepared for clinical
                                approval and billing
                            </p>

                        </div>

                    </div>


                    <div class="clinic-panel-body">

                        <%
                            if (items.isEmpty()) {
                        %>

                            <div class="clinic-empty">
                                No treatment items have been assigned
                                to this record yet.
                            </div>

                        <%
                            } else {
                        %>

                            <div class="table-wrapper">

                                <table>

                                    <thead>

                                        <tr>

                                            <th>
                                                Treatment
                                            </th>

                                            <th>
                                                Qty
                                            </th>

                                            <th>
                                                Unit Price
                                            </th>

                                            <th>
                                                Notes
                                            </th>

                                        </tr>

                                    </thead>


                                    <tbody>

                                        <%
                                            for (Map<String, Object> i : items) {
                                        %>

                                            <tr>


                                                <!-- TREATMENT -->

                                                <td>

                                                    <strong>

                                                        <%=
                                                            i.get("treatmentName") == null
                                                            ? "Treatment #" + i.get("treatmentId")
                                                            : i.get("treatmentName")
                                                        %>

                                                    </strong>

                                                </td>


                                                <!-- QUANTITY -->

                                                <td>
                                                    <%= i.get("quantity") %>
                                                </td>


                                                <!-- UNIT PRICE -->

                                                <td>

                                                    Rs.

                                                    <%=
                                                        i.get("unitPrice") == null
                                                        ? "0.00"
                                                        : i.get("unitPrice")
                                                    %>

                                                </td>


                                                <!-- NOTES -->

                                                <td>

                                                    <%=
                                                        i.get("notes") == null
                                                        ? "-"
                                                        : i.get("notes")
                                                    %>

                                                </td>

                                            </tr>

                                        <%
                                            }
                                        %>

                                    </tbody>

                                </table>

                            </div>

                        <%
                            }
                        %>

                    </div>

                </div>

            </section>


            <!-- ====================================
                 RIGHT CONTENT
                 ==================================== -->

            <aside class="clinic-stack">


                <!-- =================================
                     DOCTOR DECISION
                     ================================= -->

                <div class="clinic-panel">

                    <div class="clinic-panel-head">

                        <div>

                            <h3>
                                Doctor Decision
                            </h3>

                            <p>
                                Only pending records can be approved
                                or rejected
                            </p>

                        </div>

                    </div>


                    <div class="clinic-panel-body">

                        <%
                            if (pending) {
                        %>


                            <!-- =========================
                                 APPROVE RECORD
                                 ========================= -->

                            <form
                                method="post"
                                action="<%= cp %>/doctor/medical-record/approve"
                            >

                                <input
                                    type="hidden"
                                    name="action"
                                    value="approve"
                                >

                                <input
                                    type="hidden"
                                    name="medicalRecordId"
                                    value="<%= r.get("medicalRecordId") %>"
                                >


                                <div class="form-group">

                                    <label>
                                        Approval Comment (optional)
                                    </label>

                                    <textarea
                                        name="doctorComment"
                                        placeholder="Add a short clinical comment..."
                                    ></textarea>

                                </div>


                                <button
                                    type="submit"
                                    class="btn success"
                                >

                                    <i class="bi bi-check-circle"></i>

                                    Approve Record

                                </button>

                            </form>


                            <hr
                                style="
                                    border:0;
                                    border-top:1px solid #eee2dc;
                                    margin:18px 0
                                "
                            >


                            <!-- =========================
                                 REJECT RECORD
                                 ========================= -->

                            <form
                                method="post"
                                action="<%= cp %>/doctor/medical-record/reject"
                            >

                                <input
                                    type="hidden"
                                    name="action"
                                    value="reject"
                                >

                                <input
                                    type="hidden"
                                    name="medicalRecordId"
                                    value="<%= r.get("medicalRecordId") %>"
                                >


                                <div class="form-group">

                                    <label>
                                        Reason for Rejection
                                    </label>

                                    <textarea
                                        name="doctorComment"
                                        required
                                        placeholder="Explain what must be corrected..."
                                    ></textarea>

                                </div>


                                <button
                                    type="submit"
                                    class="btn danger"
                                >

                                    <i class="bi bi-x-circle"></i>

                                    Reject for Correction

                                </button>

                            </form>


                        <%
                            } else {
                        %>


                            <!-- DECISION COMPLETED -->

                            <div class="clinic-info-box">

                                <strong>
                                    Decision completed
                                </strong>

                                <p>

                                    <%=
                                        r.get("doctorComment") == null
                                        ? "No doctor comment was recorded."
                                        : r.get("doctorComment")
                                    %>

                                </p>

                            </div>


                        <%
                            }
                        %>


                        <!-- BACK BUTTON -->

                        <div class="clinic-form-actions">

                            <a
                                class="btn btn-outline"
                                href="<%= cp %>/doctor/medical-records"
                            >
                                Back to Records
                            </a>

                        </div>

                    </div>

                </div>


                <!-- =================================
                     AUDIT INFORMATION
                     ================================= -->

                <div class="clinic-panel">

                    <div class="clinic-panel-head">

                        <div>

                            <h3>
                                Audit Information
                            </h3>

                        </div>

                    </div>


                    <div class="clinic-panel-body">


                        <!-- CREATED -->

                        <div class="info-row">

                            <span class="info-label">
                                Created
                            </span>

                            <span class="info-value">
                                <%= r.get("createdAt") %>
                            </span>

                        </div>


                        <!-- LAST UPDATED -->

                        <div class="info-row">

                            <span class="info-label">
                                Last Updated
                            </span>

                            <span class="info-value">
                                <%= r.get("updatedAt") %>
                            </span>

                        </div>

                    </div>

                </div>

            </aside>

        </div>

    </div>

</body>

</html>