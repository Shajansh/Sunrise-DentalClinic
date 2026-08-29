<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.sunrisedental.model.Staff" %>
<%@ page import="com.sunrisedental.model.User" %>
<%@ page import="com.sunrisedental.model.Doctor" %>

<%
    Staff staff = (Staff) request.getAttribute("staff");

    User user = staff != null
            ? staff.getUser()
            : null;

    Doctor doctor = (Doctor) request.getAttribute("doctor");

    String success = request.getParameter("success");

    int role = user != null
            ? user.getRoleId()
            : 0;

    String roleName =
            role == 2 ? "Receptionist"
            : role == 3 ? "Doctor"
            : role == 4 ? "Medical Assistant"
            : role == 5 ? "Cashier"
            : "Staff";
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
        Staff Details | Sunrise Dental Clinic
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
            max-width: 850px;

            margin: 30px auto;

            padding: 0 20px;
        }


        /* ========================================
           DETAILS CARD
           ======================================== */

        .card {
            background: white;

            padding: 28px;

            border-radius: 12px;

            box-shadow:
                0 3px 14px rgba(0, 0, 0, .08);
        }


        /* ========================================
           DETAILS GRID
           ======================================== */

        .grid {
            display: grid;

            grid-template-columns: 1fr 1fr;

            gap: 18px;
        }


        /* ========================================
           DETAIL ITEM
           ======================================== */

        .item {
            border-bottom: 1px solid #e5e7eb;

            padding: 10px 0;
        }

        .item b {
            display: block;

            font-size: 12px;

            color: #81736d;

            margin-bottom: 5px;
        }


        /* ========================================
           SUCCESS MESSAGE
           ======================================== */

        .ok {
            background: #e8f5e9;

            color: #176b2c;

            padding: 12px;

            border-radius: 7px;

            margin-bottom: 18px;
        }


        /* ========================================
           ACTION BUTTONS
           ======================================== */

        .actions {
            margin-top: 25px;
        }

        .btn {
            display: inline-block;

            background: #2a201c;

            color: white;

            padding: 11px 17px;

            border-radius: 7px;

            text-decoration: none;

            margin-right: 8px;
        }

        .secondary {
            background: #81736d;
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
                 SUCCESS MESSAGE
                 ==================================== -->

            <%
                if ("created".equals(success)) {
            %>

                <div class="ok">
                    Staff account created successfully.
                </div>

            <%
                } else if ("updated".equals(success)) {
            %>

                <div class="ok">
                    Staff details updated successfully.
                </div>

            <%
                }
            %>


            <!-- ====================================
                 STAFF HEADER
                 ==================================== -->

            <h1>

                <%=
                    user != null
                    ? user.getFullName()
                    : "Staff Details"
                %>

            </h1>


            <p>
                <%= roleName %>
            </p>


            <!-- ====================================
                 STAFF DETAILS
                 ==================================== -->

            <div class="grid">


                <!-- EMPLOYEE NUMBER -->

                <div class="item">

                    <b>
                        Employee Number
                    </b>

                    <%= staff.getEmployeeNumber() %>

                </div>


                <!-- STATUS -->

                <div class="item">

                    <b>
                        Status
                    </b>

                    <%= staff.getStatus() %>

                </div>


                <!-- USERNAME -->

                <div class="item">

                    <b>
                        Username
                    </b>

                    <%=
                        user != null
                        ? user.getUsername()
                        : "-"
                    %>

                </div>


                <!-- EMAIL -->

                <div class="item">

                    <b>
                        Email
                    </b>

                    <%=
                        user != null
                        && user.getEmail() != null
                        ? user.getEmail()
                        : "-"
                    %>

                </div>


                <!-- PHONE -->

                <div class="item">

                    <b>
                        Phone
                    </b>

                    <%=
                        user != null
                        && user.getPhone() != null
                        ? user.getPhone()
                        : "-"
                    %>

                </div>


                <!-- DEPARTMENT -->

                <div class="item">

                    <b>
                        Department
                    </b>

                    <%=
                        staff.getDepartment() != null
                        ? staff.getDepartment()
                        : "-"
                    %>

                </div>


                <!-- SPECIALIZATION -->

                <div class="item">

                    <b>
                        Specialization
                    </b>

                    <%=
                        staff.getSpecialization() != null
                        ? staff.getSpecialization()
                        : "-"
                    %>

                </div>


                <!-- QUALIFICATION -->

                <div class="item">

                    <b>
                        Qualification
                    </b>

                    <%=
                        staff.getQualification() != null
                        ? staff.getQualification()
                        : "-"
                    %>

                </div>


                <!-- =================================
                     DOCTOR-SPECIFIC INFORMATION
                     ================================= -->

                <%
                    if (doctor != null) {
                %>


                    <!-- DOCTOR NUMBER -->

                    <div class="item">

                        <b>
                            Doctor Number
                        </b>

                        <%= doctor.getDoctorNumber() %>

                    </div>


                    <!-- EXPERIENCE -->

                    <div class="item">

                        <b>
                            Experience
                        </b>

                        <%= doctor.getExperienceYears() %> years

                    </div>


                <%
                    }
                %>

            </div>


            <!-- ====================================
                 ACTION BUTTONS
                 ==================================== -->

            <div class="actions">


                <!-- EDIT -->

                <a
                    class="btn"
                    href="<%= request.getContextPath() %>/admin/staff?action=edit&staffId=<%= staff.getStaffId() %>"
                >
                    Edit
                </a>


                <!-- BACK -->

                <a
                    class="btn secondary"
                    href="<%= request.getContextPath() %>/admin/staff"
                >
                    Back
                </a>

            </div>

        </div>

    </div>

</body>

</html>