<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.sunrisedental.model.Bill" %>

<%
    List<Bill> list =
            (List<Bill>) request.getAttribute("bills");

    if (list == null) {
        list = new java.util.ArrayList<>();
    }

    String cp =
            request.getContextPath();

    int outstanding = 0;
    int paid = 0;

    for (Bill b : list) {

        if ("PAID".equalsIgnoreCase(b.getPaymentStatus())) {
            paid++;
        } else {
            outstanding++;
        }
    }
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
        Bills & Payments | Sunrise Dental
    </title>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <main class="page-content">


        <!-- ========================================
             PAGE TITLE
             ======================================== -->

        <section class="clinic-page-title">

            <div>

                <div class="clinic-page-eyebrow">
                    Patient Portal · Billing
                </div>

                <h1>
                    Bills & Payments
                </h1>

                <p>
                    View current balances, past invoices
                    and downloadable billing records.
                </p>

            </div>


            <div class="clinic-page-actions">

                <span class="role-pill">
                    <%= list.size() %> total bills
                </span>

            </div>

        </section>


        <!-- ========================================
             KPI CARDS
             ======================================== -->

        <section
            class="clinic-kpi-grid"
            style="grid-template-columns:repeat(3,minmax(0,1fr))"
        >


            <!-- OUTSTANDING -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= outstanding %>
                </div>

                <div class="clinic-kpi-label">
                    Outstanding / Partial
                </div>

            </div>


            <!-- PAID -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= paid %>
                </div>

                <div class="clinic-kpi-label">
                    Paid / Past Bills
                </div>

            </div>


            <!-- TOTAL -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= list.size() %>
                </div>

                <div class="clinic-kpi-label">
                    Total Billing Records
                </div>

            </div>

        </section>


        <!-- ========================================
             CURRENT / OUTSTANDING BILLS
             ======================================== -->

        <%
            if (outstanding > 0) {
        %>

            <section
                class="clinic-panel"
                style="margin-bottom:20px"
            >

                <div class="clinic-panel-head">

                    <div>

                        <h2>
                            Current & Outstanding Bills
                        </h2>

                        <p>
                            Bills that still require payment
                            or have a partial balance.
                        </p>

                    </div>

                </div>


                <div
                    class="clinic-panel-body"
                    style="padding:0!important"
                >

                    <table>

                        <thead>

                            <tr>

                                <th>
                                    Invoice
                                </th>

                                <th>
                                    Appointment
                                </th>

                                <th>
                                    Total
                                </th>

                                <th>
                                    Payment
                                </th>

                                <th>
                                    Date
                                </th>

                                <th style="text-align:right">
                                    Actions
                                </th>

                            </tr>

                        </thead>


                        <tbody>

                            <%
                                for (Bill b : list) {

                                    if ("PAID".equalsIgnoreCase(b.getPaymentStatus())) {
                                        continue;
                                    }
                            %>

                                <tr>


                                    <!-- INVOICE -->

                                    <td>

                                        <strong>
                                            #INV-<%= String.format("%05d", b.getBillId()) %>
                                        </strong>

                                    </td>


                                    <!-- APPOINTMENT -->

                                    <td>
                                        #<%= b.getAppointmentId() %>
                                    </td>


                                    <!-- TOTAL -->

                                    <td>

                                        <strong>
                                            Rs. <%= b.getTotalAmount() %>
                                        </strong>

                                    </td>


                                    <!-- PAYMENT STATUS -->

                                    <td>

                                        <span class="clinic-badge pending">
                                            <%= b.getPaymentStatus() %>
                                        </span>

                                    </td>


                                    <!-- DATE -->

                                    <td>

                                        <%=
                                            b.getCreatedAt() == null
                                            ? "—"
                                            : b.getCreatedAt().toLocalDate()
                                        %>

                                    </td>


                                    <!-- ACTIONS -->

                                    <td>

                                        <div
                                            style="
                                                display:flex;
                                                gap:7px;
                                                justify-content:flex-end
                                            "
                                        >

                                            <a
                                                class="btn btn-outline btn-sm"
                                                href="<%= cp %>/patient/bill-view?billId=<%= b.getBillId() %>"
                                            >

                                                <i class="bi bi-eye-fill"></i>

                                                View

                                            </a>


                                            <a
                                                class="btn btn-sm"
                                                href="<%= cp %>/patient/bill-view?billId=<%= b.getBillId() %>&download=1"
                                            >

                                                <i class="bi bi-download"></i>

                                                PDF

                                            </a>

                                        </div>

                                    </td>

                                </tr>

                            <%
                                }
                            %>

                        </tbody>

                    </table>

                </div>

            </section>

        <%
            }
        %>


        <!-- ========================================
             PAST BILLS
             ======================================== -->

        <section class="clinic-panel">

            <div class="clinic-panel-head">

                <div>

                    <h2>
                        Past Bills
                    </h2>

                    <p>
                        Completed and fully paid invoices
                        remain available for your records.
                    </p>

                </div>

            </div>


            <div
                class="clinic-panel-body"
                style="padding:0!important"
            >

                <%
                    if (paid == 0) {
                %>

                    <div class="clinic-empty">
                        No paid/past bills are available yet.
                    </div>

                <%
                    } else {
                %>

                    <table>

                        <thead>

                            <tr>

                                <th>
                                    Invoice
                                </th>

                                <th>
                                    Appointment
                                </th>

                                <th>
                                    Total
                                </th>

                                <th>
                                    Status
                                </th>

                                <th>
                                    Paid/Created
                                </th>

                                <th style="text-align:right">
                                    Actions
                                </th>

                            </tr>

                        </thead>


                        <tbody>

                            <%
                                for (Bill b : list) {

                                    if (!"PAID".equalsIgnoreCase(b.getPaymentStatus())) {
                                        continue;
                                    }
                            %>

                                <tr>


                                    <!-- INVOICE -->

                                    <td>

                                        <strong>
                                            #INV-<%= String.format("%05d", b.getBillId()) %>
                                        </strong>

                                    </td>


                                    <!-- APPOINTMENT -->

                                    <td>
                                        #<%= b.getAppointmentId() %>
                                    </td>


                                    <!-- TOTAL -->

                                    <td>
                                        Rs. <%= b.getTotalAmount() %>
                                    </td>


                                    <!-- STATUS -->

                                    <td>

                                        <span class="clinic-badge paid">

                                            <i class="bi bi-check-circle-fill"></i>

                                            PAID

                                        </span>

                                    </td>


                                    <!-- DATE -->

                                    <td>

                                        <%=
                                            b.getCreatedAt() == null
                                            ? "—"
                                            : b.getCreatedAt().toLocalDate()
                                        %>

                                    </td>


                                    <!-- ACTIONS -->

                                    <td>

                                        <div
                                            style="
                                                display:flex;
                                                gap:7px;
                                                justify-content:flex-end
                                            "
                                        >

                                            <a
                                                class="btn btn-outline btn-sm"
                                                href="<%= cp %>/patient/bill-view?billId=<%= b.getBillId() %>"
                                            >

                                                <i class="bi bi-eye-fill"></i>

                                                View Invoice

                                            </a>


                                            <a
                                                class="btn btn-sm"
                                                href="<%= cp %>/patient/bill-view?billId=<%= b.getBillId() %>&download=1"
                                            >

                                                <i class="bi bi-file-earmark-arrow-down-fill"></i>

                                                Download PDF

                                            </a>

                                        </div>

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

        </section>


        <!-- ========================================
             EMPTY STATE
             ======================================== -->

        <%
            if (list.isEmpty()) {
        %>

            <div
                class="clinic-empty"
                style="margin-top:20px"
            >

                <i
                    class="bi bi-receipt"
                    style="font-size:28px"
                ></i>

                <h3>
                    No bills yet
                </h3>

                <p>
                    Your invoices will appear here
                    after treatment billing is completed.
                </p>

            </div>

        <%
            }
        %>

    </main>

</body>

</html>