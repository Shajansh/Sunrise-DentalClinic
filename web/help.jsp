<%@ page contentType="text/html" pageEncoding="UTF-8" %>

<%
    String cp = request.getContextPath();
    String role = (String) session.getAttribute("role");

    if (role == null) {
        role = "USER";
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
        Help & User Guide | Sunrise Dental Clinic
    </title>

    <style>

        .help-wrap {
            max-width: 1280px;
            margin: 0 auto;
            padding: 30px 36px 56px;
        }

        .help-hero {
            background: linear-gradient(
                125deg,
                #201512 0%,
                #4a1e10 58%,
                #c54c19 100%
            );
            color: #fff;
            padding: 32px;
            border-radius: 22px;
            box-shadow: 0 20px 46px rgba(121,48,19,.17);
            margin-bottom: 22px;
            position: relative;
            overflow: hidden;
        }

        .help-hero:after {
            content: "";
            position: absolute;
            width: 230px;
            height: 230px;
            border-radius: 50%;
            right: -75px;
            top: -120px;
            border: 1px solid rgba(255,255,255,.13);
        }

        .help-hero h1 {
            margin: 0 0 8px;
            font-size: 29px;
        }

        .help-hero p {
            margin: 0;
            color: #eadbd3;
            max-width: 760px;
        }

        .help-toolbar {
            display: flex;
            justify-content: space-between;
            gap: 12px;
            align-items: center;
            margin: 0 0 18px;
        }

        .role-now {
            display: inline-flex;
            align-items: center;
            gap: 7px;
            padding: 8px 12px;
            border-radius: 999px;
            background: #fff0e8;
            color: #b74b1d;
            border: 1px solid #f1d0c0;
            font-weight: 800;
            font-size: 11px;
        }

        .help-note {
            color: #81736d;
            font-size: 11px;
        }

        .help-grid {
            display: grid;
            grid-template-columns: repeat(2,minmax(0,1fr));
            gap: 18px;
        }

        .help-card {
            background: #fff;
            border: 1px solid #eadfd9;
            border-radius: 18px;
            overflow: hidden;
            box-shadow: 0 9px 26px rgba(95,54,34,.07);
        }

        .help-card .head {
            padding: 17px 19px;
            background: linear-gradient(180deg,#fffaf7,#fff5ef);
            border-bottom: 1px solid #eadfd9;
            color: #302824;
            font-weight: 800;
            display: flex;
            align-items: center;
            gap: 9px;
        }

        .help-card .head i {
            color: #e66020;
        }

        .help-card .body {
            padding: 19px;
        }

        .steps {
            margin: 0;
            padding-left: 22px;
            counter-reset: item;
        }

        .steps li {
            margin: 0 0 12px;
            color: #51443e;
            line-height: 1.58;
        }

        .steps li:last-child {
            margin-bottom: 0;
        }

        .tip {
            background: #fff7f2;
            border-left: 4px solid #e66020;
            padding: 13px 15px;
            border-radius: 9px;
            color: #6d4433;
            margin-top: 14px;
        }

        .wide {
            grid-column: 1/-1;
        }

        .quick-links {
            display: flex;
            gap: 9px;
            flex-wrap: wrap;
            margin-top: 15px;
        }

        .quick-links a {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            padding: 9px 12px;
            border-radius: 10px;
            background: #fff7f2;
            color: #9b3d18;
            border: 1px solid #efd5c7;
            text-decoration: none;
            font-weight: 800;
            font-size: 10px;
        }

        .quick-links a:hover {
            background: #fff0e8;
        }

        .support-list {
            display: grid;
            grid-template-columns: repeat(3,1fr);
            gap: 12px;
        }

        .support-box {
            background: #fffaf7;
            border: 1px solid #eadfd9;
            border-radius: 13px;
            padding: 14px;
        }

        .support-box strong {
            display: block;
            color: #302824;
            margin-bottom: 4px;
        }

        .support-box span {
            color: #81736d;
            font-size: 10px;
            line-height: 1.5;
        }

        @media (max-width:850px) {

            .help-grid {
                grid-template-columns: 1fr;
            }

            .wide {
                grid-column: auto;
            }

            .support-list {
                grid-template-columns: 1fr;
            }

            .help-wrap {
                padding: 20px 15px 40px;
            }

            .help-toolbar {
                align-items: flex-start;
                flex-direction: column;
            }

        }

    </style>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <main>

        <div class="help-wrap">


            <section class="help-hero">

                <h1>
                    Help & User Guide
                </h1>

                <p>
                    Step-by-step instructions for daily clinic tasks. Follow the workflow for your role and use the quick links to open the correct module.
                </p>

            </section>


            <div class="help-toolbar">

                <span class="role-now">

                    <i class="bi bi-person-badge-fill"></i>

                    Signed in as <%= role.replace('_',' ') %>

                </span>

                <span class="help-note">
                    Use this page as the staff operating guide during training and day-to-day work.
                </span>

            </div>


            <div class="help-grid">


                <section class="help-card">

                    <div class="head">

                        <i class="bi bi-person-workspace"></i>

                        Receptionist

                    </div>


                    <div class="body">

                        <ol class="steps">

                            <li>
                                Open <b>Patients</b> and select <b>Add New Patient</b> for a new walk-in patient.
                            </li>

                            <li>
                                Enter patient details. Leave portal username/password blank if you want the system to generate them automatically.
                            </li>

                            <li>
                                Give the generated patient number, username and temporary password securely to the patient.
                            </li>

                            <li>
                                For online requests, open <b>Appointment Requests</b> and select <b>Check Availability</b>.
                            </li>

                            <li>
                                Choose a doctor/date and select an available 30-minute slot. Booked slots cannot be selected.
                            </li>

                            <li>
                                Use <b>Approve & Schedule</b> to create the appointment, or reject with a clear note.
                            </li>

                            <li>
                                For walk-in or phone bookings, use <b>Appointments → Book Appointment</b>.
                            </li>

                        </ol>


                        <div class="quick-links">

                            <a href="<%= cp %>/receptionist/patients">

                                <i class="bi bi-people-fill"></i>

                                Patients

                            </a>

                            <a href="<%= cp %>/receptionist/appointment-requests">

                                <i class="bi bi-inbox-fill"></i>

                                Requests

                            </a>

                            <a href="<%= cp %>/receptionist/appointments">

                                <i class="bi bi-calendar-check-fill"></i>

                                Appointments

                            </a>

                        </div>

                    </div>

                </section>


                <section class="help-card">

                    <div class="head">

                        <i class="bi bi-heart-pulse-fill"></i>

                        Doctor

                    </div>


                    <div class="body">

                        <ol class="steps">

                            <li>
                                Open <b>Appointments</b> to review assigned visits for the day.
                            </li>

                            <li>
                                Open the patient/medical record to review clinical details submitted by the Medical Assistant.
                            </li>

                            <li>
                                Check diagnosis, symptoms, clinical notes, treatment plan and treatment items.
                            </li>

                            <li>
                                Choose <b>Approve</b> when the work is correct, or <b>Reject</b> with a clear doctor comment.
                            </li>

                            <li>
                                Approved records become eligible for Cashier billing.
                            </li>

                        </ol>


                        <div class="quick-links">

                            <a href="<%= cp %>/doctor/appointments">

                                <i class="bi bi-calendar-check-fill"></i>

                                Appointments

                            </a>

                            <a href="<%= cp %>/doctor/medical-records">

                                <i class="bi bi-file-earmark-medical-fill"></i>

                                Medical Records

                            </a>

                        </div>

                    </div>

                </section>


                <section class="help-card">

                    <div class="head">

                        <i class="bi bi-clipboard2-pulse-fill"></i>

                        Medical Assistant

                    </div>


                    <div class="body">

                        <ol class="steps">

                            <li>
                                Open <b>Appointments</b> and choose the patient being treated.
                            </li>

                            <li>
                                Create/open the medical record and enter diagnosis, symptoms, clinical notes and treatment plan.
                            </li>

                            <li>
                                Add the correct treatment items, quantity and unit price.
                            </li>

                            <li>
                                Review the record before submission.
                            </li>

                            <li>
                                Select <b>Submit to Doctor</b>. Rejected records should be corrected and resubmitted.
                            </li>

                        </ol>


                        <div class="quick-links">

                            <a href="<%= cp %>/medical-assistant/appointments">

                                <i class="bi bi-calendar-check-fill"></i>

                                Appointments

                            </a>

                            <a href="<%= cp %>/medical-assistant/reports">

                                <i class="bi bi-file-earmark-medical-fill"></i>

                                Medical Records

                            </a>

                        </div>

                    </div>

                </section>


                <section class="help-card">

                    <div class="head">

                        <i class="bi bi-cash-stack"></i>

                        Cashier

                    </div>


                    <div class="body">

                        <ol class="steps">

                            <li>
                                Open <b>Ready for Billing</b> to view doctor-approved, not-yet-billed medical records.
                            </li>

                            <li>
                                Create the bill. Patient, appointment and treatment information is loaded from the approved record.
                            </li>

                            <li>
                                Open the invoice and verify subtotal, discount and total.
                            </li>

                            <li>
                                Record the patient's payment using the correct payment method and reference.
                            </li>

                            <li>
                                Use <b>Print Invoice</b> or <b>Download PDF</b> to provide the receipt.
                            </li>

                        </ol>


                        <div class="quick-links">

                            <a href="<%= cp %>/cashier/ready-for-billing">

                                <i class="bi bi-receipt-cutoff"></i>

                                Ready for Billing

                            </a>

                            <a href="<%= cp %>/cashier/bills">

                                <i class="bi bi-card-list"></i>

                                All Bills

                            </a>

                        </div>

                    </div>

                </section>


                <section class="help-card">

                    <div class="head">

                        <i class="bi bi-shield-lock-fill"></i>

                        Admin

                    </div>


                    <div class="body">

                        <ol class="steps">

                            <li>
                                Use <b>Users</b> to manage system access and account status.
                            </li>

                            <li>
                                Use <b>Staff & Doctors</b> to maintain staff profiles and doctor details.
                            </li>

                            <li>
                                Use <b>Appointments</b> to review clinic appointment records.
                            </li>

                            <li>
                                Use <b>Treatments</b> and <b>Treatment Prices</b> to maintain clinical billing setup.
                            </li>

                            <li>
                                Deactivate linked accounts instead of deleting them when historical clinic data must be preserved.
                            </li>

                        </ol>


                        <div class="quick-links">

                            <a href="<%= cp %>/admin/users">

                                <i class="bi bi-people-fill"></i>

                                Users

                            </a>

                            <a href="<%= cp %>/admin/staff">

                                <i class="bi bi-person-badge-fill"></i>

                                Staff

                            </a>

                        </div>

                    </div>

                </section>


                <section class="help-card">

                    <div class="head">

                        <i class="bi bi-person-heart"></i>

                        Patient Portal

                    </div>


                    <div class="body">

                        <ol class="steps">

                            <li>
                                Login using the username/password issued during registration.
                            </li>

                            <li>
                                Use <b>Appointment Requests</b> to request a visit and track the receptionist decision.
                            </li>

                            <li>
                                Use <b>My Appointments</b> to view confirmed appointments.
                            </li>

                            <li>
                                Open <b>Notifications</b> for appointment, clinical and billing updates.
                            </li>

                            <li>
                                Use <b>Medical Records</b> and <b>Bills & Payments</b> to review approved records, previous bills and invoices.
                            </li>

                        </ol>

                    </div>

                </section>


                <section class="help-card wide">

                    <div class="head">

                        <i class="bi bi-exclamation-circle-fill"></i>

                        Important Operating Rules

                    </div>


                    <div class="body">

                        <div class="support-list">


                            <div class="support-box">

                                <strong>
                                    Appointment Safety
                                </strong>

                                <span>
                                    Always check doctor availability before approving a request. The system rechecks the slot during approval to reduce double bookings.
                                </span>

                            </div>


                            <div class="support-box">

                                <strong>
                                    Clinical Safety
                                </strong>

                                <span>
                                    Medical Assistant work must be submitted to the Doctor. Only doctor-approved treatment information should continue to billing.
                                </span>

                            </div>


                            <div class="support-box">

                                <strong>
                                    Security
                                </strong>

                                <span>
                                    Do not share staff passwords. Use Sign Out after completing work, especially on shared clinic computers.
                                </span>

                            </div>

                        </div>


                        <div class="tip">

                            <b>
                                Need help?
                            </b>

                            Return to your dashboard and follow the workflow above. If a database or server error appears, record the exact error message and contact the system administrator.

                        </div>

                    </div>

                </section>

            </div>

        </div>

    </main>

</body>

</html>