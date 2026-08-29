<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.sunrisedental.model.MedicalRecord" %>

<%
    MedicalRecord r =
            (MedicalRecord) request.getAttribute("record");

    String cp =
            request.getContextPath();

    if (r == null) {
        response.sendError(404);
        return;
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
        Medical Record #<%= r.getMedicalRecordId() %>
    </title>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <main class="page-content">


        <section class="clinic-page-title">

            <div>

                <div class="clinic-page-eyebrow">
                    Patient Portal · Medical Record
                </div>

                <h1>
                    Medical Record #<%= r.getMedicalRecordId() %>
                </h1>

                <p>
                    Doctor-reviewed clinical information from appointment #<%= r.getAppointmentId() %>.
                </p>

            </div>


            <div class="clinic-page-actions">

                <a
                    class="btn btn-light"
                    href="<%= cp %>/patient/medical-records"
                >

                    <i class="bi bi-arrow-left"></i>

                    Back to Records

                </a>


                <span class="clinic-badge approved">

                    <i class="bi bi-patch-check-fill"></i>

                    Approved

                </span>

            </div>

        </section>


        <section class="clinic-split">


            <div class="clinic-stack">


                <div class="clinic-panel">

                    <div class="clinic-panel-head">

                        <div>

                            <h2>
                                Clinical Assessment
                            </h2>

                            <p>
                                Recorded and reviewed by your care team.
                            </p>

                        </div>

                    </div>


                    <div
                        class="clinic-panel-body"
                        style="display:grid;grid-template-columns:1fr 1fr;gap:14px"
                    >

                        <div class="clinic-info-box">

                            <strong>
                                Diagnosis
                            </strong>

                            <p>
                                <%= r.getDiagnosis() == null ? "—" : r.getDiagnosis() %>
                            </p>

                        </div>


                        <div class="clinic-info-box">

                            <strong>
                                Symptoms
                            </strong>

                            <p>
                                <%= r.getSymptoms() == null ? "—" : r.getSymptoms() %>
                            </p>

                        </div>


                        <div
                            class="clinic-info-box"
                            style="grid-column:1/-1"
                        >

                            <strong>
                                Clinical Notes
                            </strong>

                            <p>
                                <%= r.getClinicalNotes() == null ? "—" : r.getClinicalNotes() %>
                            </p>

                        </div>


                        <div
                            class="clinic-info-box"
                            style="grid-column:1/-1"
                        >

                            <strong>
                                Treatment Plan
                            </strong>

                            <p>
                                <%= r.getTreatmentPlan() == null ? "—" : r.getTreatmentPlan() %>
                            </p>

                        </div>

                    </div>

                </div>

            </div>


            <div class="clinic-stack">


                <div class="clinic-panel">

                    <div class="clinic-panel-head">

                        <h3>
                            Record Summary
                        </h3>

                    </div>


                    <div class="clinic-panel-body">

                        <div class="clinic-list-row">

                            <span class="clinic-list-title">
                                Appointment
                            </span>

                            <strong>
                                #<%= r.getAppointmentId() %>
                            </strong>

                        </div>


                        <div class="clinic-list-row">

                            <span class="clinic-list-title">
                                Created
                            </span>

                            <strong>
                                <%= r.getCreatedAt() == null ? "—" : r.getCreatedAt().toLocalDate() %>
                            </strong>

                        </div>


                        <div class="clinic-list-row">

                            <span class="clinic-list-title">
                                Status
                            </span>

                            <span class="clinic-badge approved">
                                APPROVED
                            </span>

                        </div>

                    </div>

                </div>


                <div class="clinic-panel">

                    <div class="clinic-panel-head">

                        <h3>
                            Doctor Comment
                        </h3>

                    </div>


                    <div class="clinic-panel-body">

                        <p
                            style="font-size:11px;color:#536174;line-height:1.8;margin:0"
                        >

                            <%=
                                r.getDoctorComment() == null
                                || r.getDoctorComment().isBlank()
                                ? "No additional doctor comment was recorded."
                                : r.getDoctorComment()
                            %>

                        </p>

                    </div>

                </div>

            </div>

        </section>

    </main>

</body>

</html>