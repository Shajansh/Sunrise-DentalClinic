<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="java.time.LocalDate" %>
<%@ page import="com.sunrisedental.model.Appointment" %>

<%
    List<Appointment> list =
            (List<Appointment>) request.getAttribute("appointments");

    if (list == null) {
        list = new ArrayList<>();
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
        Today's Schedule | Receptionist
    </title>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <div class="wrap">


        <section class="clinic-hero-card">

            <h1>
                Today's Schedule
            </h1>

            <p>
                Front-desk overview of patient visits scheduled for <%= LocalDate.now() %>.
            </p>

            <div class="clinic-hero-meta">

                <span>
                    <%= list.size() %> appointment(s)
                </span>

            </div>

        </section>


        <section class="clinic-panel clinic-section-gap">


            <div class="clinic-panel-head">

                <div>

                    <h2>
                        Appointment Queue
                    </h2>

                    <p>
                        Patient and doctor schedule for today
                    </p>

                </div>

            </div>


            <div class="clinic-panel-body">

                <%
                    if (list.isEmpty()) {
                %>

                    <div class="clinic-empty">
                        No appointments are scheduled for today.
                    </div>

                <%
                    } else {
                %>

                    <div class="table-wrapper">

                        <table>

                            <thead>

                                <tr>

                                    <th>
                                        Patient
                                    </th>

                                    <th>
                                        Doctor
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

                                </tr>

                            </thead>


                            <tbody>

                                <%
                                    for (Appointment a : list) {

                                        String pn =
                                                a.getPatientName() == null
                                                ? "Patient #" + a.getPatientId()
                                                : a.getPatientName();
                                %>

                                    <tr>

                                        <td>

                                            <div class="clinical-patient">

                                                <div class="clinical-patient-avatar">
                                                    <%= pn.substring(0, 1).toUpperCase() %>
                                                </div>

                                                <div>

                                                    <div class="clinical-patient-name">
                                                        <%= pn %>
                                                    </div>

                                                    <div class="clinical-patient-meta">
                                                        Appointment #<%= a.getAppointmentId() %>
                                                    </div>

                                                </div>

                                            </div>

                                        </td>


                                        <td>

                                            <%=
                                                a.getDoctorName() == null
                                                ? "Doctor #" + a.getDoctorId()
                                                : a.getDoctorName()
                                            %>

                                        </td>


                                        <td>

                                            <strong>
                                                <%= a.getAppointmentTime() %>
                                            </strong>

                                        </td>


                                        <td>
                                            <%= a.getReason() == null ? "Dental visit" : a.getReason() %>
                                        </td>


                                        <td>

                                            <span class="clinic-badge pending">
                                                <%= a.getStatus() %>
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