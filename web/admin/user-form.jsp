<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.sunrisedental.model.User" %>

<%
    String cp = request.getContextPath();

    User editUser =
            (User) request.getAttribute("editUser");

    boolean editing = editUser != null;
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
        <%= editing ? "Edit User" : "Add User" %>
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
                    Administration · Access Control
                </div>


                <h1>
                    <%= editing
                            ? "Edit User Account"
                            : "Add New User"
                    %>
                </h1>


                <p>
                    <%= editing
                            ? "Update login and role information."
                            : "Create a secure login account for an authorised system user."
                    %>
                </p>

            </div>


            <div class="clinic-page-actions">

                <a
                    class="btn btn-outline"
                    href="<%= cp %>/admin/users"
                >
                    <i class="bi bi-arrow-left"></i>
                    Back to Users
                </a>

            </div>

        </div>


        <!-- ========================================
             USER FORM
             ======================================== -->

        <div class="clinic-form-shell">

            <section class="clinic-panel">


                <!-- PANEL HEADER -->

                <div class="clinic-panel-head">

                    <div>

                        <h2>
                            Account Details
                        </h2>

                        <p>
                            Fields marked * are required.
                        </p>

                    </div>

                </div>


                <!-- PANEL BODY -->

                <div class="clinic-panel-body">


                    <form
                        method="post"
                        action="<%= cp %>/admin/users"
                    >


                        <!-- FORM ACTION -->

                        <input
                            type="hidden"
                            name="action"
                            value="<%= editing ? "update" : "add" %>"
                        >


                        <!-- USER ID WHEN EDITING -->

                        <%
                            if (editing) {
                        %>

                            <input
                                type="hidden"
                                name="userId"
                                value="<%= editUser.getUserId() %>"
                            >

                        <%
                            }
                        %>


                        <!-- =================================
                             ACCOUNT FIELDS
                             ================================= -->

                        <div class="clinic-form-grid">


                            <!-- FULL NAME -->

                            <div>

                                <label>
                                    Full Name *
                                </label>

                                <input
                                    name="fullName"
                                    required
                                    value="<%=
                                        editing
                                        && editUser.getFullName() != null
                                        ? editUser.getFullName()
                                        : ""
                                    %>"
                                    placeholder="e.g. Nimal Perera"
                                >

                            </div>


                            <!-- USERNAME -->

                            <div>

                                <label>
                                    Username *
                                </label>

                                <input
                                    name="username"
                                    required
                                    value="<%=
                                        editing
                                        ? editUser.getUsername()
                                        : ""
                                    %>"
                                    placeholder="Login username"
                                >

                            </div>


                            <!-- PASSWORD -->

                            <div>

                                <label>
                                    Password <%= editing ? "" : "*" %>
                                </label>

                                <input
                                    type="password"
                                    name="password"
                                    <%= editing ? "" : "required" %>
                                    placeholder="<%=
                                        editing
                                        ? "Leave blank to keep current password"
                                        : "Temporary password"
                                    %>"
                                >

                            </div>


                            <!-- ROLE -->

                            <div>

                                <label>
                                    Role *
                                </label>

                                <select
                                    name="roleId"
                                    required
                                >

                                    <option value="">
                                        Select role
                                    </option>


                                    <%
                                        String[] roles = {
                                            "Admin",
                                            "Receptionist",
                                            "Doctor",
                                            "Medical Assistant",
                                            "Cashier",
                                            "Patient"
                                        };

                                        for (int i = 1; i <= 6; i++) {
                                    %>

                                        <option
                                            value="<%= i %>"
                                            <%=
                                                editing
                                                && editUser.getRoleId() == i
                                                ? "selected"
                                                : ""
                                            %>
                                        >
                                            <%= roles[i - 1] %>
                                        </option>

                                    <%
                                        }
                                    %>

                                </select>

                            </div>


                            <!-- EMAIL -->

                            <div>

                                <label>
                                    Email
                                </label>

                                <input
                                    type="email"
                                    name="email"
                                    value="<%=
                                        editing
                                        && editUser.getEmail() != null
                                        ? editUser.getEmail()
                                        : ""
                                    %>"
                                    placeholder="name@example.com"
                                >

                            </div>


                            <!-- PHONE -->

                            <div>

                                <label>
                                    Phone
                                </label>

                                <input
                                    name="phone"
                                    value="<%=
                                        editing
                                        && editUser.getPhone() != null
                                        ? editUser.getPhone()
                                        : ""
                                    %>"
                                    placeholder="07XXXXXXXX"
                                >

                            </div>

                        </div>


                        <!-- =================================
                             STAFF PROFILE INFORMATION
                             ================================= -->

                        <div
                            class="clinic-info-box"
                            style="margin-top: 18px;"
                        >

                            <strong>
                                Staff profile note
                            </strong>

                            <p>
                                For doctors, medical assistants,
                                receptionists and cashiers, use
                                Staff &amp; Doctors when you need
                                a complete staff profile in addition
                                to login access.
                            </p>

                        </div>


                        <!-- =================================
                             FORM ACTIONS
                             ================================= -->

                        <div class="clinic-form-actions">


                            <!-- CANCEL -->

                            <a
                                class="btn btn-outline"
                                href="<%= cp %>/admin/users"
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
                                        : "Create Account"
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