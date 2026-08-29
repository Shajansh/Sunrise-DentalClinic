<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="com.sunrisedental.model.Patient" %>

<%
    Patient p =
            (Patient) request.getAttribute("patient");

    if (p == null) {
        response.sendError(404);
        return;
    }

    String cp =
            request.getContextPath();

    String pn =
            p.getUser() != null
            && p.getUser().getFullName() != null
            ? p.getUser().getFullName()
            : "Patient #" + p.getPatientId();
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
        Patient Profile | Medical Assistant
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
                Patient Profile
            </h1>

            <p>
                Confirm identity and contact information
                before clinical documentation.
            </p>

        </section>


        <!-- ========================================
             PROFILE CONTENT
             ======================================== -->

        <div class="profile-shell clinic-section-gap">


            <!-- ====================================
                 PATIENT PROFILE CARD
                 ==================================== -->

            <aside class="profile-card">


                <!-- AVATAR -->

                <div class="profile-avatar-lg">
                    <%= pn.substring(0, 1).toUpperCase() %>
                </div>


                <!-- NAME -->

                <div class="profile-name">
                    <%= pn %>
                </div>


                <!-- PATIENT NUMBER -->

                <div class="profile-role">
                    <%= p.getPatientNumber() %>
                </div>


                <!-- STATUS -->

                <div class="profile-fact">

                    <span>
                        Status
                    </span>

                    <strong>

                        <%=
                            p.getStatus() == null
                            ? "ACTIVE"
                            : p.getStatus()
                        %>

                    </strong>

                </div>


                <!-- PHONE -->

                <div class="profile-fact">

                    <span>
                        Phone
                    </span>

                    <strong>

                        <%=
                            p.getUser() == null
                            || p.getUser().getPhone() == null
                            ? "-"
                            : p.getUser().getPhone()
                        %>

                    </strong>

                </div>

            </aside>


            <!-- ====================================
                 PATIENT INFORMATION
                 ==================================== -->

            <section class="clinic-panel">


                <!-- PANEL HEADER -->

                <div class="clinic-panel-head">

                    <div>

                        <h2>
                            Patient Information
                        </h2>

                        <p>
                            Clinical identity reference
                        </p>

                    </div>

                </div>


                <!-- PANEL BODY -->

                <div class="clinic-panel-body">

                    <div class="clinical-grid">


                        <!-- FULL NAME -->

                        <div class="clinical-field">

                            <div class="k">
                                Full Name
                            </div>

                            <div class="v">
                                <%= pn %>
                            </div>

                        </div>


                        <!-- PATIENT NUMBER -->

                        <div class="clinical-field">

                            <div class="k">
                                Patient Number
                            </div>

                            <div class="v">

                                <%=
                                    p.getPatientNumber() == null
                                    ? "-"
                                    : p.getPatientNumber()
                                %>

                            </div>

                        </div>


                        <!-- PHONE -->

                        <div class="clinical-field">

                            <div class="k">
                                Phone
                            </div>

                            <div class="v">

                                <%=
                                    p.getUser() == null
                                    || p.getUser().getPhone() == null
                                    ? "-"
                                    : p.getUser().getPhone()
                                %>

                            </div>

                        </div>


                        <!-- EMAIL -->

                        <div class="clinical-field">

                            <div class="k">
                                Email
                            </div>

                            <div class="v">

                                <%=
                                    p.getUser() == null
                                    || p.getUser().getEmail() == null
                                    ? "-"
                                    : p.getUser().getEmail()
                                %>

                            </div>

                        </div>


                        <!-- DATE OF BIRTH -->

                        <div class="clinical-field">

                            <div class="k">
                                Date of Birth
                            </div>

                            <div class="v">

                                <%=
                                    p.getDateOfBirth() == null
                                    ? "-"
                                    : p.getDateOfBirth()
                                %>

                            </div>

                        </div>


                        <!-- GENDER -->

                        <div class="clinical-field">

                            <div class="k">
                                Gender
                            </div>

                            <div class="v">

                                <%=
                                    p.getGender() == null
                                    ? "-"
                                    : p.getGender()
                                %>

                            </div>

                        </div>


                        <!-- ADDRESS -->

                        <div class="clinical-field full">

                            <div class="k">
                                Address
                            </div>

                            <div class="v">

                                <%=
                                    p.getAddress() == null
                                    || p.getAddress().trim().isEmpty()
                                    ? "Not provided"
                                    : p.getAddress()
                                %>

                            </div>

                        </div>


                        <!-- EMERGENCY CONTACT -->

                        <div class="clinical-field">

                            <div class="k">
                                Emergency Contact
                            </div>

                            <div class="v">

                                <%=
                                    p.getEmergencyContactName() == null
                                    || p.getEmergencyContactName().trim().isEmpty()
                                    ? "Not provided"
                                    : p.getEmergencyContactName()
                                %>

                            </div>

                        </div>


                        <!-- EMERGENCY PHONE -->

                        <div class="clinical-field">

                            <div class="k">
                                Emergency Phone
                            </div>

                            <div class="v">

                                <%=
                                    p.getEmergencyContactPhone() == null
                                    || p.getEmergencyContactPhone().trim().isEmpty()
                                    ? "Not provided"
                                    : p.getEmergencyContactPhone()
                                %>

                            </div>

                        </div>


                        <!-- ACCOUNT STATUS -->

                        <div class="clinical-field">

                            <div class="k">
                                Account Status
                            </div>

                            <div class="v">

                                <%=
                                    p.getStatus() == null
                                    ? "ACTIVE"
                                    : p.getStatus()
                                %>

                            </div>

                        </div>

                    </div>


                    <!-- =================================
                         ACTION BUTTONS
                         ================================= -->

                    <div class="clinic-form-actions">

                        <a
                            class="btn"
                            href="<%= cp %>/medical-assistant/appointments"
                        >
                            Open Appointments
                        </a>


                        <a
                            class="btn btn-outline"
                            href="<%= cp %>/medical-assistant/patients"
                        >
                            Back to Patients
                        </a>

                    </div>

                </div>

            </section>

        </div>

    </div>

</body>

</html>