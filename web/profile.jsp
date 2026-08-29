<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.sunrisedental.model.User" %>
<%@ page import="com.sunrisedental.model.Doctor" %>
<%@ page import="com.sunrisedental.model.Staff" %>
<%@ page import="com.sunrisedental.model.Patient" %>

<%
    User u =
            (User) request.getAttribute("profileUser");

    if (u == null) {
        u = (User) session.getAttribute("user");
    }

    Doctor doctor =
            (Doctor) request.getAttribute("doctorProfile");

    Staff staff =
            (Staff) request.getAttribute("staffProfile");

    Patient patient =
            (Patient) request.getAttribute("patientProfile");

    String warning =
            (String) request.getAttribute("profileDataWarning");


    String role =
            (String) session.getAttribute("role");

    if (role == null) {
        role = "USER";
    }

    String roleText =
            role.replace('_', ' ');

    String roleTitle =
            roleText.toLowerCase();

    roleTitle =
            roleTitle.substring(0,1).toUpperCase()
            + roleTitle.substring(1);


    String name =
            u != null
            && u.getFullName() != null
            && !u.getFullName().trim().isEmpty()
            ? u.getFullName()
            : "Clinic User";


    String initial =
            name.substring(0,1).toUpperCase();


    String status =
            u == null || u.getStatus() == null
            ? "ACTIVE"
            : u.getStatus();


    String professionalLabel =
            roleTitle;


    if (
        doctor != null
        && doctor.getSpecialization() != null
        && !doctor.getSpecialization().trim().isEmpty()
    ) {

        professionalLabel =
                doctor.getSpecialization();

    } else if (
        staff != null
        && staff.getDepartment() != null
        && !staff.getDepartment().trim().isEmpty()
    ) {

        professionalLabel =
                staff.getDepartment();

    } else if (patient != null) {

        professionalLabel =
                "Registered Patient";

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
        My Profile | Sunrise Dental Clinic
    </title>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <div class="wrap">


        <section class="clinic-hero-card">

            <div>

                <div class="clinic-page-eyebrow">
                    Account & Identity
                </div>

                <h1>
                    Professional Profile
                </h1>

                <p>
                    Your verified Sunrise Dental Clinic identity, contact information and role details.
                </p>

            </div>

        </section>


        <%
            if (warning != null) {
        %>

            <div class="clinic-alert warning clinic-section-gap">

                <i class="bi bi-exclamation-triangle-fill"></i>

                <%= warning %>

            </div>

        <%
            }
        %>


        <div class="profile-shell clinic-section-gap">


            <aside class="profile-card">


                <div class="profile-avatar-lg">
                    <%= initial %>
                </div>


                <div class="profile-name">

                    <%=
                        "DOCTOR".equalsIgnoreCase(role)
                        ? "Dr. "
                        : ""
                    %><%= name %>

                </div>


                <div class="profile-role">
                    <%= professionalLabel %>
                </div>


                <%
                    if (doctor != null) {
                %>

                    <div class="profile-fact">

                        <span>
                            Doctor Number
                        </span>

                        <strong>
                            <%= doctor.getDoctorNumber() == null ? "-" : doctor.getDoctorNumber() %>
                        </strong>

                    </div>

                <%
                    } else if (staff != null) {
                %>

                    <div class="profile-fact">

                        <span>
                            Employee Number
                        </span>

                        <strong>
                            <%= staff.getEmployeeNumber() == null ? "-" : staff.getEmployeeNumber() %>
                        </strong>

                    </div>

                <%
                    } else if (patient != null) {
                %>

                    <div class="profile-fact">

                        <span>
                            Patient Number
                        </span>

                        <strong>
                            <%= patient.getPatientNumber() == null ? "-" : patient.getPatientNumber() %>
                        </strong>

                    </div>

                <%
                    } else {
                %>

                    <div class="profile-fact">

                        <span>
                            User ID
                        </span>

                        <strong>
                            #<%= u == null ? 0 : u.getUserId() %>
                        </strong>

                    </div>

                <%
                    }
                %>


                <div class="profile-fact">

                    <span>
                        Account Status
                    </span>

                    <strong>

                        <span class="clinic-badge approved">
                            <%= status %>
                        </span>

                    </strong>

                </div>

            </aside>


            <section class="clinic-panel">


                <div class="clinic-panel-head">

                    <div>

                        <h2>
                            Profile Details
                        </h2>

                        <p>
                            Verified information associated with your clinic account.
                        </p>

                    </div>


                    <span class="clinic-badge">

                        <i class="bi bi-person-check-fill"></i>

                        <%= roleText %>

                    </span>

                </div>


                <div class="clinic-panel-body">


                    <div class="clinical-grid">


                        <div class="clinical-field">

                            <div class="k">
                                Full Name
                            </div>

                            <div class="v">
                                <%= name %>
                            </div>

                        </div>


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

                                <%=
                                    u == null
                                    || u.getEmail() == null
                                    || u.getEmail().trim().isEmpty()
                                    ? "Not provided"
                                    : u.getEmail()
                                %>

                            </div>

                        </div>


                        <div class="clinical-field">

                            <div class="k">
                                Phone
                            </div>

                            <div class="v">

                                <%=
                                    u == null
                                    || u.getPhone() == null
                                    || u.getPhone().trim().isEmpty()
                                    ? "Not provided"
                                    : u.getPhone()
                                %>

                            </div>

                        </div>


                        <%
                            if (doctor != null) {
                        %>


                            <div class="clinical-field">

                                <div class="k">
                                    Specialization
                                </div>

                                <div class="v">
                                    <%= doctor.getSpecialization() == null ? "Not specified" : doctor.getSpecialization() %>
                                </div>

                            </div>


                            <div class="clinical-field">

                                <div class="k">
                                    Qualification
                                </div>

                                <div class="v">
                                    <%= doctor.getQualification() == null ? "Not specified" : doctor.getQualification() %>
                                </div>

                            </div>


                            <div class="clinical-field">

                                <div class="k">
                                    Experience
                                </div>

                                <div class="v">
                                    <%= doctor.getExperienceYears() %> years
                                </div>

                            </div>


                            <div class="clinical-field">

                                <div class="k">
                                    Doctor ID
                                </div>

                                <div class="v">
                                    #<%= doctor.getDoctorId() %>
                                </div>

                            </div>


                            <div class="clinical-field full">

                                <div class="k">
                                    Clinical Responsibility
                                </div>

                                <div class="v">
                                    Review assigned patients, verify Medical Assistant submissions,
                                    approve or reject clinical records, and ensure approved treatment
                                    information is suitable for billing.
                                </div>

                            </div>


                        <%
                            } else if (staff != null) {
                        %>


                            <div class="clinical-field">

                                <div class="k">
                                    Department
                                </div>

                                <div class="v">
                                    <%= staff.getDepartment() == null ? "Not specified" : staff.getDepartment() %>
                                </div>

                            </div>


                            <div class="clinical-field">

                                <div class="k">
                                    Specialization
                                </div>

                                <div class="v">

                                    <%=
                                        staff.getSpecialization() == null
                                        || staff.getSpecialization().trim().isEmpty()
                                        ? "Not specified"
                                        : staff.getSpecialization()
                                    %>

                                </div>

                            </div>


                            <div class="clinical-field">

                                <div class="k">
                                    Qualification
                                </div>

                                <div class="v">

                                    <%=
                                        staff.getQualification() == null
                                        || staff.getQualification().trim().isEmpty()
                                        ? "Not specified"
                                        : staff.getQualification()
                                    %>

                                </div>

                            </div>


                            <div class="clinical-field">

                                <div class="k">
                                    Staff ID
                                </div>

                                <div class="v">
                                    #<%= staff.getStaffId() %>
                                </div>

                            </div>


                            <div class="clinical-field full">

                                <div class="k">
                                    Role Responsibility
                                </div>

                                <div class="v">

                                    <%
                                        if ("ADMIN".equalsIgnoreCase(role)) {
                                    %>

                                        Manage users, staff, appointments, treatments,
                                        system configuration and clinic-wide administrative functions.

                                    <%
                                        } else if ("RECEPTIONIST".equalsIgnoreCase(role)) {
                                    %>

                                        Manage patients, appointment requests,
                                        doctor availability and confirmed clinic schedules.

                                    <%
                                        } else if ("MEDICAL_ASSISTANT".equalsIgnoreCase(role)) {
                                    %>

                                        Prepare clinical records, record treatment information
                                        and submit completed medical work for doctor review.

                                    <%
                                        } else if ("CASHIER".equalsIgnoreCase(role)) {
                                    %>

                                        Process approved treatment billing, record payments
                                        and provide professional patient invoices.

                                    <%
                                        } else {
                                    %>

                                        Perform authorised clinic responsibilities
                                        according to the assigned system role.

                                    <%
                                        }
                                    %>

                                </div>

                            </div>


                        <%
                            } else if (patient != null) {
                        %>


                            <div class="clinical-field">

                                <div class="k">
                                    Date of Birth
                                </div>

                                <div class="v">
                                    <%= patient.getDateOfBirth() == null ? "Not provided" : patient.getDateOfBirth() %>
                                </div>

                            </div>


                            <div class="clinical-field">

                                <div class="k">
                                    Gender
                                </div>

                                <div class="v">
                                    <%= patient.getGender() == null ? "Not provided" : patient.getGender() %>
                                </div>

                            </div>


                            <div class="clinical-field full">

                                <div class="k">
                                    Address
                                </div>

                                <div class="v">

                                    <%=
                                        patient.getAddress() == null
                                        || patient.getAddress().trim().isEmpty()
                                        ? "Not provided"
                                        : patient.getAddress()
                                    %>

                                </div>

                            </div>


                            <div class="clinical-field">

                                <div class="k">
                                    Emergency Contact
                                </div>

                                <div class="v">

                                    <%=
                                        patient.getEmergencyContactName() == null
                                        || patient.getEmergencyContactName().trim().isEmpty()
                                        ? "Not provided"
                                        : patient.getEmergencyContactName()
                                    %>

                                </div>

                            </div>


                            <div class="clinical-field">

                                <div class="k">
                                    Emergency Phone
                                </div>

                                <div class="v">

                                    <%=
                                        patient.getEmergencyContactPhone() == null
                                        || patient.getEmergencyContactPhone().trim().isEmpty()
                                        ? "Not provided"
                                        : patient.getEmergencyContactPhone()
                                    %>

                                </div>

                            </div>


                        <%
                            } else {
                        %>


                            <div class="clinical-field">

                                <div class="k">
                                    Role
                                </div>

                                <div class="v">
                                    <%= roleText %>
                                </div>

                            </div>


                            <div class="clinical-field">

                                <div class="k">
                                    Account Created
                                </div>

                                <div class="v">
                                    <%= u == null || u.getCreatedAt() == null ? "-" : u.getCreatedAt() %>
                                </div>

                            </div>


                        <%
                            }
                        %>

                    </div>


                    <div class="action-banner clinic-section-gap">

                        <div>

                            <strong>

                                <i class="bi bi-shield-lock-fill"></i>

                                Verified role-based account

                            </strong>

                            <p>
                                Profile information is protected by your authenticated clinic role.
                                Use Sign Out after working on a shared computer.
                            </p>

                        </div>


                        <a
                            class="btn btn-outline"
                            href="<%= request.getContextPath() %>/help"
                        >

                            <i class="bi bi-question-circle"></i>

                            Open User Guide

                        </a>

                    </div>

                </div>

            </section>

        </div>

    </div>

</body>

</html>