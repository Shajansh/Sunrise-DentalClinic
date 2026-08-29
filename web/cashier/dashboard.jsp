<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="java.math.BigDecimal" %>
<%@ page import="com.sunrisedental.model.Bill" %>
<%@ page import="com.sunrisedental.model.BillingReadyRecord" %>
<%@ page import="com.sunrisedental.model.Payment" %>
<%@ page import="com.sunrisedental.model.Staff" %>

<%
    List<Bill> bills =
            (List<Bill>) request.getAttribute("bills");

    if (bills == null) {
        bills = new ArrayList<>();
    }


    List<BillingReadyRecord> ready =
            (List<BillingReadyRecord>) request.getAttribute("readyRecords");

    if (ready == null) {
        ready = new ArrayList<>();
    }


    List<Payment> payments =
            (List<Payment>) request.getAttribute("recentPayments");

    if (payments == null) {
        payments = new ArrayList<>();
    }


    Staff cashier =
            (Staff) request.getAttribute("cashierStaff");


    BigDecimal collected =
            (BigDecimal) request.getAttribute("collectedAmount");

    if (collected == null) {
        collected = BigDecimal.ZERO;
    }


    int paid = 0;
    int pending = 0;

    BigDecimal outstanding =
            BigDecimal.ZERO;


    for (Bill b : bills) {

        BigDecimal t =
                b.getTotalAmount() == null
                ? BigDecimal.ZERO
                : b.getTotalAmount();

        if ("PAID".equalsIgnoreCase(b.getPaymentStatus())) {

            paid++;

        } else {

            pending++;

            outstanding =
                    outstanding.add(t);
        }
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
        content="width=device-width, initial-scale=1"
    >

    <title>
        Cashier Dashboard | Sunrise Dental Clinic
    </title>

</head>


<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <div class="wrap">


        <!-- ========================================
             PAGE HEADER
             ======================================== -->

        <div class="clinic-page-title">

            <div>

                <div class="clinic-page-eyebrow">
                    Accounts &amp; Billing
                </div>

                <h1>
                    Cashier workspace
                </h1>

                <p>
                    Process approved treatment bills, receive payments
                    and monitor outstanding balances.
                </p>

            </div>

        </div>


        <!-- ========================================
             CASHIER PROFILE WARNING
             ======================================== -->

        <%
            if (cashier == null) {
        %>

            <div
                class="clinic-info-box"
                style="
                    border-left: 4px solid #dc2626;
                    margin-bottom: 18px;
                "
            >

                <strong>
                    Cashier profile setup required
                </strong>

                <p>
                    This login does not have a staff profile.
                    Ask the administrator to recreate or activate
                    the cashier staff account.
                </p>

            </div>

        <%
            }
        %>


        <!-- ========================================
             KPI CARDS
             ======================================== -->

        <div class="clinic-kpi-grid">


            <!-- READY FOR BILLING -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= ready.size() %>
                </div>

                <div class="clinic-kpi-label">
                    Ready for Billing
                </div>

            </div>


            <!-- PENDING PAYMENTS -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= pending %>
                </div>

                <div class="clinic-kpi-label">
                    Pending Payments
                </div>

            </div>


            <!-- PAID BILLS -->

            <div class="clinic-kpi">

                <div class="clinic-kpi-value">
                    <%= paid %>
                </div>

                <div class="clinic-kpi-label">
                    Paid Bills
                </div>

            </div>


            <!-- PAYMENTS COLLECTED -->

            <div class="clinic-kpi">

                <div
                    class="clinic-kpi-value"
                    style="font-size: 21px;"
                >
                    Rs. <%= collected %>
                </div>

                <div class="clinic-kpi-label">
                    Payments Collected
                </div>

            </div>

        </div>


        <!-- ========================================
             MAIN SPLIT SECTION
             ======================================== -->

        <div class="clinic-split">


            <!-- ====================================
                 APPROVED TREATMENTS WAITING
                 ==================================== -->

            <section class="clinic-panel">


                <!-- PANEL HEADER -->

                <div class="clinic-panel-head">

                    <div>

                        <h2>
                            Approved treatments waiting
                        </h2>

                        <p>
                            Doctor-approved records that have
                            not been billed yet.
                        </p>

                    </div>


                    <a href="<%= cp %>/cashier/ready-for-billing">
                        View all
                    </a>

                </div>


                <!-- PANEL BODY -->

                <div class="clinic-panel-body">

                    <%
                        if (ready.isEmpty()) {
                    %>

                        <div class="clinic-empty">
                            No approved treatment records are
                            waiting for billing.
                        </div>


                    <%
                        } else {

                            int n = 0;

                            for (BillingReadyRecord r : ready) {

                                if (n++ >= 5) {
                                    break;
                                }
                    %>


                            <div class="clinic-list-row">

                                <div>

                                    <div class="clinic-list-title">
                                        <%= r.getPatientName() %>
                                    </div>

                                    <div class="clinic-list-meta">

                                        <%= r.getPatientNumber() %>
                                        ·
                                        Medical Record #<%= r.getMedicalRecordId() %>
                                        ·
                                        <%= r.getTreatmentCount() %>
                                        treatment(s)

                                    </div>

                                </div>


                                <div>

                                    <strong>
                                        Rs. <%= r.getEstimatedTotal() %>
                                    </strong>

                                </div>

                            </div>


                    <%
                            }
                        }
                    %>

                </div>

            </section>


            <!-- ====================================
                 FINANCIAL SUMMARY
                 ==================================== -->

            <section class="clinic-panel">


                <!-- PANEL HEADER -->

                <div class="clinic-panel-head">

                    <div>

                        <h2>
                            Financial summary
                        </h2>

                        <p>
                            Live billing position
                        </p>

                    </div>

                </div>


                <!-- PANEL BODY -->

                <div class="clinic-panel-body">


                    <!-- OUTSTANDING -->

                    <div class="clinic-info-box">

                        <strong>
                            Outstanding
                        </strong>

                        <p>
                            Rs. <%= outstanding %>
                            remains unpaid or partially paid.
                        </p>

                    </div>


                    <!-- TOTAL BILLS -->

                    <div
                        class="clinic-info-box"
                        style="margin-top: 10px;"
                    >

                        <strong>
                            Total bills
                        </strong>

                        <p>
                            <%= bills.size() %>
                            billing records are currently stored.
                        </p>

                    </div>


                    <!-- WORKFLOW -->

                    <div
                        class="clinic-info-box"
                        style="margin-top: 10px;"
                    >

                        <strong>
                            Workflow
                        </strong>

                        <p>
                            Approved treatment → Create bill →
                            Record payment → Patient portal.
                        </p>

                    </div>

                </div>

            </section>

        </div>


        <!-- ========================================
             RECENT BILLS
             ======================================== -->

        <section
            class="clinic-panel"
            style="margin-top: 18px;"
        >


            <!-- PANEL HEADER -->

            <div class="clinic-panel-head">

                <div>

                    <h2>
                        Recent bills
                    </h2>

                    <p>
                        Open a bill to review items or
                        record a payment.
                    </p>

                </div>


                <a href="<%= cp %>/cashier/bills">
                    All bills
                </a>

            </div>


            <!-- PANEL BODY -->

            <div class="clinic-panel-body">

                <%
                    if (bills.isEmpty()) {
                %>

                    <div class="clinic-empty">
                        No bills have been created yet.
                    </div>


                <%
                    } else {

                        int n = 0;

                        for (Bill b : bills) {

                            if (n++ >= 7) {
                                break;
                            }
                %>


                        <a
                            class="clinic-list-row"
                            style="
                                text-decoration: none;
                                color: inherit;
                            "
                            href="<%= cp %>/BillServlet?action=view&billId=<%= b.getBillId() %>"
                        >

                            <div>

                                <div class="clinic-list-title">
                                    Bill #<%= b.getBillId() %>
                                </div>

                                <div class="clinic-list-meta">

                                    Patient #<%= b.getPatientId() %>
                                    ·
                                    Appointment #<%= b.getAppointmentId() %>
                                    ·
                                    Rs. <%= b.getTotalAmount() %>

                                </div>

                            </div>


                            <span
                                class="clinic-badge <%=
                                    "PAID".equalsIgnoreCase(
                                        b.getPaymentStatus()
                                    )
                                    ? "paid"
                                    : "pending"
                                %>"
                            >

                                <%= b.getPaymentStatus() %>

                            </span>

                        </a>


                <%
                        }
                    }
                %>

            </div>

        </section>

    </div>

</body>

</html>