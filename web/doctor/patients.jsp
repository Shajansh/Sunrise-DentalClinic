<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="com.sunrisedental.model.Patient" %>

<%
    List<Patient> patients =
            (List<Patient>) request.getAttribute("patients");

    if (patients == null) {
        patients = new ArrayList<>();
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
        My Patients | Doctor
    </title>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <div class="wrap">


        <!-- ========================================
             PAGE HERO
             ======================================== -->

        <section class="clinic-hero-card">

            <h1>
                My Patients
            </h1>

            <p>
                Patients linked to your appointment history.
                Use this directory to review identity before
                opening clinical records.
            </p>

        </section>


        <!-- ========================================
             PATIENT DIRECTORY
             ======================================== -->

        <section class="clinic-panel clinic-section-gap">


            <!-- PANEL HEADER -->

            <div class="clinic-panel-head">

                <div>

                    <h2>
                        Patient Directory
                    </h2>

                    <p>
                        <%= patients.size() %> patient(s) linked to your care
                    </p>

                </div>

            </div>


            <!-- PANEL BODY -->

            <div class="clinic-panel-body">

                <%
                    if (patients.isEmpty()) {
                %>

                    <div class="clinic-empty">
                        No patients are currently linked to your appointments.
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
                                        Phone
                                    </th>

                                    <th>
                                        DOB
                                    </th>

                                    <th>
                                        Gender
                                    </th>

                                    <th>
                                        Status
                                    </th>

                                    <th></th>

                                </tr>

                            </thead>


                            <tbody>

                                <%
                                    for (Patient p : patients) {

                                        String pn =
                                                p.getUser() != null
                                                && p.getUser().getFullName() != null
                                                ? p.getUser().getFullName()
                                                : "Patient #" + p.getPatientId();
                                %>


                                    <tr>


                                        <!-- PATIENT -->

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
                                                        <%= p.getPatientNumber() %>
                                                    </div>

                                                </div>

                                            </div>

                                        </td>


                                        <!-- PHONE -->

                                        <td>

                                            <%=
                                                p.getUser() == null
                                                || p.getUser().getPhone() == null
                                                ? "-"
                                                : p.getUser().getPhone()
                                            %>

                                        </td>


                                        <!-- DATE OF BIRTH -->

                                        <td>

                                            <%=
                                                p.getDateOfBirth() == null
                                                ? "-"
                                                : p.getDateOfBirth()
                                            %>

                                        </td>


                                        <!-- GENDER -->

                                        <td>

                                            <%=
                                                p.getGender() == null
                                                ? "-"
                                                : p.getGender()
                                            %>

                                        </td>


                                        <!-- STATUS -->

                                        <td>

                                            <span class="clinic-badge approved">

                                                <%=
                                                    p.getStatus() == null
                                                    ? "ACTIVE"
                                                    : p.getStatus()
                                                %>

                                            </span>

                                        </td>


                                        <!-- MEDICAL RECORDS -->

                                        <td>

                                            <a
                                                class="btn btn-sm btn-outline"
                                                href="<%= cp %>/doctor/medical-records"
                                            >
                                                Medical Records
                                            </a>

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