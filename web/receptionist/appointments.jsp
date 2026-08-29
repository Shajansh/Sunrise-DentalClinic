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
        content="width=device-width,initial-scale=1"
    >

    <title>
        Appointments | Sunrise Dental Clinic
    </title>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <div class="wrap">


        <div class="clinic-page-title">

            <div>

                <div class="clinic-page-eyebrow">
                    Front Desk
                </div>

                <h1>
                    Appointment Management
                </h1>

                <p>
                    Review confirmed clinic visits and create appointments
                    for walk-in or phone patients.
                </p>

            </div>


            <div class="clinic-page-actions">

                <span class="role-pill">
                    <%= list.size() %> appointments
                </span>

                <a
                    class="btn clinic-primary-action"
                    href="<%= cp %>/receptionist/book-appointment"
                >

                    <i class="bi bi-calendar-plus-fill"></i>

                    Book Appointment

                </a>

            </div>

        </div>


        <%
            if ("1".equals(request.getParameter("created"))) {
        %>

            <div class="success">
                Appointment created successfully and assigned to the selected doctor.
            </div>

        <%
            }
        %>


        <section class="clinic-panel">

            <div class="clinic-panel-head">

                <div>

                    <h2>
                        All Appointments
                    </h2>

                    <p>
                        Scheduled patient visits across the clinic.
                    </p>

                </div>

            </div>


            <div class="clinic-panel-body">

                <%
                    if (list.isEmpty()) {
                %>

                    <div class="clinic-empty">
                        No appointments found. Use “Book Appointment” to schedule a visit.
                    </div>

                <%
                    } else {
                %>

                    <div style="overflow:auto">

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

                                        <td>

                                            <strong>

                                                <%=
                                                    a.getPatientName() == null
                                                    ? "Patient #" + a.getPatientId()
                                                    : a.getPatientName()
                                                %>

                                            </strong>

                                            <div
                                                class="muted"
                                                style="font-size:9px"
                                            >
                                                Appointment #<%= a.getAppointmentId() %>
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
                                            <%= a.getAppointmentDate() %>
                                        </td>


                                        <td>
                                            <%= a.getAppointmentTime() %>
                                        </td>


                                        <td>

                                            <%=
                                                a.getReason() == null
                                                ? "—"
                                                : a.getReason()
                                            %>

                                        </td>


                                        <td>

                                            <span class="clinic-badge <%= st.toLowerCase() %>">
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