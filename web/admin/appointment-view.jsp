<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.sunrisedental.model.Appointment" %>

<%
    Appointment a = (Appointment) request.getAttribute("appointment");
    String cp = request.getContextPath();

    if (a == null) {
        response.sendError(404);
        return;
    }

    String status = a.getStatus() == null
            ? "UNKNOWN"
            : a.getStatus();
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
        Appointment #<%= a.getAppointmentId() %>
    </title>

    <style>

        /* ========================================
           DETAIL PAGE LAYOUT
           ======================================== */

        .detail-hero {
            display: grid;
            grid-template-columns: 1.3fr .7fr;
            gap: 18px;
        }


        /* ========================================
           VISIT CARD + REFERENCE CARD
           ======================================== */

        .visit-card,
        .ref-card {
            background: linear-gradient(
                145deg,
                #fff,
                #fffaf7
            );

            border: 1px solid #f0ddd2;
            border-radius: 18px;

            box-shadow:
                0 14px 34px rgba(23, 58, 104, .08);

            overflow: hidden;
        }


        /* ========================================
           VISIT CARD HEADER
           ======================================== */

        .visit-head {
            padding: 20px 22px;

            background: linear-gradient(
                135deg,
                #3a241b,
                #e66020
            );

            color: #fff;

            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .visit-head h2 {
            margin: 0;
            font-size: 16px;
        }

        .big-status {
            padding: 7px 11px;

            border-radius: 999px;

            background: rgba(255, 255, 255, .16);

            border:
                1px solid rgba(255, 255, 255, .22);

            font-size: 9px;
            font-weight: 800;
        }


        /* ========================================
           VISIT CARD BODY
           ======================================== */

        .visit-body {
            padding: 22px;
        }

        .detail-grid {
            display: grid;

            grid-template-columns:
                repeat(2, minmax(0, 1fr));

            gap: 14px;
        }

        .detail-box {
            padding: 15px;

            border-radius: 13px;

            background: linear-gradient(
                135deg,
                #eff6ff,
                #fffaf7
            );

            border: 1px solid #d9e8fa;
        }

        .detail-box.wide {
            grid-column: 1 / -1;
        }

        .detail-box small {
            display: block;

            font-size: 8.5px;

            text-transform: uppercase;

            letter-spacing: .6px;

            color: #7d8da4;

            font-weight: 800;

            margin-bottom: 5px;
        }

        .detail-box strong {
            color: #1b477e;
            font-size: 11.5px;
        }


        /* ========================================
           REFERENCE CARD
           ======================================== */

        .ref-head {
            padding: 18px 20px;

            background: linear-gradient(
                180deg,
                #fffaf7,
                #fff4ed
            );

            border-bottom: 1px solid #f0ddd2;
        }

        .ref-head h3 {
            margin: 0;

            color: #1a467c;

            font-size: 14px;
        }

        .ref-body {
            padding: 17px 20px;
        }


        /* ========================================
           REFERENCE ROW
           ======================================== */

        .ref-row {
            padding: 13px 0;

            border-bottom: 1px solid #e6edf6;

            display: flex;

            justify-content: space-between;

            gap: 12px;
        }

        .ref-row:last-child {
            border-bottom: 0;
        }

        .ref-row span {
            font-size: 9.5px;
            color: #7e8da1;
        }

        .ref-row strong {
            font-size: 10.5px;
            color: #284b77;
        }


        /* ========================================
           RESPONSIVE
           ======================================== */

        @media (max-width: 850px) {

            .detail-hero {
                grid-template-columns: 1fr;
            }

            .detail-grid {
                grid-template-columns: 1fr;
            }

            .detail-box.wide {
                grid-column: auto;
            }
        }

    </style>

</head>


<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <main class="page-content">


        <!-- ========================================
             PAGE TITLE
             ======================================== -->

        <section class="clinic-page-title">

            <div>

                <div class="clinic-page-eyebrow">
                    Administration · Appointment Detail
                </div>

                <h1>
                    Appointment #<%= a.getAppointmentId() %>
                </h1>

                <p>
                    Patient, doctor and scheduling information
                    for this visit.
                </p>

            </div>


            <!-- PAGE ACTIONS -->

            <div class="clinic-page-actions">

                <a
                    class="btn btn-light"
                    href="<%= cp %>/admin/appointments"
                >
                    <i class="bi bi-arrow-left"></i>
                    Back
                </a>


                <%
                    if (!"COMPLETED".equalsIgnoreCase(status)
                            && !"CANCELLED".equalsIgnoreCase(status)
                            && !"REJECTED".equalsIgnoreCase(status)) {
                %>

                    <a
                        class="btn"
                        style="background:
                            linear-gradient(
                                135deg,
                                #ffad32,
                                #e88b00
                            ) !important;"
                        href="<%= cp %>/admin/appointments?editId=<%= a.getAppointmentId() %>"
                    >
                        <i class="bi bi-pencil-square"></i>
                        Edit Appointment
                    </a>

                <%
                    }
                %>

            </div>

        </section>


        <!-- ========================================
             DETAIL LAYOUT
             ======================================== -->

        <div class="detail-hero">


            <!-- ====================================
                 VISIT INFORMATION
                 ==================================== -->

            <section class="visit-card">


                <!-- VISIT HEADER -->

                <div class="visit-head">

                    <h2>
                        <i class="bi bi-calendar2-heart-fill"></i>
                        Visit Information
                    </h2>

                    <span class="big-status">
                        <%= status %>
                    </span>

                </div>


                <!-- VISIT BODY -->

                <div class="visit-body">

                    <div class="detail-grid">


                        <!-- PATIENT -->

                        <div class="detail-box">

                            <small>
                                Patient
                            </small>

                            <strong>
                                <%= a.getPatientName() == null
                                        ? "—"
                                        : a.getPatientName() %>
                            </strong>

                            <div class="cell-sub">
                                <%= a.getPatientNumber() == null
                                        ? "—"
                                        : a.getPatientNumber() %>
                            </div>

                        </div>


                        <!-- ASSIGNED DOCTOR -->

                        <div class="detail-box">

                            <small>
                                Assigned Doctor
                            </small>

                            <strong>
                                <%= a.getDoctorName() == null
                                        ? "—"
                                        : a.getDoctorName() %>
                            </strong>

                            <div class="cell-sub">
                                <%= a.getSpecialization() == null
                                        ? "General Dentistry"
                                        : a.getSpecialization() %>
                            </div>

                        </div>


                        <!-- APPOINTMENT DATE -->

                        <div class="detail-box">

                            <small>
                                Appointment Date
                            </small>

                            <strong>

                                <i class="bi bi-calendar3"></i>

                                <%= a.getAppointmentDate() == null
                                        ? "—"
                                        : a.getAppointmentDate() %>

                            </strong>

                        </div>


                        <!-- APPOINTMENT TIME -->

                        <div class="detail-box">

                            <small>
                                Appointment Time
                            </small>

                            <strong>

                                <i class="bi bi-clock"></i>

                                <%= a.getAppointmentTime() == null
                                        ? "—"
                                        : a.getAppointmentTime() %>

                            </strong>

                        </div>


                        <!-- REASON FOR VISIT -->

                        <div class="detail-box wide">

                            <small>
                                Reason for Visit
                            </small>

                            <strong>
                                <%= a.getReason() == null
                                        ? "—"
                                        : a.getReason() %>
                            </strong>

                        </div>


                        <!-- INTERNAL NOTES -->

                        <div class="detail-box wide">

                            <small>
                                Internal Notes
                            </small>

                            <strong>
                                <%= a.getNotes() == null
                                        ? "No notes recorded."
                                        : a.getNotes() %>
                            </strong>

                        </div>


                    </div>

                </div>

            </section>


            <!-- ====================================
                 APPOINTMENT REFERENCE
                 ==================================== -->

            <aside class="ref-card">


                <!-- REFERENCE HEADER -->

                <div class="ref-head">

                    <h3>
                        Appointment Reference
                    </h3>

                </div>


                <!-- REFERENCE BODY -->

                <div class="ref-body">


                    <!-- APPOINTMENT ID -->

                    <div class="ref-row">

                        <span>
                            Appointment ID
                        </span>

                        <strong>
                            #<%= a.getAppointmentId() %>
                        </strong>

                    </div>


                    <!-- PATIENT NUMBER -->

                    <div class="ref-row">

                        <span>
                            Patient Number
                        </span>

                        <strong>
                            <%= a.getPatientNumber() == null
                                    ? "—"
                                    : a.getPatientNumber() %>
                        </strong>

                    </div>


                    <!-- DOCTOR NUMBER -->

                    <div class="ref-row">

                        <span>
                            Doctor Number
                        </span>

                        <strong>
                            <%= a.getDoctorNumber() == null
                                    ? "—"
                                    : a.getDoctorNumber() %>
                        </strong>

                    </div>


                    <!-- STATUS -->

                    <div class="ref-row">

                        <span>
                            Status
                        </span>

                        <strong>
                            <%= status %>
                        </strong>

                    </div>


                    <!-- CREATED DATE -->

                    <div class="ref-row">

                        <span>
                            Created
                        </span>

                        <strong>
                            <%= a.getCreatedAt() == null
                                    ? "—"
                                    : a.getCreatedAt().toLocalDate() %>
                        </strong>

                    </div>


                </div>

            </aside>

        </div>

    </main>

</body>

</html>