<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="com.sunrisedental.model.User" %>

<%
    String cp = request.getContextPath();

    String name = (String) session.getAttribute("fullName");

    if (name == null) {
        name = (String) session.getAttribute("username");
    }

    int totalUsers =
            request.getAttribute("totalUsers") == null
            ? 0
            : (Integer) request.getAttribute("totalUsers");

    int activeUsers =
            request.getAttribute("activeUsers") == null
            ? 0
            : (Integer) request.getAttribute("activeUsers");

    int patientCount =
            request.getAttribute("patientCount") == null
            ? 0
            : (Integer) request.getAttribute("patientCount");

    int doctorCount =
            request.getAttribute("doctorCount") == null
            ? 0
            : (Integer) request.getAttribute("doctorCount");

    int todayAppointments =
            request.getAttribute("todayAppointments") == null
            ? 0
            : (Integer) request.getAttribute("todayAppointments");

    int scheduledAppointments =
            request.getAttribute("scheduledAppointments") == null
            ? 0
            : (Integer) request.getAttribute("scheduledAppointments");

    List<User> recentUsers =
            (List<User>) request.getAttribute("recentUsers");

    if (recentUsers == null) {
        recentUsers = new ArrayList<>();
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
        Admin Dashboard | Sunrise Dental Clinic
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
                    Administration
                </div>

                <h1>
                    System overview
                </h1>

                <p>
                    Clinic activity, user access and operational
                    health at a glance.
                </p>

            </div>

        </div>


        <!-- ========================================
             KPI OVERVIEW
             ======================================== -->

        <div class="clinic-kpi-grid">


            <!-- TOTAL USERS -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= totalUsers %>
                </div>

                <div class="clinic-kpi-label">
                    Total Users
                </div>

            </div>


            <!-- ACTIVE ACCOUNTS -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= activeUsers %>
                </div>

                <div class="clinic-kpi-label">
                    Active Accounts
                </div>

            </div>


            <!-- PATIENTS -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= patientCount %>
                </div>

                <div class="clinic-kpi-label">
                    Registered Patients
                </div>

            </div>


            <!-- DOCTORS -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= doctorCount %>
                </div>

                <div class="clinic-kpi-label">
                    Doctors
                </div>

            </div>

        </div>


        <!-- ========================================
             MAIN DASHBOARD CONTENT
             ======================================== -->

        <div class="clinic-split">


            <!-- ====================================
                 RECENT USERS
                 ==================================== -->

            <section class="clinic-panel">


                <!-- PANEL HEADER -->

                <div class="clinic-panel-head">

                    <div>

                        <h2>
                            Recent user accounts
                        </h2>

                        <p>
                            Newest accounts created in the system
                        </p>

                    </div>


                    <a
                        class="btn btn-outline btn-sm"
                        href="<%= cp %>/admin/users"
                    >
                        Manage users
                    </a>

                </div>


                <!-- PANEL BODY -->

                <div class="clinic-panel-body">


                    <%
                        if (recentUsers.isEmpty()) {
                    %>

                        <div class="clinic-empty">
                            No user accounts found.
                        </div>


                    <%
                        } else {
                    %>


                        <table>

                            <thead>

                                <tr>
                                    <th>User</th>
                                    <th>Username</th>
                                    <th>Role</th>
                                    <th>Status</th>
                                </tr>

                            </thead>


                            <tbody>

                                <%
                                    for (User u : recentUsers) {

                                        String role =
                                                u.getRoleId() == 1
                                                ? "Admin"
                                                : u.getRoleId() == 2
                                                ? "Receptionist"
                                                : u.getRoleId() == 3
                                                ? "Doctor"
                                                : u.getRoleId() == 4
                                                ? "Medical Assistant"
                                                : u.getRoleId() == 5
                                                ? "Cashier"
                                                : "Patient";
                                %>


                                    <tr>


                                        <!-- USER -->

                                        <td>

                                            <strong>
                                                <%= u.getFullName() %>
                                            </strong>

                                            <div
                                                class="muted"
                                                style="font-size: 11px;"
                                            >
                                                <%=
                                                    u.getEmail() == null
                                                    ? ""
                                                    : u.getEmail()
                                                %>
                                            </div>

                                        </td>


                                        <!-- USERNAME -->

                                        <td>
                                            <%= u.getUsername() %>
                                        </td>


                                        <!-- ROLE -->

                                        <td>

                                            <span class="role-pill">
                                                <%= role %>
                                            </span>

                                        </td>


                                        <!-- STATUS -->

                                        <td>

                                            <span
                                                class="user-status <%=
                                                    "ACTIVE".equalsIgnoreCase(
                                                        u.getStatus()
                                                    )
                                                    ? "active"
                                                    : "inactive"
                                                %>"
                                            >
                                                <%= u.getStatus() %>
                                            </span>

                                        </td>

                                    </tr>


                                <%
                                    }
                                %>

                            </tbody>

                        </table>


                    <%
                        }
                    %>

                </div>

            </section>


            <!-- ====================================
                 RIGHT SIDE PANELS
                 ==================================== -->

            <div class="clinic-stack">


                <!-- ================================
                     TODAY AT THE CLINIC
                     ================================ -->

                <section class="clinic-panel">


                    <!-- PANEL HEADER -->

                    <div class="clinic-panel-head">

                        <div>

                            <h3>
                                Today at the clinic
                            </h3>

                            <p>
                                Appointment activity
                            </p>

                        </div>

                    </div>


                    <!-- PANEL BODY -->

                    <div class="clinic-panel-body">


                        <!-- TODAY APPOINTMENTS -->

                        <div class="clinic-list-row">

                            <div>

                                <div class="clinic-list-title">
                                    Today's appointments
                                </div>

                                <div class="clinic-list-meta">
                                    All scheduled visits for today
                                </div>

                            </div>


                            <strong>
                                <%= todayAppointments %>
                            </strong>

                        </div>


                        <!-- SCHEDULED APPOINTMENTS -->

                        <div class="clinic-list-row">

                            <div>

                                <div class="clinic-list-title">
                                    Scheduled appointments
                                </div>

                                <div class="clinic-list-meta">
                                    Upcoming confirmed visits
                                </div>

                            </div>


                            <strong>
                                <%= scheduledAppointments %>
                            </strong>

                        </div>

                    </div>

                </section>


                <!-- ================================
                     SYSTEM STATUS
                     ================================ -->

                <section class="clinic-panel">


                    <!-- PANEL HEADER -->

                    <div class="clinic-panel-head">

                        <div>

                            <h3>
                                System status
                            </h3>

                            <p>
                                Core application services
                            </p>

                        </div>

                    </div>


                    <!-- PANEL BODY -->

                    <div class="clinic-panel-body">


                        <!-- DATABASE STATUS -->

                        <div class="clinic-list-row">

                            <div>

                                <div class="clinic-list-title">
                                    Database
                                </div>

                                <div class="clinic-list-meta">
                                    MySQL connection
                                </div>

                            </div>


                            <span class="user-status active">
                                ONLINE
                            </span>

                        </div>


                        <!-- APPLICATION STATUS -->

                        <div class="clinic-list-row">

                            <div>

                                <div class="clinic-list-title">
                                    Application
                                </div>

                                <div class="clinic-list-meta">
                                    Tomcat web application
                                </div>

                            </div>


                            <span class="user-status active">
                                RUNNING
                            </span>

                        </div>


                        <!-- ACCESS MANAGEMENT INFO -->

                        <div
                            class="clinic-info-box"
                            style="margin-top: 14px;"
                        >

                            <strong>
                                Access management
                            </strong>

                            <p>
                                Use Users to edit, deactivate or safely
                                remove unused accounts. Staff and
                                patient-linked accounts are retained
                                for audit/history.
                            </p>

                        </div>

                    </div>

                </section>

            </div>

        </div>

    </div>

</body>

</html>