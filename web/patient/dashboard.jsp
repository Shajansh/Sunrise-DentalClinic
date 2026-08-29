<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="com.sunrisedental.model.Patient" %>
<%@ page import="com.sunrisedental.model.Notification" %>

<%
    Patient p =
            (Patient) request.getAttribute("patient");

    int ac =
            request.getAttribute("appointmentCount") == null
            ? 0
            : (Integer) request.getAttribute("appointmentCount");

    int mc =
            request.getAttribute("medicalRecordCount") == null
            ? 0
            : (Integer) request.getAttribute("medicalRecordCount");

    int bc =
            request.getAttribute("billCount") == null
            ? 0
            : (Integer) request.getAttribute("billCount");

    int nc =
            request.getAttribute("unreadNotificationCount") == null
            ? 0
            : (Integer) request.getAttribute("unreadNotificationCount");

    List<Notification> recent =
            (List<Notification>) request.getAttribute("recentNotifications");

    if (recent == null) {
        recent = new ArrayList<>();
    }

    String name =
            p != null
            && p.getUser() != null
            ? p.getUser().getFullName()
            : String.valueOf(session.getAttribute("fullName"));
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
        Patient Portal | Sunrise Dental Clinic
    </title>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <div class="wrap">


        <!-- ========================================
             PAGE TITLE
             ======================================== -->

        <div class="clinic-page-title">

            <div>

                <div class="clinic-page-eyebrow">
                    Patient Portal
                </div>

                <h1>
                    Welcome, <%= name %>
                </h1>

                <p>
                    Your appointments, clinical history
                    and account updates in one secure portal.
                </p>

            </div>


            <div class="clinic-page-actions">

                <span class="role-pill">
                    Patient No. <%= p == null ? "-" : p.getPatientNumber() %>
                </span>

            </div>

        </div>


        <!-- ========================================
             KPI CARDS
             ======================================== -->

        <div class="clinic-kpi-grid">


            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= ac %>
                </div>

                <div class="clinic-kpi-label">
                    Appointments
                </div>

            </div>


            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= mc %>
                </div>

                <div class="clinic-kpi-label">
                    Medical Records
                </div>

            </div>


            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= bc %>
                </div>

                <div class="clinic-kpi-label">
                    Bills
                </div>

            </div>


            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= nc %>
                </div>

                <div class="clinic-kpi-label">
                    Unread Notifications
                </div>

            </div>

        </div>


        <!-- ========================================
             MAIN CONTENT
             ======================================== -->

        <div class="clinic-split">


            <!-- ====================================
                 RECENT NOTIFICATIONS
                 ==================================== -->

            <section class="clinic-panel">

                <div class="clinic-panel-head">

                    <div>

                        <h2>
                            Recent notifications
                        </h2>

                        <p>
                            Appointment, treatment and billing updates
                        </p>

                    </div>

                </div>


                <div class="clinic-panel-body">

                    <%
                        if (recent.isEmpty()) {
                    %>

                        <div class="clinic-empty">
                            No notifications yet.
                        </div>

                    <%
                        } else {

                            for (Notification n : recent) {
                    %>

                                <div class="clinic-list-row">

                                    <div>

                                        <div class="clinic-list-title">

                                            <%= n.getTitle() %>

                                            <%
                                                if (!n.isRead()) {
                                            %>

                                                <span class="clinic-badge unread">
                                                    NEW
                                                </span>

                                            <%
                                                }
                                            %>

                                        </div>


                                        <div class="clinic-list-meta">

                                            <%= n.getMessage() %>

                                            <br>

                                            <%=
                                                n.getCreatedAt() == null
                                                ? ""
                                                : n.getCreatedAt()
                                            %>

                                        </div>

                                    </div>

                                </div>

                    <%
                            }
                        }
                    %>

                </div>

            </section>


            <!-- ====================================
                 PATIENT INFORMATION
                 ==================================== -->

            <section class="clinic-panel">

                <div class="clinic-panel-head">

                    <div>

                        <h3>
                            Patient information
                        </h3>

                        <p>
                            Your registered clinic profile
                        </p>

                    </div>

                </div>


                <div class="clinic-panel-body">


                    <!-- PATIENT NUMBER -->

                    <div class="clinic-info-box">

                        <strong>
                            Patient Number
                        </strong>

                        <p>
                            <%= p == null ? "-" : p.getPatientNumber() %>
                        </p>

                    </div>


                    <!-- REGISTERED ADDRESS -->

                    <div
                        class="clinic-info-box"
                        style="margin-top:10px"
                    >

                        <strong>
                            Registered Address
                        </strong>

                        <p>

                            <%=
                                p == null
                                || p.getAddress() == null
                                ? "Not provided"
                                : p.getAddress()
                            %>

                        </p>

                    </div>


                    <!-- PORTAL USE -->

                    <div
                        class="clinic-info-box"
                        style="margin-top:10px"
                    >

                        <strong>
                            Portal use
                        </strong>

                        <p>
                            Use the left menu to request an appointment,
                            view scheduled visits, medical records,
                            bills and notifications.
                        </p>

                    </div>

                </div>

            </section>

        </div>

    </div>

</body>

</html>