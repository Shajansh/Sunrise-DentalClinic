<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="com.sunrisedental.model.*" %>

<%
    Doctor doctor =
            (Doctor) request.getAttribute("doctor");

    List<Appointment> apps =
            (List<Appointment>) request.getAttribute("doctorAppointments");

    if (apps == null) {
        apps = new ArrayList<>();
    }

    String name =
            (String) session.getAttribute("fullName");

    if (name == null) {
        name = (String) session.getAttribute("username");
    }

    int today = 0;
    int scheduled = 0;

    for (Appointment a : apps) {

        if (
            a.getAppointmentDate() != null
            && a.getAppointmentDate().equals(java.time.LocalDate.now())
        ) {
            today++;
        }

        if ("SCHEDULED".equalsIgnoreCase(a.getStatus())) {
            scheduled++;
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
        Doctor Dashboard | Sunrise Dental Clinic
    </title>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <div class="wrap">


        <!-- ========================================
             PAGE HEADER
             ======================================== -->

        <div class="clinic-page-title">

            <div>

                <div class="clinic-page-eyebrow">
                    Clinical Workspace
                </div>

                <h1>
                    Dr. <%= name == null ? "Doctor" : name %>
                </h1>

                <p>
                    Assigned visits and clinical review workload.
                </p>

            </div>


            <div class="clinic-page-actions">

                <span class="role-pill">

                    <%=
                        doctor == null
                        ? "Doctor"
                        : doctor.getSpecialization()
                    %>

                </span>

            </div>

        </div>


        <!-- ========================================
             KPI CARDS
             ======================================== -->

        <div class="clinic-kpi-grid">


            <!-- TODAY'S APPOINTMENTS -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= today %>
                </div>

                <div class="clinic-kpi-label">
                    Today's Appointments
                </div>

            </div>


            <!-- SCHEDULED -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= scheduled %>
                </div>

                <div class="clinic-kpi-label">
                    Scheduled
                </div>

            </div>


            <!-- ASSIGNED TOTAL -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= apps.size() %>
                </div>

                <div class="clinic-kpi-label">
                    Assigned Total
                </div>

            </div>


            <!-- DOCTOR NUMBER -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">

                    <%=
                        doctor == null
                        ? "-"
                        : doctor.getDoctorNumber()
                    %>

                </div>

                <div class="clinic-kpi-label">
                    Doctor Number
                </div>

            </div>

        </div>


        <!-- ========================================
             MAIN CONTENT
             ======================================== -->

        <div class="clinic-split">


            <!-- ====================================
                 UPCOMING APPOINTMENTS
                 ==================================== -->

            <section class="clinic-panel">


                <!-- PANEL HEADER -->

                <div class="clinic-panel-head">

                    <div>

                        <h2>
                            Upcoming assigned appointments
                        </h2>

                        <p>
                            Patients currently assigned to your schedule
                        </p>

                    </div>

                </div>


                <!-- PANEL BODY -->

                <div class="clinic-panel-body">

                    <%
                        if (apps.isEmpty()) {
                    %>

                        <div class="clinic-empty">
                            No appointments are assigned to you yet.
                        </div>


                    <%
                        } else {

                            int shown = 0;

                            for (Appointment a : apps) {

                                if (shown++ >= 6) {
                                    break;
                                }
                    %>


                            <div class="clinic-list-row">

                                <div>

                                    <div class="clinic-list-title">

                                        <%=
                                            a.getPatientName() == null
                                            ? "Patient #" + a.getPatientId()
                                            : a.getPatientName()
                                        %>

                                    </div>


                                    <div class="clinic-list-meta">

                                        <%= a.getAppointmentDate() %>
                                        ·
                                        <%= a.getAppointmentTime() %>
                                        ·

                                        <%=
                                            a.getReason() == null
                                            ? "Dental appointment"
                                            : a.getReason()
                                        %>

                                    </div>

                                </div>


                                <span
                                    class="clinic-badge <%=
                                        "SCHEDULED".equalsIgnoreCase(
                                            a.getStatus()
                                        )
                                        ? "approved"
                                        : ""
                                    %>"
                                >

                                    <%= a.getStatus() %>

                                </span>

                            </div>


                    <%
                            }
                        }
                    %>

                </div>

            </section>


            <!-- ====================================
                 CLINICAL PROFILE
                 ==================================== -->

            <section class="clinic-panel">


                <!-- PANEL HEADER -->

                <div class="clinic-panel-head">

                    <div>

                        <h3>
                            Clinical profile
                        </h3>

                        <p>
                            Your current doctor record
                        </p>

                    </div>

                </div>


                <!-- PANEL BODY -->

                <div class="clinic-panel-body">


                    <!-- SPECIALIZATION -->

                    <div class="clinic-info-box">

                        <strong>
                            Specialization
                        </strong>

                        <p>

                            <%=
                                doctor == null
                                ? "-"
                                : doctor.getSpecialization()
                            %>

                        </p>

                    </div>


                    <!-- EXPERIENCE -->

                    <div
                        class="clinic-info-box"
                        style="margin-top:10px"
                    >

                        <strong>
                            Experience
                        </strong>

                        <p>

                            <%=
                                doctor == null
                                ? "-"
                                : doctor.getExperienceYears() + " years"
                            %>

                        </p>

                    </div>


                    <!-- REVIEW WORKFLOW -->

                    <div
                        class="clinic-info-box"
                        style="margin-top:10px"
                    >

                        <strong>
                            Review workflow
                        </strong>

                        <p>
                            Medical Assistant submissions appear under
                            Medical Records for approval or rejection.
                        </p>

                    </div>

                </div>

            </section>

        </div>

    </div>

</body>

</html>