<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.sunrisedental.model.AppointmentRequest" %>

<%
    String cp =
            request.getContextPath();

    List<AppointmentRequest> requests =
            (List<AppointmentRequest>) request.getAttribute("requests");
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
        Appointment Requests | Sunrise Dental Clinic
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
                    Patient Portal
                </div>

                <h1>
                    Appointment Requests
                </h1>

                <p>
                    Track your submitted appointment requests
                    and receptionist decisions.
                </p>

            </div>


            <div class="clinic-page-actions">

                <a
                    class="btn clinic-primary-action"
                    href="<%= cp %>/patient/appointment-requests?view=new"
                >

                    <i class="bi bi-calendar-plus-fill"></i>

                    New Appointment Request

                </a>

            </div>

        </div>


        <!-- ========================================
             SUCCESS MESSAGE
             ======================================== -->

        <%
            if (request.getParameter("submitted") != null) {
        %>

            <div class="success">
                Appointment request submitted successfully.
                Receptionist review is pending.
            </div>

        <%
            }
        %>


        <!-- ========================================
             REQUEST HISTORY
             ======================================== -->

        <section class="clinic-panel">


            <!-- PANEL HEADER -->

            <div class="clinic-panel-head">

                <div>

                    <h2>
                        Request History
                    </h2>

                    <p>
                        Your latest appointment requests
                        and their current status.
                    </p>

                </div>

            </div>


            <!-- PANEL BODY -->

            <div class="clinic-panel-body">

                <%
                    if (requests == null || requests.isEmpty()) {
                %>

                    <div class="clinic-empty">
                        No appointment requests yet.
                        Use “New Appointment Request” when you need a visit.
                    </div>


                <%
                    } else {
                %>


                    <div style="overflow:auto">

                        <table>

                            <thead>

                                <tr>

                                    <th>
                                        Doctor
                                    </th>

                                    <th>
                                        Date
                                    </th>

                                    <th>
                                        Time
                                    </th>

                                    <th>
                                        Reason
                                    </th>

                                    <th>
                                        Status
                                    </th>

                                    <th>
                                        Receptionist Note
                                    </th>

                                </tr>

                            </thead>


                            <tbody>

                                <%
                                    for (AppointmentRequest x : requests) {

                                        String st =
                                                x.getStatus() == null
                                                ? "PENDING"
                                                : x.getStatus();
                                %>


                                    <tr>


                                        <!-- DOCTOR -->

                                        <td>

                                            <strong>
                                                <%= x.getDoctorName() %>
                                            </strong>

                                        </td>


                                        <!-- DATE -->

                                        <td>
                                            <%= x.getRequestedDate() %>
                                        </td>


                                        <!-- TIME -->

                                        <td>
                                            <%= x.getRequestedTime() %>
                                        </td>


                                        <!-- REASON -->

                                        <td>

                                            <%=
                                                x.getReason() == null
                                                ? "—"
                                                : x.getReason()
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


                                        <!-- RECEPTIONIST NOTE -->

                                        <td>

                                            <%=
                                                x.getReceptionistNotes() == null
                                                ? "—"
                                                : x.getReceptionistNotes()
                                            %>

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