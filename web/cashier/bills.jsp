<%-- 
    Document   : bills
    Created on : Aug 20, 2026, 10:04:33 PM
    Author     : Shajansha
--%>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.sunrisedental.model.Bill" %>

<%
    String contextPath = request.getContextPath();

    List<Bill> bills =
            (List<Bill>) request.getAttribute("bills");

    if (bills == null) {
        bills = new java.util.ArrayList<>();
    }

    String message =
            request.getParameter("message");

    String error =
            request.getParameter("error");
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">

    <title>Cashier - Bills</title>

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <style>
        * {
            box-sizing: border-box;
        }

        body {
            margin: 0;
            font-family: Arial, Helvetica, sans-serif;
            background: #f4f7fb;
            color: #302824;
        }

        .layout {
            display: flex;
            min-height: 100vh;
        }

        .sidebar {
            width: 240px;
            background: #172554;
            color: white;
            padding: 25px 15px;
            position: fixed;
            top: 0;
            bottom: 0;
            left: 0;
        }

        .brand {
            font-size: 21px;
            font-weight: bold;
            padding: 0 12px 25px;
            border-bottom: 1px solid rgba(255,255,255,.15);
            margin-bottom: 20px;
        }

        .brand small {
            display: block;
            margin-top: 5px;
            font-size: 12px;
            color: #f4c3a6;
            font-weight: normal;
        }

        .nav a {
            display: block;
            color: #eadbd3;
            text-decoration: none;
            padding: 13px 14px;
            border-radius: 8px;
            margin-bottom: 7px;
            font-size: 14px;
        }

        .nav a:hover,
        .nav a.active {
            background: #e66020;
            color: white;
        }

        .main {
            margin-left: 240px;
            width: calc(100% - 240px);
            padding: 30px;
        }

        .topbar {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 25px;
        }

        .topbar h1 {
            margin: 0;
            font-size: 28px;
        }

        .topbar p {
            margin: 6px 0 0;
            color: #81736d;
        }

        .button {
            display: inline-block;
            text-decoration: none;
            border: none;
            cursor: pointer;
            padding: 11px 16px;
            border-radius: 8px;
            font-weight: bold;
            font-size: 14px;
        }

        .primary {
            background: #e66020;
            color: white;
        }

        .secondary {
            background: #e2e8f0;
            color: #302824;
        }

        .success {
            background: #16a34a;
            color: white;
        }

        .danger {
            background: #dc2626;
            color: white;
        }

        .card {
            background: white;
            border-radius: 12px;
            padding: 22px;
            box-shadow: 0 3px 15px rgba(15,23,42,.07);
        }

        .alert {
            padding: 13px 16px;
            border-radius: 8px;
            margin-bottom: 18px;
        }

        .alert.success-alert {
            background: #dcfce7;
            color: #166534;
        }

        .alert.error-alert {
            background: #fee2e2;
            color: #991b1b;
        }

        .table-wrapper {
            overflow-x: auto;
        }

        table {
            width: 100%;
            border-collapse: collapse;
        }

        th,
        td {
            padding: 14px 12px;
            border-bottom: 1px solid #e5e7eb;
            text-align: left;
            white-space: nowrap;
        }

        th {
            background: #f8fafc;
            color: #475569;
            font-size: 13px;
        }

        td {
            font-size: 14px;
        }

        tr:hover td {
            background: #f8fafc;
        }

        .badge {
            display: inline-block;
            padding: 5px 9px;
            border-radius: 20px;
            font-size: 12px;
            font-weight: bold;
        }

        .unpaid {
            background: #fee2e2;
            color: #991b1b;
        }

        .paid {
            background: #dcfce7;
            color: #166534;
        }

        .partial {
            background: #fef3c7;
            color: #92400e;
        }

        .pending {
            background: #e0e7ff;
            color: #3730a3;
        }

        .completed {
            background: #dcfce7;
            color: #166534;
        }

        .cancelled {
            background: #fee2e2;
            color: #991b1b;
        }

        .empty {
            text-align: center;
            padding: 50px 20px;
            color: #81736d;
        }

        .actions {
            display: flex;
            gap: 7px;
        }

        @media(max-width: 850px) {

            .sidebar {
                width: 190px;
            }

            .main {
                margin-left: 190px;
                width: calc(100% - 190px);
                padding: 20px;
            }
        }

        @media(max-width: 650px) {

            .sidebar {
                display: none;
            }

            .main {
                margin-left: 0;
                width: 100%;
            }

            .topbar {
                flex-direction: column;
                align-items: flex-start;
                gap: 15px;
            }
        }
    

        /* ===== Sunrise premium terracotta theme override ===== */
        body{background:linear-gradient(180deg,#fffaf7 0%,#fbf7f4 52%,#f8f3ef 100%)!important;color:#171311!important;font-family:'DM Sans','Segoe UI',Arial,sans-serif!important;}
        .layout{display:block!important;min-height:auto!important;}
        .layout > .sidebar{display:none!important;}
        .main{margin:0 auto!important;width:auto!important;max-width:1480px!important;padding:31px 36px 52px!important;background:transparent!important;}
        .topbar,.header{padding:23px 25px!important;margin-bottom:24px!important;border-radius:20px!important;background:linear-gradient(112deg,#fff 0%,#fff8f3 66%,#f9e8dd 100%)!important;border:1px solid #ead9cf!important;box-shadow:0 8px 24px rgba(95,54,34,.06)!important;}
        .topbar h1,.header h1,h1{font-family:'Manrope','Segoe UI',sans-serif!important;color:#171311!important;font-size:25px!important;font-weight:800!important;letter-spacing:-.7px!important;}
        .topbar p,.subtitle{color:#81736d!important;font-size:11px!important;}
        .card{background:#fff!important;border:1px solid #eadfd9!important;border-radius:18px!important;box-shadow:0 8px 24px rgba(95,54,34,.06)!important;}
        .card h2{font-family:'Manrope','Segoe UI',sans-serif!important;color:#302824!important;}
        .button,.add-btn{border-radius:11px!important;transition:.2s ease!important;}
        .button.primary,.primary,.add-btn{background:linear-gradient(135deg,#e66020,#f28a43)!important;color:#fff!important;box-shadow:0 8px 18px rgba(230,96,32,.18)!important;}
        .button.primary:hover,.primary:hover,.add-btn:hover{background:linear-gradient(135deg,#c94e18,#e66020)!important;transform:translateY(-1px);}
        .secondary{background:#fff4ed!important;color:#8e3c19!important;border:1px solid #f0d7c8!important;}
        .remove-btn,.danger{background:#bc342f!important;color:#fff!important;}
        input,select,textarea{border:1px solid #dfd1ca!important;border-radius:11px!important;background:#fffdfb!important;color:#302824!important;}
        input:focus,select:focus,textarea:focus{border-color:#e66020!important;box-shadow:0 0 0 3px rgba(230,96,32,.11)!important;outline:none!important;}
        label{color:#5f5049!important;}
        th,.items-table th{background:#f9eee7!important;color:#6b554b!important;border-bottom:1px solid #eadfd9!important;}
        td,.items-table td{border-bottom:1px solid #f1e8e4!important;}
        tr:hover td{background:#fff9f5!important;}
        .paid,.completed{background:#e8f5ee!important;color:#27885b!important;}
        .partial,.pending{background:#fff1df!important;color:#a85d13!important;}
        .unpaid,.cancelled{background:#fdebea!important;color:#a82f2a!important;}
        .alert.success-alert{background:#ecf7f1!important;color:#27714f!important;border:1px solid #cfe9dc!important;}
        .alert.error-alert,.alert,.empty-treatment{background:#fff0ed!important;color:#a1372f!important;border:1px solid #f2d0c9!important;}
        .hint,.empty{color:#81736d!important;}
        .summary-row{border-bottom:1px solid #eadfd9!important;}
        .summary-total{color:#ba4213!important;}
        @media(max-width:650px){.main{padding:20px 14px 36px!important}.topbar,.header{align-items:flex-start!important}.topbar{gap:15px!important}}
</style>
</head>

<body>
<%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>

<div class="layout">

    <!-- SIDEBAR -->
    <aside class="sidebar">

        <div class="brand">
            Sunrise Dental Clinic
            <small>Cashier Panel</small>
        </div>

        <nav class="nav">

            <a href="<%= contextPath %>/cashier/dashboard">
                Dashboard
            </a>

            <a href="<%= contextPath %>/BillServlet?action=list"
               class="active">
                Bills
            </a>

            <a href="<%= contextPath %>/cashier/ready-for-billing">
                Create Bill
            </a>

            <a href="<%= contextPath %>/logout">
                Logout
            </a>

        </nav>

    </aside>


    <!-- MAIN -->
    <main class="main">

        <div class="topbar">

            <div>
                <h1>Billing Management</h1>
                <p>View and manage patient bills.</p>
            </div>

            <a class="button primary"
               href="<%= contextPath %>/cashier/ready-for-billing">
                + Create New Bill
            </a>

        </div>


        <% if (message != null && !message.trim().isEmpty()) { %>

            <div class="alert success-alert">
                <%= message %>
            </div>

        <% } %>


        <% if (error != null && !error.trim().isEmpty()) { %>

            <div class="alert error-alert">
                <%= error %>
            </div>

        <% } %>


        <div class="card">

            <div class="table-wrapper">

                <% if (bills.isEmpty()) { %>

                    <div class="empty">

                        <h3>No bills found</h3>

                        <p>
                            There are currently no bills in the system.
                        </p>

                        <a class="button primary"
                           href="<%= contextPath %>/cashier/ready-for-billing">
                            Create First Bill
                        </a>

                    </div>

                <% } else { %>

                    <table>

                        <thead>

                        <tr>
                            <th>Bill ID</th>
                            <th>Patient ID</th>
                            <th>Appointment ID</th>
                            <th>Subtotal</th>
                            <th>Discount</th>
                            <th>Total</th>
                            <th>Payment</th>
                            <th>Bill Status</th>
                            <th>Created</th>
                            <th>Actions</th>
                        </tr>

                        </thead>

                        <tbody>

                        <% for (Bill bill : bills) { %>

                            <%
                                String paymentStatus =
                                        bill.getPaymentStatus();

                                String billStatus =
                                        bill.getBillStatus();

                                if (paymentStatus == null) {
                                    paymentStatus = "UNPAID";
                                }

                                if (billStatus == null) {
                                    billStatus = "PENDING";
                                }

                                String paymentClass =
                                        paymentStatus.equalsIgnoreCase("PAID")
                                                ? "paid"
                                                : paymentStatus.equalsIgnoreCase("PARTIAL")
                                                    ? "partial"
                                                    : "unpaid";

                                String billClass =
                                        billStatus.equalsIgnoreCase("COMPLETED")
                                                ? "completed"
                                                : billStatus.equalsIgnoreCase("CANCELLED")
                                                    ? "cancelled"
                                                    : "pending";
                            %>

                            <tr>

                                <td>
                                    <strong>
                                        #<%= bill.getBillId() %>
                                    </strong>
                                </td>

                                <td>
                                    <%= bill.getPatientId() %>
                                </td>

                                <td>
                                    <%= bill.getAppointmentId() %>
                                </td>

                                <td>
                                    Rs.
                                    <%= bill.getSubtotal() == null
                                            ? "0.00"
                                            : bill.getSubtotal() %>
                                </td>

                                <td>
                                    Rs.
                                    <%= bill.getDiscount() == null
                                            ? "0.00"
                                            : bill.getDiscount() %>
                                </td>

                                <td>
                                    <strong>
                                        Rs.
                                        <%= bill.getTotalAmount() == null
                                                ? "0.00"
                                                : bill.getTotalAmount() %>
                                    </strong>
                                </td>

                                <td>

                                    <span class="badge <%= paymentClass %>">
                                        <%= paymentStatus %>
                                    </span>

                                </td>

                                <td>

                                    <span class="badge <%= billClass %>">
                                        <%= billStatus %>
                                    </span>

                                </td>

                                <td>
                                    <%= bill.getCreatedAt() == null
                                            ? "-"
                                            : bill.getCreatedAt() %>
                                </td>

                                <td>

                                    <div class="actions">

                                        <a class="button primary"
                                           href="<%= contextPath %>/BillServlet?action=view&billId=<%= bill.getBillId() %>">
                                            View
                                        </a>

                                    </div>

                                </td>

                            </tr>

                        <% } %>

                        </tbody>

                    </table>

                <% } %>

            </div>

        </div>

    </main>

</div>

</body>
</html>

