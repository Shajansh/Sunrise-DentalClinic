<%-- 
    Document   : system
    Created on : Aug 19, 2026, 11:19:16 PM
    Author     : Shajansha
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%
    // =========================================================
    // LOGIN CHECK
    // =========================================================

    if (session.getAttribute("user") == null) {

        response.sendRedirect(
            request.getContextPath() + "/login.jsp"
        );

        return;
    }


    // =========================================================
    // ADMIN ROLE CHECK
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


    // =========================================================
    // SESSION INFORMATION
    // =========================================================

    String username =
        (String) session.getAttribute("username");

    if (username == null) {
        username = "Administrator";
    }


    // =========================================================
    // SYSTEM INFORMATION
    // =========================================================

    String applicationName =
        "Sunrise Dental Clinic";

    String applicationVersion =
        "1.0";

    String javaVersion =
        System.getProperty("java.version");

    String javaVendor =
        System.getProperty("java.vendor");

    String operatingSystem =
        System.getProperty("os.name")
        + " "
        + System.getProperty("os.version");

    String serverInfo =
        application.getServerInfo();

    String servletVersion =
        application.getMajorVersion()
        + "."
        + application.getMinorVersion();

    String contextPath =
        request.getContextPath();

    String currentTime =
        java.time.LocalDateTime.now()
        .toString();
%>


<!DOCTYPE html>

<html>

<head>

    <meta charset="UTF-8">

    <title>
        System Information - Sunrise Dental Clinic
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


        /* =====================================================
           HEADER
           ===================================================== */

        .header {

            background: #e66020;

            color: white;

            padding: 20px 30px;

            display: flex;

            justify-content: space-between;

            align-items: center;

            box-shadow:
                0 2px 8px rgba(0,0,0,0.15);
        }


        .header h1 {

            margin: 0;

            font-size: 24px;
        }


        .header-right {

            display: flex;

            align-items: center;

            gap: 15px;
        }


        .admin-label {

            font-size: 14px;
        }


        .logout {

            color: white;

            text-decoration: none;

            background: #d32f2f;

            padding: 10px 18px;

            border-radius: 5px;

            font-weight: bold;
        }


        .logout:hover {

            background: #b71c1c;
        }


        /* =====================================================
           CONTAINER
           ===================================================== */

        .container {

            max-width: 1200px;

            margin: auto;

            padding: 30px;
        }


        /* =====================================================
           PAGE TITLE
           ===================================================== */

        .page-title {

            background: white;

            padding: 25px;

            border-radius: 10px;

            margin-bottom: 25px;

            box-shadow:
                0 2px 8px rgba(0,0,0,0.08);
        }


        .page-title h2 {

            margin: 0 0 10px 0;

            color: #e66020;
        }


        .page-title p {

            margin: 0;

            color: #666;
        }


        /* =====================================================
           INFORMATION GRID
           ===================================================== */

        .info-grid {

            display: grid;

            grid-template-columns:
                repeat(2, 1fr);

            gap: 20px;
        }


        .info-card {

            background: white;

            padding: 25px;

            border-radius: 10px;

            box-shadow:
                0 2px 8px rgba(0,0,0,0.08);
        }


        .info-card h3 {

            margin-top: 0;

            margin-bottom: 20px;

            color: #e66020;

            border-bottom:
                1px solid #e0e0e0;

            padding-bottom: 10px;
        }


        .info-row {

            display: flex;

            justify-content: space-between;

            gap: 20px;

            padding: 12px 0;

            border-bottom:
                1px solid #eeeeee;
        }


        .info-row:last-child {

            border-bottom: none;
        }


        .label {

            font-weight: bold;

            color: #555;
        }


        .value {

            color: #333;

            text-align: right;

            word-break: break-word;
        }


        /* =====================================================
           STATUS
           ===================================================== */

        .status {

            display: inline-block;

            padding: 6px 12px;

            border-radius: 20px;

            background: #e8f5e9;

            color: #2e7d32;

            font-weight: bold;

            font-size: 13px;
        }


        /* =====================================================
           BACK BUTTON
           ===================================================== */

        .actions {

            margin-top: 25px;
        }


        .back-button {

            display: inline-block;

            padding: 10px 18px;

            background: #e66020;

            color: white;

            text-decoration: none;

            border-radius: 5px;

            font-weight: bold;
        }


        .back-button:hover {

            background: #1565c0;
        }


        /* =====================================================
           RESPONSIVE
           ===================================================== */

        @media (max-width: 800px) {

            .info-grid {

                grid-template-columns: 1fr;
            }


            .header {

                flex-direction: column;

                align-items: flex-start;

                gap: 15px;
            }


            .header-right {

                width: 100%;

                justify-content: space-between;
            }
        }


        @media (max-width: 500px) {

            .container {

                padding: 20px;
            }


            .info-row {

                flex-direction: column;

                gap: 5px;
            }


            .value {

                text-align: left;
            }
        }

    </style>

