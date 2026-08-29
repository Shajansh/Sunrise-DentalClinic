<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="com.sunrisedental.model.Patient" %>
<%@ page import="com.sunrisedental.model.User" %>

<%
    Patient p =
            (Patient) request.getAttribute("patient");

    if (p == null) {
        response.sendError(404);
        return;
    }

    User u =
            p.getUser();

    String pn =
            u != null && u.getFullName() != null
            ? u.getFullName()
            : "Patient #" + p.getPatientId();

    String cp =
            request.getContextPath();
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
        Patient Profile | Receptionist
    </title>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <div class="wrap">


        <section class="clinic-hero-card">

            <h1>
                Patient Profile
            </h1>

            <p>
                Reception desk view of patient identity, portal details
                and emergency contact information.
            </p>

        </section>


        <div class="profile-shell clinic-section-gap">


            <aside class="profile-card">

                <div class="profile-avatar-lg">
                    <%= pn.substring(0, 1).toUpperCase() %>
                </div>

                <div class="profile-name">
                    <%= pn %>
                </div>

                <div class="profile-role">
                    <%= p.getPatientNumber() %>
                </div>


                <div class="profile-fact">

                    <span>
                        Phone
                    </span>

                    <strong>
                        <%= u == null || u.getPhone() == null ? "-" : u.getPhone() %>
                    </strong>

                </div>


                <div class="profile-fact">

                    <span>
                        Status
                    </span>

                    <strong>
                        <%= p.getStatus() == null ? "ACTIVE" : p.getStatus() %>
                    </strong>

                </div>

            </aside>


            <section class="clinic-panel">


                <div class="clinic-panel-head">

                    <div>

                        <h2>
                            Patient Information
                        </h2>

                        <p>
                            Registration and portal information
                        </p>

                    </div>

                </div>


                <div class="clinic-panel-body">


                    <div class="clinical-grid">


                        <div class="clinical-field">

                            <div class="k">
                                Username
                            </div>

                            <div class="v">
                                <%= u == null ? "-" : u.getUsername() %>
                            </div>

                        </div>


                        <div class="clinical-field">

                            <div class="k">
                                Email
                            </div>

                            <div class="v">
                                <%= u == null || u.getEmail() == null ? "-" : u.getEmail() %>
                            </div>

                        </div>


                        <div class="clinical-field">

                            <div class="k">
                                Date of Birth
                            </div>

                            <div class="v">
                                <%= p.getDateOfBirth() == null ? "-" : p.getDateOfBirth() %>
                            </div>

                        </div>


                        <div class="clinical-field">

                            <div class="k">
                                Gender
                            </div>

                            <div class="v">
                                <%= p.getGender() == null ? "-" : p.getGender() %>
                            </div>

                        </div>


                        <div class="clinical-field full">

                            <div class="k">
                                Address
                            </div>

                            <div class="v">
                                <%= p.getAddress() == null ? "-" : p.getAddress() %>
                            </div>

                        </div>


                        <div class="clinical-field">

                            <div class="k">
                                Emergency Contact
                            </div>

                            <div class="v">
                                <%= p.getEmergencyContactName() == null ? "-" : p.getEmergencyContactName() %>
                            </div>

                        </div>


                        <div class="clinical-field">

                            <div class="k">
                                Emergency Phone
                            </div>

                            <div class="v">
                                <%= p.getEmergencyContactPhone() == null ? "-" : p.getEmergencyContactPhone() %>
                            </div>

                        </div>

                    </div>


                    <div class="clinic-form-actions">


                        <a
                            class="btn"
                            href="<%= cp %>/receptionist/book-appointment?patientId=<%= p.getPatientId() %>"
                        >
                            Book Appointment
                        </a>


                        <a
                            class="btn btn-outline"
                            href="<%= cp %>/receptionist/patients"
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