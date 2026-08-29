<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.sunrisedental.model.Staff" %>
<%@ page import="com.sunrisedental.model.User" %>
<%@ page import="com.sunrisedental.model.Doctor" %>

<%
    Staff staff = (Staff) request.getAttribute("staff");
    Doctor doctor = (Doctor) request.getAttribute("doctor");

    User user = staff != null
            ? staff.getUser()
            : null;

    boolean editing = staff != null;

    String error = (String) request.getAttribute("error");
    String roleParam = request.getParameter("roleId");

    int roleId = editing && user != null
            ? user.getRoleId()
            : (roleParam != null
                    ? Integer.parseInt(roleParam)
                    : 3);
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
        <%= editing ? "Edit Staff" : "Add Staff" %> | Sunrise Dental Clinic
    </title>

    <style>

        * {
            box-sizing: border-box;
        }

        body {
            margin: 0;

            font-family: Arial, sans-serif;

            background: #f4f7fb;

            color: #302824;
        }


        /* ========================================
           TOP BAR
           ======================================== */

        .top {
            background: #2a201c;

            color: white;

            padding: 18px 28px;
        }

        .top a {
            color: white;

            text-decoration: none;
        }


        /* ========================================
           PAGE WRAPPER
           ======================================== */

        .wrap {
            max-width: 900px;

            margin: 30px auto;

            padding: 0 20px;
        }


        /* ========================================
           FORM CARD
           ======================================== */

        .card {
            background: white;

            padding: 28px;

            border-radius: 12px;

            box-shadow:
                0 3px 14px rgba(0, 0, 0, .08);
        }


        /* ========================================
           FORM GRID
           ======================================== */

        .grid {
            display: grid;

            grid-template-columns: 1fr 1fr;

            gap: 18px;
        }

        .full {
            grid-column: 1 / -1;
        }


        /* ========================================
           FORM FIELDS
           ======================================== */

        label {
            display: block;

            font-weight: 600;

            margin-bottom: 7px;
        }

        input,
        select {
            width: 100%;

            padding: 11px;

            border: 1px solid #ccd3dc;

            border-radius: 7px;

            font-size: 14px;
        }


        /* ========================================
           ACTION BUTTONS
           ======================================== */

        .actions {
            margin-top: 24px;

            display: flex;

            gap: 10px;
        }

        .btn {
            background: #2a201c;

            color: white;

            border: 0;

            padding: 11px 18px;

            border-radius: 7px;

            cursor: pointer;

            text-decoration: none;
        }

        .secondary {
            background: #81736d;
        }


        /* ========================================
           ERROR MESSAGE
           ======================================== */

        .error {
            background: #fdecec;

            color: #9b1c1c;

            padding: 12px;

            border-radius: 7px;

            margin-bottom: 18px;
        }


        /* ========================================
           FIELD HINT
           ======================================== */

        .hint {
            font-size: 12px;

            color: #81736d;

            margin-top: 5px;
        }


        /* ========================================
           RESPONSIVE
           ======================================== */

        @media (max-width: 700px) {

            .grid {
                grid-template-columns: 1fr;
            }
        }

    </style>

</head>


