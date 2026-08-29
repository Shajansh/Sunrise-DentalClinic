<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.sunrisedental.model.Appointment" %>

<%
    if (session.getAttribute("user") == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    Integer roleId = (Integer) session.getAttribute("roleId");

    if (roleId == null || roleId != 1) {
        response.sendError(403, "Administrator access required.");
        return;
    }

    List<Appointment> appointments =
            (List<Appointment>) request.getAttribute("appointments");

    String success = request.getParameter("success");
    String error = request.getParameter("error");
    String cp = request.getContextPath();

    int total = appointments == null ? 0 : appointments.size();
    int pending = 0;
    int approved = 0;
    int completed = 0;

    if (appointments != null) {

        for (Appointment a : appointments) {

            String s = a.getStatus();

            if ("PENDING".equalsIgnoreCase(s)) {

                pending++;

            } else if ("APPROVED".equalsIgnoreCase(s)
                    || "SCHEDULED".equalsIgnoreCase(s)) {

                approved++;

            } else if ("COMPLETED".equalsIgnoreCase(s)) {

                completed++;
            }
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
        Appointments | Sunrise Dental Clinic
    </title>

    <style>

        /* ========================================
           KPI CARDS
           ======================================== */

        .appt-kpis {
            display: grid;
            grid-template-columns: repeat(4, minmax(0, 1fr));
            gap: 14px;
            margin: 0 0 18px;
        }

        .appt-kpi {
            position: relative;
            overflow: hidden;

            padding: 18px 19px;

            border-radius: 16px;

            background: linear-gradient(
                145deg,
                #fff,
                #f6faff
            );

            border: 1px solid #dce7f5;

            box-shadow:
                0 10px 26px rgba(25, 58, 102, .07);
        }

        .appt-kpi:before {
            content: "";

            position: absolute;

            right: -22px;
            top: -22px;

            width: 78px;
            height: 78px;

            border-radius: 50%;

            background: rgba(22, 119, 255, .08);
        }

        .appt-kpi span {
            font-size: 9px;
            font-weight: 800;

            text-transform: uppercase;

            letter-spacing: .65px;

            color: #8391a7;
        }

        .appt-kpi strong {
            display: block;

            font-size: 24px;

            color: #123f78;

            margin-top: 3px;
        }

        .appt-kpi i {
            position: absolute;

            right: 17px;
            bottom: 14px;

            font-size: 21px;

            color: #e66020;
        }


        /* ========================================
           APPOINTMENT TABLE SHELL
           ======================================== */

        .admin-table-shell {
            background: linear-gradient(
                145deg,
                #fff,
                #fffaf7
            );

            border: 1px solid #dce6f2;

            border-radius: 18px;

            box-shadow:
                0 14px 34px rgba(25, 54, 92, .08);

            overflow: hidden;
        }


        /* ========================================
           TABLE HEADER
           ======================================== */

        .admin-table-head {
            padding: 17px 19px;

            background: linear-gradient(
                135deg,
                #3a241b,
                #145eb8
            );

            color: #fff;

            display: flex;

            justify-content: space-between;
            align-items: center;

            gap: 15px;
        }

        .admin-table-head h2 {
            margin: 0;
            font-size: 15px;
        }

        .admin-table-head p {
            margin: 3px 0 0;

            font-size: 9.5px;

            color: #d7e7fb;
        }


        /* ========================================
           TABLE
           ======================================== */

        .appt-table-wrap {
            overflow-x: auto;
            padding: 0 16px 16px;
        }

        .appt-table {
            min-width: 1180px;
            margin-top: 16px;
        }


        /* ========================================
           PATIENT / DOCTOR CELLS
           ======================================== */

        .patient-cell,
        .doctor-cell {
            display: flex;

            gap: 9px;

            align-items: center;
        }

        .cell-avatar {
            width: 34px;
            height: 34px;

            border-radius: 10px;

            display: grid;
            place-items: center;

            background: #e9f3ff;

            color: #e66020;

            font-size: 14px;
        }

        .doctor-cell .cell-avatar {
            background: #e9fbf4;
            color: #14804a;
        }

        .cell-name {
            font-weight: 700;

            color: #203b61;

            font-size: 10.5px;
        }

        .cell-sub {
            font-size: 8.5px;

            color: #8d99aa;

            margin-top: 2px;
        }


        /* ========================================
           STATUS
           ======================================== */

        .status-chip {
            display: inline-flex;

            align-items: center;

            gap: 5px;

            padding: 6px 9px;

            border-radius: 999px;

            font-size: 8.5px;

            font-weight: 800;

            text-transform: uppercase;
        }

        .st-pending {
            background: #fff4da;
            color: #ad6a00;
        }

        .st-approved,
        .st-scheduled {
            background: #e8f4ff;
            color: #1263bd;
        }

        .st-completed {
            background: #e8f8ef;
            color: #147849;
        }

        .st-rejected,
        .st-cancelled {
            background: #ffe9eb;
            color: #c13743;
        }


        /* ========================================
           ACTION BUTTONS
           ======================================== */

        .action-stack {
            display: flex;

            gap: 7px;

            align-items: center;

            flex-wrap: wrap;

            min-width: 285px;
        }

        .action-stack form {
            margin: 0;
        }

        .appt-action {
            height: 34px !important;

            padding: 0 11px !important;

            border-radius: 9px !important;

            font-size: 9px !important;

            font-weight: 800 !important;

            box-shadow: none !important;
        }

        .appt-action.view {
            background: linear-gradient(
                135deg,
                #e66020,
                #0d63dc
            ) !important;

            color: #fff !important;
        }

        .appt-action.edit {
            background: linear-gradient(
                135deg,
                #ffad32,
                #e88b00
            ) !important;

            color: #fff !important;
        }

        .appt-action.approve {
            background: linear-gradient(
                135deg,
                #20a76d,
                #14804a
            ) !important;
        }

        .appt-action.reject,
        .appt-action.cancel {
            background: #fff !important;

            color: #c23a45 !important;

            border: 1px solid #f1bcc1 !important;
        }


        /* ========================================
           EMPTY STATE
           ======================================== */

        .empty-modern {
            padding: 55px 20px;

            text-align: center;

            color: #8996a8;
        }

        .empty-modern i {
            font-size: 38px;

            color: #b9c9dd;
        }

        .empty-modern h3 {
            color: #284c79;

            margin: 8px 0 4px;
        }


        /* ========================================
           ALERT MESSAGES
           ======================================== */

        .alert-box {
            margin: 0 0 15px;

            padding: 11px 14px;

            border-radius: 11px;

            font-size: 10px;

            font-weight: 600;
        }

        .alert-ok {
            background: #e8f8ef;

            color: #126c40;

            border: 1px solid #ccebd9;
        }

        .alert-bad {
            background: #fff0f1;

            color: #ae2d38;

            border: 1px solid #ffd8dc;
        }


        /* ========================================
           RESPONSIVE
           ======================================== */

        @media (max-width: 900px) {

            .appt-kpis {
                grid-template-columns: repeat(2, 1fr);
            }
        }

        @media (max-width: 560px) {

            .appt-kpis {
                grid-template-columns: 1fr;
            }
        }

    </style>

</head>


<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <main class="page-content">


        <!-- ========================================
             PAGE HEADER
             ======================================== -->

        <section class="clinic-page-title">

            <div>

                <div class="clinic-page-eyebrow">
                    Administration · Scheduling
                </div>

                <h1>
                    Appointment Management
                </h1>

                <p>
                    Review patient visits, doctor assignments and
                    appointment status from one workspace.
                </p>

            </div>


            <div class="clinic-page-actions">

                <span class="role-pill">

                    <i class="bi bi-shield-check"></i>

                    Administrator

                </span>

            </div>

        </section>


        <!-- ========================================
             KPI CARDS
             ======================================== -->

        <div class="appt-kpis">


            <!-- TOTAL -->

            <div class="appt-kpi">

                <span>
                    Total Appointments
                </span>

                <strong>
                    <%= total %>
                </strong>

                <i class="bi bi-calendar2-week-fill"></i>

            </div>


            <!-- PENDING -->

            <div class="appt-kpi">

                <span>
                    Pending Review
                </span>

                <strong>
                    <%= pending %>
                </strong>

                <i class="bi bi-hourglass-split"></i>

            </div>


            <!-- APPROVED -->

            <div class="appt-kpi">

                <span>
                    Scheduled / Approved
                </span>

                <strong>
                    <%= approved %>
                </strong>

                <i class="bi bi-calendar-check-fill"></i>

            </div>


            <!-- COMPLETED -->

            <div class="appt-kpi">

                <span>
                    Completed
                </span>

                <strong>
                    <%= completed %>
                </strong>

                <i class="bi bi-check2-circle"></i>

            </div>

        </div>


        <!-- ========================================
             SUCCESS MESSAGE
             ======================================== -->

        <%
            if (success != null) {
        %>

            <div class="alert-box alert-ok">

                <i class="bi bi-check-circle-fill"></i>

                Appointment action completed successfully.

            </div>

        <%
            }
        %>


        <!-- ========================================
             ERROR MESSAGE
             ======================================== -->

        <%
            if (error != null) {
        %>

            <div class="alert-box alert-bad">

                <i class="bi bi-exclamation-triangle-fill"></i>

                Unable to process the appointment.

                <%=
                    (!"invalid".equals(error)
                            && !"approve".equals(error)
                            && !"reject".equals(error)
                            && !"cancel".equals(error)
                            && !"action".equals(error))
                            ? error
                            : ""
                %>

            </div>

        <%
            }
        %>


        <!-- ========================================
             APPOINTMENT TABLE SECTION
             ======================================== -->

        <section class="admin-table-shell">


            <!-- TABLE HEADER -->

            <div class="admin-table-head">

                <div>

                    <h2>
                        <i class="bi bi-calendar-check-fill"></i>
                        All Appointments
                    </h2>

                    <p>
                        Use View for full details and Edit
                        to reschedule an active visit.
                    </p>

                </div>


                <span style="font-size: 10px; font-weight: 700;">
                    <%= total %> records
                </span>

            </div>


            <!-- ====================================
                 EMPTY APPOINTMENT STATE
                 ==================================== -->

            <%
                if (appointments == null || appointments.isEmpty()) {
            %>

                <div class="empty-modern">

                    <i class="bi bi-calendar-x"></i>

                    <h3>
                        No appointments yet
                    </h3>

                    <p>
                        Appointments created by reception or approved
                        patient requests will appear here.
                    </p>

                </div>


            <%
                } else {
            %>


                <!-- ================================
                     APPOINTMENT TABLE
                     ================================ -->

                <div class="appt-table-wrap">

                    <table class="appt-table">

                        <thead>

                            <tr>

                                <th>ID</th>

                                <th>Patient</th>

                                <th>Doctor</th>

                                <th>Date &amp; Time</th>

                                <th>Reason</th>

                                <th>Status</th>

                                <th>Actions</th>

                            </tr>

                        </thead>


                        <tbody>

                            <%
                                for (Appointment a : appointments) {

                                    String s =
                                            a.getStatus() == null
                                            ? "UNKNOWN"
                                            : a.getStatus();

                                    String sc = "st-pending";

                                    if ("APPROVED".equalsIgnoreCase(s)) {

                                        sc = "st-approved";

                                    } else if ("SCHEDULED".equalsIgnoreCase(s)) {

                                        sc = "st-scheduled";

                                    } else if ("COMPLETED".equalsIgnoreCase(s)) {

                                        sc = "st-completed";

                                    } else if ("REJECTED".equalsIgnoreCase(s)) {

                                        sc = "st-rejected";

                                    } else if ("CANCELLED".equalsIgnoreCase(s)) {

                                        sc = "st-cancelled";
                                    }
                            %>


                                <tr>


                                    <!-- =========================
                                         APPOINTMENT ID
                                         ========================= -->

                                    <td>

                                        <strong style="color: #174a85;">
                                            #<%= a.getAppointmentId() %>
                                        </strong>

                                    </td>


                                    <!-- =========================
                                         PATIENT
                                         ========================= -->

                                    <td>

                                        <div class="patient-cell">

                                            <div class="cell-avatar">

                                                <i class="bi bi-person-fill"></i>

                                            </div>


                                            <div>

                                                <div class="cell-name">

                                                    <%=
                                                        a.getPatientName() == null
                                                        ? "—"
                                                        : a.getPatientName()
                                                    %>

                                                </div>


                                                <div class="cell-sub">

                                                    <%=
                                                        a.getPatientNumber() == null
                                                        ? "No patient number"
                                                        : a.getPatientNumber()
                                                    %>

                                                </div>

                                            </div>

                                        </div>

                                    </td>


                                    <!-- =========================
                                         DOCTOR
                                         ========================= -->

                                    <td>

                                        <div class="doctor-cell">

                                            <div class="cell-avatar">

                                                <i class="bi bi-person-badge-fill"></i>

                                            </div>


                                            <div>

                                                <div class="cell-name">

                                                    <%=
                                                        a.getDoctorName() == null
                                                        ? "—"
                                                        : a.getDoctorName()
                                                    %>

                                                </div>


                                                <div class="cell-sub">

                                                    <%=
                                                        a.getSpecialization() == null
                                                        ? "General Dentistry"
                                                        : a.getSpecialization()
                                                    %>

                                                </div>

                                            </div>

                                        </div>

                                    </td>


                                    <!-- =========================
                                         DATE AND TIME
                                         ========================= -->

                                    <td>

                                        <strong>

                                            <%=
                                                a.getAppointmentDate() == null
                                                ? "—"
                                                : a.getAppointmentDate()
                                            %>

                                        </strong>


                                        <div class="cell-sub">

                                            <i class="bi bi-clock"></i>

                                            <%=
                                                a.getAppointmentTime() == null
                                                ? "—"
                                                : a.getAppointmentTime()
                                            %>

                                        </div>

                                    </td>


                                    <!-- =========================
                                         REASON
                                         ========================= -->

                                    <td>

                                        <%=
                                            a.getReason() == null
                                            ? "—"
                                            : a.getReason()
                                        %>

                                    </td>


                                    <!-- =========================
                                         STATUS
                                         ========================= -->

                                    <td>

                                        <span class="status-chip <%= sc %>">

                                            <i
                                                class="bi bi-circle-fill"
                                                style="font-size: 5px;"
                                            ></i>

                                            <%= s %>

                                        </span>

                                    </td>


                                    <!-- =========================
                                         ACTIONS
                                         ========================= -->

                                    <td>

                                        <div class="action-stack">


                                            <!-- VIEW DETAILS -->

                                            <a
                                                class="btn appt-action view"
                                                href="<%= cp %>/admin/appointments?viewId=<%= a.getAppointmentId() %>"
                                            >

                                                <i class="bi bi-eye-fill"></i>

                                                View Details

                                            </a>


                                            <!-- EDIT -->

                                            <%
                                                if (!"COMPLETED".equalsIgnoreCase(s)
                                                        && !"CANCELLED".equalsIgnoreCase(s)
                                                        && !"REJECTED".equalsIgnoreCase(s)) {
                                            %>

                                                <a
                                                    class="btn appt-action edit"
                                                    href="<%= cp %>/admin/appointments?editId=<%= a.getAppointmentId() %>"
                                                >

                                                    <i class="bi bi-pencil-square"></i>

                                                    Edit

                                                </a>

                                            <%
                                                }
                                            %>


                                            <!-- PENDING ACTIONS -->

                                            <%
                                                if ("PENDING".equalsIgnoreCase(s)) {
                                            %>


                                                <!-- APPROVE -->

                                                <form
                                                    method="post"
                                                    action="<%= cp %>/admin/appointments"
                                                >

                                                    <input
                                                        type="hidden"
                                                        name="appointmentId"
                                                        value="<%= a.getAppointmentId() %>"
                                                    >

                                                    <input
                                                        type="hidden"
                                                        name="action"
                                                        value="approve"
                                                    >

                                                    <button
                                                        class="appt-action approve"
                                                        onclick="return confirm('Approve this appointment?')"
                                                    >

                                                        <i class="bi bi-check-lg"></i>

                                                        Approve

                                                    </button>

                                                </form>


                                                <!-- REJECT -->

                                                <form
                                                    method="post"
                                                    action="<%= cp %>/admin/appointments"
                                                >

                                                    <input
                                                        type="hidden"
                                                        name="appointmentId"
                                                        value="<%= a.getAppointmentId() %>"
                                                    >

                                                    <input
                                                        type="hidden"
                                                        name="action"
                                                        value="reject"
                                                    >

                                                    <button
                                                        class="appt-action reject"
                                                        onclick="return confirm('Reject this appointment?')"
                                                    >

                                                        <i class="bi bi-x-lg"></i>

                                                        Reject

                                                    </button>

                                                </form>


                                            <%
                                                }
                                            %>


                                            <!-- CANCEL -->

                                            <%
                                                if (!"COMPLETED".equalsIgnoreCase(s)
                                                        && !"CANCELLED".equalsIgnoreCase(s)
                                                        && !"REJECTED".equalsIgnoreCase(s)) {
                                            %>

                                                <form
                                                    method="post"
                                                    action="<%= cp %>/admin/appointments"
                                                >

                                                    <input
                                                        type="hidden"
                                                        name="appointmentId"
                                                        value="<%= a.getAppointmentId() %>"
                                                    >

                                                    <input
                                                        type="hidden"
                                                        name="action"
                                                        value="cancel"
                                                    >

                                                    <button
                                                        class="appt-action cancel"
                                                        onclick="return confirm('Cancel this appointment?')"
                                                    >

                                                        <i class="bi bi-slash-circle"></i>

                                                        Cancel

                                                    </button>

                                                </form>

                                            <%
                                                }
                                            %>


                                        </div>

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


        </section>

    </main>

</body>

</html>