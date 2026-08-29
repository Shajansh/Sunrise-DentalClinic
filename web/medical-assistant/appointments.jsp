<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="com.sunrisedental.model.Appointment" %>

<%
    List<Appointment> appointments =
            (List<Appointment>) request.getAttribute("appointments");

    if (appointments == null) {
        appointments = new ArrayList<>();
    }

    String cp = request.getContextPath();

    int today = 0;

    for (Appointment a : appointments) {

        if (
            a.getAppointmentDate() != null
            && a.getAppointmentDate().equals(java.time.LocalDate.now())
        ) {
            today++;
        }
    }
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
        Appointments | Medical Assistant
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
                Treatment Appointments
            </h1>

            <p>
                Select a scheduled patient visit to create
                or continue clinical documentation.
            </p>


            <div class="clinic-hero-meta">

                <span>
                    <%= today %> today
                </span>

                <span>
                    <%= appointments.size() %> total appointments
                </span>

            </div>

        </section>


        <!-- ========================================
             PATIENT SCHEDULE
             ======================================== -->

        <section class="clinic-panel clinic-section-gap">


            <!-- PANEL HEADER -->

            <div class="clinic-panel-head">

                <div>

                    <h2>
                        Patient Schedule
                    </h2>

                    <p>
                        Appointments available for clinical documentation
                    </p>

                </div>

            </div>


            <!-- PANEL BODY -->

            <div class="clinic-panel-body">

                <%
                    if (appointments.isEmpty()) {
                %>

                    <div class="clinic-empty">
                        No appointments are currently available.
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
                                        Doctor
                                    </th>

                                    <th>
                                        Date &amp; Time
                                    </th>

                                    <th>
                                        Reason
                                    </th>

                                    <th>
                                        Status
                                    </th>

                                    <th></th>

                                </tr>

                            </thead>


                            <tbody>

                                <%
                                    for (Appointment a : appointments) {

                                        String pn =
                                                a.getPatientName() != null
                                                ? a.getPatientName()
                                                : "Patient #" + a.getPatientId();
                                %>


                                    <tr>


                                        <!-- =========================
                                             PATIENT
                                             ========================= -->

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
                                                            a.getPatientNumber() == null
                                                            ? "Patient ID " + a.getPatientId()
                                                            : a.getPatientNumber()
                                                        %>

                                                        · APT-<%= a.getAppointmentId() %>

                                                    </div>

                                                </div>

                                            </div>

                                        </td>


                                        <!-- =========================
                                             DOCTOR
                                             ========================= -->

                                        <td>

                                            <%=
                                                a.getDoctorName() != null
                                                ? a.getDoctorName()
                                                : "Doctor #" + a.getDoctorId()
                                            %>


                                            <div class="cell-sub">

                                                <%=
                                                    a.getSpecialization() == null
                                                    ? ""
                                                    : a.getSpecialization()
                                                %>

                                            </div>

                                        </td>


                                        <!-- =========================
                                             DATE & TIME
                                             ========================= -->

                                        <td>

                                            <strong>
                                                <%= a.getAppointmentDate() %>
                                            </strong>


                                            <div class="cell-sub">
                                                <%= a.getAppointmentTime() %>
                                            </div>

                                        </td>


                                        <!-- =========================
                                             REASON
                                             ========================= -->

                                        <td>

                                            <%=
                                                a.getReason() == null
                                                ? "Dental visit"
                                                : a.getReason()
                                            %>

                                        </td>


                                        <!-- =========================
                                             STATUS
                                             ========================= -->

                                        <td>

                                            <span
                                                class="clinic-badge <%=
                                                    "COMPLETED".equalsIgnoreCase(
                                                        a.getStatus()
                                                    )
                                                    ? "approved"
                                                    : "pending"
                                                %>"
                                            >

                                                <%= a.getStatus() %>

                                            </span>

                                        </td>


                                        <!-- =========================
                                             ACTION
                                             ========================= -->

                                        <td>

                                            <a
                                                class="btn btn-sm"
                                                href="<%= cp %>/medical-assistant/create-medical-record?appointmentId=<%= a.getAppointmentId() %>"
                                            >

                                                <i class="bi bi-clipboard2-pulse"></i>

                                                Open Treatment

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