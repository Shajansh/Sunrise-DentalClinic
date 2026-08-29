<%@ page contentType="text/html" pageEncoding="UTF-8" %>

<%
    String name =
            (String) session.getAttribute("fullName");

    if (name == null) {
        name = (String) session.getAttribute("username");
    }

    int pc =
            request.getAttribute("patientCount") == null
            ? 0
            : (Integer) request.getAttribute("patientCount");

    int ac =
            request.getAttribute("appointmentCount") == null
            ? 0
            : (Integer) request.getAttribute("appointmentCount");

    int tc =
            request.getAttribute("todayCount") == null
            ? 0
            : (Integer) request.getAttribute("todayCount");

    int pr =
            request.getAttribute("pendingRequestCount") == null
            ? 0
            : (Integer) request.getAttribute("pendingRequestCount");

    int dc =
            request.getAttribute("doctorCount") == null
            ? 0
            : (Integer) request.getAttribute("doctorCount");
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
        Receptionist Dashboard | Sunrise Dental Clinic
    </title>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <div class="wrap">


        <div class="clinic-page-title">

            <div>

                <div class="clinic-page-eyebrow">
                    Front Desk
                </div>

                <h1>
                    Good day, <%= name %>
                </h1>

                <p>
                    Monitor patient registration and today's appointment workload.
                </p>

            </div>

        </div>


        <div class="clinic-kpi-grid">


            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= tc %>
                </div>

                <div class="clinic-kpi-label">
                    Today's Visits
                </div>

            </div>


            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= pr %>
                </div>

                <div class="clinic-kpi-label">
                    Pending Requests
                </div>

            </div>


            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= pc %>
                </div>

                <div class="clinic-kpi-label">
                    Patients
                </div>

            </div>


            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= dc %>
                </div>

                <div class="clinic-kpi-label">
                    Available Doctors
                </div>

            </div>

        </div>


        <div class="clinic-split">


            <section class="clinic-panel">

                <div class="clinic-panel-head">

                    <div>

                        <h2>
                            Front desk priorities
                        </h2>

                        <p>
                            Items that normally require receptionist attention
                        </p>

                    </div>

                </div>


                <div class="clinic-panel-body">


                    <div class="clinic-list-row">

                        <div>

                            <div class="clinic-list-title">
                                Appointment requests awaiting review
                            </div>

                            <div class="clinic-list-meta">
                                Check doctor availability before approval
                            </div>

                        </div>

                        <span class="clinic-badge pending">
                            <%= pr %> pending
                        </span>

                    </div>


                    <div class="clinic-list-row">

                        <div>

                            <div class="clinic-list-title">
                                Today's confirmed appointments
                            </div>

                            <div class="clinic-list-meta">
                                Coordinate patient arrivals and doctor schedules
                            </div>

                        </div>

                        <strong>
                            <%= tc %>
                        </strong>

                    </div>


                    <div class="clinic-list-row">

                        <div>

                            <div class="clinic-list-title">
                                Total appointment records
                            </div>

                            <div class="clinic-list-meta">
                                Current clinic appointment history
                            </div>

                        </div>

                        <strong>
                            <%= ac %>
                        </strong>

                    </div>

                </div>

            </section>


            <section class="clinic-panel">

                <div class="clinic-panel-head">

                    <div>

                        <h3>
                            Reception workflow
                        </h3>

                        <p>
                            Standard clinic process
                        </p>

                    </div>

                </div>


                <div class="clinic-panel-body">


                    <div class="clinic-info-box">

                        <strong>
                            Walk-in / phone patient
                        </strong>

                        <p>
                            Register the patient if new, then book a confirmed
                            appointment from the sidebar.
                        </p>

                    </div>


                    <div
                        class="clinic-info-box"
                        style="margin-top:10px"
                    >

                        <strong>
                            Online patient request
                        </strong>

                        <p>
                            Open Appointment Requests, verify availability,
                            then approve or reject.
                        </p>

                    </div>

                </div>

            </section>

        </div>

    </div>

</body>

</html>