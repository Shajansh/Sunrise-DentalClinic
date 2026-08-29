<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.sunrisedental.model.Patient" %>
<%@ page import="com.sunrisedental.model.User" %>

<%
    List<Patient> patients =
            (List<Patient>) request.getAttribute("patients");

    if (patients == null) {
        patients = java.util.Collections.emptyList();
    }

    String search =
            (String) request.getAttribute("search");

    if (search == null) {
        search = "";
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
        Patients | Sunrise Dental Clinic
    </title>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <div class="wrap">


        <div class="clinic-page-title">

            <div>

                <div class="clinic-page-eyebrow">
                    Front Desk · Patient Registry
                </div>

                <h1>
                    Patient Management
                </h1>

                <p>
                    Search registered patients, open profiles and register new walk-in patients.
                </p>

            </div>


            <div class="clinic-page-actions">

                <span class="role-pill">
                    <%= patients.size() %> patients shown
                </span>

                <a
                    class="btn clinic-primary-action"
                    href="<%= cp %>/receptionist/patients?action=create"
                >
                    <i class="bi bi-person-plus-fill"></i>
                    Add New Patient
                </a>

            </div>

        </div>


        <%
            if ("1".equals(request.getParameter("created"))) {
        %>

            <div class="success">
                Patient registered successfully. Login credentials and the patient profile were created.
            </div>

        <%
            }
        %>


        <%
            if (request.getAttribute("error") != null) {
        %>

            <div class="error">
                <%= request.getAttribute("error") %>
            </div>

        <%
            }
        %>


        <div class="clinic-list-toolbar">

            <div>

                <div class="toolbar-title">
                    Patient Directory
                </div>

                <div class="toolbar-meta">
                    Search by patient number, name, phone, email or username.
                </div>

            </div>


            <form
                method="get"
                action="<%= cp %>/receptionist/patients"
                style="display:flex;gap:8px;flex:1;max-width:650px"
            >

                <input
                    name="search"
                    value="<%= search %>"
                    placeholder="Search patient records"
                >

                <button type="submit">
                    <i class="bi bi-search"></i>
                    Search
                </button>

                <a
                    class="btn btn-outline"
                    href="<%= cp %>/receptionist/patients"
                >
                    Clear
                </a>

            </form>

        </div>


        <section class="clinic-panel">

            <div class="clinic-panel-head">

                <div>

                    <h2>
                        Registered Patients
                    </h2>

                    <p>
                        Open a patient profile for contact, demographic and appointment information.
                    </p>

                </div>

            </div>


            <div class="clinic-panel-body">

                <%
                    if (patients.isEmpty()) {
                %>

                    <div class="clinic-empty">
                        No patient records found. Use “Add New Patient” to create the first patient.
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
                                        Phone
                                    </th>

                                    <th>
                                        Email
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

                                    <th>
                                        Action
                                    </th>

                                </tr>

                            </thead>


                            <tbody>

                                <%
                                    for (Patient p : patients) {

                                        User u =
                                                p.getUser();

                                        boolean active =
                                                p.getStatus() == null
                                                || "ACTIVE".equalsIgnoreCase(p.getStatus());
                                %>

                                    <tr>

                                        <td>

                                            <strong>
                                                <%= u == null ? "Patient" : u.getFullName() %>
                                            </strong>

                                            <div
                                                class="muted"
                                                style="font-size:9px"
                                            >
                                                <%= p.getPatientNumber() %>
                                            </div>

                                        </td>


                                        <td>
                                            <%= u == null || u.getPhone() == null ? "—" : u.getPhone() %>
                                        </td>


                                        <td>
                                            <%= u == null || u.getEmail() == null ? "—" : u.getEmail() %>
                                        </td>


                                        <td>
                                            <%= p.getDateOfBirth() == null ? "—" : p.getDateOfBirth() %>
                                        </td>


                                        <td>
                                            <%= p.getGender() == null ? "—" : p.getGender() %>
                                        </td>


                                        <td>

                                            <span class="user-status <%= active ? "active" : "inactive" %>">
                                                <%= active ? "ACTIVE" : "INACTIVE" %>
                                            </span>

                                        </td>


                                        <td>

                                            <a
                                                class="btn btn-outline btn-sm"
                                                href="<%= cp %>/receptionist/patients?action=view&id=<%= p.getPatientId() %>"
                                            >
                                                <i class="bi bi-eye-fill"></i>
                                                View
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