<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <!-- ========================================
         TOP NAVIGATION
         ======================================== -->

    <div class="top">

        <a href="<%= request.getContextPath() %>/admin/staff">
            ← Staff Management
        </a>

    </div>


    <!-- ========================================
         PAGE CONTENT
         ======================================== -->

    <div class="wrap">

        <div class="card">


            <!-- ====================================
                 PAGE TITLE
                 ==================================== -->

            <h1>
                <%= editing
                        ? "Edit Staff Member"
                        : "Add Staff Member"
                %>
            </h1>


            <!-- ====================================
                 ERROR MESSAGE
                 ==================================== -->

            <%
                if (error != null) {
            %>

                <div class="error">
                    <%= error %>
                </div>

            <%
                }
            %>


            <!-- ====================================
                 STAFF FORM
                 ==================================== -->

            <form
                method="post"
                action="<%= request.getContextPath() %>/admin/staff"
            >

                <input
                    type="hidden"
                    name="action"
                    value="<%= editing ? "update" : "create" %>"
                >


                <!-- STAFF ID WHEN EDITING -->

                <%
                    if (editing) {
                %>

                    <input
                        type="hidden"
                        name="staffId"
                        value="<%= staff.getStaffId() %>"
                    >

                <%
                    }
                %>


                <div class="grid">


                    <!-- =================================
                         FULL NAME
                         ================================= -->

                    <div>

                        <label>
                            Full Name *
                        </label>

                        <input
                            name="fullName"
                            required
                            value="<%=
                                editing && user != null
                                ? user.getFullName()
                                : (
                                    request.getParameter("fullName") != null
                                    ? request.getParameter("fullName")
                                    : ""
                                )
                            %>"
                        >

                    </div>


                    <!-- =================================
                         ROLE
                         ================================= -->

                    <div>

                        <label>
                            Role *
                        </label>

                        <select
                            name="roleId"
                            id="roleId"
                            required
                            <%= editing ? "disabled" : "" %>
                            onchange="toggleDoctorFields()"
                        >

                            <option
                                value="2"
                                <%= roleId == 2 ? "selected" : "" %>
                            >
                                Receptionist
                            </option>

                            <option
                                value="3"
                                <%= roleId == 3 ? "selected" : "" %>
                            >
                                Doctor
                            </option>

                            <option
                                value="4"
                                <%= roleId == 4 ? "selected" : "" %>
                            >
                                Medical Assistant
                            </option>

                            <option
                                value="5"
                                <%= roleId == 5 ? "selected" : "" %>
                            >
                                Cashier
                            </option>

                        </select>


                        <!-- LOCKED ROLE WHEN EDITING -->

                        <%
                            if (editing) {
                        %>

                            <input
                                type="hidden"
                                name="roleId"
                                value="<%= roleId %>"
                            >

                            <div class="hint">
                                Role is locked after account creation
                                to protect linked clinical data.
                            </div>

                        <%
                            }
                        %>

                    </div>


                    <!-- =================================
                         LOGIN INFORMATION
                         ================================= -->

                    <%
                        if (!editing) {
                    %>


                        <!-- USERNAME -->

                        <div>

                            <label>
                                Username *
                            </label>

                            <input
                                name="username"
                                required
                                value="<%=
                                    request.getParameter("username") != null
                                    ? request.getParameter("username")
                                    : ""
                                %>"
                            >

                        </div>


                        <!-- PASSWORD -->

                        <div>

                            <label>
                                Password *
                            </label>

                            <input
                                type="password"
                                name="password"
                                required
                            >

                        </div>


                    <%
                        }
                    %>


                    <!-- =================================
                         EMAIL
                         ================================= -->

                    <div>

                        <label>
                            Email
                        </label>

                        <input
                            type="email"
                            name="email"
                            value="<%=
                                editing
                                && user != null
                                && user.getEmail() != null
                                ? user.getEmail()
                                : (
                                    request.getParameter("email") != null
                                    ? request.getParameter("email")
                                    : ""
                                )
                            %>"
                        >

                    </div>


                    <!-- =================================
                         PHONE
                         ================================= -->

                    <div>

                        <label>
                            Phone
                        </label>

                        <input
                            name="phone"
                            value="<%=
                                editing
                                && user != null
                                && user.getPhone() != null
                                ? user.getPhone()
                                : (
                                    request.getParameter("phone") != null
                                    ? request.getParameter("phone")
                                    : ""
                                )
                            %>"
                        >

                    </div>


                    <!-- =================================
                         EMPLOYEE NUMBER
                         ================================= -->

                    <div>

                        <label>
                            Employee Number *
                        </label>

                        <input
                            name="employeeNumber"
                            required
                            value="<%=
                                editing
                                ? staff.getEmployeeNumber()
                                : (
                                    request.getParameter("employeeNumber") != null
                                    ? request.getParameter("employeeNumber")
                                    : ""
                                )
                            %>"
                            placeholder="e.g. DR002"
                        >

                    </div>


                    <!-- =================================
                         DEPARTMENT
                         ================================= -->

                    <div>

                        <label>
                            Department
                        </label>

                        <input
                            name="department"
                            value="<%=
                                editing
                                && staff.getDepartment() != null
                                ? staff.getDepartment()
                                : (
                                    request.getParameter("department") != null
                                    ? request.getParameter("department")
                                    : "Dental"
                                )
                            %>"
                        >

                    </div>


                    <!-- =================================
                         SPECIALIZATION
                         ================================= -->

                    <div>

                        <label>
                            Specialization
                        </label>

                        <input
                            name="specialization"
                            value="<%=
                                editing
                                && staff.getSpecialization() != null
                                ? staff.getSpecialization()
                                : (
                                    request.getParameter("specialization") != null
                                    ? request.getParameter("specialization")
                                    : ""
                                )
                            %>"
                            placeholder="e.g. General Dentistry"
                        >

                    </div>


                    <!-- =================================
                         QUALIFICATION
                         ================================= -->

                    <div>

                        <label>
                            Qualification
                        </label>

                        <input
                            name="qualification"
                            value="<%=
                                editing
                                && staff.getQualification() != null
                                ? staff.getQualification()
                                : (
                                    request.getParameter("qualification") != null
                                    ? request.getParameter("qualification")
                                    : ""
                                )
                            %>"
                            placeholder="e.g. BDS"
                        >

                    </div>


                    <!-- =================================
                         STATUS
                         ================================= -->

                    <div>

                        <label>
                            Status
                        </label>

                        <select name="status">

                            <option
                                value="ACTIVE"
                                <%=
                                    !editing
                                    || "ACTIVE".equalsIgnoreCase(
                                        staff.getStatus()
                                    )
                                    ? "selected"
                                    : ""
                                %>
                            >
                                ACTIVE
                            </option>

                            <option
                                value="INACTIVE"
                                <%=
                                    editing
                                    && "INACTIVE".equalsIgnoreCase(
                                        staff.getStatus()
                                    )
                                    ? "selected"
                                    : ""
                                %>
                            >
                                INACTIVE
                            </option>

                        </select>

                    </div>


                    <div></div>


                    <!-- =================================
                         DOCTOR-SPECIFIC FIELDS
                         ================================= -->

                    <div
                        id="doctorFields"
                        class="full"
                    >

                        <div class="grid">


                            <!-- DOCTOR NUMBER -->

                            <div>

                                <label>
                                    Doctor Number *
                                </label>

                                <input
                                    id="doctorNumber"
                                    name="doctorNumber"
                                    value="<%=
                                        doctor != null
                                        ? doctor.getDoctorNumber()
                                        : (
                                            request.getParameter("doctorNumber") != null
                                            ? request.getParameter("doctorNumber")
                                            : ""
                                        )
                                    %>"
                                    placeholder="e.g. DOC002"
                                >

                            </div>


                            <!-- EXPERIENCE YEARS -->

                            <div>

                                <label>
                                    Experience Years
                                </label>

                                <input
                                    type="number"
                                    min="0"
                                    name="experienceYears"
                                    value="<%=
                                        doctor != null
                                        ? doctor.getExperienceYears()
                                        : (
                                            request.getParameter("experienceYears") != null
                                            ? request.getParameter("experienceYears")
                                            : "0"
                                        )
                                    %>"
                                >

                            </div>

                        </div>

                    </div>

                </div>


                <!-- ====================================
                     FORM ACTIONS
                     ==================================== -->

                <div class="actions">

                    <button
                        class="btn"
                        type="submit"
                    >
                        <%= editing
                                ? "Save Changes"
                                : "Create Staff Account"
                        %>
                    </button>


                    <a
                        class="btn secondary"
                        href="<%= request.getContextPath() %>/admin/staff"
                    >
                        Cancel
                    </a>

                </div>

            </form>

        </div>

    </div>


    <!-- ========================================
         DOCTOR FIELD TOGGLE
         ======================================== -->

    <script>

        function toggleDoctorFields() {

            var role =
                    document.getElementById('roleId').value;

            var box =
                    document.getElementById('doctorFields');

            var no =
                    document.getElementById('doctorNumber');

            box.style.display =
                    role === '3'
                    ? 'block'
                    : 'none';

            no.required =
                    role === '3';
        }

        toggleDoctorFields();

    </script>

</body>

</html>