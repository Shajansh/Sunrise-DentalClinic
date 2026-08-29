<%@ page import="com.sunrisedental.model.Treatment" %>

<%
    String cp = request.getContextPath();

    Treatment t =
            (Treatment) request.getAttribute("editTreatment");

    boolean editing = t != null;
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
        <%= editing ? "Edit Treatment" : "Add Treatment" %>
        | Sunrise Dental Clinic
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
                    <%= editing
                            ? "Edit Treatment"
                            : "Add New Treatment"
                    %>
                </h1>

                <p>
                    Keep treatment names, categories and prices clear
                    for clinical and billing workflows.
                </p>

            </div>


            <div class="clinic-page-actions">

                <a
                    class="btn btn-outline"
                    href="<%= cp %>/admin/treatments"
                >
                    <i class="bi bi-arrow-left"></i>
                    Back to Treatments
                </a>

            </div>

        </div>


        <!-- ========================================
             TREATMENT FORM
             ======================================== -->

        <div class="clinic-form-shell">

            <section class="clinic-panel">


                <!-- PANEL HEADER -->

                <div class="clinic-panel-head">

                    <div>

                        <h2>
                            Treatment Details
                        </h2>

                        <p>
                            These values are used by Medical Assistant
                            and Cashier workflows.
                        </p>

                    </div>

                </div>


                <!-- PANEL BODY -->

                <div class="clinic-panel-body">

                    <form
                        method="post"
                        action="<%= cp %>/admin/treatments"
                    >


                        <!-- TREATMENT ID WHEN EDITING -->

                        <%
                            if (editing) {
                        %>

                            <input
                                type="hidden"
                                name="treatmentId"
                                value="<%= t.getTreatmentId() %>"
                            >

                        <%
                            }
                        %>


                        <div class="clinic-form-grid">


                            <!-- =================================
                                 TREATMENT NAME
                                 ================================= -->

                            <div>

                                <label>
                                    Treatment Name *
                                </label>

                                <input
                                    name="treatmentName"
                                    maxlength="150"
                                    required
                                    value="<%=
                                        editing
                                        ? t.getTreatmentName()
                                        : ""
                                    %>"
                                    placeholder="e.g. Composite Filling"
                                >

                            </div>


                            <!-- =================================
                                 CATEGORY
                                 ================================= -->

                            <div>

                                <label>
                                    Category
                                </label>

                                <input
                                    name="category"
                                    maxlength="100"
                                    value="<%=
                                        editing
                                        && t.getCategory() != null
                                        ? t.getCategory()
                                        : ""
                                    %>"
                                    placeholder="Preventive / Restorative"
                                >

                            </div>


                            <!-- =================================
                                 PRICE
                                 ================================= -->

                            <div>

                                <label>
                                    Price (LKR) *
                                </label>

                                <input
                                    type="number"
                                    name="price"
                                    min="0"
                                    step="0.01"
                                    required
                                    value="<%=
                                        editing
                                        && t.getPrice() != null
                                        ? t.getPrice()
                                        : ""
                                    %>"
                                    placeholder="0.00"
                                >

                            </div>


                            <!-- =================================
                                 STATUS
                                 ================================= -->

                            <div>

                                <label>
                                    Status
                                </label>

                                <select name="status">

                                    <option
                                        value="ACTIVE"
                                        <%=
                                            !editing
                                            || "ACTIVE".equalsIgnoreCase(
                                                t.getStatus()
                                            )
                                            ? "selected"
                                            : ""
                                        %>
                                    >
                                        ACTIVE
                                    </option>

                                    <option
                                        value="INACTIVE"
                                        <%=
                                            editing
                                            && "INACTIVE".equalsIgnoreCase(
                                                t.getStatus()
                                            )
                                            ? "selected"
                                            : ""
                                        %>
                                    >
                                        INACTIVE
                                    </option>

                                </select>

                            </div>


                            <!-- =================================
                                 DESCRIPTION
                                 ================================= -->

                            <div class="full">

                                <label>
                                    Description
                                </label>

                                <textarea
                                    name="description"
                                    placeholder="Short clinical description"
                                ><%=
                                    editing
                                    && t.getDescription() != null
                                    ? t.getDescription()
                                    : ""
                                %></textarea>

                            </div>

                        </div>


                        <!-- ====================================
                             FORM ACTIONS
                             ==================================== -->

                        <div class="clinic-form-actions">


                            <!-- CANCEL -->

                            <a
                                class="btn btn-outline"
                                href="<%= cp %>/admin/treatments"
                            >
                                Cancel
                            </a>


                            <!-- SUBMIT -->

                            <button
                                class="clinic-primary-action"
                                type="submit"
                            >

                                <i class="bi bi-check2-circle"></i>

                                <%= editing
                                        ? "Save Changes"
                                        : "Add Treatment"
                                %>

                            </button>

                        </div>

                    </form>

                </div>

            </section>

        </div>

    </div>

</body>

</html>