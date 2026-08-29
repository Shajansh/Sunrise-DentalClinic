<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.*" %>
<%@ page import="com.sunrisedental.model.*" %>

<%
    Doctor doctor =
            (Doctor) request.getAttribute("doctor");

    List<Treatment> treatments =
            (List<Treatment>) request.getAttribute("treatments");

    if (treatments == null) {
        treatments = new ArrayList<>();
    }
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
        Treatments | Doctor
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
                Treatment Reference
            </h1>

            <p>
                Review active clinic treatments and standard prices
                used by the clinical and billing workflow.
            </p>


            <div class="clinic-hero-meta">

                <span>

                    <%=
                        doctor == null
                        ? "Doctor"
                        : doctor.getSpecialization()
                    %>

                </span>


                <span>
                    <%= treatments.size() %> treatment(s)
                </span>

            </div>

        </section>


        <!-- ========================================
             TREATMENT LIST
             ======================================== -->

        <section class="clinic-panel clinic-section-gap">


            <!-- PANEL HEADER -->

            <div class="clinic-panel-head">

                <div>

                    <h2>
                        Clinic Treatments
                    </h2>

                    <p>
                        Reference list maintained by Administration
                    </p>

                </div>

            </div>


            <!-- PANEL BODY -->

            <div class="clinic-panel-body">

                <%
                    if (treatments.isEmpty()) {
                %>

                    <div class="clinic-empty">
                        No treatment definitions are available.
                    </div>


                <%
                    } else {
                %>


                    <div class="table-wrapper">

                        <table>

                            <thead>

                                <tr>

                                    <th>
                                        Treatment
                                    </th>

                                    <th>
                                        Description
                                    </th>

                                    <th>
                                        Standard Price
                                    </th>

                                    <th>
                                        Status
                                    </th>

                                </tr>

                            </thead>


                            <tbody>

                                <%
                                    for (Treatment t : treatments) {
                                %>


                                    <tr>


                                        <!-- TREATMENT -->

                                        <td>

                                            <strong>
                                                <%= t.getTreatmentName() %>
                                            </strong>

                                        </td>


                                        <!-- DESCRIPTION -->

                                        <td>

                                            <%=
                                                t.getDescription() == null
                                                ? "-"
                                                : t.getDescription()
                                            %>

                                        </td>


                                        <!-- STANDARD PRICE -->

                                        <td>

                                            Rs.

                                            <%=
                                                t.getPrice() == null
                                                ? "0.00"
                                                : t.getPrice()
                                            %>

                                        </td>


                                        <!-- STATUS -->

                                        <td>

                                            <span class="clinic-badge approved">

                                                <%=
                                                    t.getStatus() == null
                                                    ? "ACTIVE"
                                                    : t.getStatus()
                                                %>

                                            </span>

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

            </div>

        </section>

    </div>

</body>

</html>