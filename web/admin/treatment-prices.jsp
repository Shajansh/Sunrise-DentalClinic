<%-- 
    Document   : treatment-prices
    Created on : Aug 19, 2026, 11:16:21 PM
    Author     : Shajansha
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%@page import="java.util.List"%>
<%@page import="com.sunrisedental.model.Treatment"%>

<%
    // =========================================================
    // LOGIN CHECK
    // =========================================================

    if (session.getAttribute("user") == null) {

        response.sendRedirect(
                request.getContextPath()
                + "/login.jsp"
        );

        return;
    }


    // =========================================================
    // ADMIN CHECK
    // =========================================================

    Integer roleId =
            (Integer) session.getAttribute("roleId");

    if (roleId == null || roleId != 1) {

        response.sendError(
                HttpServletResponse.SC_FORBIDDEN,
                "Administrator access required."
        );

        return;
    }


    String username =
            (String) session.getAttribute("username");


    List<Treatment> treatments =
            (List<Treatment>) request.getAttribute("treatments");

%>

<!DOCTYPE html>

<html>

<head>

    <meta charset="UTF-8">

    <title>
        Treatment Prices - Sunrise Dental Clinic
    </title>


    <style>

        * {
            box-sizing: border-box;
        }


        body {

            margin: 0;

            font-family: Arial, sans-serif;

            background: #f4f7fb;

            color: #333;
        }


        .header {

            background: #e66020;

            color: white;

            padding: 20px 30px;

            display: flex;

            justify-content: space-between;

            align-items: center;
        }


        .header h1 {

            margin: 0;

            font-size: 23px;
        }


        .header-right {

            display: flex;

            align-items: center;

            gap: 15px;
        }


        .back {

            color: white;

            text-decoration: none;

            background: #455a64;

            padding: 9px 15px;

            border-radius: 5px;
        }


        .logout {

            color: white;

            text-decoration: none;

            background: #d32f2f;

            padding: 9px 15px;

            border-radius: 5px;
        }


        .container {

            max-width: 1200px;

            margin: 30px auto;

            padding: 0 20px;
        }


        .welcome {

            background: white;

            padding: 20px;

            border-radius: 8px;

            margin-bottom: 20px;

            box-shadow:
                0 2px 8px rgba(0,0,0,0.08);
        }


        .welcome h2 {

            margin-top: 0;

            color: #e66020;
        }


        .message {

            padding: 12px 15px;

            border-radius: 5px;

            margin-bottom: 20px;

            font-weight: bold;
        }


        .success {

            background: #e8f5e9;

            color: #2e7d32;
        }


        .error {

            background: #ffebee;

            color: #c62828;
        }


        .table-container {

            background: white;

            padding: 20px;

            border-radius: 8px;

            box-shadow:
                0 2px 8px rgba(0,0,0,0.08);

            overflow-x: auto;
        }


        table {

            width: 100%;

            border-collapse: collapse;
        }


        th {

            background: #e66020;

            color: white;

            padding: 13px;

            text-align: left;
        }


        td {

            padding: 12px;

            border-bottom:
                1px solid #ddd;
        }


        tr:hover {

            background: #fffaf7;
        }


        .price-form {

            display: flex;

            gap: 8px;

            align-items: center;
        }


        .price-input {

            width: 120px;

            padding: 8px;

            border:
                1px solid #ccc;

            border-radius: 4px;

            font-size: 14px;
        }


        .update-button {

            border: none;

            background: #e66020;

            color: white;

            padding: 8px 13px;

            border-radius: 4px;

            cursor: pointer;

            font-weight: bold;
        }


        .update-button:hover {

            background: #1565c0;
        }


        .active {

            color: #2e7d32;

            font-weight: bold;
        }


        .inactive {

            color: #c62828;

            font-weight: bold;
        }


        .empty {

            text-align: center;

            padding: 30px;

            color: #777;
        }


        @media (max-width: 700px) {

            .header {

                flex-direction: column;

                align-items: flex-start;

                gap: 15px;
            }


            .header-right {

                width: 100%;
            }


            .price-form {

                flex-direction: column;

                align-items: flex-start;
            }
        }

    </style>

