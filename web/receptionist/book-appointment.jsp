<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.sunrisedental.model.Patient" %>
<%@ page import="com.sunrisedental.model.DoctorOption" %>

<%
    List<Patient> patients =
            (List<Patient>) request.getAttribute("patients");

    if (patients == null) {
        patients = new java.util.ArrayList<>();
    }

    List<DoctorOption> doctors =
            (List<DoctorOption>) request.getAttribute("doctors");

    if (doctors == null) {
        doctors = new java.util.ArrayList<>();
    }

    String cp =
            request.getContextPath();

    String selectedPatient =
            request.getParameter("patientId");
%>

<!DOCTYPE html>

<html>

<head>

    <meta charset="UTF-8">

    <title>
        Book Appointment
    </title>

    <style>

        body {
            font-family: Arial;
            background: #f4f7fb;
        }

        .box {
            max-width: 700px;
            margin: 35px auto;
            background: #fff;
            padding: 28px;
            border-radius: 10px;
        }

        label {
            display: block;
            margin-top: 14px;
            font-weight: bold;
        }

        input,
        select,
        textarea {
            width: 100%;
            padding: 10px;
            margin-top: 6px;
            box-sizing: border-box;
        }

        .btn {
            margin-top: 20px;
            background: #e66020;
            color: white;
            padding: 11px 18px;
            border: 0;
            border-radius: 6px;
        }

        .back {
            float: right;
        }

    </style>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <div class="box">

        <a
            class="back"
            href="<%= cp %>/receptionist/dashboard"
        >
            Dashboard
        </a>


        <h2>
            Book Appointment
        </h2>


        <%
            if (request.getAttribute("error") != null) {
        %>

            <p style="color:red">
                <%= request.getAttribute("error") %>
            </p>

        <%
            }
        %>


        <form
            method="post"
            action="<%= cp %>/receptionist/book-appointment"
        >


            <label>
                Patient
            </label>

            <select
                name="patientId"
                required
            >

                <option value="">
                    Select patient
                </option>

                <%
                    for (Patient p : patients) {
                %>

                    <option
                        value="<%= p.getPatientId() %>"
                        <%= String.valueOf(p.getPatientId()).equals(selectedPatient) ? "selected" : "" %>
                    >

                        <%= p.getPatientNumber() %> -
                        <%= p.getUser() == null ? "Patient" : p.getUser().getFullName() %>

                    </option>

                <%
                    }
                %>

            </select>


            <label>
                Doctor
            </label>

            <select
                name="doctorId"
                required
            >

                <option value="">
                    Select doctor
                </option>

                <%
                    for (DoctorOption d : doctors) {
                %>

                    <option value="<%= d.getStaffId() %>">

                        <%= d.getDoctorName() %> -
                        <%= d.getSpecialization() %>

                    </option>

                <%
                    }
                %>

            </select>


            <label>
                Date
            </label>

            <input
                type="date"
                name="appointmentDate"
                required
            >


            <label>
                Time
            </label>

            <input
                type="time"
                name="appointmentTime"
                required
            >


            <label>
                Reason
            </label>

            <textarea name="reason"></textarea>


            <label>
                Notes
            </label>

            <textarea name="notes"></textarea>


            <button class="btn">
                Create Appointment
            </button>

        </form>

    </div>

</body>

</html>