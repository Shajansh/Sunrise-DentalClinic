<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List,java.time.format.DateTimeFormatter" %>
<%@ page import="com.sunrisedental.model.MedicalRecord" %>

<%
    List<MedicalRecord> list =
            (List<MedicalRecord>) request.getAttribute("records");

    if (list == null) {
        list = new java.util.ArrayList<>();
    }

    String cp =
            request.getContextPath();

    int approved = 0;

    for (MedicalRecord r : list) {
        if ("APPROVED".equalsIgnoreCase(r.getApprovalStatus())) {
            approved++;
        }
    }
%>

<!DOCTYPE html>

<html>

<head>

    <meta charset="UTF-8">

    <meta
        name="viewport"
        content="width=device-width,initial-scale=1"
    >

    <title>
        Medical Records | Sunrise Dental
    </title>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <main class="page-content">


        <section class="clinic-page-title">

            <div>

                <div class="clinic-page-eyebrow">
                    Patient Portal · Clinical History
                </div>

                <h1>
                    My Medical Records
                </h1>

                <p>
                    Securely review your approved diagnoses,
                    treatment plans and doctor notes.
                </p>

            </div>


            <div class="clinic-page-actions">

                <span class="role-pill">
                    <%= approved %> approved records
                </span>

            </div>

        </section>


        <section
            class="clinic-kpi-grid"
            style="grid-template-columns:repeat(3,minmax(0,1fr))"
        >


            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= approved %>
                </div>

                <div class="clinic-kpi-label">
                    Approved Records
                </div>

            </div>


            <div class="clinic-kpi">

                <div class="clinic-kpi-value">

                    <i class="bi bi-shield-check"></i>

                </div>

                <div class="clinic-kpi-label">
                    Doctor Reviewed
                </div>

            </div>


            <div class="clinic-kpi">

                <div class="clinic-kpi-value">

                    <i class="bi bi-clock-history"></i>

                </div>

                <div class="clinic-kpi-label">
                    Clinical History
                </div>

            </div>

        </section>


        <section class="clinic-panel">

            <div class="clinic-panel-head">

                <div>

                    <h2>
                        Clinical Record Timeline
                    </h2>

                    <p>
                        Only doctor-approved records are visible in your portal.
                    </p>

                </div>

            </div>


            <div class="clinic-panel-body">

                <%
                    boolean any = false;

                    for (MedicalRecord r : list) {

                        if (!"APPROVED".equalsIgnoreCase(r.getApprovalStatus())) {
                            continue;
                        }

                        any = true;
                %>


                    <article
                        style="
                            display:grid;
                            grid-template-columns:56px minmax(0,1fr) auto;
                            gap:16px;
                            align-items:start;
                            padding:18px 4px;
                            border-bottom:1px solid #e7edf5
                        "
                    >


                        <div
                            style="
                                width:48px;
                                height:48px;
                                border-radius:14px;
                                background:linear-gradient(135deg,#fff3eb,#ffe6d6);
                                color:#e66020;
                                display:grid;
                                place-items:center;
                                font-size:20px
                            "
                        >

                            <i class="bi bi-file-earmark-medical-fill"></i>

                        </div>


                        <div>


                            <div
                                style="
                                    display:flex;
                                    gap:9px;
                                    align-items:center;
                                    flex-wrap:wrap
                                "
                            >

                                <strong
                                    style="
                                        font-size:13px;
                                        color:#163b6a
                                    "
                                >
                                    Record #<%= r.getMedicalRecordId() %>
                                </strong>


                                <span class="clinic-badge approved">

                                    <i class="bi bi-check-circle-fill"></i>

                                    Approved

                                </span>

                            </div>


                            <div
                                style="
                                    font-size:10px;
                                    color:#8795aa;
                                    margin:5px 0 10px
                                "
                            >

                                Appointment #<%= r.getAppointmentId() %>
                                ·
                                <%=
                                    r.getCreatedAt() == null
                                    ? "Date unavailable"
                                    : r.getCreatedAt().toLocalDate()
                                %>

                            </div>


                            <div
                                style="
                                    font-size:11px;
                                    color:#536174
                                "
                            >

                                <strong>
                                    Diagnosis:
                                </strong>

                                <%=
                                    r.getDiagnosis() == null
                                    || r.getDiagnosis().isBlank()
                                    ? "Not specified"
                                    : r.getDiagnosis()
                                %>

                            </div>


                            <div
                                style="
                                    font-size:10px;
                                    color:#7d8aa0;
                                    margin-top:5px;
                                    max-width:760px
                                "
                            >

                                <%=
                                    r.getTreatmentPlan() == null
                                    || r.getTreatmentPlan().isBlank()
                                    ? "Treatment plan is available in the full record."
                                    : r.getTreatmentPlan()
                                %>

                            </div>

                        </div>


                        <a
                            class="btn btn-outline"
                            href="<%= cp %>/patient/medical-record-view?recordId=<%= r.getMedicalRecordId() %>"
                        >

                            <i class="bi bi-eye-fill"></i>

                            View Full Record

                        </a>

                    </article>


                <%
                    }

                    if (!any) {
                %>


                    <div class="clinic-empty">

                        <i
                            class="bi bi-file-earmark-medical"
                            style="font-size:28px"
                        ></i>

                        <h3>
                            No approved medical records yet
                        </h3>

                        <p>
                            Your doctor-approved clinical history
                            will appear here after treatment review.
                        </p>

                    </div>


                <%
                    }
                %>

            </div>

        </section>

    </main>

</body>

</html>