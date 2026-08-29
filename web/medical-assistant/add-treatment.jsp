<%@ page contentType="text/html" pageEncoding="UTF-8" %>

<!DOCTYPE html>

<html>

<head>

    <meta charset="UTF-8">

    <meta
        name="viewport"
        content="width=device-width, initial-scale=1"
    >

    <title>
        Treatment Assignment | Sunrise Dental Clinic
    </title>

</head>

<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <div class="wrap">


        <!-- ========================================
             TREATMENT ASSIGNMENT
             ======================================== -->

        <section class="clinic-panel">


            <!-- PANEL HEADER -->

            <div class="clinic-panel-head">

                <div>

                    <h2>
                        Treatment Assignment
                    </h2>

                    <p>
                        Treatments are managed inside each medical record.
                    </p>

                </div>

            </div>


            <!-- PANEL BODY -->

            <div class="clinic-panel-body">


                <!-- INFORMATION -->

                <div class="clinic-empty">

                    Open Medical Records, choose the patient record,
                    and use the Add Treatment panel.

                </div>


                <!-- ACTION -->

                <div class="clinic-form-actions">

                    <a
                        class="btn"
                        href="<%= request.getContextPath() %>/medical-assistant/reports"
                    >
                        Open Medical Records
                    </a>

                </div>

            </div>

        </section>

    </div>

</body>

</html>