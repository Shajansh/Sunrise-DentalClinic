<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="com.sunrisedental.model.Patient" %>

<%
    List<Patient> ps =
            (List<Patient>) request.getAttribute("patients");

    if (ps == null) {
        ps = new ArrayList<>();
    }

    String cp =
            request.getContextPath();

    String search =
            request.getParameter("search");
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
        Patients | Medical Assistant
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
                Patient Directory
            </h1>

            <p>
                Review patient identity and contact information
                before beginning clinical work.
            </p>

        </section>


        <!-- ========================================
             PATIENT LIST
             ======================================== -->

        <section class="clinic-panel clinic-section-gap">


            <!-- PANEL HEADER -->

            <div class="clinic-panel-head">

                <div>

                    <h2>
                        Patients
                    </h2>

                    <p>
                        <%= ps.size() %> patient record(s) available
                    </p>

                </div>


                <!-- SEARCH -->

                <form
                    style="display:flex; gap:8px; align-items:center"
                    method="get"
                >

                    <input
                        style="min-width:230px"
                        name="search"
                        value="<%= search == null ? "" : search %>"
                        placeholder="Search name, phone, patient no."
                    >

                    <button class="btn btn-sm">
                        Search
                    </button>

                </form>

            </div>


            <!-- ====================================
                 PANEL BODY
                 ==================================== -->

            <div class="clinic-panel-body">

                <%
                    if (ps.isEmpty()) {
                %>

                    <div class="clinic-empty">
                        No patients found.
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
                                    for (Patient p : ps) {

                                        String pn =
                                                p.getUser() != null
                                                && p.getUser().getFullName() != null
                                                ? p.getUser().getFullName()
                                                : "Patient #" + p.getPatientId();
                                %>


                                    <tr>


                                        <!-- =========================
                                             PATIENT
                                             ========================= -->

                                        <td>

                                            <div class="clinical-patient">

                                                <div class="clinical-patient-avatar">

                                                    <%=
                                                        pn.substring(0, 1)
                                                          .toUpperCase()
                                                    %>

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


                                        <!-- =========================
                                             PHONE
                                             ========================= -->

                                        <td>

                                            <%=
                                                p.getUser() == null
                                                || p.getUser().getPhone() == null
                                                ? "-"
                                                : p.getUser().getPhone()
                                            %>

                                        </td>


                                        <!-- =========================
                                             GENDER
                                             ========================= -->

                                        <td>

                                            <%=
                                                p.getGender() == null
                                                ? "-"
                                                : p.getGender()
                                            %>

                                        </td>


                                        <!-- =========================
                                             STATUS
                                             ========================= -->

                                        <td>

                                            <span class="clinic-badge approved">

                                                <%=
                                                    p.getStatus() == null
                                                    ? "ACTIVE"
                                                    : p.getStatus()
                                                %>

                                            </span>

                                        </td>


                                        <!-- =========================
                                             ACTION
                                             ========================= -->

                                        <td>

                                            <a
                                                class="btn btn-sm btn-outline"
                                                href="<%= cp %>/medical-assistant/patient-view?patientId=<%= p.getPatientId() %>"
                                            >
                                                View Profile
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