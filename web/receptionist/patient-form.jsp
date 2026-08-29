<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.time.LocalDate" %>

<%
    String cp = request.getContextPath();
    String g = request.getParameter("gender");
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
        Register Patient | Sunrise Dental Clinic
    </title>

    <style>

        .patient-shell {
            max-width: 1180px;
            margin: 0 auto;
            padding: 30px 36px 52px;
        }

        .patient-hero {
            background: linear-gradient(
                125deg,
                #201512 0%,
                #4a1e10 58%,
                #c54c19 100%
            );
            color: #fff;
            padding: 28px 30px;
            border-radius: 22px;
            box-shadow: 0 20px 46px rgba(121,48,19,.17);
            margin-bottom: 22px;
            position: relative;
            overflow: hidden;
        }

        .patient-hero:after {
            content: "";
            position: absolute;
            width: 220px;
            height: 220px;
            border-radius: 50%;
            right: -80px;
            top: -110px;
            border: 1px solid rgba(255,255,255,.12);
        }

        .patient-hero h1 {
            margin: 0 0 7px;
            font-size: 28px;
            color: #fff;
        }

        .patient-hero p {
            margin: 0;
            color: #eadbd3;
        }

        .form-card {
            background: #fff;
            border: 1px solid #eadfd9;
            border-radius: 18px;
            box-shadow: 0 12px 32px rgba(95,54,34,.08);
            overflow: hidden;
        }

        .form-head {
            padding: 20px 24px;
            background: linear-gradient(180deg,#fffaf7,#fff5ef);
            border-bottom: 1px solid #eadfd9;
            display: flex;
            justify-content: space-between;
            gap: 18px;
            align-items: center;
        }

        .form-head h2 {
            margin: 0;
            color: #302824;
        }

        .form-body {
            padding: 26px;
        }

        .grid {
            display: grid;
            grid-template-columns: repeat(2,minmax(0,1fr));
            gap: 18px;
        }

        .full {
            grid-column: 1/-1;
        }

        .field label {
            display: block;
            font-size: 13px;
            font-weight: 700;
            color: #675751;
            margin-bottom: 7px;
        }

        .field input,
        .field select,
        .field textarea {
            width: 100%;
            border: 1px solid #e2d6d0;
            background: #fff;
            border-radius: 11px;
            padding: 12px 13px;
            font: inherit;
            outline: none;
        }

        .field input:focus,
        .field select:focus,
        .field textarea:focus {
            border-color: #e68a5b;
            box-shadow: 0 0 0 3px rgba(230,96,32,.09);
            background: #fff;
        }

        .field small {
            display: block;
            color: #81736d;
            margin-top: 6px;
        }

        .field textarea {
            min-height: 100px;
            resize: vertical;
        }

        .error {
            margin: 0 0 20px;
            padding: 13px 15px;
            border-radius: 10px;
            background: #fff1ef;
            color: #a63731;
            border: 1px solid #efcfcb;
        }

        .info {
            padding: 10px 13px;
            border-radius: 999px;
            background: #fff0e8;
            color: #b74b1d;
            border: 1px solid #f1d0c0;
            font-weight: 700;
        }

        .actions {
            display: flex;
            justify-content: flex-end;
            gap: 10px;
            margin-top: 24px;
            padding-top: 20px;
            border-top: 1px solid #f1e8e4;
        }

        .btnx {
            display: inline-flex;
            align-items: center;
            gap: 7px;
            text-decoration: none;
            border: 0;
            border-radius: 10px;
            padding: 11px 18px;
            font-weight: 700;
            cursor: pointer;
        }

        .primary {
            background: linear-gradient(135deg,#e66020,#d74c16);
            color: #fff;
        }

        .secondary {
            background: #fff7f2;
            color: #6d4433;
            border: 1px solid #e5d5cd;
        }

        @media (max-width:760px) {

            .patient-shell {
                padding: 18px;
            }

            .grid {
                grid-template-columns: 1fr;
            }

            .full {
                grid-column: auto;
            }

            .form-head {
                align-items: flex-start;
                flex-direction: column;
            }

        }

    </style>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>

    <main class="clinic-main">

        <div class="patient-shell">


            <section class="patient-hero">

                <h1>
                    Register New Patient
                </h1>

                <p>
                    Create a patient profile and portal account safely from the reception desk.
                </p>

            </section>


            <section class="form-card">


                <div class="form-head">

                    <div>

                        <h2>
                            Patient & Login Details
                        </h2>

                        <div style="color:#81736d;font-size:13px;margin-top:4px">
                            Patient number is generated automatically after successful registration.
                        </div>

                    </div>

                    <div class="info">
                        Fields marked * are required
                    </div>

                </div>


                <div class="form-body">


                    <%
                        if (request.getAttribute("error") != null) {
                    %>

                        <div class="error">

                            <strong>
                                Unable to register patient:
                            </strong>

                            <%= request.getAttribute("error") %>

                        </div>

                    <%
                        }
                    %>


                    <form
                        method="post"
                        action="<%= cp %>/receptionist/patients"
                        autocomplete="off"
                    >

                        <input
                            type="hidden"
                            name="action"
                            value="create"
                        >


                        <div class="grid">


                            <div class="field">

                                <label>
                                    Full Name *
                                </label>

                                <input
                                    name="fullName"
                                    required
                                    minlength="2"
                                    maxlength="150"
                                    title="Use a valid patient name"
                                    value="<%= request.getParameter("fullName") == null ? "" : request.getParameter("fullName") %>"
                                >

                            </div>


                            <div class="field">

                                <label>
                                    Phone Number *
                                </label>

                                <input
                                    type="tel"
                                    name="phone"
                                    required
                                    maxlength="20"
                                    pattern="[+0-9() -]{9,20}"
                                    title="Enter a valid phone number"
                                    value="<%= request.getParameter("phone") == null ? "" : request.getParameter("phone") %>"
                                >

                                <small>
                                    Example: 0771234567 or +94771234567
                                </small>

                            </div>


                            <div class="field">

                                <label>
                                    Email Address
                                </label>

                                <input
                                    type="email"
                                    name="email"
                                    maxlength="150"
                                    value="<%= request.getParameter("email") == null ? "" : request.getParameter("email") %>"
                                >

                            </div>


                            <div class="field">

                                <label>
                                    Date of Birth
                                </label>

                                <input
                                    type="date"
                                    name="dateOfBirth"
                                    max="<%= LocalDate.now() %>"
                                    value="<%= request.getParameter("dateOfBirth") == null ? "" : request.getParameter("dateOfBirth") %>"
                                >

                            </div>


                            <div class="field">

                                <label>
                                    Gender
                                </label>

                                <select name="gender">

                                    <option value="">
                                        Select gender
                                    </option>

                                    <option
                                        value="Male"
                                        <%= "Male".equals(g) ? "selected" : "" %>
                                    >
                                        Male
                                    </option>

                                    <option
                                        value="Female"
                                        <%= "Female".equals(g) ? "selected" : "" %>
                                    >
                                        Female
                                    </option>

                                    <option
                                        value="Other"
                                        <%= "Other".equals(g) ? "selected" : "" %>
                                    >
                                        Other
                                    </option>

                                </select>

                            </div>


                            <div class="field">

                                <label>
                                    Emergency Contact Name
                                </label>

                                <input
                                    name="emergencyContact"
                                    maxlength="100"
                                    value="<%= request.getParameter("emergencyContact") == null ? "" : request.getParameter("emergencyContact") %>"
                                >

                            </div>


                            <div class="field">

                                <label>
                                    Emergency Contact Phone
                                </label>

                                <input
                                    type="tel"
                                    name="emergencyPhone"
                                    maxlength="20"
                                    pattern="[+0-9() -]{9,20}"
                                    title="Enter a valid emergency phone number"
                                    value="<%= request.getParameter("emergencyPhone") == null ? "" : request.getParameter("emergencyPhone") %>"
                                >

                            </div>


                            <div class="field">

                                <label>
                                    Portal Username
                                </label>

                                <input
                                    name="username"
                                    minlength="4"
                                    maxlength="30"
                                    pattern="[A-Za-z0-9._-]{4,30}"
                                    title="4-30 letters, numbers, dot, underscore or hyphen"
                                    value="<%= request.getParameter("username") == null ? "" : request.getParameter("username") %>"
                                >

                                <small>
                                    Leave blank to generate automatically.
                                </small>

                            </div>


                            <div class="field">

                                <label>
                                    Temporary Password
                                </label>

                                <input
                                    type="password"
                                    name="password"
                                    minlength="6"
                                    maxlength="255"
                                    autocomplete="new-password"
                                >

                                <small>
                                    Leave blank to generate automatically. Custom passwords must contain a letter and number.
                                </small>

                            </div>


                            <div class="field full">

                                <label>
                                    Address
                                </label>

                                <textarea
                                    name="address"
                                    maxlength="255"
                                ><%= request.getParameter("address") == null ? "" : request.getParameter("address") %></textarea>

                            </div>

                        </div>


                        <div class="actions">

                            <a
                                class="btnx secondary"
                                href="<%= cp %>/receptionist/patients"
                            >

                                <i class="bi bi-arrow-left"></i>

                                Cancel

                            </a>


                            <button
                                class="btnx primary"
                                type="submit"
                            >

                                <i class="bi bi-person-plus-fill"></i>

                                Register Patient

                            </button>

                        </div>

                    </form>

                </div>

            </section>

        </div>

    </main>

</body>

</html>