<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.sunrisedental.model.Appointment" %>

<%
    List<Appointment> list =
            (List<Appointment>) request.getAttribute("appointments");

    if (list == null) {
        list = new java.util.ArrayList<>();
    }

    String cp =
            request.getContextPath();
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
        My Appointments | Sunrise Dental Clinic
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
                    My Appointments
                </h1>

                <p>
                    View your confirmed clinic visits
                    and upcoming dental appointments.
                </p>

            </div>


            <div class="clinic-page-actions">

                <a
                    class="btn clinic-primary-action"
                    href="<%= cp %>/patient/appointment-requests?view=new"
                >

                    <i class="bi bi-calendar-plus-fill"></i>

                    Request Appointment

                </a>

            </div>

        </div>


        <!-- ========================================
             SCHEDULED VISITS
             ======================================== -->

        <section class="clinic-panel">


            <!-- PANEL HEADER -->

            <div class="clinic-panel-head">

                <div>

                    <h2>
                        Scheduled Visits
                    </h2>

                    <p>
                        Appointments confirmed by the Sunrise Dental Clinic
                        reception team.
                    </p>

                </div>

            </div>


            <!-- PANEL BODY -->

            <div class="clinic-panel-body">

                <%
                    if (list.isEmpty()) {
                %>

                    <div class="clinic-empty">
                        No confirmed appointments yet.
                        Use “Request Appointment” when you need a visit.
                    </div>

                <%
                    } else {
                %>


                    <div style="overflow:auto">

                        <table>

                            <thead>

                                <tr>

                                    <th>
                                        Date
                                    </th>

                                    <th>
                                        Time
                                    </th>

                                    <th>
                                        Doctor
                                    </th>

                                    <th>
                                        Reason
                                    </th>

                                    <th>
                                        Status
                                    </th>

                                </tr>

                            </thead>


                            <tbody>

                                <%
                                    for (Appointment a : list) {

                                        String st =
                                                a.getStatus() == null
                                                ? "SCHEDULED"
                                                : a.getStatus();
                                %>


                                    <tr>


                                        <!-- DATE -->

                                        <td>

                                            <strong>
                                                <%= a.getAppointmentDate() %>
                                            </strong>

                                        </td>


                                        <!-- TIME -->

                                        <td>
                                            <%= a.getAppointmentTime() %>
                                        </td>


                                        <!-- DOCTOR -->

                                        <td>

                                            <%=
                                                a.getDoctorName() == null
                                                ? "—"
                                                : a.getDoctorName()
                                            %>

                                        </td>


                                        <!-- REASON -->

                                        <td>

                                            <%=
                                                a.getReason() == null
                                                ? "—"
                                                : a.getReason()
                                            %>

                                        </td>


                                        <!-- STATUS -->

                                        <td>

                                            <span
                                                class="clinic-badge <%= st.toLowerCase() %>"
                                            >
                                                <%= st %>
                                            </span>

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