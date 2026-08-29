<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.sunrisedental.model.User" %>

<%
    if (session.getAttribute("user") == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    Integer roleId = (Integer) session.getAttribute("roleId");

    if (roleId == null || roleId != 1) {
        response.sendError(403);
        return;
    }

    String cp = request.getContextPath();

    List<User> users =
            (List<User>) request.getAttribute("users");

    String search =
            (String) request.getAttribute("search");

    if (search == null) {
        search = "";
    }

    String roleFilter =
            (String) request.getAttribute("roleFilter");

    if (roleFilter == null) {
        roleFilter = "";
    }

    String success = request.getParameter("success");
    String error = request.getParameter("error");

    String message = null;
    String messageType = "";

    if ("added".equals(success)) {

        message = "User account created successfully.";
        messageType = "success";

    } else if ("updated".equals(success)) {

        message = "User details updated successfully.";
        messageType = "success";

    } else if ("status".equals(success)) {

        message = "User access status updated.";
        messageType = "success";

    } else if ("deleted".equals(success)) {

        message = "Unused user account permanently removed.";
        messageType = "success";

    } else if ("self".equals(error)) {

        message = "You cannot deactivate your own administrator account.";
        messageType = "error";

    } else if ("selfdelete".equals(error)) {

        message = "You cannot delete your own account.";
        messageType = "error";

    } else if ("adminDelete".equals(error)) {

        message = "Administrator accounts cannot be permanently deleted here.";
        messageType = "error";

    } else if ("linked".equals(error)) {

        message = "This account is linked to clinic history. Deactivate it instead of deleting it.";
        messageType = "error";

    } else if (error != null) {

        message = "Unable to complete the requested user operation.";
        messageType = "error";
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
        User Management | Sunrise Dental Clinic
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
                    User Management
                </h1>

                <p>
                    Manage login access, roles and account status
                    from one secure workspace.
                </p>

            </div>


            <div class="clinic-page-actions">

                <span class="role-pill">

                    <%=
                        users == null
                        ? 0
                        : users.size()
                    %>
                    accounts

                </span>


                <a
                    class="btn clinic-primary-action"
                    href="<%= cp %>/admin/users?view=form"
                >

                    <i class="bi bi-person-plus-fill"></i>

                    Add New User

                </a>

            </div>

        </div>


        <!-- ========================================
             SUCCESS / ERROR MESSAGE
             ======================================== -->

        <%
            if (message != null) {
        %>

            <div class="<%= messageType %>">
                <%= message %>
            </div>

        <%
            }
        %>


        <!-- ========================================
             ROLE FILTER TABS
             ======================================== -->

        <div
            class="role-filter-tabs"
            style="
                display: flex;
                gap: 8px;
                flex-wrap: wrap;
                margin-bottom: 14px;
            "
        >

            <%
                String[][] roleTabs = {
                    {"", "All Users"},
                    {"1", "Admin"},
                    {"2", "Receptionist"},
                    {"3", "Doctor"},
                    {"4", "Medical Assistant"},
                    {"5", "Cashier"},
                    {"6", "Patient"}
                };

                for (String[] rt : roleTabs) {

                    boolean act =
                            rt[0].equals(roleFilter);
            %>

                <a
                    href="<%= cp %>/admin/users<%= rt[0].isEmpty() ? "" : "?role=" + rt[0] %>"
                    class="btn btn-sm <%= act ? "" : "btn-outline" %>"
                >
                    <%= rt[1] %>
                </a>

            <%
                }
            %>

        </div>


        <!-- ========================================
             SEARCH / FILTER TOOLBAR
             ======================================== -->

        <div class="clinic-list-toolbar">

            <div>

                <div class="toolbar-title">
                    System Accounts
                </div>

                <div class="toolbar-meta">
                    Search users and manage access without mixing
                    creation forms into the list.
                </div>

            </div>


            <form
                method="get"
                action="<%= cp %>/admin/users"
                style="
                    display: flex;
                    gap: 8px;
                    align-items: center;
                    flex-wrap: wrap;
                    min-width: min(100%, 560px);
                "
            >

                <!-- SEARCH -->

                <input
                    name="search"
                    value="<%= search %>"
                    placeholder="Search name, username or email"
                    style="
                        flex: 1;
                        min-width: 210px;
                    "
                >


                <!-- ROLE FILTER -->

                <select
                    name="role"
                    style="width: 180px;"
                >

                    <option value="">
                        All roles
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
                                String.valueOf(i).equals(roleFilter)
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


                <!-- FILTER BUTTON -->

                <button type="submit">

                    <i class="bi bi-search"></i>

                    Filter

                </button>


                <!-- CLEAR -->

                <a
                    class="btn btn-outline"
                    href="<%= cp %>/admin/users"
                >
                    Clear
                </a>

            </form>

        </div>


        <!-- ========================================
             ACCOUNT DIRECTORY
             ======================================== -->

        <section class="clinic-panel">


            <!-- PANEL HEADER -->

            <div class="clinic-panel-head">

                <div>

                    <h2>
                        Account Directory
                    </h2>

                    <p>
                        Deactivate linked accounts to preserve
                        medical and financial history.
                    </p>

                </div>

            </div>


            <!-- PANEL BODY -->

            <div class="clinic-panel-body">


                <!-- =================================
                     EMPTY STATE
                     ================================= -->

                <%
                    if (users == null || users.isEmpty()) {
                %>

                    <div class="clinic-empty">
                        No users match the current filter.
                    </div>


                <%
                    } else {
                %>


                    <!-- =============================
                         USER TABLE
                         ============================= -->

                    <div style="overflow: auto;">

                        <table>

                            <thead>

                                <tr>

                                    <th>
                                        User
                                    </th>

                                    <th>
                                        Role
                                    </th>

                                    <th>
                                        Contact
                                    </th>

                                    <th>
                                        Status
                                    </th>

                                    <th style="text-align: right;">
                                        Actions
                                    </th>

                                </tr>

                            </thead>


                            <tbody>

                                <%
                                    for (User u : users) {

                                        String role =
                                                u.getRoleId() == 1
                                                ? "Admin"
                                                : u.getRoleId() == 2
                                                ? "Receptionist"
                                                : u.getRoleId() == 3
                                                ? "Doctor"
                                                : u.getRoleId() == 4
                                                ? "Medical Assistant"
                                                : u.getRoleId() == 5
                                                ? "Cashier"
                                                : "Patient";

                                        boolean active =
                                                "ACTIVE".equalsIgnoreCase(
                                                    u.getStatus()
                                                );
                                %>


                                    <tr>


                                        <!-- =========================
                                             USER
                                             ========================= -->

                                        <td>

                                            <strong>
                                                <%= u.getFullName() %>
                                            </strong>


                                            <div
                                                class="muted"
                                                style="font-size: 11px;"
                                            >

                                                @<%= u.getUsername() %>
                                                ·
                                                ID <%= u.getUserId() %>

                                            </div>

                                        </td>


                                        <!-- =========================
                                             ROLE
                                             ========================= -->

                                        <td>

                                            <span class="role-pill">
                                                <%= role %>
                                            </span>

                                        </td>


                                        <!-- =========================
                                             CONTACT
                                             ========================= -->

                                        <td>

                                            <%=
                                                u.getEmail() == null
                                                || u.getEmail().isEmpty()
                                                ? "—"
                                                : u.getEmail()
                                            %>


                                            <div
                                                class="muted"
                                                style="font-size: 11px;"
                                            >

                                                <%=
                                                    u.getPhone() == null
                                                    ? ""
                                                    : u.getPhone()
                                                %>

                                            </div>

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
                                             ACTIONS
                                             ========================= -->

                                        <td>

                                            <div
                                                class="action-menu"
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
                                                    href="<%= cp %>/admin/users?view=form&editId=<%= u.getUserId() %>"
                                                >

                                                    <i class="bi bi-pencil-square"></i>

                                                    Edit

                                                </a>


                                                <!-- =================
                                                     STATUS TOGGLE
                                                     ================= -->

                                                <%
                                                    if (
                                                        u.getRoleId() != 1
                                                        || !Integer.valueOf(
                                                            u.getUserId()
                                                        ).equals(
                                                            session.getAttribute(
                                                                "userId"
                                                            )
                                                        )
                                                    ) {
                                                %>

                                                    <form
                                                        method="post"
                                                        action="<%= cp %>/admin/users"
                                                        style="display: inline;"
                                                    >

                                                        <input
                                                            type="hidden"
                                                            name="action"
                                                            value="toggleStatus"
                                                        >

                                                        <input
                                                            type="hidden"
                                                            name="userId"
                                                            value="<%= u.getUserId() %>"
                                                        >


                                                        <button
                                                            class="<%= active ? "btn-secondary" : "" %> btn-sm"
                                                            type="submit"
                                                        >

                                                            <%= active
                                                                    ? "Deactivate"
                                                                    : "Activate"
                                                            %>

                                                        </button>

                                                    </form>

                                                <%
                                                    }
                                                %>


                                                <!-- =================
                                                     DELETE
                                                     ================= -->

                                                <%
                                                    if (u.getRoleId() != 1) {
                                                %>

                                                    <form
                                                        method="post"
                                                        action="<%= cp %>/admin/users"
                                                        style="display: inline;"
                                                        onsubmit="return confirm('Delete this unused account? Linked clinic records are protected.');"
                                                    >

                                                        <input
                                                            type="hidden"
                                                            name="action"
                                                            value="delete"
                                                        >

                                                        <input
                                                            type="hidden"
                                                            name="userId"
                                                            value="<%= u.getUserId() %>"
                                                        >


                                                        <button
                                                            class="btn-danger btn-sm"
                                                            type="submit"
                                                        >

                                                            <i class="bi bi-trash3"></i>

                                                            Delete

                                                        </button>

                                                    </form>

                                                <%
                                                    }
                                                %>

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