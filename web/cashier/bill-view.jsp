<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<%@ page import="com.sunrisedental.model.Bill" %>
<%@ page import="com.sunrisedental.model.BillItem" %>
<%@ page import="com.sunrisedental.model.Payment" %>
<%@ page import="com.sunrisedental.model.Patient" %>
<%@ page import="com.sunrisedental.model.Appointment" %>

<%@ page import="java.util.List" %>
<%@ page import="java.math.BigDecimal" %>
<%@ page import="java.time.format.DateTimeFormatter" %>

<%
    String contextPath = request.getContextPath();

    Bill bill = (Bill) request.getAttribute("bill");

    if (bill == null) {
        response.sendError(404, "Bill not found.");
        return;
    }

    List<BillItem> items = bill.getItems();

    if (items == null) {
        items = new java.util.ArrayList<>();
    }

    List<Payment> payments =
            (List<Payment>) request.getAttribute("payments");

    if (payments == null) {
        payments = new java.util.ArrayList<>();
    }

    BigDecimal totalPaid =
            (BigDecimal) request.getAttribute("totalPaid");

    if (totalPaid == null) {
        totalPaid = BigDecimal.ZERO;
    }

    BigDecimal remaining =
            (BigDecimal) request.getAttribute("remaining");

    if (remaining == null) {
        remaining = BigDecimal.ZERO;
    }

    Patient patient =
            (Patient) request.getAttribute("patient");

    Appointment appointment =
            (Appointment) request.getAttribute("appointment");


    String paymentStatus =
            bill.getPaymentStatus() == null
            ? "UNPAID"
            : bill.getPaymentStatus();

    String billStatus =
            bill.getBillStatus() == null
            ? "PENDING"
            : bill.getBillStatus();


    String patientName =
            appointment != null
            && appointment.getPatientName() != null
            ? appointment.getPatientName()
            : (
                patient != null
                && patient.getUser() != null
                ? patient.getUser().getFullName()
                : "Patient"
            );

    String patientNumber =
            patient != null
            && patient.getPatientNumber() != null
            ? patient.getPatientNumber()
            : "—";

    String patientPhone =
            patient != null
            && patient.getUser() != null
            && patient.getUser().getPhone() != null
            ? patient.getUser().getPhone()
            : "—";

    String patientAddress =
            patient != null
            && patient.getAddress() != null
            ? patient.getAddress()
            : "—";


    String doctorName =
            appointment != null
            && appointment.getDoctorName() != null
            ? appointment.getDoctorName()
            : "—";

    String appointmentDate =
            appointment != null
            && appointment.getAppointmentDate() != null
            ? appointment.getAppointmentDate().toString()
            : "—";

    String appointmentTime =
            appointment != null
            && appointment.getAppointmentTime() != null
            ? appointment.getAppointmentTime().toString()
            : "—";

    String visitReason =
            appointment != null
            && appointment.getReason() != null
            && !appointment.getReason().trim().isEmpty()
            ? appointment.getReason()
            : "—";


    String createdDate =
            bill.getCreatedAt() != null
            ? bill.getCreatedAt().format(
                    DateTimeFormatter.ofPattern("dd MMM yyyy")
              )
            : "—";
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
        Invoice #<%= bill.getBillId() %> | Sunrise Dental
    </title>


    <style>

        /* ========================================
           MAIN BILLING WORKSPACE
           ======================================== */

        .billing-workspace {
            display: grid;

            grid-template-columns:
                minmax(0, 1.55fr)
                minmax(285px, .55fr);

            gap: 20px;

            align-items: start;
        }


        /* ========================================
           INVOICE PAPER
           ======================================== */

        .invoice-paper {
            background: #fff;

            border: 1px solid #eadfd9;

            border-radius: 18px;

            overflow: hidden;

            box-shadow:
                0 18px 50px rgba(25, 54, 94, .10);
        }


        /* ========================================
           INVOICE HEADER
           ======================================== */

        .invoice-head {
            background: linear-gradient(
                135deg,
                #2b1710,
                #a74317 65%,
                #e66020
            );

            color: white;

            padding: 30px 34px;

            display: flex;

            justify-content: space-between;

            gap: 20px;
        }


        .invoice-brand {
            display: flex;

            align-items: center;

            gap: 13px;
        }


        .invoice-logo {
            width: 48px;

            height: 48px;

            border-radius: 14px;

            background: rgba(255, 255, 255, .15);

            border:
                1px solid rgba(255, 255, 255, .22);

            display: grid;

            place-items: center;

            font-size: 22px;
        }


        .invoice-brand h2 {
            margin: 0 0 4px;

            font-size: 21px;
        }


        .invoice-brand p {
            margin: 0;

            color: #ffe2d1;

            font-size: 9.5px;

            line-height: 1.5;
        }


        .invoice-no {
            text-align: right;
        }


        .invoice-no small {
            display: block;

            color: #f6c7a8;

            font-size: 8.5px;

            text-transform: uppercase;

            letter-spacing: 1px;
        }


        .invoice-no strong {
            font-size: 22px;
        }


        /* ========================================
           INVOICE BODY
           ======================================== */

        .invoice-body {
            padding: 29px 33px;
        }


        /* ========================================
           PATIENT / VISIT INFORMATION
           ======================================== */

        .invoice-info {
            display: grid;

            grid-template-columns: 1.15fr .85fr;

            gap: 16px;

            margin-bottom: 23px;
        }


        .info-block {
            background: linear-gradient(
                135deg,
                #f4f8ff,
                #fff1e8
            );

            border: 1px solid #efdcd1;

            border-radius: 13px;

            padding: 15px;
        }


        .info-block small {
            display: block;

            color: #8c756a;

            text-transform: uppercase;

            letter-spacing: .7px;

            font-size: 8px;

            font-weight: 800;

            margin-bottom: 6px;
        }


        .info-block strong {
            font-size: 12px;

            color: #6f4937;
        }


        .info-lines {
            font-size: 9px;

            color: #8b766c;

            line-height: 1.7;

            margin-top: 5px;
        }


        /* ========================================
           INVOICE ITEMS TABLE
           ======================================== */

        .invoice-items {
            width: 100%;

            border-collapse: separate !important;

            border-spacing: 0 !important;

            border: 1px solid #eadfd9 !important;

            border-radius: 12px !important;

            overflow: hidden;
        }


        .invoice-items th {
            background: linear-gradient(
                135deg,
                #8f3715,
                #e66020
            ) !important;

            color: #fff !important;

            font-size: 8px !important;
        }


        .invoice-items td {
            font-size: 9.5px !important;
        }


        /* ========================================
           INVOICE TOTAL
           ======================================== */

        .invoice-total {
            margin-left: auto;

            width: min(390px, 100%);

            padding-top: 18px;
        }


        .total-row {
            display: flex;

            justify-content: space-between;

            padding: 7px 0;

            font-size: 10px;

            color: #7b6860;
        }


        .total-row.grand {
            border-top: 2px solid #e1c9bc;

            margin-top: 5px;

            padding-top: 12px;

            font-size: 16px;

            font-weight: 800;

            color: #9c3d17;
        }


        /* ========================================
           PAYMENT STATUS BANNER
           ======================================== */

        .payment-banner {
            margin-top: 20px;

            padding: 14px 16px;

            border-radius: 12px;

            background: linear-gradient(
                135deg,
                #fff1e8,
                #fffaf7
            );

            border: 1px solid #efd7ca;

            display: flex;

            justify-content: space-between;

            gap: 14px;

            align-items: center;
        }


        .payment-banner small {
            font-size: 8px;

            color: #8b766c;

            text-transform: uppercase;

            font-weight: 800;

            letter-spacing: .6px;
        }


        .payment-banner strong {
            color: #a74317;

            font-size: 11px;
        }


        /* ========================================
           INVOICE FOOTER
           ======================================== */

        .invoice-footer {
            padding: 17px 33px;

            background: #fff8f4;

            border-top: 1px solid #eadfd9;

            color: #89766c;

            font-size: 8.5px;

            text-align: center;
        }


        /* ========================================
           CASHIER SIDE PANELS
           ======================================== */

        .cashier-side {
            display: grid;

            gap: 15px;
        }


        .cashier-panel {
            background: linear-gradient(
                145deg,
                #fff,
                #fffaf7
            );

            border: 1px solid #eadfd9;

            border-radius: 16px;

            box-shadow:
                0 12px 30px rgba(24, 55, 95, .07);

            overflow: hidden;
        }


        .cashier-panel-head {
            padding: 14px 16px;

            background: linear-gradient(
                180deg,
                #fffaf7,
                #fff1e8
            );

            border-bottom: 1px solid #eadfd9;
        }


        .cashier-panel-head h3 {
            margin: 0;

            color: #9c3d17;

            font-size: 12px;
        }


        .cashier-panel-body {
            padding: 15px 16px;
        }


        /* ========================================
           MONEY ROW
           ======================================== */

        .money-row {
            display: flex;

            justify-content: space-between;

            gap: 12px;

            padding: 9px 0;

            border-bottom: 1px solid #e9eef5;

            font-size: 9.5px;

            color: #88736a;
        }


        .money-row:last-child {
            border-bottom: 0;
        }


        .money-row strong {
            color: #6f4937;
        }


        /* ========================================
           PAYMENT STATUS
           ======================================== */

        .pay-status {
            display: inline-flex;

            padding: 5px 9px;

            border-radius: 999px;

            font-size: 8px;

            font-weight: 800;
        }


        .pay-paid {
            background: #e8f8ef;

            color: #147849;
        }


        .pay-partial {
            background: #fff4da;

            color: #a96800;
        }


        .pay-unpaid {
            background: #ffe9eb;

            color: #bd3642;
        }


        /* ========================================
           PAYMENT FORM
           ======================================== */

        .payment-form {
            display: grid;

            gap: 10px;
        }


        .payment-form input,
        .payment-form select {
            font-size: 10px !important;
        }


        /* ========================================
           PAYMENT HISTORY
           ======================================== */

        .history-item {
            display: flex;

            justify-content: space-between;

            gap: 10px;

            padding: 10px 0;

            border-bottom: 1px solid #f1e8e4;
        }


        .history-item:last-child {
            border-bottom: 0;
        }


        .history-item strong {
            font-size: 9.5px;

            color: #694a3c;
        }


        .history-item span {
            font-size: 8px;

            color: #98847a;
        }


        /* ========================================
           PDF LOADING
           ======================================== */

        .pdf-loading {
            position: fixed;

            inset: 0;

            background: rgba(5, 20, 50, .55);

            display: none;

            align-items: center;

            justify-content: center;

            z-index: 9999;
        }


        .pdf-loading.show {
            display: flex;
        }


        .loading-box {
            background: #fff;

            padding: 18px 24px;

            border-radius: 14px;

            font-weight: 700;

            color: #9c3d17;
        }


        /* ========================================
           RESPONSIVE
           ======================================== */

        @media (max-width: 1050px) {

            .billing-workspace {
                grid-template-columns: 1fr;
            }

            .cashier-side {
                grid-template-columns: repeat(2, 1fr);
            }
        }


        @media (max-width: 720px) {

            .invoice-head,
            .invoice-info {
                display: grid;

                grid-template-columns: 1fr;
            }

            .invoice-no {
                text-align: left;
            }

            .cashier-side {
                grid-template-columns: 1fr;
            }

            .invoice-body {
                padding: 22px 18px;
            }
        }


        /* ========================================
           PRINT
           ======================================== */

        @media print {

            @page {
                size: A4;

                margin: 9mm;
            }

            .clinic-sidebar,
            .clinic-topbar,
            .clinic-page-title,
            .cashier-side,
            .no-print {
                display: none !important;
            }

            body {
                padding: 0 !important;

                background: #fff !important;
            }

            .page-content {
                padding: 0 !important;

                margin: 0 !important;
            }

            .billing-workspace {
                display: block;
            }

            .invoice-paper {
                box-shadow: none;

                border: 0;

                border-radius: 0;
            }

            .invoice-body {
                padding: 20px 24px;
            }

            .invoice-head {
                print-color-adjust: exact;

                -webkit-print-color-adjust: exact;
            }

            .invoice-items tr {
                break-inside: avoid;
            }
        }

    </style>

