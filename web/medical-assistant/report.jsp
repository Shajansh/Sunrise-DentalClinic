<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="com.sunrisedental.model.*" %>

<%
    MedicalRecord r =
            (MedicalRecord) request.getAttribute("medicalRecord");

    List<MedicalRecordTreatment> items =
            (List<MedicalRecordTreatment>) request.getAttribute("medicalRecordTreatments");

    List<Treatment> treatments =
            (List<Treatment>) request.getAttribute("availableTreatments");

    if (r == null) {
        response.sendRedirect(
                request.getContextPath() + "/medical-assistant/reports"
        );
        return;
    }

    if (items == null) {
        items = new ArrayList<>();
    }

    if (treatments == null) {
        treatments = new ArrayList<>();
    }

    Patient p =
            r.getPatient();

    Appointment a =
            r.getAppointment();

    String pn =
            (p != null
            && p.getUser() != null
            && p.getUser().getFullName() != null)
            ? p.getUser().getFullName()
            : "Patient #" + r.getPatientId();

    String st =
            r.getApprovalStatus() == null
            ? "DRAFT"
            : r.getApprovalStatus();

    boolean editable =
            "DRAFT".equalsIgnoreCase(st)
            || "REJECTED".equalsIgnoreCase(st);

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
        Medical Record | Medical Assistant
    </title>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <div class="wrap">


        <!-- ========================================
             PAGE HERO
             ======================================== -->

        <section class="clinic-hero-card">

            <h1>
                Medical Record #<%= r.getMedicalRecordId() %>
            </h1>

            <p>
                Complete the clinical documentation and treatment assignment
                before submitting to the Doctor.
            </p>

            <div class="clinic-hero-meta">

                <span>
                    <%= pn %>
                </span>

                <span>
                    Appointment #<%= r.getAppointmentId() %>
                </span>

                <span>
                    <%= st %>
                </span>

            </div>

        </section>


        <!-- ========================================
             MAIN CONTENT
             ======================================== -->

        <div class="clinic-split clinic-section-gap">


            <!-- ====================================
                 LEFT CONTENT
                 ==================================== -->

            <section class="clinic-stack">


                <!-- =================================
                     PATIENT & VISIT
                     ================================= -->

                <div class="clinic-panel">

                    <div class="clinic-panel-head">

                        <div>

                            <h2>
                                Patient &amp; Visit
                            </h2>

                            <p>
                                Identity and appointment context
                            </p>

                        </div>

                        <span
                            class="clinic-badge <%=
                                "APPROVED".equalsIgnoreCase(st)
                                ? "approved"
                                : "PENDING".equalsIgnoreCase(st)
                                ? "pending"
                                : "REJECTED".equalsIgnoreCase(st)
                                ? "rejected"
                                : ""
                            %>"
                        >
                            <%= st %>
                        </span>

                    </div>


                    <div class="clinic-panel-body">


                        <!-- PATIENT -->

                        <div class="clinical-patient">

                            <div class="clinical-patient-avatar">
                                <%= pn.substring(0, 1).toUpperCase() %>
                            </div>


                            <div>

                                <div class="clinical-patient-name">
                                    <%= pn %>
                                </div>

                                <div class="clinical-patient-meta">

                                    <%=
                                        p == null
                                        ? "Patient ID " + r.getPatientId()
                                        : p.getPatientNumber()
                                    %>

                                    <%
                                        if (
                                            p != null
                                            && p.getUser() != null
                                            && p.getUser().getPhone() != null
                                        ) {
                                    %>

                                        · <%= p.getUser().getPhone() %>

                                    <%
                                        }
                                    %>

                                </div>

                            </div>

                        </div>


                        <!-- APPOINTMENT INFO -->

                        <div class="clinical-grid clinic-section-gap">


                            <!-- DATE -->

                            <div class="clinical-field">

                                <div class="k">
                                    Appointment Date
                                </div>

                                <div class="v">

                                    <%=
                                        a == null
                                        || a.getAppointmentDate() == null
                                        ? "-"
                                        : a.getAppointmentDate()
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
                                        a == null
                                        || a.getAppointmentTime() == null
                                        ? "-"
                                        : a.getAppointmentTime()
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

                                <%=
                                    editable
                                    ? "Update clinical information before submission"
                                    : "Clinical details are read-only while under/after doctor review"
                                %>

                            </p>

                        </div>

                    </div>


                    <div class="clinic-panel-body">

                        <%
                            if (editable) {
                        %>


                            <!-- EDITABLE CLINICAL FORM -->

                            <form
                                method="post"
                                action="<%= cp %>/medical-assistant/report"
                            >

                                <input
                                    type="hidden"
                                    name="action"
                                    value="update"
                                >

                                <input
                                    type="hidden"
                                    name="medicalRecordId"
                                    value="<%= r.getMedicalRecordId() %>"
                                >

                                <input
                                    type="hidden"
                                    name="appointmentId"
                                    value="<%= r.getAppointmentId() %>"
                                >

                                <input
                                    type="hidden"
                                    name="patientId"
                                    value="<%= r.getPatientId() %>"
                                >

                                <input
                                    type="hidden"
                                    name="doctorId"
                                    value="<%= r.getDoctorId() %>"
                                >


                                <div class="clinic-form-grid">


                                    <!-- DIAGNOSIS -->

                                    <div class="form-group">

                                        <label>
                                            Diagnosis
                                        </label>

                                        <input
                                            name="diagnosis"
                                            value="<%= r.getDiagnosis() == null ? "" : r.getDiagnosis() %>"
                                            placeholder="Clinical diagnosis"
                                        >

                                    </div>


                                    <!-- SYMPTOMS -->

                                    <div class="form-group">

                                        <label>
                                            Symptoms
                                        </label>

                                        <input
                                            name="symptoms"
                                            value="<%= r.getSymptoms() == null ? "" : r.getSymptoms() %>"
                                            placeholder="Reported symptoms"
                                        >

                                    </div>


                                    <!-- CLINICAL NOTES -->

                                    <div class="form-group full">

                                        <label>
                                            Clinical Notes
                                        </label>

                                        <textarea
                                            name="clinicalNotes"
                                        ><%= r.getClinicalNotes() == null ? "" : r.getClinicalNotes() %></textarea>

                                    </div>


                                    <!-- TREATMENT PLAN -->

                                    <div class="form-group full">

                                        <label>
                                            Treatment Plan
                                        </label>

                                        <textarea
                                            name="treatmentPlan"
                                        ><%= r.getTreatmentPlan() == null ? "" : r.getTreatmentPlan() %></textarea>

                                    </div>

                                </div>


                                <div class="clinic-form-actions">

                                    <button type="submit">

                                        <i class="bi bi-save"></i>

                                        Save Clinical Details

                                    </button>

                                </div>

                            </form>


                        <%
                            } else {
                        %>


                            <!-- READ-ONLY CLINICAL DETAILS -->

                            <div class="clinical-grid">


                                <!-- DIAGNOSIS -->

                                <div class="clinical-field">

                                    <div class="k">
                                        Diagnosis
                                    </div>

                                    <div class="v">

                                        <%=
                                            r.getDiagnosis() == null
                                            ? "-"
                                            : r.getDiagnosis()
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
                                            r.getSymptoms() == null
                                            ? "-"
                                            : r.getSymptoms()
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
                                            r.getClinicalNotes() == null
                                            ? "-"
                                            : r.getClinicalNotes()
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
                                            r.getTreatmentPlan() == null
                                            ? "-"
                                            : r.getTreatmentPlan()
                                        %>

                                    </div>

                                </div>

                            </div>


                        <%
                            }
                        %>

                    </div>

                </div>


                <!-- =================================
                     TREATMENT ASSIGNMENT
                     ================================= -->

                <div class="clinic-panel">

                    <div class="clinic-panel-head">

                        <div>

                            <h2>
                                Treatment Assignment
                            </h2>

                            <p>
                                Every record should contain the treatments
                                performed before doctor submission
                            </p>

                        </div>

                        <span
                            class="clinic-badge <%= items.isEmpty() ? "rejected" : "approved" %>"
                        >
                            <%= items.size() %> item(s)
                        </span>

                    </div>


                    <div class="clinic-panel-body">

                        <%
                            if (items.isEmpty()) {
                        %>

                            <div class="clinic-empty">
                                No treatments assigned yet.
                                Add at least one treatment before submitting this record.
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
                                                Total
                                            </th>

                                            <th>
                                                Notes
                                            </th>

                                        </tr>

                                    </thead>


                                    <tbody>

                                        <%
                                            for (MedicalRecordTreatment i : items) {

                                                String tn =
                                                        i.getTreatment() != null
                                                        ? i.getTreatment().getTreatmentName()
                                                        : "Treatment #" + i.getTreatmentId();
                                        %>


                                            <tr>


                                                <!-- TREATMENT -->

                                                <td>

                                                    <strong>
                                                        <%= tn %>
                                                    </strong>

                                                </td>


                                                <!-- QUANTITY -->

                                                <td>
                                                    <%= i.getQuantity() %>
                                                </td>


                                                <!-- UNIT PRICE -->

                                                <td>
                                                    Rs. <%= i.getUnitPrice() %>
                                                </td>


                                                <!-- TOTAL -->

                                                <td>
                                                    Rs. <%= i.getTotalPrice() %>
                                                </td>


                                                <!-- NOTES -->

                                                <td>

                                                    <%=
                                                        i.getNotes() == null
                                                        ? "-"
                                                        : i.getNotes()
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
                 RIGHT SIDE
                 ==================================== -->

            <aside class="clinic-stack">

                <%
                    if (editable) {
                %>


                    <!-- =================================
                         ADD TREATMENT
                         ================================= -->

                    <div class="clinic-panel">

                        <div class="clinic-panel-head">

                            <div>

                                <h3>
                                    Add Treatment
                                </h3>

                                <p>
                                    Assign treatment before submission
                                </p>

                            </div>

                        </div>


                        <div class="clinic-panel-body">

                            <form
                                method="post"
                                action="<%= cp %>/medical-assistant/report"
                            >

                                <input
                                    type="hidden"
                                    name="action"
                                    value="add-treatment"
                                >

                                <input
                                    type="hidden"
                                    name="medicalRecordId"
                                    value="<%= r.getMedicalRecordId() %>"
                                >


                                <!-- TREATMENT -->

                                <div class="form-group">

                                    <label>
                                        Treatment
                                    </label>

                                    <select
                                        name="treatmentId"
                                        required
                                    >

                                        <option value="">
                                            Select treatment
                                        </option>

                                        <%
                                            for (Treatment t : treatments) {
                                        %>

                                            <option value="<%= t.getTreatmentId() %>">

                                                <%= t.getTreatmentName() %>
                                                -
                                                Rs. <%= t.getPrice() %>

                                            </option>

                                        <%
                                            }
                                        %>

                                    </select>

                                </div>


                                <!-- QUANTITY -->

                                <div class="form-group">

                                    <label>
                                        Quantity
                                    </label>

                                    <input
                                        type="number"
                                        name="quantity"
                                        min="1"
                                        value="1"
                                        required
                                    >

                                </div>


                                <!-- UNIT PRICE -->

                                <div class="form-group">

                                    <label>
                                        Unit Price
                                    </label>

                                    <input
                                        type="number"
                                        name="unitPrice"
                                        min="0"
                                        step="0.01"
                                        required
                                    >

                                </div>


                                <!-- NOTES -->

                                <div class="form-group">

                                    <label>
                                        Notes
                                    </label>

                                    <textarea
                                        name="notes"
                                        placeholder="Optional treatment note"
                                    ></textarea>

                                </div>


                                <button type="submit">

                                    <i class="bi bi-plus-circle"></i>

                                    Add Treatment

                                </button>

                            </form>

                        </div>

                    </div>


                    <!-- =================================
                         SUBMIT FOR REVIEW
                         ================================= -->

                    <div class="clinic-panel">

                        <div class="clinic-panel-head">

                            <div>

                                <h3>
                                    Submit for Review
                                </h3>

                                <p>
                                    Send completed clinical work
                                    to the assigned Doctor
                                </p>

                            </div>

                        </div>


                        <div class="clinic-panel-body">


                            <!-- SUBMIT FORM -->

                            <form
                                method="post"
                                action="<%= cp %>/medical-assistant/report"
                            >

                                <input
                                    type="hidden"
                                    name="action"
                                    value="submit"
                                >

                                <input
                                    type="hidden"
                                    name="medicalRecordId"
                                    value="<%= r.getMedicalRecordId() %>"
                                >


                                <button
                                    type="submit"
                                    class="btn success"
                                    <%= items.isEmpty()
                                            ? "disabled style='opacity:.45;cursor:not-allowed'"
                                            : ""
                                    %>
                                >

                                    <i class="bi bi-send-check"></i>

                                    Submit to Doctor

                                </button>

                            </form>


                            <!-- NO TREATMENT WARNING -->

                            <%
                                if (items.isEmpty()) {
                            %>

                                <div
                                    class="hint"
                                    style="margin-top:10px"
                                >
                                    Treatment assignment is required before submission.
                                </div>

                            <%
                                }
                            %>


                            <!-- DOCTOR CORRECTION NOTE -->

                            <%
                                if (
                                    "REJECTED".equalsIgnoreCase(st)
                                    && r.getDoctorComment() != null
                                ) {
                            %>

                                <div
                                    class="error"
                                    style="margin-top:12px"
                                >

                                    <strong>
                                        Doctor correction note:
                                    </strong>

                                    <br>

                                    <%= r.getDoctorComment() %>

                                </div>

                            <%
                                }
                            %>

                        </div>

                    </div>


                <%
                    } else {
                %>


                    <!-- =================================
                         REVIEW STATUS
                         ================================= -->

                    <div class="clinic-panel">

                        <div class="clinic-panel-head">

                            <div>

                                <h3>
                                    Review Status
                                </h3>

                            </div>

                        </div>


                        <div class="clinic-panel-body">

                            <div class="clinic-info-box">

                                <strong>
                                    <%= st %>
                                </strong>

                                <p>

                                    <%=
                                        "PENDING".equalsIgnoreCase(st)
                                        ? "This record is waiting for doctor review."
                                        : "APPROVED".equalsIgnoreCase(st)
                                        ? "The Doctor approved this clinical record."
                                        : "This record is currently locked."
                                    %>

                                </p>

                            </div>


                            <!-- DOCTOR COMMENT -->

                            <%
                                if (r.getDoctorComment() != null) {
                            %>

                                <div
                                    class="clinic-info-box"
                                    style="margin-top:10px"
                                >

                                    <strong>
                                        Doctor Comment
                                    </strong>

                                    <p>
                                        <%= r.getDoctorComment() %>
                                    </p>

                                </div>

                            <%
                                }
                            %>

                        </div>

                    </div>


                <%
                    }
                %>


                <!-- =================================
                     BACK
                     ================================= -->

                <a
                    class="btn btn-outline"
                    href="<%= cp %>/medical-assistant/reports"
                >
                    Back to Medical Records
                </a>

            </aside>

        </div>

    </div>

</body>

</html>