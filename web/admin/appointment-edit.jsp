<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.sunrisedental.model.Appointment" %>

<%
    Appointment a = (Appointment) request.getAttribute("appointment");
    String cp = request.getContextPath();

    if (a == null) {
        response.sendError(404);
        return;
    }
%>

<!DOCTYPE html>
<html>

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Edit Appointment</title>

    <style>
        .edit-shell {
            max-width: 980px;
            margin: auto;
            background: linear-gradient(145deg, #fff, #fffaf7);
            border: 1px solid #d9e5f3;
            border-radius: 19px;
            box-shadow: 0 16px 38px rgba(25, 57, 98, .09);
            overflow: hidden;
        }

        .edit-head {
            padding: 20px 23px;
            background: linear-gradient(
                135deg,
                #3a241b,
                #145eb8 65%,
                #e66020
            );
            color: white;

            display: flex;
            justify-content: space-between;
            align-items: center;
            gap: 15px;
        }

        .edit-head h2 {
            margin: 0;
            font-size: 16px;
        }

        .edit-head p {
            margin: 4px 0 0;
            color: #d3e5fb;
            font-size: 9.5px;
        }

        .edit-status {
            background: rgba(255, 255, 255, .15);
            border: 1px solid rgba(255, 255, 255, .23);
            padding: 7px 11px;
            border-radius: 999px;
            font-size: 9px;
            font-weight: 800;
        }

        .edit-body {
            padding: 24px;
        }

        /* =========================
           LINKED INFORMATION
           ========================= */

        .linked-grid {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 13px;
            margin-bottom: 20px;
        }

        .linked-card {
            padding: 15px;
            border-radius: 13px;
            background: #fff4ed;
            border: 1px solid #d5e6fb;
        }

        .linked-card small {
            display: block;
            color: #8190a5;
            font-size: 8.5px;
            text-transform: uppercase;
            letter-spacing: .55px;
            font-weight: 800;
        }

        .linked-card strong {
            display: block;
            color: #174b84;
            font-size: 11.5px;
            margin-top: 4px;
        }

        /* =========================
           SCHEDULE SECTION
           ========================= */

        .schedule-section {
            padding: 18px;
            border-radius: 14px;
            background: #fbfdff;
            border: 1px solid #e0e8f3;
        }

        .schedule-section h3 {
            font-size: 12px;
            color: #1c4d85;
            margin: 0 0 15px;
        }

        .schedule-grid {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 15px;
        }

        .schedule-grid .full {
            grid-column: 1 / -1;
        }

        /* =========================
           SAVE ACTION BAR
           ========================= */

        .save-bar {
            display: flex;
            justify-content: flex-end;
            gap: 10px;

            margin-top: 20px;
            padding-top: 18px;

            border-top: 1px solid #e3eaf4;
        }

        .save-btn {
            background: linear-gradient(
                135deg,
                #e66020,
                #0d63dc
            ) !important;

            padding: 11px 17px !important;
            font-size: 10px !important;
        }

        /* =========================
           RESPONSIVE
           ========================= */

        @media (max-width: 700px) {

            .linked-grid,
            .schedule-grid {
                grid-template-columns: 1fr;
            }

            .schedule-grid .full {
                grid-column: auto;
            }
        }
    </style>
</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>

    <main class="page-content">

        <!-- =========================
             PAGE HEADER
             ========================= -->
        <section class="clinic-page-title">

            <div>
                <div class="clinic-page-eyebrow">
                    Administration · Scheduling
                </div>

                <h1>Edit Appointment</h1>

                <p>
                    Reschedule the visit while preserving the linked
                    patient and doctor.
                </p>
            </div>

            <div class="clinic-page-actions">
                <a
                    class="btn btn-light"
                    href="<%= cp %>/admin/appointments?viewId=<%= a.getAppointmentId() %>"
                >
                    <i class="bi bi-eye-fill"></i>
                    View Details
                </a>
            </div>

        </section>


        <!-- =========================
             EDIT APPOINTMENT CARD
             ========================= -->
        <section class="edit-shell">

            <!-- Header -->
            <div class="edit-head">

                <div>
                    <h2>
                        Appointment #<%= a.getAppointmentId() %>
                    </h2>

                    <p>
                        Update date, time, reason or internal notes.
                    </p>
                </div>

                <span class="edit-status">
                    <%= a.getStatus() %>
                </span>

            </div>


            <!-- Body -->
            <div class="edit-body">

                <!-- =========================
                     LINKED PATIENT / DOCTOR
                     ========================= -->
                <div class="linked-grid">

                    <div class="linked-card">
                        <small>Patient</small>

                        <strong>
                            <i class="bi bi-person-fill"></i>
                            <%= a.getPatientName() %>
                            ·
                            <%= a.getPatientNumber() %>
                        </strong>
                    </div>


                    <div class="linked-card">
                        <small>Assigned Doctor</small>

                        <strong>
                            <i class="bi bi-person-badge-fill"></i>
                            <%= a.getDoctorName() %>
                            ·
                            <%= a.getSpecialization() %>
                        </strong>
                    </div>

                </div>


                <!-- =========================
                     EDIT FORM
                     ========================= -->
                <form
                    method="post"
                    action="<%= cp %>/admin/appointments"
                >

                    <input
                        type="hidden"
                        name="action"
                        value="update"
                    >

                    <input
                        type="hidden"
                        name="appointmentId"
                        value="<%= a.getAppointmentId() %>"
                    >


                    <!-- Schedule Information -->
                    <div class="schedule-section">

                        <h3>
                            <i class="bi bi-calendar2-week-fill"></i>
                            Schedule &amp; Visit Information
                        </h3>


                        <div class="schedule-grid">

                            <!-- Appointment Date -->
                            <div>
                                <label>Appointment Date</label>

                                <input
                                    type="date"
                                    name="appointmentDate"
                                    required
                                    value="<%= a.getAppointmentDate() %>"
                                >
                            </div>


                            <!-- Appointment Time -->
                            <div>
                                <label>Appointment Time</label>

                                <input
                                    type="time"
                                    name="appointmentTime"
                                    required
                                    value="<%= a.getAppointmentTime() %>"
                                >
                            </div>


                            <!-- Reason -->
                            <div class="full">

                                <label>Reason for Visit</label>

                                <input
                                    name="reason"
                                    value="<%= a.getReason() == null ? "" : a.getReason() %>"
                                    placeholder="Reason for appointment"
                                >

                            </div>


                            <!-- Notes -->
                            <div class="full">

                                <label>Internal Notes</label>

                                <textarea
                                    name="notes"
                                    placeholder="Add scheduling or reception notes"
                                ><%= a.getNotes() == null ? "" : a.getNotes() %></textarea>

                            </div>

                        </div>
                    </div>


                    <!-- =========================
                         ACTION BUTTONS
                         ========================= -->
                    <div class="save-bar">

                        <a
                            class="btn btn-outline"
                            href="<%= cp %>/admin/appointments"
                        >
                            Cancel
                        </a>

                        <button
                            class="save-btn"
                            type="submit"
                        >
                            <i class="bi bi-check2-circle"></i>
                            Save Appointment Changes
                        </button>

                    </div>

                </form>

            </div>

        </section>

    </main>

</body>
</html>