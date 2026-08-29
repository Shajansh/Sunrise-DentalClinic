<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="com.sunrisedental.model.*" %>

<%
    List<MedicalRecord> all =
            (List<MedicalRecord>) request.getAttribute("medicalRecords");

    List<MedicalRecord> needs =
            (List<MedicalRecord>) request.getAttribute("needsActionRecords");

    List<MedicalRecord> pending =
            (List<MedicalRecord>) request.getAttribute("pendingReviewRecords");

    List<MedicalRecord> approved =
            (List<MedicalRecord>) request.getAttribute("approvedRecords");

    Map<Integer, Integer> counts =
            (Map<Integer, Integer>) request.getAttribute("treatmentCounts");

    if (all == null) {
        all = new ArrayList<>();
    }

    if (needs == null) {
        needs = new ArrayList<>();
    }

    if (pending == null) {
        pending = new ArrayList<>();
    }

    if (approved == null) {
        approved = new ArrayList<>();
    }

    if (counts == null) {
        counts = new HashMap<>();
    }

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
        Medical Records | Medical Assistant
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
                Medical Record Workspace
            </h1>

            <p>
                Records that still need treatment assignment or correction
                are prioritised first, followed by records waiting for
                doctor review.
            </p>

            <div class="clinic-hero-meta">

                <span>

                    <i class="bi bi-exclamation-circle"></i>

                    <%= needs.size() %> need action

                </span>

                <span>

                    <i class="bi bi-hourglass-split"></i>

                    <%= pending.size() %> with doctor

                </span>

            </div>

        </section>


        <!-- ========================================
             KPI CARDS
             ======================================== -->

        <div class="clinic-kpi-grid clinic-section-gap">


            <!-- NEEDS ACTION -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= needs.size() %>
                </div>

                <div class="clinic-kpi-label">
                    Needs Treatment / Correction
                </div>

            </div>


            <!-- PENDING REVIEW -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= pending.size() %>
                </div>

                <div class="clinic-kpi-label">
                    Pending Doctor Review
                </div>

            </div>


            <!-- APPROVED -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= approved.size() %>
                </div>

                <div class="clinic-kpi-label">
                    Approved
                </div>

            </div>


            <!-- TOTAL -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= all.size() %>
                </div>

                <div class="clinic-kpi-label">
                    Total Records
                </div>

            </div>

        </div>


        <!-- ========================================
             NEEDS TREATMENT / ACTION
             ======================================== -->

        <section
            id="needs-action"
            class="clinic-panel clinic-section-gap"
        >

            <div class="clinic-panel-head">

                <div>

                    <h2>
                        Needs Treatment / Action
                    </h2>

                    <p>
                        Open these records first. They have no treatment items,
                        remain in draft, or were returned by the Doctor.
                    </p>

                </div>

            </div>


            <div class="clinic-panel-body">

                <%
                    if (needs.isEmpty()) {
                %>

                    <div class="clinic-empty">
                        Nothing needs immediate treatment action.
                    </div>

                <%
                    } else {

                        for (MedicalRecord r : needs) {

                            Patient p =
                                    r.getPatient();

                            String pn =
                                    (
                                        p != null
                                        && p.getUser() != null
                                        && p.getUser().getFullName() != null
                                    )
                                    ? p.getUser().getFullName()
                                    : "Patient #" + r.getPatientId();

                            int c =
                                    counts.get(r.getMedicalRecordId()) == null
                                    ? 0
                                    : counts.get(r.getMedicalRecordId());
                %>


                            <div class="workflow-card urgent">

                                <div class="workflow-top">

                                    <div class="clinical-patient">

                                        <div class="clinical-patient-avatar">
                                            <%= pn.substring(0, 1).toUpperCase() %>
                                        </div>


                                        <div>

                                            <div class="workflow-title">
                                                <%= pn %>
                                            </div>

                                            <div class="workflow-meta">

                                                <%=
                                                    p == null
                                                    ? "Patient ID " + r.getPatientId()
                                                    : p.getPatientNumber()
                                                %>

                                                ·
                                                Record #<%= r.getMedicalRecordId() %>
                                                ·
                                                Appointment #<%= r.getAppointmentId() %>

                                            </div>

                                        </div>

                                    </div>


                                    <span
                                        class="clinic-badge <%=
                                            "REJECTED".equalsIgnoreCase(
                                                r.getApprovalStatus()
                                            )
                                            ? "rejected"
                                            : "pending"
                                        %>"
                                    >

                                        <%=
                                            r.getApprovalStatus() == null
                                            ? "DRAFT"
                                            : r.getApprovalStatus()
                                        %>

                                    </span>

                                </div>


                                <div class="workflow-meta">

                                    <strong>
                                        Treatments:
                                    </strong>

                                    <%= c %> assigned

                                    ·

                                    <strong>
                                        Diagnosis:
                                    </strong>

                                    <%=
                                        r.getDiagnosis() == null
                                        ? "Not recorded"
                                        : r.getDiagnosis()
                                    %>


                                    <%
                                        if (
                                            "REJECTED".equalsIgnoreCase(
                                                r.getApprovalStatus()
                                            )
                                            && r.getDoctorComment() != null
                                        ) {
                                    %>

                                        ·

                                        <strong>
                                            Doctor note:
                                        </strong>

                                        <%= r.getDoctorComment() %>

                                    <%
                                        }
                                    %>

                                </div>


                                <div class="workflow-actions">

                                    <a
                                        class="btn btn-sm"
                                        href="<%= cp %>/medical-assistant/report?id=<%= r.getMedicalRecordId() %>"
                                    >

                                        <i class="bi bi-pencil-square"></i>

                                        Open &amp; Complete

                                    </a>

                                </div>

                            </div>


                <%
                        }
                    }
                %>

            </div>

        </section>


        <!-- ========================================
             PENDING DOCTOR REVIEW
             ======================================== -->

        <section class="clinic-panel clinic-section-gap">

            <div class="clinic-panel-head">

                <div>

                    <h2>
                        Pending Doctor Review
                    </h2>

                    <p>
                        Submitted records are locked for review until
                        the Doctor makes a decision.
                    </p>

                </div>

            </div>


            <div class="clinic-panel-body">

                <%
                    if (pending.isEmpty()) {
                %>

                    <div class="clinic-empty">
                        No records are currently waiting for doctor review.
                    </div>

                <%
                    } else {

                        for (MedicalRecord r : pending) {

                            Patient p =
                                    r.getPatient();

                            String pn =
                                    (
                                        p != null
                                        && p.getUser() != null
                                        && p.getUser().getFullName() != null
                                    )
                                    ? p.getUser().getFullName()
                                    : "Patient #" + r.getPatientId();
                %>


                            <div class="workflow-card pending">

                                <div class="workflow-top">

                                    <div>

                                        <div class="workflow-title">
                                            <%= pn %>
                                        </div>

                                        <div class="workflow-meta">

                                            <%=
                                                p == null
                                                ? "Patient ID " + r.getPatientId()
                                                : p.getPatientNumber()
                                            %>

                                            ·
                                            Record #<%= r.getMedicalRecordId() %>

                                        </div>

                                    </div>


                                    <span class="clinic-badge pending">
                                        Pending Review
                                    </span>

                                </div>


                                <div class="workflow-actions">

                                    <a
                                        class="btn btn-sm btn-outline"
                                        href="<%= cp %>/medical-assistant/report?id=<%= r.getMedicalRecordId() %>"
                                    >
                                        View Submitted Record
                                    </a>

                                </div>

                            </div>


                <%
                        }
                    }
                %>

            </div>

        </section>


        <!-- ========================================
             ALL MEDICAL RECORDS
             ======================================== -->

        <section class="clinic-panel clinic-section-gap">

            <div class="clinic-panel-head">

                <div>

                    <h2>
                        All Medical Records
                    </h2>

                    <p>
                        Complete clinical record history
                    </p>

                </div>

            </div>


            <div class="clinic-panel-body">

                <div class="table-wrapper">

                    <table>

                        <thead>

                            <tr>

                                <th>
                                    Patient
                                </th>

                                <th>
                                    Record
                                </th>

                                <th>
                                    Appointment
                                </th>

                                <th>
                                    Treatments
                                </th>

                                <th>
                                    Status
                                </th>

                                <th></th>

                            </tr>

                        </thead>


                        <tbody>

                            <%
                                for (MedicalRecord r : all) {

                                    Patient p =
                                            r.getPatient();

                                    String pn =
                                            (
                                                p != null
                                                && p.getUser() != null
                                                && p.getUser().getFullName() != null
                                            )
                                            ? p.getUser().getFullName()
                                            : "Patient #" + r.getPatientId();

                                    int c =
                                            counts.get(r.getMedicalRecordId()) == null
                                            ? 0
                                            : counts.get(r.getMedicalRecordId());

                                    String st =
                                            r.getApprovalStatus() == null
                                            ? "DRAFT"
                                            : r.getApprovalStatus();
                            %>


                                <tr>


                                    <!-- PATIENT -->

                                    <td>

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

                                                </div>

                                            </div>

                                        </div>

                                    </td>


                                    <!-- RECORD -->

                                    <td>
                                        #<%= r.getMedicalRecordId() %>
                                    </td>


                                    <!-- APPOINTMENT -->

                                    <td>
                                        #<%= r.getAppointmentId() %>
                                    </td>


                                    <!-- TREATMENTS -->

                                    <td>
                                        <%= c %>
                                    </td>


                                    <!-- STATUS -->

                                    <td>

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

                                    </td>


                                    <!-- ACTION -->

                                    <td>

                                        <a
                                            class="btn btn-sm btn-outline"
                                            href="<%= cp %>/medical-assistant/report?id=<%= r.getMedicalRecordId() %>"
                                        >
                                            Open
                                        </a>

                                    </td>

                                </tr>


                            <%
                                }
                            %>

                        </tbody>

                    </table>

                </div>

            </div>

        </section>

    </div>

</body>

</html>