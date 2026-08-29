<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List,java.math.BigDecimal" %>
<%@ page import="com.sunrisedental.model.Bill,com.sunrisedental.model.BillItem,com.sunrisedental.model.Payment,com.sunrisedental.model.Patient" %>

<%
    Bill bill =
            (Bill) request.getAttribute("bill");

    Patient patient =
            (Patient) request.getAttribute("patient");

    List<Payment> payments =
            (List<Payment>) request.getAttribute("payments");

    if (payments == null) {
        payments = new java.util.ArrayList<>();
    }

    BigDecimal paid =
            (BigDecimal) request.getAttribute("totalPaid");

    if (paid == null) {
        paid = BigDecimal.ZERO;
    }

    BigDecimal remaining =
            (BigDecimal) request.getAttribute("remaining");

    if (remaining == null) {
        remaining = BigDecimal.ZERO;
    }

    boolean auto =
            Boolean.TRUE.equals(request.getAttribute("autoDownload"));

    String cp =
            request.getContextPath();

    if (bill == null) {
        response.sendError(404);
        return;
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
        Invoice #<%= bill.getBillId() %> | Sunrise Dental
    </title>


    <style>

        .invoice-shell {
            max-width: 1000px;
            margin: 0 auto;
        }

        .invoice-paper {
            background: #fff;
            border: 1px solid #eadfd9;
            border-radius: 18px;
            overflow: hidden;
            box-shadow: 0 18px 50px rgba(25, 54, 94, .10);
        }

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

        .invoice-brand h2 {
            margin: 0 0 4px;
            font-size: 22px;
        }

        .invoice-brand p {
            margin: 0;
            color: #ffe2d1;
            font-size: 10px;
        }

        .invoice-no {
            text-align: right;
        }

        .invoice-no small {
            display: block;
            color: #f2c4a7;
            font-size: 9px;
            text-transform: uppercase;
            letter-spacing: 1px;
        }

        .invoice-no strong {
            font-size: 20px;
        }

        .invoice-body {
            padding: 30px 34px;
        }

        .invoice-info {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 18px;
            margin-bottom: 24px;
        }

        .info-block {
            background: #fff8f4;
            border: 1px solid #eadfd9;
            border-radius: 12px;
            padding: 15px;
        }

        .info-block small {
            display: block;
            color: #927d73;
            text-transform: uppercase;
            letter-spacing: .7px;
            font-size: 8px;
            margin-bottom: 6px;
        }

        .info-block strong {
            font-size: 12px;
            color: #68493b;
        }

        .invoice-total {
            margin-left: auto;
            width: min(390px, 100%);
            padding-top: 18px;
        }

        .total-row {
            display: flex;
            justify-content: space-between;
            padding: 8px 0;
            font-size: 11px;
            color: #7b6860;
        }

        .total-row.grand {
            border-top: 2px solid #e3cdc1;
            margin-top: 5px;
            padding-top: 13px;
            font-size: 16px;
            font-weight: 800;
            color: #9c3d17;
        }

        .invoice-footer {
            padding: 18px 34px;
            background: #fff8f4;
            border-top: 1px solid #eadfd9;
            color: #89766c;
            font-size: 9px;
            text-align: center;
        }


        @media print {

            .clinic-sidebar,
            .clinic-topbar,
            .no-print {
                display: none !important;
            }

            body {
                padding: 0 !important;
                background: #fff !important;
            }

            .page-content {
                padding: 0 !important;
            }

            .invoice-paper {
                box-shadow: none;
                border: 0;
                border-radius: 0;
            }

            .invoice-shell {
                max-width: none;
            }

        }

    </style>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <main class="page-content">


        <div class="invoice-shell">


            <!-- ========================================
                 ACTION BUTTONS
                 ======================================== -->

            <div
                class="clinic-page-actions no-print"
                style="justify-content:space-between; margin-bottom:15px"
            >

                <a
                    class="btn btn-outline"
                    href="<%= cp %>/patient/bills"
                >

                    <i class="bi bi-arrow-left"></i>

                    Back to Bills

                </a>


                <div style="display:flex; gap:8px">

                    <button
                        class="btn btn-outline"
                        onclick="window.print()"
                    >

                        <i class="bi bi-printer-fill"></i>

                        Print

                    </button>


                    <button
                        id="pdfBtn"
                        class="btn"
                        onclick="downloadInvoicePdf()"
                    >

                        <i class="bi bi-download"></i>

                        Download PDF

                    </button>

                </div>

            </div>


            <!-- ========================================
                 INVOICE
                 ======================================== -->

            <div
                class="invoice-paper"
                id="patientInvoice"
            >


                <!-- ====================================
                     INVOICE HEADER
                     ==================================== -->

                <div class="invoice-head">


                    <div class="invoice-brand">

                        <h2>
                            Sunrise Dental Clinic
                        </h2>

                        <p>
                            Professional Dental Care · Patient Invoice
                        </p>

                    </div>


                    <div class="invoice-no">

                        <small>
                            Invoice Number
                        </small>

                        <strong>
                            #INV-<%= String.format("%05d", bill.getBillId()) %>
                        </strong>

                        <small style="margin-top:7px">

                            Issued
                            <%=
                                bill.getCreatedAt() == null
                                ? "—"
                                : bill.getCreatedAt().toLocalDate()
                            %>

                        </small>

                    </div>

                </div>


                <!-- ====================================
                     INVOICE BODY
                     ==================================== -->

                <div class="invoice-body">


                    <!-- ================================
                         BILLING INFORMATION
                         ================================ -->

                    <div class="invoice-info">


                        <!-- BILLED TO -->

                        <div class="info-block">

                            <small>
                                Billed To
                            </small>

                            <strong>

                                <%=
                                    patient != null
                                    && patient.getUser() != null
                                    ? patient.getUser().getFullName()
                                    : "Patient"
                                %>

                            </strong>


                            <div
                                style="
                                    font-size:9px;
                                    color:#88736a;
                                    margin-top:5px
                                "
                            >

                                Patient No:
                                <%=
                                    patient == null
                                    ? "—"
                                    : patient.getPatientNumber()
                                %>

                                <br>

                                <%=
                                    patient != null
                                    && patient.getAddress() != null
                                    ? patient.getAddress()
                                    : ""
                                %>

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


                            <div
                                style="
                                    font-size:9px;
                                    color:#88736a;
                                    margin-top:5px
                                "
                            >

                                Medical Record #<%= bill.getMedicalRecordId() %>

                                <br>

                                Payment: <%= bill.getPaymentStatus() %>

                            </div>

                        </div>

                    </div>


                    <!-- ================================
                         BILL ITEMS
                         ================================ -->

                    <table>

                        <thead>

                            <tr>

                                <th>
                                    Treatment / Service
                                </th>

                                <th>
                                    Qty
                                </th>

                                <th>
                                    Unit Price
                                </th>

                                <th style="text-align:right">
                                    Amount
                                </th>

                            </tr>

                        </thead>


                        <tbody>

                            <%
                                if (bill.getItems() != null) {

                                    for (BillItem item : bill.getItems()) {
                            %>

                                        <tr>


                                            <!-- DESCRIPTION -->

                                            <td>

                                                <strong>

                                                    <%=
                                                        item.getDescription() == null
                                                        ? "Dental treatment"
                                                        : item.getDescription()
                                                    %>

                                                </strong>

                                            </td>


                                            <!-- QUANTITY -->

                                            <td>
                                                <%= item.getQuantity() %>
                                            </td>


                                            <!-- UNIT PRICE -->

                                            <td>
                                                Rs. <%= item.getUnitPrice() %>
                                            </td>


                                            <!-- AMOUNT -->

                                            <td style="text-align:right">
                                                Rs. <%= item.getAmount() %>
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


                        <div class="total-row">

                            <span>
                                Subtotal
                            </span>

                            <strong>
                                Rs. <%= bill.getSubtotal() %>
                            </strong>

                        </div>


                        <div class="total-row">

                            <span>
                                Discount
                            </span>

                            <strong>
                                Rs. <%= bill.getDiscount() %>
                            </strong>

                        </div>


                        <div class="total-row grand">

                            <span>
                                Total
                            </span>

                            <span>
                                Rs. <%= bill.getTotalAmount() %>
                            </span>

                        </div>


                        <div class="total-row">

                            <span>
                                Paid
                            </span>

                            <strong>
                                Rs. <%= paid %>
                            </strong>

                        </div>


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
                         PAYMENT HISTORY
                         ================================ -->

                    <%
                        if (!payments.isEmpty()) {
                    %>

                        <h3
                            style="
                                font-size:12px;
                                color:#8f3715;
                                margin:25px 0 10px
                            "
                        >
                            Payment History
                        </h3>


                        <table>

                            <thead>

                                <tr>

                                    <th>
                                        Date
                                    </th>

                                    <th>
                                        Method
                                    </th>

                                    <th>
                                        Reference
                                    </th>

                                    <th>
                                        Amount
                                    </th>

                                </tr>

                            </thead>


                            <tbody>

                                <%
                                    for (Payment pay : payments) {
                                %>

                                    <tr>


                                        <!-- DATE -->

                                        <td>

                                            <%=
                                                pay.getPaymentDate() == null
                                                ? "—"
                                                : pay.getPaymentDate()
                                            %>

                                        </td>


                                        <!-- METHOD -->

                                        <td>
                                            <%= pay.getPaymentMethod() %>
                                        </td>


                                        <!-- REFERENCE -->

                                        <td>

                                            <%=
                                                pay.getReferenceNumber() == null
                                                ? "—"
                                                : pay.getReferenceNumber()
                                            %>

                                        </td>


                                        <!-- AMOUNT -->

                                        <td>
                                            Rs. <%= pay.getAmount() %>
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


                <!-- ====================================
                     INVOICE FOOTER
                     ==================================== -->

                <div class="invoice-footer">
                    Thank you for choosing Sunrise Dental Clinic.
                    Keep this invoice for your medical and payment records.
                </div>

            </div>

        </div>

    </main>


    <!-- ========================================
         PDF LIBRARIES
         ======================================== -->

    <script
        src="https://cdnjs.cloudflare.com/ajax/libs/html2canvas/1.4.1/html2canvas.min.js"
    ></script>

    <script
        src="https://cdnjs.cloudflare.com/ajax/libs/jspdf/2.5.1/jspdf.umd.min.js"
    ></script>


    <script>

        async function downloadInvoicePdf() {

            if (!window.html2canvas || !window.jspdf) {

                alert(
                    'PDF library could not load. Use Print → Save as PDF.'
                );

                return;
            }


            const el =
                    document.getElementById('patientInvoice');


            const canvas =
                    await html2canvas(
                        el,
                        {
                            scale: 2,
                            backgroundColor: '#fff',
                            useCORS: true
                        }
                    );


            const img =
                    canvas.toDataURL('image/png');


            const {
                jsPDF
            } = window.jspdf;


            const pdf =
                    new jsPDF(
                        'p',
                        'mm',
                        'a4'
                    );


            const w =
                    190;

            const h =
                    canvas.height * w / canvas.width;

            let y =
                    10;


            pdf.addImage(
                img,
                'PNG',
                10,
                y,
                w,
                h
            );


            pdf.save(
                'SunriseDental_Invoice_<%= bill.getBillId() %>.pdf'
            );

        }


        <%
            if (auto) {
        %>

            window.addEventListener(
                'load',
                () => setTimeout(
                    downloadInvoicePdf,
                    600
                )
            );

        <%
            }
        %>

    </script>

</body>

</html>