<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.*" %>

<%
    List<Map<String, Object>> records =
            (List<Map<String, Object>>) request.getAttribute("medicalRecords");

    List<Map<String, Object>> pending =
            (List<Map<String, Object>>) request.getAttribute("pendingRecords");

    if (records == null) {
        records = new ArrayList<>();
    }

    if (pending == null) {
        pending = new ArrayList<>();
    }

    int approved = 0;
    int rejected = 0;

    for (Map<String, Object> r : records) {

        String s =
                String.valueOf(r.get("approvalStatus"));

        if ("APPROVED".equalsIgnoreCase(s)) {
            approved++;
        }

        if ("REJECTED".equalsIgnoreCase(s)) {
            rejected++;
        }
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
        Medical Records | Doctor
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
                Medical Record Review
            </h1>

            <p>
                Review Medical Assistant submissions with patient identity,
                appointment context and clinical details before approving
                treatment information.
            </p>

            <div class="clinic-hero-meta">

                <span>

                    <i class="bi bi-inbox"></i>

                    <%= pending.size() %> awaiting review

                </span>

                <span>

                    <i class="bi bi-shield-check"></i>

                    Doctor-controlled approval

                </span>

            </div>

        </section>


        <!-- ========================================
             KPI CARDS
             ======================================== -->

        <div class="clinic-kpi-grid clinic-section-gap">


            <!-- PENDING REVIEW -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= pending.size() %>
                </div>

                <div class="clinic-kpi-label">
                    Pending Review
                </div>

            </div>


            <!-- APPROVED -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= approved %>
                </div>

                <div class="clinic-kpi-label">
                    Approved
                </div>

            </div>


            <!-- REJECTED -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= rejected %>
                </div>

                <div class="clinic-kpi-label">
                    Rejected
                </div>

            </div>


            <!-- TOTAL RECORDS -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= records.size() %>
                </div>

                <div class="clinic-kpi-label">
                    Total Records
                </div>

            </div>

        </div>


        <!-- ========================================
             AWAITING REVIEW
             ======================================== -->

        <section class="clinic-panel clinic-section-gap">


            <!-- PANEL HEADER -->

            <div class="clinic-panel-head">

                <div>

                    <h2>
                        Awaiting Your Review
                    </h2>

                    <p>
                        Pending records are shown first so urgent
                        clinical work is not missed
                    </p>

                </div>

            </div>


            <!-- PANEL BODY -->

            <div class="clinic-panel-body">

                <%
                    if (pending.isEmpty()) {
                %>

                    <div class="clinic-empty">
                        No medical records are waiting for doctor review.
                    </div>


                <%
                    } else {

                        for (Map<String, Object> r : pending) {

                            String pn =
                                    String.valueOf(r.get("patientName"));

                            if (pn == null || "null".equals(pn)) {
                                pn = "Patient #" + r.get("patientId");
                            }
                %>


                            <div class="workflow-card urgent">


                                <!-- WORKFLOW TOP -->

                                <div class="workflow-top">

                                    <div class="clinical-patient">


                                        <!-- PATIENT AVATAR -->

                                        <div class="clinical-patient-avatar">
                                            <%= pn.substring(0, 1).toUpperCase() %>
                                        </div>


                                        <!-- PATIENT INFO -->

                                        <div>

                                            <div class="clinical-patient-name">
                                                <%= pn %>
                                            </div>

                                            <div class="clinical-patient-meta">

                                                <%= r.get("patientNumber") %>
                                                ·
                                                Record #<%= r.get("medicalRecordId") %>
                                                ·
                                                Appointment #<%= r.get("appointmentId") %>

                                            </div>

                                        </div>

                                    </div>


                                    <!-- STATUS -->

                                    <span class="clinic-badge pending">
                                        Pending Review
                                    </span>

                                </div>


                                <!-- WORKFLOW META -->

                                <div class="workflow-meta">

                                    <strong>
                                        Diagnosis:
                                    </strong>

                                    <%=
                                        r.get("diagnosis") == null
                                        ? "Not recorded"
                                        : r.get("diagnosis")
                                    %>

                                    &nbsp; · &nbsp;

                                    <strong>
                                        Visit:
                                    </strong>

                                    <%=
                                        r.get("appointmentDate") == null
                                        ? "-"
                                        : r.get("appointmentDate")
                                    %>

                                    <%=
                                        r.get("appointmentTime") == null
                                        ? ""
                                        : r.get("appointmentTime")
                                    %>

                                </div>


                                <!-- WORKFLOW ACTIONS -->

                                <div class="workflow-actions">

                                    <a
                                        class="btn btn-sm"
                                        href="<%= cp %>/doctor/medical-record?id=<%= r.get("medicalRecordId") %>"
                                    >

                                        <i class="bi bi-file-earmark-medical"></i>

                                        Review Record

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


            <!-- PANEL HEADER -->

            <div class="clinic-panel-head">

                <div>

                    <h2>
                        All Medical Records
                    </h2>

                    <p>
                        Clinical history assigned to your doctor profile
                    </p>

                </div>

            </div>


            <!-- PANEL BODY -->

            <div class="clinic-panel-body">

                <%
                    if (records.isEmpty()) {
                %>

                    <div class="clinic-empty">
                        No medical records are assigned to you.
                    </div>


                <%
                    } else {
                %>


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
                                        Diagnosis
                                    </th>

                                    <th>
                                        Status
                                    </th>

                                    <th></th>

                                </tr>

                            </thead>


                            <tbody>

                                <%
                                    for (Map<String, Object> r : records) {

                                        String pn =
                                                String.valueOf(r.get("patientName"));

                                        if (pn == null || "null".equals(pn)) {
                                            pn = "Patient #" + r.get("patientId");
                                        }

                                        String st =
                                                String.valueOf(r.get("approvalStatus"));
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
                                                        <%= r.get("patientNumber") %>
                                                    </div>

                                                </div>

                                            </div>

                                        </td>


                                        <!-- RECORD -->

                                        <td>
                                            #<%= r.get("medicalRecordId") %>
                                        </td>


                                        <!-- APPOINTMENT -->

                                        <td>

                                            <%=
                                                r.get("appointmentDate") == null
                                                ? "#" + r.get("appointmentId")
                                                : r.get("appointmentDate")
                                                  + " "
                                                  + r.get("appointmentTime")
                                            %>

                                        </td>


                                        <!-- DIAGNOSIS -->

                                        <td>

                                            <%=
                                                r.get("diagnosis") == null
                                                ? "Pending diagnosis"
                                                : r.get("diagnosis")
                                            %>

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


                                        <!-- VIEW -->

                                        <td>

                                            <a
                                                class="btn btn-sm btn-outline"
                                                href="<%= cp %>/doctor/medical-record?id=<%= r.get("medicalRecordId") %>"
                                            >
                                                View
                                            </a>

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

        </section>

    </div>

</body>

</html>