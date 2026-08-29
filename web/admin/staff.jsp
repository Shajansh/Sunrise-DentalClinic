<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.sunrisedental.model.Staff" %>
<%@ page import="com.sunrisedental.model.User" %>

<%
    List<Staff> staffList =
            (List<Staff>) request.getAttribute("staffList");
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
        Staff Management | Sunrise Dental Clinic
    </title>


    <style>

        /* ========================================
           GLOBAL
           ======================================== */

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

            display: flex;

            justify-content: space-between;

            align-items: center;
        }

        .top a {
            color: white;

            text-decoration: none;

            margin-left: 18px;
        }


        /* ========================================
           PAGE WRAPPER
           ======================================== */

        .wrap {
            max-width: 1200px;

            margin: 30px auto;

            padding: 0 20px;
        }


        /* ========================================
           PAGE HEADER
           ======================================== */

        .head {
            display: flex;

            justify-content: space-between;

            align-items: center;

            margin-bottom: 20px;

            gap: 15px;
        }


        /* ========================================
           BUTTON
           ======================================== */

        .btn {
            display: inline-block;

            background: #2a201c;

            color: white;

            padding: 11px 16px;

            border-radius: 7px;

            text-decoration: none;

            border: 0;

            cursor: pointer;
        }


        /* ========================================
           TABLE CARD
           ======================================== */

        .card {
            background: white;

            border-radius: 12px;

            box-shadow:
                0 3px 14px rgba(0, 0, 0, .08);

            overflow: auto;
        }


        /* ========================================
           TABLE
           ======================================== */

        .table {
            width: 100%;

            border-collapse: collapse;

            min-width: 900px;
        }

        .table th,
        .table td {
            padding: 14px;

            border-bottom: 1px solid #e5e7eb;

            text-align: left;
        }

        .table th {
            background: #eef4fa;
        }


        /* ========================================
           STATUS BADGE
           ======================================== */

        .badge {
            padding: 5px 9px;

            border-radius: 20px;

            font-size: 12px;

            background: #e8f5e9;

            color: #176b2c;
        }

        .inactive {
            background: #fdecec;

            color: #a11;
        }


        /* ========================================
           TEXT
           ======================================== */

        .muted {
            color: #81736d;
        }


        /* ========================================
           ACTION LINKS
           ======================================== */

        .actions a {
            margin-right: 10px;
        }


        /* ========================================
           EMPTY STATE
           ======================================== */

        .empty {
            padding: 35px;

            text-align: center;
        }

    </style>

</head>


<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <!-- ========================================
         TOP BAR
         ======================================== -->

    <div class="top">

        <strong>
            Sunrise Dental Clinic - Admin
        </strong>


        <div>

            <a
                href="<%= request.getContextPath() %>/admin/dashboard"
            >
                Dashboard
            </a>

            <a
                href="<%= request.getContextPath() %>/logout"
            >
                Logout
            </a>

        </div>

    </div>


    <!-- ========================================
         PAGE CONTENT
         ======================================== -->

    <div class="wrap">


        <!-- ====================================
             PAGE HEADER
             ==================================== -->

        <div class="head">

            <div>

                <h1>
                    Staff Management
                </h1>

                <div class="muted">
                    Manage receptionists, doctors, medical assistants
                    and cashiers.
                </div>

            </div>


            <a
                class="btn"
                href="<%= request.getContextPath() %>/admin/staff?action=new"
            >
                + Add Staff Member
            </a>

        </div>


        <!-- ====================================
             STAFF TABLE CARD
             ==================================== -->

        <div class="card">


            <!-- EMPTY STATE -->

            <%
                if (staffList == null || staffList.isEmpty()) {
            %>

                <div class="empty">
                    No staff records found.
                </div>


            <%
                } else {
            %>


                <!-- ================================
                     STAFF TABLE
                     ================================ -->

                <table class="table">

                    <thead>

                        <tr>

                            <th>
                                Employee No.
                            </th>

                            <th>
                                Name
                            </th>

                            <th>
                                Role
                            </th>

                            <th>
                                Department
                            </th>

                            <th>
                                Specialization
                            </th>

                            <th>
                                Status
                            </th>

                            <th>
                                Actions
                            </th>

                        </tr>

                    </thead>


                    <tbody>

                        <%
                            for (Staff s : staffList) {

                                User u = s.getUser();
                        %>


                            <tr>


                                <!-- EMPLOYEE NUMBER -->

                                <td>
                                    <%= s.getEmployeeNumber() %>
                                </td>


                                <!-- NAME -->

                                <td>

                                    <%=
                                        u != null
                                        ? u.getFullName()
                                        : "-"
                                    %>

                                </td>


                                <!-- ROLE -->

                                <td>

                                    <%
                                        int role =
                                                u != null
                                                ? u.getRoleId()
                                                : 0;

                                        out.print(
                                                role == 2
                                                ? "Receptionist"
                                                : role == 3
                                                ? "Doctor"
                                                : role == 4
                                                ? "Medical Assistant"
                                                : role == 5
                                                ? "Cashier"
                                                : "Staff"
                                        );
                                    %>

                                </td>


                                <!-- DEPARTMENT -->

                                <td>

                                    <%=
                                        s.getDepartment() != null
                                        ? s.getDepartment()
                                        : "-"
                                    %>

                                </td>


                                <!-- SPECIALIZATION -->

                                <td>

                                    <%=
                                        s.getSpecialization() != null
                                        ? s.getSpecialization()
                                        : "-"
                                    %>

                                </td>


                                <!-- STATUS -->

                                <td>

                                    <span
                                        class="badge <%=
                                            "INACTIVE".equalsIgnoreCase(
                                                s.getStatus()
                                            )
                                            ? "inactive"
                                            : ""
                                        %>"
                                    >

                                        <%= s.getStatus() %>

                                    </span>

                                </td>


                                <!-- ACTIONS -->

                                <td class="actions">


                                    <!-- VIEW -->

                                    <a
                                        href="<%= request.getContextPath() %>/admin/staff?action=view&staffId=<%= s.getStaffId() %>"
                                    >
                                        View
                                    </a>


                                    <!-- EDIT -->

                                    <a
                                        href="<%= request.getContextPath() %>/admin/staff?action=edit&staffId=<%= s.getStaffId() %>"
                                    >
                                        Edit
                                    </a>

                                </td>

                            </tr>


                        <%
                            }
                        %>

                    </tbody>

                </table>


            <%
                }
            %>

        </div>

    </div>

</body>

</html>