</head>


<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <main class="page-content">


        <!-- ========================================
             PAGE HEADER
             ======================================== -->

        <section class="clinic-page-title no-print">

            <div>

                <div class="clinic-page-eyebrow">
                    Cashier · Billing
                </div>

                <h1>
                    Invoice #INV-<%= String.format("%05d", bill.getBillId()) %>
                </h1>

                <p>
                    Review treatment charges, record payments and
                    issue a professional patient invoice.
                </p>

            </div>


            <div class="clinic-page-actions">


                <!-- ALL BILLS -->

                <a
                    class="btn btn-light"
                    href="<%= contextPath %>/cashier/bills"
                >

                    <i class="bi bi-arrow-left"></i>

                    All Bills

                </a>


                <!-- PRINT -->

                <button
                    class="btn btn-light"
                    type="button"
                    onclick="window.print()"
                >

                    <i class="bi bi-printer-fill"></i>

                    Print

                </button>


                <!-- DOWNLOAD PDF -->

                <button
                    class="btn"
                    id="downloadPdfBtn"
                    type="button"
                    onclick="downloadInvoicePdf()"
                >

                    <i class="bi bi-download"></i>

                    Download PDF

                </button>

            </div>

        </section>


        <!-- ========================================
             BILLING WORKSPACE
             ======================================== -->

        <div class="billing-workspace">


            <!-- ====================================
                 INVOICE
                 ==================================== -->

            <section
                class="invoice-paper"
                id="cashierInvoice"
            >


                <!-- ================================
                     INVOICE HEADER
                     ================================ -->

                <div class="invoice-head">


                    <div class="invoice-brand">

                        <div class="invoice-logo">

                            <i class="bi bi-heart-pulse-fill"></i>

                        </div>


                        <div>

                            <h2>
                                Sunrise Dental Clinic
                            </h2>

                            <p>
                                Professional Dental Care · Patient Invoice
                                <br>
                                Billing Department · Jaffna, Sri Lanka
                            </p>

                        </div>

                    </div>


                    <div class="invoice-no">

                        <small>
                            Invoice Number
                        </small>

                        <strong>
                            #INV-<%= String.format("%05d", bill.getBillId()) %>
                        </strong>

                        <small style="margin-top: 7px;">
                            Issued <%= createdDate %>
                        </small>

                    </div>

                </div>


                <!-- ================================
                     INVOICE BODY
                     ================================ -->

                <div class="invoice-body">


                    <!-- PATIENT / VISIT INFORMATION -->

                    <div class="invoice-info">


                        <!-- BILLED TO -->

                        <div class="info-block">

                            <small>
                                Billed To
                            </small>

                            <strong>
                                <%= patientName %>
                            </strong>

                            <div class="info-lines">

                                Patient No:
                                <%= patientNumber %>

                                <br>

                                <%= patientPhone %>

                                <br>

                                <%= patientAddress %>

                            </div>

                        </div>


                        <!-- VISIT REFERENCE -->

                        <div class="info-block">

                            <small>
                                Visit Reference
                            </small>

                            <strong>
                                Appointment #<%= bill.getAppointmentId() %>
                            </strong>

                            <div class="info-lines">

                                Medical Record:

                                <%=
                                    bill.getMedicalRecordId() > 0
                                    ? "#" + bill.getMedicalRecordId()
                                    : "—"
                                %>

                                <br>

                                Doctor:
                                <%= doctorName %>

                                <br>

                                Visit:
                                <%= appointmentDate %>
                                ·
                                <%= appointmentTime %>

                                <br>

                                Reason:
                                <%= visitReason %>

                            </div>

                        </div>

                    </div>


                    <!-- ================================
                         TREATMENT ITEMS
                         ================================ -->

                    <table class="invoice-items">

                        <thead>

                            <tr>

                                <th>
                                    #
                                </th>

                                <th>
                                    Treatment / Service
                                </th>

                                <th>
                                    Qty
                                </th>

                                <th>
                                    Unit Price
                                </th>

                                <th style="text-align: right;">
                                    Amount
                                </th>

                            </tr>

                        </thead>


                        <tbody>

                            <%
                                int i = 1;

                                if (items.isEmpty()) {
                            %>

                                <tr>

                                    <td colspan="5">
                                        No treatment items found.
                                    </td>

                                </tr>


                            <%
                                } else {

                                    for (BillItem item : items) {
                            %>


                                <tr>

                                    <td>
                                        <%= i++ %>
                                    </td>


                                    <td>

                                        <strong>

                                            <%=
                                                item.getDescription() == null
                                                ? "Dental Treatment"
                                                : item.getDescription()
                                            %>

                                        </strong>

                                    </td>


                                    <td>
                                        <%= item.getQuantity() %>
                                    </td>


                                    <td>

                                        Rs.

                                        <%=
                                            item.getUnitPrice() == null
                                            ? "0.00"
                                            : item.getUnitPrice()
                                        %>

                                    </td>


                                    <td style="text-align: right;">

                                        <strong>

                                            Rs.

                                            <%=
                                                item.getAmount() == null
                                                ? "0.00"
                                                : item.getAmount()
                                            %>

                                        </strong>

                                    </td>

                                </tr>


                            <%
                                    }
                                }
                            %>

                        </tbody>

                    </table>


                    <!-- ================================
                         TOTALS
                         ================================ -->

                    <div class="invoice-total">


                        <!-- SUBTOTAL -->

                        <div class="total-row">

                            <span>
                                Subtotal
                            </span>

                            <strong>

                                Rs.

                                <%=
                                    bill.getSubtotal() == null
                                    ? "0.00"
                                    : bill.getSubtotal()
                                %>

                            </strong>

                        </div>


                        <!-- DISCOUNT -->

                        <div class="total-row">

                            <span>
                                Discount
                            </span>

                            <strong>

                                Rs.

                                <%=
                                    bill.getDiscount() == null
                                    ? "0.00"
                                    : bill.getDiscount()
                                %>

                            </strong>

                        </div>


                        <!-- TOTAL -->

                        <div class="total-row grand">

                            <span>
                                Total
                            </span>

                            <span>

                                Rs.

                                <%=
                                    bill.getTotalAmount() == null
                                    ? "0.00"
                                    : bill.getTotalAmount()
                                %>

                            </span>

                        </div>


                        <!-- PAID -->

                        <div class="total-row">

                            <span>
                                Paid
                            </span>

                            <strong>
                                Rs. <%= totalPaid %>
                            </strong>

                        </div>


                        <!-- REMAINING -->

                        <div class="total-row">

                            <span>
                                Remaining
                            </span>

                            <strong>
                                Rs. <%= remaining %>
                            </strong>

                        </div>

                    </div>


                    <!-- ================================
                         PAYMENT / BILL STATUS
                         ================================ -->

                    <div class="payment-banner">

                        <div>

                            <small>
                                Payment Status
                            </small>

                            <br>

                            <strong>
                                <%= paymentStatus %>
                            </strong>

                        </div>


                        <div style="text-align: right;">

                            <small>
                                Bill Status
                            </small>

                            <br>

                            <strong>
                                <%= billStatus %>
                            </strong>

                        </div>

                    </div>

                </div>


                <!-- ================================
                     INVOICE FOOTER
                     ================================ -->

                <div class="invoice-footer">

                    Thank you for choosing Sunrise Dental Clinic.
                    Keep this invoice for your medical and payment records.

                </div>

            </section>


            <!-- ====================================
                 CASHIER SIDE
                 ==================================== -->

            <aside class="cashier-side no-print">


                <!-- ================================
                     PAYMENT OVERVIEW
                     ================================ -->

                <section class="cashier-panel">

                    <div class="cashier-panel-head">

                        <h3>

                            <i class="bi bi-wallet2"></i>

                            Payment Overview

                        </h3>

                    </div>


                    <div class="cashier-panel-body">


                        <div class="money-row">

                            <span>
                                Invoice Total
                            </span>

                            <strong>

                                Rs.

                                <%=
                                    bill.getTotalAmount() == null
                                    ? "0.00"
                                    : bill.getTotalAmount()
                                %>

                            </strong>

                        </div>


                        <div class="money-row">

                            <span>
                                Paid
                            </span>

                            <strong>
                                Rs. <%= totalPaid %>
                            </strong>

                        </div>


                        <div class="money-row">

                            <span>
                                Outstanding
                            </span>

                            <strong>
                                Rs. <%= remaining %>
                            </strong>

                        </div>


                        <div class="money-row">

                            <span>
                                Status
                            </span>


                            <span
                                class="pay-status <%=
                                    "PAID".equalsIgnoreCase(paymentStatus)
                                    ? "pay-paid"
                                    : "PARTIAL".equalsIgnoreCase(paymentStatus)
                                    ? "pay-partial"
                                    : "pay-unpaid"
                                %>"
                            >

                                <%= paymentStatus %>

                            </span>

                        </div>

                    </div>

                </section>


                <!-- ================================
                     RECORD PAYMENT
                     ================================ -->

                <section class="cashier-panel">

                    <div class="cashier-panel-head">

                        <h3>

                            <i class="bi bi-credit-card-fill"></i>

                            Record Payment

                        </h3>

                    </div>


                    <div class="cashier-panel-body">

                        <%
                            if (
                                !"PAID".equalsIgnoreCase(paymentStatus)
                                && !"CANCELLED".equalsIgnoreCase(billStatus)
                                && remaining.compareTo(BigDecimal.ZERO) > 0
                            ) {
                        %>


                            <form
                                class="payment-form"
                                method="post"
                                action="<%= contextPath %>/BillServlet"
                            >


                                <input
                                    type="hidden"
                                    name="action"
                                    value="recordPayment"
                                >


                                <input
                                    type="hidden"
                                    name="billId"
                                    value="<%= bill.getBillId() %>"
                                >


                                <!-- AMOUNT -->

                                <div>

                                    <label>
                                        Amount (Rs.)
                                    </label>

                                    <input
                                        type="number"
                                        name="amount"
                                        min="0.01"
                                        max="<%= remaining %>"
                                        step="0.01"
                                        required
                                    >

                                </div>


                                <!-- PAYMENT METHOD -->

                                <div>

                                    <label>
                                        Payment Method
                                    </label>

                                    <select
                                        name="paymentMethod"
                                        required
                                    >

                                        <option value="">
                                            Select method
                                        </option>

                                        <option value="CASH">
                                            Cash
                                        </option>

                                        <option value="CARD">
                                            Card
                                        </option>

                                        <option value="BANK_TRANSFER">
                                            Bank Transfer
                                        </option>

                                    </select>

                                </div>


                                <!-- REFERENCE NUMBER -->

                                <div>

                                    <label>
                                        Reference Number
                                    </label>

                                    <input
                                        type="text"
                                        name="paymentReference"
                                        placeholder="Optional"
                                    >

                                </div>


                                <!-- PAYMENT NOTE -->

                                <div>

                                    <label>
                                        Payment Note
                                    </label>

                                    <input
                                        type="text"
                                        name="notes"
                                        placeholder="Optional"
                                    >

                                </div>


                                <!-- SUBMIT -->

                                <button type="submit">

                                    <i class="bi bi-check2-circle"></i>

                                    Record Payment

                                </button>

                            </form>


                        <%
                            } else {
                        %>


                            <div class="clinic-empty">

                                No additional payment is required
                                for this invoice.

                            </div>


                        <%
                            }
                        %>

                    </div>

                </section>


                <!-- ================================
                     PAYMENT HISTORY
                     ================================ -->

                <section class="cashier-panel">

                    <div class="cashier-panel-head">

                        <h3>

                            <i class="bi bi-clock-history"></i>

                            Payment History

                        </h3>

                    </div>


                    <div class="cashier-panel-body">

                        <%
                            if (payments.isEmpty()) {
                        %>


                            <div class="clinic-empty">
                                No payments recorded yet.
                            </div>


                        <%
                            } else {

                                for (Payment p : payments) {
                        %>


                            <div class="history-item">

                                <div>

                                    <strong>
                                        <%= p.getPaymentMethod() %>
                                    </strong>

                                    <br>

                                    <span>

                                        <%=
                                            p.getPaymentDate() == null
                                            ? "—"
                                            : p.getPaymentDate()
                                        %>

                                        <%=
                                            p.getReferenceNumber() == null
                                            ? ""
                                            : " · " + p.getReferenceNumber()
                                        %>

                                    </span>

                                </div>


                                <strong>
                                    Rs. <%= p.getAmount() %>
                                </strong>

                            </div>


                        <%
                                }
                            }
                        %>

                    </div>

                </section>

            </aside>

        </div>

    </main>


    <!-- ========================================
         PDF LOADING OVERLAY
         ======================================== -->

    <div
        class="pdf-loading"
        id="pdfLoading"
    >

        <div class="loading-box">
            Preparing invoice PDF…
        </div>

    </div>


    <!-- ========================================
         PDF LIBRARIES
         ======================================== -->

    <script
        src="https://cdnjs.cloudflare.com/ajax/libs/html2canvas/1.4.1/html2canvas.min.js"
    ></script>

    <script
        src="https://cdnjs.cloudflare.com/ajax/libs/jspdf/2.5.1/jspdf.umd.min.js"
    ></script>


    <!-- ========================================
         DOWNLOAD PDF
         ======================================== -->

    <script>

        async function downloadInvoicePdf() {

            const loading =
                    document.getElementById('pdfLoading');

            const button =
                    document.getElementById('downloadPdfBtn');


            try {

                if (!window.html2canvas || !window.jspdf) {

                    alert(
                        'PDF library could not load. ' +
                        'Use Print → Save as PDF.'
                    );

                    return;
                }


                loading.classList.add('show');

                button.disabled = true;


                const invoice =
                        document.getElementById('cashierInvoice');


                const canvas =
                        await html2canvas(
                            invoice,
                            {
                                scale: 2,
                                backgroundColor: '#fff',
                                useCORS: true
                            }
                        );


                const image =
                        canvas.toDataURL('image/png');


                const { jsPDF } =
                        window.jspdf;


                const pdf =
                        new jsPDF(
                            'p',
                            'mm',
                            'a4'
                        );


                const width = 190;

                const height =
                        canvas.height
                        * width
                        / canvas.width;


                let y = 10;

                let remainingHeight =
                        height;


                pdf.addImage(
                    image,
                    'PNG',
                    10,
                    y,
                    width,
                    height
                );


                remainingHeight -= 277;


                while (remainingHeight > 0) {

                    pdf.addPage();


                    y =
                        10
                        - (height - remainingHeight);


                    pdf.addImage(
                        image,
                        'PNG',
                        10,
                        y,
                        width,
                        height
                    );


                    remainingHeight -= 277;
                }


                pdf.save(
                    'SunriseDental_Invoice_<%= bill.getBillId() %>.pdf'
                );


            } catch (e) {

                console.error(e);

                alert(
                    'Unable to generate PDF. ' +
                    'Use Print → Save as PDF.'
                );


            } finally {

                loading.classList.remove('show');

                button.disabled = false;
            }
        }

    </script>

</body>

</html>