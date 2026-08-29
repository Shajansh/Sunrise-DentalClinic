<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="com.sunrisedental.model.Appointment" %>

<%
    Appointment a =
            (Appointment) request.getAttribute("appointment");

    if (a == null) {
        response.sendRedirect(
                request.getContextPath()
                + "/medical-assistant/appointments"
        );
        return;
    }

    String cp =
            request.getContextPath();

    String pn =
            a.getPatientName() != null
            ? a.getPatientName()
            : "Patient #" + a.getPatientId();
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
        Create Medical Record | Sunrise Dental Clinic
    </title>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <div class="wrap">


        <!-- ========================================
             PAGE HERO
             ======================================== -->

        <section class="clinic-hero-card">

            <h1>
                Start Clinical Record
            </h1>

            <p>
                Create the initial medical record for this appointment.
                Treatment items can be assigned immediately after saving.
            </p>


            <div class="clinic-hero-meta">

                <span>
                    <%= pn %>
                </span>

                <span>
                    Appointment #<%= a.getAppointmentId() %>
                </span>

            </div>

        </section>


        <!-- ========================================
             MAIN CONTENT
             ======================================== -->

        <div class="clinic-split clinic-section-gap">


            <!-- ====================================
                 CLINICAL INFORMATION
                 ==================================== -->

            <section class="clinic-panel">

                <div class="clinic-panel-head">

                    <div>

                        <h2>
                            Clinical Information
                        </h2>

                        <p>
                            Record observations accurately
                            before treatment assignment
                        </p>

                    </div>

                </div>


                <div class="clinic-panel-body">

                    <form
                        method="post"
                        action="<%= cp %>/medical-assistant/create-medical-record"
                    >

                        <input
                            type="hidden"
                            name="appointmentId"
                            value="<%= a.getAppointmentId() %>"
                        >


                        <div class="clinic-form-grid">


                            <!-- DIAGNOSIS -->

                            <div class="form-group">

                                <label>
                                    Diagnosis
                                </label>

                                <textarea
                                    name="diagnosis"
                                    required
                                    placeholder="Enter diagnosis"
                                ></textarea>

                            </div>


                            <!-- SYMPTOMS -->

                            <div class="form-group">

                                <label>
                                    Symptoms
                                </label>

                                <textarea
                                    name="symptoms"
                                    placeholder="Reported symptoms"
                                ></textarea>

                            </div>


                            <!-- CLINICAL NOTES -->

                            <div class="form-group full">

                                <label>
                                    Clinical Notes
                                </label>

                                <textarea
                                    name="clinicalNotes"
                                    placeholder="Clinical observations and notes"
                                ></textarea>

                            </div>


                            <!-- TREATMENT PLAN -->

                            <div class="form-group full">

                                <label>
                                    Treatment Plan
                                </label>

                                <textarea
                                    name="treatmentPlan"
                                    placeholder="Recommended treatment plan"
                                ></textarea>

                            </div>

                        </div>


                        <!-- FORM ACTIONS -->

                        <div class="clinic-form-actions">

                            <button type="submit">

                                <i class="bi bi-file-earmark-plus"></i>

                                Create Medical Record

                            </button>


                            <a
                                class="btn btn-outline"
                                href="<%= cp %>/medical-assistant/appointments"
                            >
                                Cancel
                            </a>

                        </div>

                    </form>

                </div>

            </section>


            <!-- ====================================
                 RIGHT SIDE INFO
                 ==================================== -->

            <aside class="clinic-stack">


                <!-- PATIENT -->

                <div class="clinic-panel">

                    <div class="clinic-panel-head">

                        <div>

                            <h3>
                                Patient
                            </h3>

                        </div>

                    </div>


                    <div class="clinic-panel-body">

                        <div class="clinical-patient">

                            <div class="clinical-patient-avatar">
                                <%= pn.substring(0, 1).toUpperCase() %>
                            </div>


                            <div>

                                <div class="clinical-patient-name">
                                    <%= pn %>
                                </div>

                                <div class="clinical-patient-meta">

                                    <%=
                                        a.getPatientNumber() == null
                                        ? "Patient ID " + a.getPatientId()
                                        : a.getPatientNumber()
                                    %>

                                </div>

                            </div>

                        </div>

                    </div>

                </div>


                <!-- APPOINTMENT -->

                <div class="clinic-panel">

                    <div class="clinic-panel-head">

                        <div>

                            <h3>
                                Appointment
                            </h3>

                        </div>

                    </div>


                    <div class="clinic-panel-body">


                        <!-- DATE -->

                        <div class="info-row">

                            <span class="info-label">
                                Date
                            </span>

                            <span class="info-value">
                                <%= a.getAppointmentDate() %>
                            </span>

                        </div>


                        <!-- TIME -->

                        <div class="info-row">

                            <span class="info-label">
                                Time
                            </span>

                            <span class="info-value">
                                <%= a.getAppointmentTime() %>
                            </span>

                        </div>


                        <!-- DOCTOR -->

                        <div class="info-row">

                            <span class="info-label">
                                Doctor
                            </span>

                            <span class="info-value">

                                <%=
                                    a.getDoctorName() != null
                                    ? a.getDoctorName()
                                    : "Doctor #" + a.getDoctorId()
                                %>

                            </span>

                        </div>


                        <!-- REASON -->

                        <div class="info-row">

                            <span class="info-label">
                                Reason
                            </span>

                            <span class="info-value">

                                <%=
                                    a.getReason() == null
                                    ? "Dental visit"
                                    : a.getReason()
                                %>

                            </span>

                        </div>

                    </div>

                </div>

            </aside>

        </div>

    </div>

</body>

</html>