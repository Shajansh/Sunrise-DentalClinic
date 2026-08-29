<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="com.sunrisedental.model.DoctorOption" %>

<%
    List<DoctorOption> list =
            (List<DoctorOption>) request.getAttribute("doctors");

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
        Doctor Directory | Receptionist
    </title>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <div class="wrap">


        <section class="clinic-hero-card">

            <h1>
                Doctor Directory
            </h1>

            <p>
                Reference active doctors and specializations while handling
                patient requests and appointment scheduling.
            </p>

        </section>


        <section class="clinic-panel clinic-section-gap">

            <div class="clinic-panel-head">

                <div>

                    <h2>
                        Active Doctors
                    </h2>

                    <p>
                        <%= list.size() %> doctor(s) currently available in the clinic directory
                    </p>

                </div>

            </div>


            <div class="clinic-panel-body">

                <%
                    if (list.isEmpty()) {
                %>

                    <div class="clinic-empty">
                        No active doctors are configured.
                    </div>

                <%
                    } else {
                %>

                    <div class="table-wrapper">

                        <table>

                            <thead>

                                <tr>

                                    <th>
                                        Doctor
                                    </th>

                                    <th>
                                        Doctor No.
                                    </th>

                                    <th>
                                        Staff ID
                                    </th>

                                    <th>
                                        Specialization
                                    </th>

                                </tr>

                            </thead>


                            <tbody>

                                <%
                                    for (DoctorOption d : list) {

                                        String dn =
                                                d.getDoctorName() == null
                                                ? "Doctor"
                                                : d.getDoctorName();
                                %>

                                    <tr>

                                        <td>

                                            <div class="clinical-patient">

                                                <div class="clinical-patient-avatar">
                                                    <%= dn.substring(0, 1).toUpperCase() %>
                                                </div>

                                                <div>

                                                    <div class="clinical-patient-name">
                                                        <%= dn %>
                                                    </div>

                                                    <div class="clinical-patient-meta">
                                                        Clinical staff
                                                    </div>

                                                </div>

                                            </div>

                                        </td>


                                        <td>

                                            <%=
                                                d.getDoctorNumber() == null
                                                ? "-"
                                                : d.getDoctorNumber()
                                            %>

                                        </td>


                                        <td>
                                            #<%= d.getStaffId() %>
                                        </td>


                                        <td>

                                            <span class="role-pill">

                                                <%=
                                                    d.getSpecialization() == null
                                                    ? "General Dentistry"
                                                    : d.getSpecialization()
                                                %>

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