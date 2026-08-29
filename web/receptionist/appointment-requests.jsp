<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.sunrisedental.model.AppointmentRequest" %>

<%
    List<AppointmentRequest> requests =
            (List<AppointmentRequest>) request.getAttribute("requests");

    String error =
            (String) request.getAttribute("error");

    int pending = 0;
    int approved = 0;
    int rejected = 0;

    if (requests != null) {

        for (AppointmentRequest x : requests) {

            if ("PENDING".equalsIgnoreCase(x.getStatus())) {
                pending++;
            } else if ("APPROVED".equalsIgnoreCase(x.getStatus())) {
                approved++;
            } else if ("REJECTED".equalsIgnoreCase(x.getStatus())) {
                rejected++;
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
        content="width=device-width, initial-scale=1.0"
    >

    <title>
        Appointment Requests | Sunrise Dental
    </title>


    <style>

        .req-page {
            padding: 34px;
            max-width: 1450px;
            margin: 0 auto;
        }

        .req-hero {
            background: linear-gradient(
                135deg,
                #2a201c 0%,
                #0b65c2 65%,
                #10a9d8 100%
            );
            border-radius: 24px;
            padding: 30px 32px;
            color: white;
            display: flex;
            justify-content: space-between;
            align-items: center;
            gap: 20px;
            box-shadow: 0 18px 45px rgba(7, 35, 87, .18);
            margin-bottom: 24px;
        }

        .req-hero h1 {
            margin: 0;
            font-size: 29px;
        }

        .req-hero p {
            margin: 7px 0 0;
            color: rgba(255, 255, 255, .8);
            font-size: 13px;
        }

        .req-hero-icon {
            width: 64px;
            height: 64px;
            border-radius: 18px;
            background: rgba(255, 255, 255, .15);
            display: grid;
            place-items: center;
            font-size: 28px;
        }

        .stats {
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr));
            gap: 16px;
            margin-bottom: 22px;
        }

        .stat {
            background: white;
            border-radius: 18px;
            padding: 18px 20px;
            border: 1px solid #f6ebe5;
            box-shadow: 0 9px 28px rgba(10, 42, 102, .06);
        }

        .stat .n {
            font-size: 25px;
            font-weight: 800;
            color: #2a201c;
        }

        .stat .l {
            font-size: 12px;
            color: #75849b;
            margin-top: 3px;
        }

        .panel {
            background: white;
            border: 1px solid #f6ebe5;
            border-radius: 20px;
            overflow: hidden;
            box-shadow: 0 10px 34px rgba(10, 42, 102, .06);
        }

        .panel-head {
            padding: 20px 24px;
            border-bottom: 1px solid #edf2f8;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .panel-head h2 {
            margin: 0;
            color: #2a201c;
            font-size: 18px;
        }

        .panel-head span {
            font-size: 12px;
            color: #8390a4;
        }

        .table-wrap {
            overflow: auto;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            min-width: 980px;
        }

        th {
            background: #f4f8fd;
            color: #66758a;
            font-size: 11px;
            text-transform: uppercase;
            letter-spacing: .55px;
            padding: 14px 16px;
            text-align: left;
        }

        td {
            padding: 16px;
            border-top: 1px solid #edf2f7;
            font-size: 13px;
            color: #334155;
            vertical-align: middle;
        }

        tbody tr:hover {
            background: #f9fbff;
        }

        .patient-name,
        .doctor-name {
            font-weight: 700;
            color: #172b4d;
        }

        .sub {
            font-size: 11px;
            color: #8a98aa;
            margin-top: 3px;
        }

        .badge {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            border-radius: 999px;
            padding: 6px 10px;
            font-size: 10px;
            font-weight: 800;
        }

        .pending {
            background: #fff6db;
            color: #a76800;
        }

        .approved {
            background: #dcfce7;
            color: #15803d;
        }

        .rejected {
            background: #fee2e2;
            color: #b91c1c;
        }

        .review-btn {
            display: inline-flex;
            align-items: center;
            gap: 7px;
            background: #c94e18;
            color: white;
            text-decoration: none;
            padding: 9px 13px;
            border-radius: 10px;
            font-size: 11px;
            font-weight: 700;
            box-shadow: 0 6px 15px rgba(18, 103, 213, .2);
        }

        .review-btn:hover {
            background: #0a52b0;
        }

        .reject-form {
            display: inline-flex;
            gap: 6px;
            margin-left: 6px;
        }

        .reject-form input {
            width: 130px;
            padding: 8px 9px;
            border: 1px solid #f2e3db;
            border-radius: 9px;
            font-size: 11px;
        }

        .reject-btn {
            border: 0;
            background: #fff0f0;
            color: #bd2626;
            border-radius: 9px;
            padding: 8px 10px;
            font-weight: 700;
            cursor: pointer;
        }

        .msg {
            padding: 13px 16px;
            border-radius: 12px;
            margin-bottom: 16px;
            font-size: 12px;
            font-weight: 600;
        }

        .msg.ok {
            background: #e9fbef;
            color: #166534;
            border: 1px solid #c9f0d4;
        }

        .msg.err {
            background: #fff0f0;
            color: #991b1b;
            border: 1px solid #ffd0d0;
        }

        .empty {
            padding: 50px 20px;
            text-align: center;
            color: #7b8798;
        }

        .empty i {
            font-size: 32px;
            color: #b6c4d6;
            display: block;
            margin-bottom: 8px;
        }

        @media (max-width: 900px) {

            .req-page {
                padding: 20px;
            }

            .stats {
                grid-template-columns: 1fr;
            }

            .req-hero {
                padding: 24px;
            }

            .req-hero-icon {
                display: none;
            }

        }

    </style>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <main class="clinic-main">

        <div class="req-page">


            <section class="req-hero">

                <div>

                    <h1>
                        Appointment Requests
                    </h1>

                    <p>
                        Review patient requests, verify the doctor's schedule
                        and confirm a safe appointment slot.
                    </p>

                </div>


                <div class="req-hero-icon">

                    <i class="bi bi-calendar2-check-fill"></i>

                </div>

            </section>


            <%
                if (request.getParameter("approved") != null) {
            %>

                <div class="msg ok">

                    <i class="bi bi-check-circle-fill"></i>

                    Request approved and appointment scheduled successfully.

                </div>

            <%
                }
            %>


            <%
                if (request.getParameter("rejected") != null) {
            %>

                <div class="msg ok">

                    <i class="bi bi-check-circle-fill"></i>

                    Request rejected and patient status updated.

                </div>

            <%
                }
            %>


            <%
                if (error != null) {
            %>

                <div class="msg err">

                    <i class="bi bi-exclamation-triangle-fill"></i>

                    <%= error %>

                </div>

            <%
                }
            %>


            <div class="stats">


                <div class="stat">

                    <div class="n">
                        <%= pending %>
                    </div>

                    <div class="l">
                        Waiting for schedule review
                    </div>

                </div>


                <div class="stat">

                    <div class="n">
                        <%= approved %>
                    </div>

                    <div class="l">
                        Approved requests
                    </div>

                </div>


                <div class="stat">

                    <div class="n">
                        <%= rejected %>
                    </div>

                    <div class="l">
                        Rejected requests
                    </div>

                </div>

            </div>


            <section class="panel">


                <div class="panel-head">

                    <div>

                        <h2>
                            Patient Requests
                        </h2>

                        <span>
                            Availability must be checked before approval.
                        </span>

                    </div>

                </div>


                <%
                    if (requests == null || requests.isEmpty()) {
                %>

                    <div class="empty">

                        <i class="bi bi-inbox"></i>

                        No appointment requests found.

                    </div>

                <%
                    } else {
                %>


                    <div class="table-wrap">

                        <table>

                            <thead>

                                <tr>

                                    <th>
                                        Request
                                    </th>

                                    <th>
                                        Patient
                                    </th>

                                    <th>
                                        Preferred Doctor
                                    </th>

                                    <th>
                                        Requested Slot
                                    </th>

                                    <th>
                                        Reason
                                    </th>

                                    <th>
                                        Status
                                    </th>

                                    <th>
                                        Action
                                    </th>

                                </tr>

                            </thead>


                            <tbody>

                                <%
                                    for (AppointmentRequest x : requests) {

                                        String st =
                                                x.getStatus() == null
                                                ? "PENDING"
                                                : x.getStatus();
                                %>


                                    <tr>


                                        <td>

                                            <strong>
                                                #AR-<%= String.format("%04d", x.getRequestId()) %>
                                            </strong>

                                            <div class="sub">

                                                <%=
                                                    x.getCreatedAt() == null
                                                    ? ""
                                                    : x.getCreatedAt().toLocalDate()
                                                %>

                                            </div>

                                        </td>


                                        <td>

                                            <div class="patient-name">
                                                <%= x.getPatientName() %>
                                            </div>

                                            <div class="sub">
                                                <%= x.getPatientNumber() %>
                                            </div>

                                        </td>


                                        <td>

                                            <div class="doctor-name">
                                                <%= x.getDoctorName() %>
                                            </div>

                                            <div class="sub">

                                                <%=
                                                    x.getSpecialization() == null
                                                    ? "General Dentistry"
                                                    : x.getSpecialization()
                                                %>

                                            </div>

                                        </td>


                                        <td>

                                            <strong>
                                                <%= x.getRequestedDate() %>
                                            </strong>

                                            <div class="sub">
                                                <%= x.getRequestedTime() %>
                                            </div>

                                        </td>


                                        <td>

                                            <%=
                                                x.getReason() == null
                                                ? "—"
                                                : x.getReason()
                                            %>

                                        </td>


                                        <td>

                                            <span class="badge <%= st.toLowerCase() %>">

                                                <i
                                                    class="bi bi-circle-fill"
                                                    style="font-size:5px"
                                                ></i>

                                                <%= st %>

                                            </span>

                                        </td>


                                        <td>

                                            <%
                                                if ("PENDING".equalsIgnoreCase(st)) {
                                            %>


                                                <a
                                                    class="review-btn"
                                                    href="<%= request.getContextPath() %>/receptionist/appointment-requests?view=review&requestId=<%= x.getRequestId() %>"
                                                >

                                                    <i class="bi bi-calendar2-week"></i>

                                                    Check Availability

                                                </a>


                                                <form
                                                    class="reject-form"
                                                    method="post"
                                                    action="<%= request.getContextPath() %>/receptionist/appointment-requests"
                                                >

                                                    <input
                                                        type="hidden"
                                                        name="requestId"
                                                        value="<%= x.getRequestId() %>"
                                                    >

                                                    <input
                                                        type="hidden"
                                                        name="action"
                                                        value="reject"
                                                    >

                                                    <input
                                                        name="notes"
                                                        placeholder="Reject reason"
                                                    >

                                                    <button
                                                        class="reject-btn"
                                                        title="Reject request"
                                                    >

                                                        <i class="bi bi-x-lg"></i>

                                                    </button>

                                                </form>


                                            <%
                                                } else {
                                            %>


                                                <span class="sub">

                                                    <%=
                                                        x.getReceptionistNotes() == null
                                                        ? "Reviewed"
                                                        : x.getReceptionistNotes()
                                                    %>

                                                </span>


                                            <%
                                                }
                                            %>

                                        </td>

                                    </tr>


                                <%
                                    }
                                %>

                            </tbody>

                        </table>

                    </div>


                <%
                    }
                %>

            </section>

        </div>

    </main>

</body>

</html>