</head>


<body>
<%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


<!-- =========================================================
     HEADER
     ========================================================= -->

<div class="header">

    <h1>
        Sunrise Dental Clinic
    </h1>


    <div class="header-right">

        <span class="admin-label">

            Administrator:
            <strong>
                <%= username %>
            </strong>

        </span>


        <a
            class="logout"
            href="<%=request.getContextPath()%>/logout"
        >
            Logout
        </a>

    </div>

</div>


<!-- =========================================================
     MAIN CONTENT
     ========================================================= -->

<div class="container">


    <div class="page-title">

        <h2>
            System Information
        </h2>

        <p>
            View application, server and runtime
            information for Sunrise Dental Clinic.
        </p>

    </div>


    <div class="info-grid">


        <!-- =================================================
             APPLICATION INFORMATION
             ================================================= -->

        <div class="info-card">

            <h3>
                Application Information
            </h3>


            <div class="info-row">

                <span class="label">
                    Application Name
                </span>

                <span class="value">
                    <%= applicationName %>
                </span>

            </div>


            <div class="info-row">

                <span class="label">
                    Version
                </span>

                <span class="value">
                    <%= applicationVersion %>
                </span>

            </div>


            <div class="info-row">

                <span class="label">
                    Context Path
                </span>

                <span class="value">
                    <%= contextPath %>
                </span>

            </div>


            <div class="info-row">

                <span class="label">
                    Current Administrator
                </span>

                <span class="value">
                    <%= username %>
                </span>

            </div>


            <div class="info-row">

                <span class="label">
                    System Status
                </span>

                <span class="value">

                    <span class="status">
                        RUNNING
                    </span>

                </span>

            </div>

        </div>


        <!-- =================================================
             JAVA INFORMATION
             ================================================= -->

        <div class="info-card">

            <h3>
                Java Runtime Information
            </h3>


            <div class="info-row">

                <span class="label">
                    Java Version
                </span>

                <span class="value">
                    <%= javaVersion %>
                </span>

            </div>


            <div class="info-row">

                <span class="label">
                    Java Vendor
                </span>

                <span class="value">
                    <%= javaVendor %>
                </span>

            </div>

        </div>


        <!-- =================================================
             SERVER INFORMATION
             ================================================= -->

        <div class="info-card">

            <h3>
                Server Information
            </h3>


            <div class="info-row">

                <span class="label">
                    Server
                </span>

                <span class="value">
                    <%= serverInfo %>
                </span>

            </div>


            <div class="info-row">

                <span class="label">
                    Servlet Version
                </span>

                <span class="value">
                    <%= servletVersion %>
                </span>

            </div>

        </div>


        <!-- =================================================
             OPERATING SYSTEM
             ================================================= -->

        <div class="info-card">

            <h3>
                Operating System
            </h3>


            <div class="info-row">

                <span class="label">
                    Operating System
                </span>

                <span class="value">
                    <%= operatingSystem %>
                </span>

            </div>


            <div class="info-row">

                <span class="label">
                    Current Server Time
                </span>

                <span class="value">
                    <%= currentTime %>
                </span>

            </div>

        </div>


    </div>


    <!-- =====================================================
         BACK BUTTON
         ===================================================== -->

    <div class="actions">

        <a
            class="back-button"
            href="<%=request.getContextPath()%>/admin/dashboard"
        >
            Back to Admin Dashboard
        </a>

    </div>


</div>


</body>

</html>