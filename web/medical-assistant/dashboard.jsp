<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="com.sunrisedental.model.*" %>

<%
    Staff s =
            (Staff) request.getAttribute("medicalAssistant");

    List<MedicalRecord> rs =
            (List<MedicalRecord>) request.getAttribute("medicalRecords");

    if (rs == null) {
        rs = new ArrayList<>();
    }

    String name =
            (String) session.getAttribute("fullName");

    if (name == null) {
        name = (String) session.getAttribute("username");
    }

    if (name == null) {
        name = "Medical Assistant";
    }

    int drafts = 0;
    int pending = 0;
    int approved = 0;
    int rejected = 0;

    for (MedicalRecord r : rs) {

        String st = r.getApprovalStatus();

        if ("DRAFT".equalsIgnoreCase(st)) {

            drafts++;

        } else if ("PENDING".equalsIgnoreCase(st)) {

            pending++;

        } else if ("APPROVED".equalsIgnoreCase(st)) {

            approved++;

        } else if ("REJECTED".equalsIgnoreCase(st)) {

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
        Medical Assistant Dashboard | Sunrise Dental Clinic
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
                Welcome, <%= name %>
            </h1>

            <p>
                Prepare accurate medical records, assign treatments
                and submit completed clinical work to the Doctor.
            </p>

            <div class="clinic-hero-meta">

                <span>
                    <%= drafts + rejected %> need action
                </span>

                <span>
                    <%= pending %> pending doctor review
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
                    <%= drafts + rejected %>
                </div>

                <div class="clinic-kpi-label">
                    Needs Action
                </div>

            </div>


            <!-- PENDING REVIEW -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= pending %>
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


            <!-- TOTAL RECORDS -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= rs.size() %>
                </div>

                <div class="clinic-kpi-label">
                    Total Records
                </div>

            </div>

        </div>


        <!-- ========================================
             MAIN CONTENT
             ======================================== -->

        <div class="clinic-split clinic-section-gap">


            <!-- ====================================
                 PRIORITY CLINICAL WORK
                 ==================================== -->

            <section class="clinic-panel">


                <!-- PANEL HEADER -->

                <div class="clinic-panel-head">

                    <div>

                        <h2>
                            Priority Clinical Work
                        </h2>

                        <p>
                            Draft or returned records are shown first
                        </p>

                    </div>

                    <a
                        href="<%= cp %>/medical-assistant/reports?view=needs-action#needs-action"
                    >
                        Open Needs Treatment
                    </a>

                </div>


                <!-- PANEL BODY -->

                <div class="clinic-panel-body">

                    <%
                        int shown = 0;

                        for (MedicalRecord r : rs) {

                            String st =
                                    r.getApprovalStatus() == null
                                    ? "DRAFT"
                                    : r.getApprovalStatus();

                            if (
                                !(
                                    "DRAFT".equalsIgnoreCase(st)
                                    || "REJECTED".equalsIgnoreCase(st)
                                )
                            ) {
                                continue;
                            }

                            if (shown++ >= 6) {
                                break;
                            }

                            Patient p = r.getPatient();

                            String pn =
                                    p != null
                                    && p.getUser() != null
                                    && p.getUser().getFullName() != null
                                    ? p.getUser().getFullName()
                                    : "Patient #" + r.getPatientId();
                    %>


                            <div class="clinic-list-row">

                                <div>

                                    <div class="clinic-list-title">
                                        <%= pn %>
                                    </div>

                                    <div class="clinic-list-meta">

                                        Record #<%= r.getMedicalRecordId() %>
                                        ·

                                        <%=
                                            r.getDiagnosis() == null
                                            ? "Clinical details pending"
                                            : r.getDiagnosis()
                                        %>

                                    </div>

                                </div>


                                <a
                                    class="btn btn-sm"
                                    href="<%= cp %>/medical-assistant/report?id=<%= r.getMedicalRecordId() %>"
                                >
                                    Open
                                </a>

                            </div>


                    <%
                        }
                    %>


                    <%
                        if (shown == 0) {
                    %>

                        <div class="clinic-empty">
                            No draft or returned records need immediate action.
                        </div>

                    <%
                        }
                    %>

                </div>

            </section>


            <!-- ====================================
                 STAFF PROFILE
                 ==================================== -->

            <aside class="clinic-panel">


                <!-- PANEL HEADER -->

                <div class="clinic-panel-head">

                    <div>

                        <h3>
                            Staff Profile
                        </h3>

                        <p>
                            Clinical workspace identity
                        </p>

                    </div>

                </div>


                <!-- PANEL BODY -->

                <div class="clinic-panel-body">


                    <!-- EMPLOYEE NUMBER -->

                    <div class="clinic-info-box">

                        <strong>
                            Employee Number
                        </strong>

                        <p>

                            <%=
                                s == null
                                ? "-"
                                : s.getEmployeeNumber()
                            %>

                        </p>

                    </div>


                    <!-- DEPARTMENT -->

                    <div
                        class="clinic-info-box"
                        style="margin-top:10px"
                    >

                        <strong>
                            Department
                        </strong>

                        <p>

                            <%=
                                s == null
                                ? "-"
                                : s.getDepartment()
                            %>

                        </p>

                    </div>


                    <!-- WORKFLOW -->

                    <div
                        class="clinic-info-box"
                        style="margin-top:10px"
                    >

                        <strong>
                            Workflow
                        </strong>

                        <p>
                            Appointment → Medical Record →
                            Treatment Assignment → Doctor Review.
                        </p>

                    </div>

                </div>

            </aside>

        </div>

    </div>

</body>

</html>