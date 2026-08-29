<%-- 
    Document   : create-bill
    Created on : Aug 20, 2026, 10:06:10 PM
    Author     : Shajansha
--%>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.sunrisedental.dao.TreatmentDAO" %>
<%@ page import="com.sunrisedental.model.Treatment" %>
<%@ page import="java.util.List" %>

<%
    String contextPath = request.getContextPath();

    String error =
            (String) request.getAttribute("error");

    List<Treatment> treatments = null;

    try {

        TreatmentDAO dao =
                new TreatmentDAO.TreatmentDAOImpl();

        treatments = dao.findAll();

    } catch (Exception e) {

        treatments = new java.util.ArrayList<>();
    }

    if (treatments == null) {
        treatments = new java.util.ArrayList<>();
    }
%>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">

    <title>Create Bill - Cashier</title>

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
            min-height: 100vh;
            display: flex;
        }

        .sidebar {
            position: fixed;
            top: 0;
            bottom: 0;
            left: 0;
            width: 240px;
            background: #172554;
            color: white;
            padding: 25px 15px;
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

        .header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 25px;
        }

        h1 {
            margin: 0;
            font-size: 28px;
        }

        .subtitle {
            color: #81736d;
            margin-top: 6px;
        }

        .card {
            background: white;
            border-radius: 12px;
            padding: 25px;
            box-shadow: 0 3px 15px rgba(15,23,42,.07);
            margin-bottom: 20px;
        }

        .card h2 {
            margin-top: 0;
            font-size: 19px;
        }

        .grid {
            display: grid;
            grid-template-columns: repeat(2, 1fr);
            gap: 18px;
        }

        .field {
            display: flex;
            flex-direction: column;
            gap: 7px;
        }

        label {
            font-size: 13px;
            font-weight: bold;
            color: #475569;
        }

        input,
        select {
            width: 100%;
            padding: 11px 12px;
            border: 1px solid #cbd5e1;
            border-radius: 8px;
            font-size: 14px;
            outline: none;
        }

        input:focus,
        select:focus {
            border-color: #e66020;
        }

        .items-table {
            width: 100%;
            border-collapse: collapse;
        }

        .items-table th,
        .items-table td {
            padding: 10px;
            border-bottom: 1px solid #e5e7eb;
        }

        .items-table th {
            text-align: left;
            background: #f8fafc;
            font-size: 13px;
        }

        .items-table input {
            min-width: 100px;
        }

        .item-description {
            min-width: 180px;
        }

        .remove-btn {
            background: #dc2626;
            color: white;
            border: none;
            padding: 9px 11px;
            border-radius: 7px;
            cursor: pointer;
        }

        .add-btn {
            background: #16a34a;
            color: white;
            border: none;
            padding: 10px 15px;
            border-radius: 8px;
            cursor: pointer;
            font-weight: bold;
            margin-top: 15px;
        }

        .summary {
            margin-left: auto;
            max-width: 400px;
        }

        .summary-row {
            display: flex;
            justify-content: space-between;
            padding: 9px 0;
            border-bottom: 1px solid #e5e7eb;
        }

        .summary-total {
            font-size: 20px;
            font-weight: bold;
            padding-top: 15px;
        }

        .buttons {
            display: flex;
            justify-content: flex-end;
            gap: 10px;
            margin-top: 25px;
        }

        .button {
            border: none;
            text-decoration: none;
            cursor: pointer;
            padding: 12px 18px;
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

        .alert {
            padding: 14px;
            border-radius: 8px;
            margin-bottom: 20px;
            background: #fee2e2;
            color: #991b1b;
        }

        .hint {
            color: #81736d;
            font-size: 12px;
            margin-top: 5px;
        }

        .empty-treatment {
            color: #dc2626;
            padding: 15px;
            background: #fef2f2;
            border-radius: 8px;
        }

        @media(max-width: 800px) {

            .sidebar {
                display: none;
            }

            .main {
                margin-left: 0;
                width: 100%;
                padding: 20px;
            }

            .grid {
                grid-template-columns: 1fr;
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

            <a href="<%= contextPath %>/BillServlet?action=list">
                Bills
            </a>

            <a href="<%= contextPath %>/cashier/ready-for-billing"
               class="active">
                Create Bill
            </a>

            <a href="<%= contextPath %>/logout">
                Logout
            </a>

        </nav>

    </aside>


    <!-- MAIN -->

    <main class="main">

        <div class="header">

            <div>

                <h1>Create New Bill</h1>

                <div class="subtitle">
                    Create a treatment bill for a patient appointment.
                </div>

            </div>

        </div>


        <% if (error != null && !error.trim().isEmpty()) { %>

            <div class="alert">
                <strong>Error:</strong>
                <%= error %>
            </div>

        <% } %>


        <form method="post"
              action="<%= contextPath %>/BillServlet"
              onsubmit="return validateBill();">

            <input type="hidden"
                   name="action"
                   value="create">


            <!-- PATIENT / APPOINTMENT -->

            <div class="card">

                <h2>Patient & Appointment</h2>

                <div class="grid">

                    <div class="field">

                        <label for="patientId">
                            Patient ID *
                        </label>

                        <input type="number"
                               id="patientId"
                               name="patientId"
                               min="1"
                               required
                               placeholder="Enter patient ID">

                        <div class="hint">
                            Enter the existing patient ID.
                        </div>

                    </div>


                    <div class="field">

                        <label for="appointmentId">
                            Appointment ID *
                        </label>

                        <input type="number"
                               id="appointmentId"
                               name="appointmentId"
                               min="1"
                               required
                               placeholder="Enter appointment ID">

                        <div class="hint">
                            Enter the appointment connected to this bill.
                        </div>

                    </div>

                </div>

            </div>


            <!-- ITEMS -->

            <div class="card">

                <h2>Treatment Items</h2>

                <% if (treatments.isEmpty()) { %>

                    <div class="empty-treatment">
                        No treatments are currently available.
                        Add treatments from the Admin Treatment Management section first.
                    </div>

                <% } else { %>

                    <div style="overflow-x:auto;">

                        <table class="items-table">

                            <thead>

                            <tr>

                                <th>Treatment</th>
                                <th>Description</th>
                                <th>Quantity</th>
                                <th>Unit Price</th>
                                <th>Amount</th>
                                <th>Action</th>

                            </tr>

                            </thead>

                            <tbody id="itemsBody">

                            <tr class="item-row">

                                <td>

                                    <select name="treatmentId"
                                            class="treatment-select"
                                            onchange="setTreatmentPrice(this)"
                                            required>

                                        <option value="">
                                            Select treatment
                                        </option>

                                        <% for (Treatment treatment : treatments) {

                                            if (treatment.getStatus() != null &&
                                                !"ACTIVE".equalsIgnoreCase(
                                                    treatment.getStatus())) {
                                                continue;
                                            }

                                            String price =
                                                    treatment.getPrice() == null
                                                            ? "0.00"
                                                            : treatment.getPrice().toPlainString();
                                        %>

                                            <option value="<%= treatment.getTreatmentId() %>"
                                                    data-price="<%= price %>"
                                                    data-name="<%= treatment.getTreatmentName() %>">

                                                <%= treatment.getTreatmentName() %>
                                                - Rs. <%= price %>

                                            </option>

                                        <% } %>

                                    </select>

                                </td>


                                <td>

                                    <input type="text"
                                           name="description"
                                           class="item-description"
                                           placeholder="Treatment description">

                                </td>


                                <td>

                                    <input type="number"
                                           name="quantity"
                                           class="quantity"
                                           min="1"
                                           value="1"
                                           onchange="calculateRow(this)"
                                           required>

                                </td>


                                <td>

                                    <input type="number"
                                           name="unitPrice"
                                           class="unit-price"
                                           min="0"
                                           step="0.01"
                                           value="0.00"
                                           onchange="calculateRow(this)"
                                           required>

                                </td>


                                <td>

                                    <input type="text"
                                           class="amount"
                                           value="0.00"
                                           readonly>

                                </td>


                                <td>

                                    <button type="button"
                                            class="remove-btn"
                                            onclick="removeRow(this)">
                                        Remove
                                    </button>

                                </td>

                            </tr>

                            </tbody>

                        </table>

                    </div>


                    <button type="button"
                            class="add-btn"
                            onclick="addRow()">
                        + Add Treatment
                    </button>

                <% } %>

            </div>


            <!-- BILL SUMMARY -->

            <div class="card">

                <h2>Bill Summary</h2>

                <div class="summary">

                    <div class="summary-row">

                        <span>Subtotal</span>

                        <strong>
                            Rs. <span id="subtotal">0.00</span>
                        </strong>

                    </div>


                    <div class="field"
                         style="margin-top:15px;">

                        <label for="discount">
                            Discount (Rs.)
                        </label>

                        <input type="number"
                               id="discount"
                               name="discount"
                               min="0"
                               step="0.01"
                               value="0.00"
                               oninput="calculateSummary()">

                    </div>


                    <div class="summary-row summary-total">

                        <span>Total</span>

                        <strong>
                            Rs. <span id="total">0.00</span>
                        </strong>

                    </div>

                </div>


                <div class="buttons">

                    <a class="button secondary"
                       href="<%= contextPath %>/BillServlet?action=list">
                        Cancel
                    </a>

                    <button type="submit"
                            class="button primary">
                        Create Bill
                    </button>

                </div>

            </div>

        </form>

    </main>

</div>


<script>

    function setTreatmentPrice(select) {

        const row =
            select.closest(".item-row");

        const option =
            select.options[select.selectedIndex];

        const price =
            option.getAttribute("data-price");

        const name =
            option.getAttribute("data-name");

        const priceInput =
            row.querySelector(".unit-price");

        const description =
            row.querySelector(".item-description");

        if (price) {
            priceInput.value = price;
        }

        if (description.value.trim() === "" && name) {
            description.value = name;
        }

        calculateRow(priceInput);
    }


    function calculateRow(element) {

        const row =
            element.closest(".item-row");

        const quantity =
            parseFloat(
                row.querySelector(".quantity").value
            ) || 0;

        const unitPrice =
            parseFloat(
                row.querySelector(".unit-price").value
            ) || 0;

        const amount =
            quantity * unitPrice;

        row.querySelector(".amount").value =
            amount.toFixed(2);

        calculateSummary();
    }


    function calculateSummary() {

        let subtotal = 0;

        document
            .querySelectorAll(".item-row")
            .forEach(function(row) {

                const quantity =
                    parseFloat(
                        row.querySelector(".quantity").value
                    ) || 0;

                const unitPrice =
                    parseFloat(
                        row.querySelector(".unit-price").value
                    ) || 0;

                subtotal +=
                    quantity * unitPrice;
            });


        let discount =
            parseFloat(
                document.getElementById("discount").value
            ) || 0;


        if (discount < 0) {
            discount = 0;
        }


        let total =
            subtotal - discount;


        if (total < 0) {
            total = 0;
        }


        document.getElementById("subtotal").textContent =
            subtotal.toFixed(2);

        document.getElementById("total").textContent =
            total.toFixed(2);
    }


    function addRow() {

        const body =
            document.getElementById("itemsBody");

        const firstRow =
            document.querySelector(".item-row");

        const newRow =
            firstRow.cloneNode(true);


        newRow
            .querySelector(".treatment-select")
            .selectedIndex = 0;


        newRow
            .querySelector(".item-description")
            .value = "";


        newRow
            .querySelector(".quantity")
            .value = "1";


        newRow
            .querySelector(".unit-price")
            .value = "0.00";


        newRow
            .querySelector(".amount")
            .value = "0.00";


        body.appendChild(newRow);

        calculateSummary();
    }


    function removeRow(button) {

        const rows =
            document.querySelectorAll(".item-row");


        if (rows.length <= 1) {

            alert(
                "At least one treatment item is required."
            );

            return;
        }


        button
            .closest(".item-row")
            .remove();


        calculateSummary();
    }


    function validateBill() {

        const patientId =
            document.getElementById("patientId").value;

        const appointmentId =
            document.getElementById("appointmentId").value;


        if (!patientId || parseInt(patientId) <= 0) {

            alert("Please enter a valid Patient ID.");

            return false;
        }


        if (!appointmentId ||
            parseInt(appointmentId) <= 0) {

            alert("Please enter a valid Appointment ID.");

            return false;
        }


        const rows =
            document.querySelectorAll(".item-row");


        if (rows.length === 0) {

            alert("Please add at least one treatment.");

            return false;
        }


        let validItem = false;


        for (let row of rows) {

            const treatment =
                row.querySelector(".treatment-select").value;

            const quantity =
                parseInt(
                    row.querySelector(".quantity").value
                ) || 0;

            const price =
                parseFloat(
                    row.querySelector(".unit-price").value
                ) || 0;


            if (treatment &&
                quantity > 0 &&
                price >= 0) {

                validItem = true;
            }
        }


        if (!validItem) {

            alert(
                "Please select at least one valid treatment."
            );

            return false;
        }


        return true;
    }


    document.addEventListener(
        "DOMContentLoaded",
        function() {

            calculateSummary();

        }
    );

</script>

</body>
</html>

