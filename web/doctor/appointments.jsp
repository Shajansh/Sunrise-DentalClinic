<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="com.sunrisedental.model.Appointment" %>
<%@ page import="com.sunrisedental.model.Doctor" %>

<%
    Doctor doctor =
            (Doctor) request.getAttribute("doctor");

    List<Appointment> appointments =
            (List<Appointment>) request.getAttribute("appointments");

    if (appointments == null) {
        appointments = new ArrayList<>();
    }

    int today = 0;
    int upcoming = 0;
    int completed = 0;

    for (Appointment a : appointments) {

        if (
            a.getAppointmentDate() != null
            && a.getAppointmentDate().equals(java.time.LocalDate.now())
        ) {
            today++;
        }

        if (
            a.getAppointmentDate() != null
            && !a.getAppointmentDate().isBefore(java.time.LocalDate.now())
            && !"CANCELLED".equalsIgnoreCase(a.getStatus())
        ) {
            upcoming++;
        }

        if ("COMPLETED".equalsIgnoreCase(a.getStatus())) {
            completed++;
        }
    }

    String cp = request.getContextPath();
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
        Doctor Appointments | Sunrise Dental Clinic
    </title>

</head>


<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <div class="wrap">


        <!-- ========================================
             DOCTOR HERO
             ======================================== -->

        <section class="clinic-hero-card">

            <h1>
                My Appointments
            </h1>

            <p>
                Review your assigned patient visits,
                appointment context and current clinical workload.
            </p>


            <div class="clinic-hero-meta">

                <span>

                    <i class="bi bi-person-badge"></i>

                    <%=
                        doctor == null
                        ? "Doctor"
                        : doctor.getDoctorNumber()
                    %>

                </span>


                <span>

                    <i class="bi bi-heart-pulse"></i>

                    <%=
                        doctor == null
                        ? "Clinical Care"
                        : doctor.getSpecialization()
                    %>

                </span>

            </div>

        </section>


        <!-- ========================================
             KPI CARDS
             ======================================== -->

        <div class="clinic-kpi-grid clinic-section-gap">


            <!-- TODAY -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= today %>
                </div>

                <div class="clinic-kpi-label">
                    Today
                </div>

            </div>


            <!-- UPCOMING -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= upcoming %>
                </div>

                <div class="clinic-kpi-label">
                    Upcoming
                </div>

            </div>


            <!-- COMPLETED -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= completed %>
                </div>

                <div class="clinic-kpi-label">
                    Completed
                </div>

            </div>


            <!-- ASSIGNED TOTAL -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= appointments.size() %>
                </div>

                <div class="clinic-kpi-label">
                    Assigned Total
                </div>

            </div>

        </div>


        <!-- ========================================
             ASSIGNED SCHEDULE
             ======================================== -->

        <section class="clinic-panel clinic-section-gap">


            <!-- PANEL HEADER -->

            <div class="clinic-panel-head">

                <div>

                    <h2>
                        Assigned Schedule
                    </h2>

                    <p>
                        Patient visits currently linked to
                        your doctor profile
                    </p>

                </div>

            </div>


            <!-- PANEL BODY -->

            <div class="clinic-panel-body">

                <%
                    if (appointments.isEmpty()) {
                %>

                    <div class="clinic-empty">
                        No appointments are currently assigned to you.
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
                                        Date &amp; Time
                                    </th>

                                    <th>
                                        Visit Reason
                                    </th>

                                    <th>
                                        Status
                                    </th>

                                    <th>
                                        Clinical Action
                                    </th>

                                </tr>

                            </thead>


                            <tbody>

                                <%
                                    for (Appointment a : appointments) {

                                        String patient =
                                                a.getPatientName() != null
                                                ? a.getPatientName()
                                                : "Patient #" + a.getPatientId();

                                        String initials =
                                                patient.trim().isEmpty()
                                                ? "P"
                                                : patient.substring(0, 1).toUpperCase();
                                %>


                                    <tr>


                                        <!-- =========================
                                             PATIENT
                                             ========================= -->

                                        <td>

                                            <div class="clinical-patient">

                                                <div class="clinical-patient-avatar">
                                                    <%= initials %>
                                                </div>


                                                <div>

                                                    <div class="clinical-patient-name">
                                                        <%= patient %>
                                                    </div>


                                                    <div class="clinical-patient-meta">

                                                        <%=
                                                            a.getPatientNumber() == null
                                                            ? "Patient ID " + a.getPatientId()
                                                            : a.getPatientNumber()
                                                        %>

                                                        · Appointment #<%= a.getAppointmentId() %>

                                                    </div>

                                                </div>

                                            </div>

                                        </td>


                                        <!-- =========================
                                             DATE & TIME
                                             ========================= -->

                                        <td>

                                            <strong>

                                                <%=
                                                    a.getAppointmentDate() == null
                                                    ? "-"
                                                    : a.getAppointmentDate()
                                                %>

                                            </strong>


                                            <div class="cell-sub">

                                                <%=
                                                    a.getAppointmentTime() == null
                                                    ? "-"
                                                    : a.getAppointmentTime()
                                                %>

                                            </div>

                                        </td>


                                        <!-- =========================
                                             VISIT REASON
                                             ========================= -->

                                        <td>

                                            <%=
                                                a.getReason() == null
                                                || a.getReason().trim().isEmpty()
                                                ? "General dental visit"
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
                                                    : "SCHEDULED".equalsIgnoreCase(
                                                        a.getStatus()
                                                    )
                                                    ? "pending"
                                                    : ""
                                                %>"
                                            >

                                                <%=
                                                    a.getStatus() == null
                                                    ? "SCHEDULED"
                                                    : a.getStatus()
                                                %>

                                            </span>

                                        </td>


                                        <!-- =========================
                                             CLINICAL ACTION
                                             ========================= -->

                                        <td>

                                            <a
                                                class="btn btn-sm"
                                                href="<%= cp %>/doctor/patients"
                                            >

                                                <i class="bi bi-person-lines-fill"></i>

                                                Patient Records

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