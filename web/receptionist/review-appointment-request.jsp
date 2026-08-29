<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.time.LocalDate" %>
<%@ page import="com.sunrisedental.model.AppointmentRequest" %>
<%@ page import="com.sunrisedental.model.DoctorOption" %>
<%@ page import="com.sunrisedental.model.DoctorAvailabilitySlot" %>

<%
    AppointmentRequest ar =
            (AppointmentRequest) request.getAttribute("appointmentRequest");

    List<DoctorOption> doctors =
            (List<DoctorOption>) request.getAttribute("doctors");

    List<DoctorAvailabilitySlot> slots =
            (List<DoctorAvailabilitySlot>) request.getAttribute("slots");

    Integer selectedDoctorId =
            (Integer) request.getAttribute("selectedDoctorId");

    LocalDate selectedDate =
            (LocalDate) request.getAttribute("selectedDate");

    Boolean requestedAvailable =
            (Boolean) request.getAttribute("requestedAvailable");

    String error =
            (String) request.getAttribute("error");

    if (ar == null) {
        response.sendRedirect(
                request.getContextPath() + "/receptionist/appointment-requests"
        );
        return;
    }

    DoctorOption selectedDoctor = null;

    if (doctors != null) {

        for (DoctorOption d : doctors) {

            if (selectedDoctorId != null && d.getStaffId() == selectedDoctorId) {
                selectedDoctor = d;
                break;
            }
        }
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
        Review Appointment Request | Sunrise Dental
    </title>

    <style>

        .review-page {
            padding: 32px;
            max-width: 1400px;
            margin: 0 auto;
        }

        .crumb {
            font-size: 11px;
            color: #8190a5;
            margin-bottom: 14px;
        }

        .crumb a {
            color: #c94e18;
            text-decoration: none;
            font-weight: 700;
        }

        .hero {
            background: linear-gradient(
                135deg,
                #081f4e,
                #0b5fc1 62%,
                #13a6d8
            );
            border-radius: 24px;
            padding: 28px 30px;
            color: #fff;
            display: flex;
            justify-content: space-between;
            align-items: center;
            box-shadow: 0 18px 45px rgba(7,39,91,.18);
            margin-bottom: 22px;
        }

        .hero h1 {
            margin: 0;
            font-size: 27px;
        }

        .hero p {
            margin: 7px 0 0;
            color: rgba(255,255,255,.8);
            font-size: 12px;
        }

        .hero .id {
            background: rgba(255,255,255,.13);
            border: 1px solid rgba(255,255,255,.18);
            padding: 12px 16px;
            border-radius: 13px;
            font-size: 12px;
        }

        .grid {
            display: grid;
            grid-template-columns: 360px 1fr;
            gap: 20px;
        }

        .card {
            background: #fff;
            border: 1px solid #f6ebe5;
            border-radius: 20px;
            box-shadow: 0 10px 30px rgba(8,31,78,.06);
            overflow: hidden;
        }

        .card-head {
            padding: 18px 20px;
            border-bottom: 1px solid #edf2f7;
        }

        .card-head h2 {
            font-size: 16px;
            color: #2a201c;
            margin: 0;
        }

        .card-head p {
            font-size: 11px;
            color: #8492a7;
            margin: 5px 0 0;
        }

        .card-body {
            padding: 20px;
        }

        .profile {
            display: flex;
            gap: 12px;
            align-items: center;
            padding: 14px;
            background: linear-gradient(135deg,#fffaf7,#fff5ef);
            border-radius: 14px;
            margin-bottom: 16px;
        }

        .avatar {
            width: 42px;
            height: 42px;
            border-radius: 13px;
            background: #c94e18;
            color: #fff;
            display: grid;
            place-items: center;
            font-weight: 800;
        }

        .profile strong {
            display: block;
            color: #172b4d;
            font-size: 13px;
        }

        .profile span {
            font-size: 10px;
            color: #7f8da0;
        }

        .info-row {
            padding: 12px 0;
            border-bottom: 1px solid #edf2f7;
        }

        .info-row:last-child {
            border-bottom: 0;
        }

        .label {
            font-size: 9px;
            text-transform: uppercase;
            letter-spacing: .7px;
            color: #95a2b3;
            font-weight: 800;
        }

        .value {
            font-size: 12px;
            color: #263b58;
            margin-top: 4px;
            font-weight: 600;
        }

        .request-status {
            padding: 12px;
            border-radius: 12px;
            margin-top: 15px;
            font-size: 11px;
            font-weight: 700;
        }

        .request-status.yes {
            background: #e6f8ed;
            color: #187641;
        }

        .request-status.no {
            background: #fff0ec;
            color: #a83b24;
        }

        .schedule-toolbar {
            display: grid;
            grid-template-columns: 1fr 1fr auto;
            gap: 10px;
            align-items: end;
        }

        .field label {
            display: block;
            font-size: 10px;
            font-weight: 800;
            color: #65758b;
            margin-bottom: 6px;
        }

        .field select,
        .field input {
            width: 100%;
            box-sizing: border-box;
            border: 1px solid #f2e3db;
            border-radius: 11px;
            padding: 11px 12px;
            font: inherit;
            font-size: 12px;
            background: white;
            color: #23364f;
        }

        .check-btn {
            border: 0;
            background: #2a201c;
            color: white;
            border-radius: 11px;
            padding: 12px 16px;
            font-weight: 700;
            cursor: pointer;
        }

        .legend {
            display: flex;
            gap: 15px;
            flex-wrap: wrap;
            margin: 18px 0 12px;
            font-size: 10px;
            color: #718096;
        }

        .dot {
            width: 8px;
            height: 8px;
            border-radius: 50%;
            display: inline-block;
            margin-right: 4px;
        }

        .slot-grid {
            display: grid;
            grid-template-columns: repeat(4,minmax(0,1fr));
            gap: 10px;
        }

        .slot {
            position: relative;
        }

        .slot input {
            position: absolute;
            opacity: 0;
            pointer-events: none;
        }

        .slot label {
            display: block;
            border: 1px solid #f2e3db;
            border-radius: 13px;
            padding: 12px 8px;
            text-align: center;
            font-size: 12px;
            font-weight: 700;
            color: #2d4668;
            background: #fff;
            cursor: pointer;
            transition: .18s;
        }

        .slot label:hover {
            border-color: #5aa5f5;
            background: #f4f9ff;
        }

        .slot input:checked + label {
            background: #c94e18;
            color: #fff;
            border-color: #c94e18;
            box-shadow: 0 7px 18px rgba(18,103,213,.22);
        }

        .slot.busy label {
            background: #f5f6f8;
            color: #a4adba;
            text-decoration: line-through;
            cursor: not-allowed;
        }

        .slot.break label {
            background: #fff8e7;
            color: #a36b00;
            cursor: not-allowed;
        }

        .slot.requested label:after {
            content: 'Requested';
            display: block;
            font-size: 8px;
            margin-top: 4px;
            opacity: .75;
        }

        .approve-panel {
            margin-top: 18px;
            background: linear-gradient(135deg,#fffaf7,#fff5ef);
            border: 1px solid #dceafb;
            border-radius: 16px;
            padding: 16px;
        }

        .approve-panel textarea {
            width: 100%;
            box-sizing: border-box;
            border: 1px solid #d7e3f0;
            border-radius: 11px;
            padding: 11px;
            font: inherit;
            font-size: 11px;
            resize: vertical;
            min-height: 70px;
        }

        .actions {
            display: flex;
            justify-content: space-between;
            gap: 10px;
            margin-top: 12px;
        }

        .approve-btn {
            border: 0;
            background: linear-gradient(135deg,#159447,#1db45b);
            color: #fff;
            padding: 11px 16px;
            border-radius: 11px;
            font-weight: 800;
            cursor: pointer;
        }

        .reject-btn {
            border: 1px solid #ffd0d0;
            background: #fff;
            color: #b52b2b;
            padding: 10px 14px;
            border-radius: 11px;
            font-weight: 800;
            cursor: pointer;
        }

        .msg {
            padding: 12px 14px;
            border-radius: 12px;
            background: #fff0f0;
            color: #9b2222;
            border: 1px solid #ffd1d1;
            margin-bottom: 14px;
            font-size: 11px;
        }

        .note {
            margin-top: 12px;
            font-size: 9px;
            color: #8a98aa;
            line-height: 1.5;
        }

        @media (max-width:1050px) {

            .grid {
                grid-template-columns: 1fr;
            }

            .schedule-toolbar {
                grid-template-columns: 1fr;
            }

            .slot-grid {
                grid-template-columns: repeat(3,1fr);
            }

        }

        @media (max-width:600px) {

            .review-page {
                padding: 18px;
            }

            .slot-grid {
                grid-template-columns: repeat(2,1fr);
            }

            .hero {
                padding: 22px;
            }

            .hero .id {
                display: none;
            }

        }

    </style>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <main class="clinic-main">

        <div class="review-page">


            <div class="crumb">

                <a href="<%= request.getContextPath() %>/receptionist/appointment-requests">

                    <i class="bi bi-arrow-left"></i>

                    Appointment Requests

                </a>

                &nbsp;/&nbsp; Schedule Review

            </div>


            <section class="hero">

                <div>

                    <h1>
                        Doctor Availability Review
                    </h1>

                    <p>
                        Confirm the doctor's schedule before creating the patient's appointment.
                    </p>

                </div>

                <div class="id">

                    Request

                    <strong>
                        #AR-<%= String.format("%04d", ar.getRequestId()) %>
                    </strong>

                </div>

            </section>


            <%
                if (error != null) {
            %>

                <div class="msg">

                    <i class="bi bi-exclamation-triangle-fill"></i>

                    <%= error %>

                </div>

            <%
                }
            %>


            <div class="grid">


                <aside class="card">

                    <div class="card-head">

                        <h2>
                            Patient Request
                        </h2>

                        <p>
                            Original appointment preference
                        </p>

                    </div>


                    <div class="card-body">


                        <div class="profile">

                            <div class="avatar">
                                <%= ar.getPatientName() == null ? "P" : ar.getPatientName().substring(0,1).toUpperCase() %>
                            </div>

                            <div>

                                <strong>
                                    <%= ar.getPatientName() %>
                                </strong>

                                <span>
                                    <%= ar.getPatientNumber() %>
                                </span>

                            </div>

                        </div>


                        <div class="info-row">

                            <div class="label">
                                Preferred Doctor
                            </div>

                            <div class="value">

                                <%= ar.getDoctorName() %>

                                <br>

                                <span style="font-weight:400;color:#8290a2">
                                    <%= ar.getSpecialization() == null ? "General Dentistry" : ar.getSpecialization() %>
                                </span>

                            </div>

                        </div>


                        <div class="info-row">

                            <div class="label">
                                Requested Date & Time
                            </div>

                            <div class="value">
                                <%= ar.getRequestedDate() %> · <%= ar.getRequestedTime() %>
                            </div>

                        </div>


                        <div class="info-row">

                            <div class="label">
                                Reason for Visit
                            </div>

                            <div class="value">
                                <%= ar.getReason() == null ? "Not specified" : ar.getReason() %>
                            </div>

                        </div>


                        <%
                            if (
                                selectedDoctorId != null
                                && selectedDoctorId == ar.getPreferredDoctorId()
                                && selectedDate.equals(ar.getRequestedDate())
                            ) {
                        %>

                            <div class="request-status <%= Boolean.TRUE.equals(requestedAvailable) ? "yes" : "no" %>">

                                <i class="bi <%= Boolean.TRUE.equals(requestedAvailable) ? "bi-check-circle-fill" : "bi-exclamation-circle-fill" %>"></i>

                                Requested time is
                                <%= Boolean.TRUE.equals(requestedAvailable) ? "available" : "not available" %>.

                            </div>

                        <%
                            }
                        %>

                    </div>

                </aside>


                <section class="card">

                    <div class="card-head">

                        <h2>
                            Schedule & Available Slots
                        </h2>

                        <p>
                            Change doctor/date if needed, then choose an available 30-minute slot.
                        </p>

                    </div>


                    <div class="card-body">


                        <form
                            method="get"
                            action="<%= request.getContextPath() %>/receptionist/appointment-requests"
                            class="schedule-toolbar"
                        >

                            <input
                                type="hidden"
                                name="view"
                                value="review"
                            >

                            <input
                                type="hidden"
                                name="requestId"
                                value="<%= ar.getRequestId() %>"
                            >


                            <div class="field">

                                <label>
                                    DOCTOR
                                </label>

                                <select
                                    name="doctorId"
                                    required
                                >

                                    <%
                                        if (doctors != null) {

                                            for (DoctorOption d : doctors) {
                                    %>

                                                <option
                                                    value="<%= d.getStaffId() %>"
                                                    <%= selectedDoctorId != null && selectedDoctorId == d.getStaffId() ? "selected" : "" %>
                                                >
                                                    <%= d.getDoctorName() %> — <%= d.getSpecialization() == null ? "General Dentistry" : d.getSpecialization() %>
                                                </option>

                                    <%
                                            }
                                        }
                                    %>

                                </select>

                            </div>


                            <div class="field">

                                <label>
                                    DATE
                                </label>

                                <input
                                    type="date"
                                    name="date"
                                    value="<%= selectedDate %>"
                                    min="<%= LocalDate.now() %>"
                                    required
                                >

                            </div>


                            <button class="check-btn">

                                <i class="bi bi-arrow-repeat"></i>

                                Check Schedule

                            </button>

                        </form>


                        <div class="legend">

                            <span>
                                <i class="dot" style="background:#22a45a"></i>
                                Available
                            </span>

                            <span>
                                <i class="dot" style="background:#b8c0ca"></i>
                                Booked/Past
                            </span>

                            <span>
                                <i class="dot" style="background:#e6ad25"></i>
                                Clinic Break
                            </span>

                            <span>
                                <i class="dot" style="background:#c94e18"></i>
                                Selected
                            </span>

                        </div>


                        <form
                            method="post"
                            action="<%= request.getContextPath() %>/receptionist/appointment-requests"
                            id="approveForm"
                        >

                            <input
                                type="hidden"
                                name="action"
                                value="approve"
                            >

                            <input
                                type="hidden"
                                name="requestId"
                                value="<%= ar.getRequestId() %>"
                            >

                            <input
                                type="hidden"
                                name="doctorId"
                                value="<%= selectedDoctorId %>"
                            >

                            <input
                                type="hidden"
                                name="scheduledDate"
                                value="<%= selectedDate %>"
                            >


                            <div class="slot-grid">

                                <%
                                    if (slots != null) {

                                        for (DoctorAvailabilitySlot s : slots) {

                                            boolean blocked =
                                                    !s.isAvailable();
                                %>

                                            <div class="slot <%= s.isBreakTime() ? "break" : blocked ? "busy" : "" %> <%= s.isRequestedSlot() ? "requested" : "" %>">

                                                <input
                                                    type="radio"
                                                    id="slot_<%= s.getTime().toString().replace(':','_') %>"
                                                    name="scheduledTime"
                                                    value="<%= s.getTime() %>"
                                                    <%= blocked ? "disabled" : (s.isRequestedSlot() ? "checked" : "") %>
                                                    required
                                                >

                                                <label for="slot_<%= s.getTime().toString().replace(':','_') %>">

                                                    <%= s.getTime() %>

                                                    <%
                                                        if (s.isBreakTime()) {
                                                    %>

                                                        <small style="display:block;font-size:8px;margin-top:3px">
                                                            Break
                                                        </small>

                                                    <%
                                                        } else if (blocked) {
                                                    %>

                                                        <small style="display:block;font-size:8px;margin-top:3px">
                                                            <%= s.isPast() ? "Past" : "Booked" %>
                                                        </small>

                                                    <%
                                                        }
                                                    %>

                                                </label>

                                            </div>

                                <%
                                        }
                                    }
                                %>

                            </div>


                            <div class="approve-panel">

                                <div class="field">

                                    <label>
                                        RECEPTIONIST NOTE (OPTIONAL)
                                    </label>

                                    <textarea
                                        name="notes"
                                        placeholder="Example: Patient informed by phone; alternative slot confirmed."
                                    ></textarea>

                                </div>


                                <div class="actions">

                                    <button
                                        type="button"
                                        class="reject-btn"
                                        onclick="document.getElementById('rejectBox').style.display='block'"
                                    >

                                        <i class="bi bi-x-circle"></i>

                                        Reject Request

                                    </button>


                                    <button class="approve-btn">

                                        <i class="bi bi-check-circle-fill"></i>

                                        Approve & Schedule Appointment

                                    </button>

                                </div>


                                <div class="note">

                                    <i class="bi bi-shield-check"></i>

                                    Availability is checked again when you approve,
                                    preventing double booking even if another receptionist
                                    schedules the doctor at the same time.

                                </div>

                            </div>

                        </form>


                        <form
                            method="post"
                            action="<%= request.getContextPath() %>/receptionist/appointment-requests"
                            id="rejectBox"
                            style="display:none;margin-top:12px;background:#fff5f5;border:1px solid #ffd8d8;border-radius:14px;padding:14px"
                        >

                            <input
                                type="hidden"
                                name="action"
                                value="reject"
                            >

                            <input
                                type="hidden"
                                name="requestId"
                                value="<%= ar.getRequestId() %>"
                            >


                            <div class="field">

                                <label>
                                    REJECTION REASON
                                </label>

                                <input
                                    name="notes"
                                    placeholder="Explain why the request cannot be scheduled"
                                    required
                                >

                            </div>


                            <div style="margin-top:10px;text-align:right">

                                <button class="reject-btn">
                                    Confirm Rejection
                                </button>

                            </div>

                        </form>

                    </div>

                </section>

            </div>

        </div>

    </main>

</body>

</html>