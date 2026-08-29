<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="com.sunrisedental.model.Patient" %>

<%
    Patient p =
            (Patient) request.getAttribute("createdPatient");

    String u =
            (String) request.getAttribute("temporaryUsername");

    String pw =
            (String) request.getAttribute("temporaryPassword");

    if (p == null) {
        response.sendRedirect(
                request.getContextPath() + "/receptionist/patients"
        );
        return;
    }

    String name =
            p.getUser() == null
            ? "Patient"
            : p.getUser().getFullName();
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
        Patient Registered | Sunrise Dental Clinic
    </title>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <div class="wrap">


        <section class="clinic-hero-card">

            <h1>
                Patient Registered Successfully
            </h1>

            <p>
                The patient profile and portal access have been created.
                Provide the temporary credentials securely.
            </p>

        </section>


        <div class="clinic-split clinic-section-gap">


            <section class="clinic-panel">

                <div class="clinic-panel-head">

                    <div>

                        <h2>
                            <%= name %>
                        </h2>

                        <p>
                            Registration summary
                        </p>

                    </div>


                    <span class="clinic-badge approved">
                        Created
                    </span>

                </div>


                <div class="clinic-panel-body">


                    <div class="clinical-grid">


                        <div class="clinical-field">

                            <div class="k">
                                Patient Number
                            </div>

                            <div class="v">
                                <%= p.getPatientNumber() %>
                            </div>

                        </div>


                        <div class="clinical-field">

                            <div class="k">
                                Patient ID
                            </div>

                            <div class="v">
                                #<%= p.getPatientId() %>
                            </div>

                        </div>

                    </div>


                    <div class="action-banner clinic-section-gap">

                        <div>

                            <strong>
                                Next recommended step
                            </strong>

                            <p>
                                Book the patient's first appointment or return
                                to the patient directory.
                            </p>

                        </div>

                    </div>


                    <div class="clinic-form-actions">


                        <a
                            class="btn"
                            href="<%= request.getContextPath() %>/receptionist/book-appointment?patientId=<%= p.getPatientId() %>"
                        >
                            Book First Appointment
                        </a>


                        <a
                            class="btn btn-outline"
                            href="<%= request.getContextPath() %>/receptionist/patients"
                        >
                            Patient List
                        </a>

                    </div>

                </div>

            </section>


            <aside class="clinic-panel">

                <div class="clinic-panel-head">

                    <div>

                        <h3>
                            Temporary Portal Credentials
                        </h3>

                        <p>
                            Share privately with the patient
                        </p>

                    </div>

                </div>


                <div class="clinic-panel-body">


                    <div class="clinic-info-box">

                        <strong>
                            Username
                        </strong>

                        <p style="font-size:15px;font-weight:800;color:#392820">
                            <%= u == null ? "-" : u %>
                        </p>

                    </div>


                    <div
                        class="clinic-info-box"
                        style="margin-top:10px"
                    >

                        <strong>
                            Temporary Password
                        </strong>

                        <p style="font-size:15px;font-weight:800;color:#392820">
                            <%= pw == null ? "-" : pw %>
                        </p>

                    </div>


                    <div
                        class="hint"
                        style="margin-top:12px"
                    >
                        The patient can use these credentials to access
                        appointments, notifications, medical records and bills.
                    </div>

                </div>

            </aside>

        </div>

    </div>

</body>

</html>