<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="com.sunrisedental.model.BillingReadyRecord" %>

<%
    String cp = request.getContextPath();

    List<BillingReadyRecord> rows =
            (List<BillingReadyRecord>) request.getAttribute("readyRecords");

    if (rows == null) {
        rows = new ArrayList<>();
    }
%>

<!DOCTYPE html>
<html>

<head>

    <meta charset="UTF-8">

    <meta
        name="viewport"
        content="width=device-width,initial-scale=1"
    >

    <title>
        Ready for Billing | Sunrise Dental Clinic
    </title>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>

    <div class="wrap">

        <!-- PAGE HEADER -->

        <div class="clinic-page-title">

            <div>

                <div class="clinic-page-eyebrow">
                    Billing Queue
                </div>

                <h1>
                    Ready for billing
                </h1>

                <p>
                    Only doctor-approved treatment records that have
                    not already been billed are shown here.
                </p>

            </div>

        </div>


        <!-- ERROR MESSAGE -->

        <%
            if (request.getParameter("error") != null) {
        %>

            <div
                class="clinic-info-box"
                style="
                    border-left:4px solid #dc2626;
                    margin-bottom:16px
                "
            >

                <strong>
                    Unable to create bill
                </strong>

                <p>
                    <%= request.getParameter("error") %>
                </p>

            </div>

        <%
            }
        %>


        <!-- APPROVED RECORDS -->

        <section class="clinic-panel">

            <div class="clinic-panel-head">

                <div>

                    <h2>
                        Approved treatment records
                    </h2>

                    <p>
                        <%= rows.size() %> record(s) waiting
                    </p>

                </div>

            </div>


            <div
                class="clinic-panel-body"
                style="overflow:auto"
            >

                <table>

                    <thead>

                        <tr>

                            <th>Patient</th>

                            <th>Appointment</th>

                            <th>Doctor</th>

                            <th>Diagnosis</th>

                            <th>Treatments</th>

                            <th>Estimated Total</th>

                            <th>Billing</th>

                        </tr>

                    </thead>


                    <tbody>

                        <%
                            if (rows.isEmpty()) {
                        %>

                            <tr>

                                <td colspan="7">

                                    <div class="clinic-empty">

                                        Nothing is waiting for billing.
                                        A medical record must be submitted
                                        by the Medical Assistant and approved
                                        by the Doctor first.

                                    </div>

                                </td>

                            </tr>

                        <%
                            } else {

                                for (BillingReadyRecord r : rows) {
                        %>

                            <tr>

                                <!-- PATIENT -->

                                <td>

                                    <strong>
                                        <%= r.getPatientName() %>
                                    </strong>

                                    <br>

                                    <small>
                                        <%= r.getPatientNumber() %>
                                    </small>

                                </td>


                                <!-- APPOINTMENT -->

                                <td>
                                    #<%= r.getAppointmentId() %>
                                </td>


                                <!-- DOCTOR -->

                                <td>
                                    <%= r.getDoctorName() %>
                                </td>


                                <!-- DIAGNOSIS -->

                                <td>

                                    <%= r.getDiagnosis() == null
                                            ? "-"
                                            : r.getDiagnosis()
                                    %>

                                </td>


                                <!-- TREATMENTS -->

                                <td>
                                    <%= r.getTreatmentCount() %>
                                </td>


                                <!-- ESTIMATED TOTAL -->

                                <td>

                                    <strong>
                                        Rs. <%= r.getEstimatedTotal() %>
                                    </strong>

                                </td>


                                <!-- CREATE BILL -->

                                <td>

                                    <form
                                        method="post"
                                        action="<%= cp %>/BillServlet"
                                        style="
                                            display:flex;
                                            gap:8px;
                                            align-items:center
                                        "
                                    >

                                        <input
                                            type="hidden"
                                            name="action"
                                            value="createFromMedicalRecord"
                                        >

                                        <input
                                            type="hidden"
                                            name="medicalRecordId"
                                            value="<%= r.getMedicalRecordId() %>"
                                        >

                                        <input
                                            type="number"
                                            step="0.01"
                                            min="0"
                                            name="discount"
                                            value="0"
                                            style="width:90px"
                                            title="Discount"
                                        >

                                        <button type="submit">
                                            Create Bill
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

        </section>

    </div>

</body>

</html>