<%@ page import="java.util.List" %>
<%@ page import="com.sunrisedental.model.DoctorOption" %>

<%
    String cp =
            request.getContextPath();

    List<DoctorOption> doctors =
            (List<DoctorOption>) request.getAttribute("doctors");

    String error =
            (String) request.getAttribute("error");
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
        Request Appointment | Sunrise Dental Clinic
    </title>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <div class="wrap">


        <div class="clinic-page-title">

            <div>

                <div class="clinic-page-eyebrow">
                    Patient Portal
                </div>

                <h1>
                    Request an Appointment
                </h1>

                <p>
                    Choose your preferred doctor, date and time.
                    Reception will confirm availability.
                </p>

            </div>


            <div class="clinic-page-actions">

                <a
                    class="btn btn-outline"
                    href="<%= cp %>/patient/appointment-requests"
                >

                    <i class="bi bi-arrow-left"></i>

                    Request History

                </a>

            </div>

        </div>


        <%
            if (error != null) {
        %>

            <div class="error">
                <%= error %>
            </div>

        <%
            }
        %>


        <div class="clinic-form-shell">

            <section class="clinic-panel">


                <div class="clinic-panel-head">

                    <div>

                        <h2>
                            Visit Request
                        </h2>

                        <p>
                            Submit your preferred appointment details.
                        </p>

                    </div>

                </div>


                <div class="clinic-panel-body">

                    <form
                        method="post"
                        action="<%= cp %>/patient/appointment-requests"
                    >

                        <input
                            type="hidden"
                            name="action"
                            value="submit"
                        >


                        <div class="clinic-form-grid">


                            <div>

                                <label>
                                    Preferred Doctor *
                                </label>

                                <select
                                    name="doctorId"
                                    required
                                >

                                    <option value="">
                                        Select doctor
                                    </option>

                                    <%
                                        if (doctors != null) {
                                            for (DoctorOption d : doctors) {
                                    %>

                                                <option value="<%= d.getStaffId() %>">
                                                    <%= d.getDoctorName() %> — <%= d.getSpecialization() == null ? "General Dentistry" : d.getSpecialization() %>
                                                </option>

                                    <%
                                            }
                                        }
                                    %>

                                </select>

                            </div>


                            <div>

                                <label>
                                    Requested Date *
                                </label>

                                <input
                                    type="date"
                                    name="requestedDate"
                                    required
                                >

                            </div>


                            <div>

                                <label>
                                    Requested Time *
                                </label>

                                <input
                                    type="time"
                                    name="requestedTime"
                                    required
                                >

                            </div>


                            <div class="full">

                                <label>
                                    Reason for Visit
                                </label>

                                <textarea
                                    name="reason"
                                    rows="4"
                                    placeholder="Briefly describe why you need the appointment"
                                ></textarea>

                            </div>

                        </div>


                        <div
                            class="clinic-info-box"
                            style="margin-top:18px"
                        >

                            <strong>
                                What happens next?
                            </strong>

                            <p>
                                Reception will check doctor availability and
                                approve or reject the request. You will receive
                                a portal notification when the status changes.
                            </p>

                        </div>


                        <div class="clinic-form-actions">

                            <a
                                class="btn btn-outline"
                                href="<%= cp %>/patient/appointment-requests"
                            >
                                Cancel
                            </a>


                            <button
                                class="clinic-primary-action"
                                type="submit"
                            >

                                <i class="bi bi-send-fill"></i>

                                Submit Request

                            </button>

                        </div>

                    </form>

                </div>

            </section>

        </div>

    </div>

</body>

</html>