</head>


<body>
<%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


<div class="header">

    <h1>
        Sunrise Dental Clinic - Treatment Prices
    </h1>


    <div class="header-right">

        <a
            class="back"
            href="<%=request.getContextPath()%>/admin/dashboard"
        >
            Dashboard
        </a>


        <a
            class="logout"
            href="<%=request.getContextPath()%>/logout"
        >
            Logout
        </a>

    </div>

</div>


<div class="container">


    <div class="welcome">

        <h2>
            Treatment Price Management
        </h2>

        <p>
            Administrator:
            <strong>
                <%= username == null ? "Admin" : username %>
            </strong>
        </p>

        <p>
            Update the prices of existing dental treatments.
        </p>

    </div>


    <%
        String success =
                request.getParameter("success");

        String error =
                request.getParameter("error");


        if ("1".equals(success)) {
    %>

        <div class="message success">
            Treatment price updated successfully.
        </div>

    <%
        }


        if ("empty".equals(error)) {
    %>

        <div class="message error">
            Please enter a price.
        </div>

    <%
        }


        if ("negative".equals(error)) {
    %>

        <div class="message error">
            Price cannot be negative.
        </div>

    <%
        }


        if ("invalid".equals(error)) {
    %>

        <div class="message error">
            Please enter a valid price.
        </div>

    <%
        }


        if ("update".equals(error)) {
    %>

        <div class="message error">
            Unable to update the treatment price.
        </div>

    <%
        }
    %>


    <div class="table-container">

        <table>

            <thead>

                <tr>

                    <th>
                        ID
                    </th>

                    <th>
                        Treatment
                    </th>

                    <th>
                        Category
                    </th>

                    <th>
                        Current Price
                    </th>

                    <th>
                        Status
                    </th>

                    <th>
                        Update Price
                    </th>

                </tr>

            </thead>


            <tbody>

            <%
                if (treatments == null
                        || treatments.isEmpty()) {
            %>

                <tr>

                    <td
                        colspan="6"
                        class="empty"
                    >
                        No treatments found.
                    </td>

                </tr>

            <%
                } else {

                    for (Treatment treatment : treatments) {
            %>

                <tr>

                    <td>
                        <%= treatment.getTreatmentId() %>
                    </td>


                    <td>
                        <strong>
                            <%= treatment.getTreatmentName() %>
                        </strong>
                    </td>


                    <td>
                        <%= treatment.getCategory() == null
                                ? "-"
                                : treatment.getCategory() %>
                    </td>


                    <td>

                        Rs.
                        <%= treatment.getPrice() == null
                                ? "0.00"
                                : treatment.getPrice() %>

                    </td>


                    <td>

                        <span class="<%= 
                            "ACTIVE".equalsIgnoreCase(
                                treatment.getStatus()
                            )
                            ? "active"
                            : "inactive"
                        %>">

                            <%= treatment.getStatus() == null
                                    ? "-"
                                    : treatment.getStatus() %>

                        </span>

                    </td>


                    <td>

                        <form
                            class="price-form"
                            method="post"
                            action="<%=request.getContextPath()%>/admin/treatment-prices"
                        >

                            <input
                                type="hidden"
                                name="treatmentId"
                                value="<%=treatment.getTreatmentId()%>"
                            >


                            <input
                                class="price-input"
                                type="number"
                                name="price"
                                step="0.01"
                                min="0"
                                required
                                value="<%= treatment.getPrice() == null
                                        ? "0.00"
                                        : treatment.getPrice() %>"
                            >


                            <button
                                class="update-button"
                                type="submit"
                            >
                                Update
                            </button>

                        </form>

                    </td>

                </tr>

            <%
                    }
                }
            %>

            </tbody>

        </table>

    </div>

</div>


</body>

</html>