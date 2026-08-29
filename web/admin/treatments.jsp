<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.sunrisedental.model.Treatment" %>

<%
    String cp = request.getContextPath();

    List<Treatment> treatments =
            (List<Treatment>) request.getAttribute("treatments");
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
        Treatments | Sunrise Dental Clinic
    </title>

</head>


<body>

    <%@ include file="/WEB-INF/jspf/clinic-sidebar.jspf" %>


    <div class="wrap">


        <!-- ========================================
             PAGE HEADER
             ======================================== -->

        <div class="clinic-page-title">

            <div>

                <div class="clinic-page-eyebrow">
                    Clinical Setup
                </div>

                <h1>
                    Treatment Management
                </h1>

                <p>
                    Maintain the clinic treatment catalogue,
                    pricing and availability.
                </p>

            </div>


            <div class="clinic-page-actions">

                <span class="role-pill">

                    <%=
                        treatments == null
                        ? 0
                        : treatments.size()
                    %>
                    treatments

                </span>


                <a
                    class="btn clinic-primary-action"
                    href="<%= cp %>/admin/treatments?action=add"
                >

                    <i class="bi bi-plus-circle-fill"></i>

                    Add New Treatment

                </a>

            </div>

        </div>


        <!-- ========================================
             TREATMENT CATALOGUE
             ======================================== -->

        <section class="clinic-panel">


            <!-- PANEL HEADER -->

            <div class="clinic-panel-head">

                <div>

                    <h2>
                        Treatment Catalogue
                    </h2>

                    <p>
                        Use Edit for details and Activate/Deactivate
                        to control availability.
                    </p>

                </div>

            </div>


            <!-- PANEL BODY -->

            <div class="clinic-panel-body">


                <!-- =================================
                     EMPTY STATE
                     ================================= -->

                <%
                    if (treatments == null || treatments.isEmpty()) {
                %>

                    <div class="clinic-empty">

                        No treatments available.
                        Use “Add New Treatment” to create the first one.

                    </div>


                <%
                    } else {
                %>


                    <!-- =============================
                         TREATMENT TABLE
                         ============================= -->

                    <div style="overflow: auto;">

                        <table>

                            <thead>

                                <tr>

                                    <th>
                                        Treatment
                                    </th>

                                    <th>
                                        Category
                                    </th>

                                    <th>
                                        Price (LKR)
                                    </th>

                                    <th>
                                        Status
                                    </th>

                                    <th>
                                        Created
                                    </th>

                                    <th style="text-align: right;">
                                        Actions
                                    </th>

                                </tr>

                            </thead>


                            <tbody>

                                <%
                                    for (Treatment t : treatments) {

                                        boolean active =
                                                "ACTIVE".equalsIgnoreCase(
                                                    t.getStatus()
                                                );
                                %>


                                    <tr>


                                        <!-- =========================
                                             TREATMENT
                                             ========================= -->

                                        <td>

                                            <strong>
                                                <%= t.getTreatmentName() %>
                                            </strong>


                                            <div
                                                class="muted"
                                                style="font-size: 10px;"
                                            >

                                                <%=
                                                    t.getDescription() == null
                                                    || t.getDescription().isBlank()
                                                    ? "No description"
                                                    : t.getDescription()
                                                %>

                                            </div>

                                        </td>


                                        <!-- =========================
                                             CATEGORY
                                             ========================= -->

                                        <td>

                                            <%=
                                                t.getCategory() == null
                                                || t.getCategory().isBlank()
                                                ? "General"
                                                : t.getCategory()
                                            %>

                                        </td>


                                        <!-- =========================
                                             PRICE
                                             ========================= -->

                                        <td>

                                            <strong>

                                                Rs.
                                                <%=
                                                    t.getPrice() == null
                                                    ? "0.00"
                                                    : t.getPrice()
                                                %>

                                            </strong>

                                        </td>


                                        <!-- =========================
                                             STATUS
                                             ========================= -->

                                        <td>

                                            <span
                                                class="user-status <%= active ? "active" : "inactive" %>"
                                            >

                                                <%= active
                                                        ? "ACTIVE"
                                                        : "INACTIVE"
                                                %>

                                            </span>

                                        </td>


                                        <!-- =========================
                                             CREATED DATE
                                             ========================= -->

                                        <td>

                                            <%=
                                                t.getCreatedAt() == null
                                                ? "—"
                                                : t.getCreatedAt()
                                            %>

                                        </td>


                                        <!-- =========================
                                             ACTIONS
                                             ========================= -->

                                        <td>

                                            <div
                                                style="
                                                    display: flex;
                                                    justify-content: flex-end;
                                                    gap: 7px;
                                                    flex-wrap: wrap;
                                                "
                                            >


                                                <!-- EDIT -->

                                                <a
                                                    class="btn btn-outline btn-sm"
                                                    href="<%= cp %>/admin/treatments?action=edit&id=<%= t.getTreatmentId() %>"
                                                >

                                                    <i class="bi bi-pencil-square"></i>

                                                    Edit

                                                </a>


                                                <!-- STATUS UPDATE -->

                                                <form
                                                    method="post"
                                                    action="<%= cp %>/admin/treatments"
                                                    style="display: inline;"
                                                >

                                                    <input
                                                        type="hidden"
                                                        name="action"
                                                        value="status"
                                                    >

                                                    <input
                                                        type="hidden"
                                                        name="id"
                                                        value="<%= t.getTreatmentId() %>"
                                                    >

                                                    <input
                                                        type="hidden"
                                                        name="status"
                                                        value="<%= active ? "INACTIVE" : "ACTIVE" %>"
                                                    >


                                                    <button
                                                        type="submit"
                                                        class="<%= active ? "btn-secondary" : "" %> btn-sm"
                                                    >

                                                        <%= active
                                                                ? "Deactivate"
                                                                : "Activate"
                                                        %>

                                                    </button>

                                                </form>

                                            </div>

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