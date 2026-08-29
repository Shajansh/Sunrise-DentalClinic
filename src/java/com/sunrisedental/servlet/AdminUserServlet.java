package com.sunrisedental.servlet;

import com.sunrisedental.model.User;
import com.sunrisedental.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/admin/users")
public class AdminUserServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final UserService.UserServiceImpl userService =
            new UserService.UserServiceImpl();


    // =========================================================
    // GET
    // =========================================================

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        HttpSession session =
                request.getSession(false);

        if (session == null
                || session.getAttribute("user") == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp?error=1"
            );

            return;
        }

        Integer roleId =
                (Integer) session.getAttribute("roleId");

        if (roleId == null || roleId != 1) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Admin access required."
            );

            return;
        }

        try {

            String view =
                    request.getParameter("view");

            String editId =
                    request.getParameter("editId");


            // Add/Edit is intentionally shown on a separate page so the list stays clean.
            if ("form".equalsIgnoreCase(view)
                    || editId != null) {

                User editUser = null;

                if (editId != null
                        && !editId.isBlank()) {

                    editUser =
                            userService.findById(
                                    Integer.parseInt(editId)
                            );

                    if (editUser == null) {

                        response.sendError(
                                HttpServletResponse.SC_NOT_FOUND,
                                "User not found."
                        );

                        return;
                    }
                }

                request.setAttribute(
                        "editUser",
                        editUser
                );

                request.getRequestDispatcher(
                        "/admin/user-form.jsp"
                ).forward(
                        request,
                        response
                );

                return;
            }


            List<User> users =
                    userService.findAll();

            String search =
                    request.getParameter("search");

            if (search != null) {
                search = search.trim();
            }

            String roleFilter =
                    request.getParameter("role");

            List<User> filteredUsers =
                    new ArrayList<>();


            for (User user : users) {

                boolean matchesSearch = true;
                boolean matchesRole = true;

                if (search != null
                        && !search.isEmpty()) {

                    String q =
                            search.toLowerCase();

                    String username =
                            user.getUsername() == null
                                    ? ""
                                    : user.getUsername().toLowerCase();

                    String fullName =
                            user.getFullName() == null
                                    ? ""
                                    : user.getFullName().toLowerCase();

                    String email =
                            user.getEmail() == null
                                    ? ""
                                    : user.getEmail().toLowerCase();

                    matchesSearch =
                            username.contains(q)
                            || fullName.contains(q)
                            || email.contains(q);
                }

                if (roleFilter != null
                        && !roleFilter.isEmpty()) {

                    try {

                        matchesRole =
                                user.getRoleId()
                                == Integer.parseInt(roleFilter);

                    } catch (NumberFormatException e) {

                        matchesRole = false;
                    }
                }

                if (matchesSearch && matchesRole) {
                    filteredUsers.add(user);
                }
            }


            request.setAttribute(
                    "users",
                    filteredUsers
            );

            request.setAttribute(
                    "search",
                    search == null ? "" : search
            );

            request.setAttribute(
                    "roleFilter",
                    roleFilter == null ? "" : roleFilter
            );

            request.getRequestDispatcher(
                    "/admin/users.jsp"
            ).forward(
                    request,
                    response
            );

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid user ID."
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to load users.",
                    e
            );
        }
    }


    // =========================================================
    // POST
    // =========================================================

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        HttpSession session =
                request.getSession(false);


        // -----------------------------------------------------
        // CHECK LOGIN
        // -----------------------------------------------------

        if (session == null
                || session.getAttribute("user") == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp?error=1"
            );

            return;
        }


        // -----------------------------------------------------
        // CHECK ADMIN
        // -----------------------------------------------------

        Integer roleId =
                (Integer) session.getAttribute("roleId");

        if (roleId == null || roleId != 1) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Admin access required."
            );

            return;
        }


        request.setCharacterEncoding("UTF-8");

        String action =
                request.getParameter("action");

        if (action == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users"
            );

            return;
        }


        try {

            // =================================================
            // ADD USER
            // =================================================

            if ("add".equalsIgnoreCase(action)) {

                addUser(
                        request,
                        response
                );

                return;
            }


            // =================================================
            // UPDATE USER
            // =================================================

            if ("update".equalsIgnoreCase(action)) {

                updateUser(
                        request,
                        response
                );

                return;
            }


            // =================================================
            // ACTIVATE / DEACTIVATE
            // =================================================

            if ("toggleStatus".equalsIgnoreCase(action)) {

                toggleStatus(
                        request,
                        response,
                        session
                );

                return;
            }


            if ("delete".equalsIgnoreCase(action)) {

                deleteUser(
                        request,
                        response,
                        session
                );

                return;
            }


            // =================================================
            // UNKNOWN ACTION
            // =================================================

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=action"
            );

        } catch (Exception e) {

            e.printStackTrace();

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=database"
            );
        }
    }


    // =========================================================
    // ADD USER
    // =========================================================

    private void addUser(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws Exception {

        String username =
                clean(request.getParameter("username"));

        String password =
                clean(request.getParameter("password"));

        String fullName =
                clean(request.getParameter("fullName"));

        String email =
                clean(request.getParameter("email"));

        String phone =
                clean(request.getParameter("phone"));

        String roleValue =
                clean(request.getParameter("roleId"));


        // -----------------------------------------------------
        // VALIDATION
        // -----------------------------------------------------

        if (username.isEmpty()
                || password.isEmpty()
                || fullName.isEmpty()
                || roleValue.isEmpty()) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=empty"
            );

            return;
        }


        int roleId;

        try {

            roleId =
                    Integer.parseInt(roleValue);

        } catch (NumberFormatException e) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=role"
            );

            return;
        }


        if (!validRole(roleId)) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=role"
            );

            return;
        }


        // -----------------------------------------------------
        // CHECK DUPLICATE USERNAME
        // -----------------------------------------------------

        User existing =
                userService.findByUsername(username);

        if (existing != null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=duplicate"
            );

            return;
        }


        // -----------------------------------------------------
        // CREATE USER
        // -----------------------------------------------------

        User user =
                new User();

        user.setUsername(username);
        user.setPassword(password);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setRoleId(roleId);
        user.setStatus("ACTIVE");


        boolean saved =
                userService.save(user);

        if (saved) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?success=added"
            );

        } else {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=save"
            );
        }
    }


    // =========================================================
    // UPDATE USER
    // =========================================================

    private void updateUser(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws Exception {

        String idValue =
                clean(request.getParameter("userId"));

        if (idValue.isEmpty()) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=id"
            );

            return;
        }


        int userId;

        try {

            userId =
                    Integer.parseInt(idValue);

        } catch (NumberFormatException e) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=id"
            );

            return;
        }


        User existing =
                userService.findById(userId);

        if (existing == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=notfound"
            );

            return;
        }


        String username =
                clean(request.getParameter("username"));

        String password =
                clean(request.getParameter("password"));

        String fullName =
                clean(request.getParameter("fullName"));

        String email =
                clean(request.getParameter("email"));

        String phone =
                clean(request.getParameter("phone"));

        String roleValue =
                clean(request.getParameter("roleId"));


        // -----------------------------------------------------
        // VALIDATION
        // -----------------------------------------------------

        if (username.isEmpty()
                || fullName.isEmpty()
                || roleValue.isEmpty()) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=empty"
            );

            return;
        }


        int newRoleId;

        try {

            newRoleId =
                    Integer.parseInt(roleValue);

        } catch (NumberFormatException e) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=role"
            );

            return;
        }


        if (!validRole(newRoleId)) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=role"
            );

            return;
        }


        // -----------------------------------------------------
        // DUPLICATE USERNAME CHECK
        // -----------------------------------------------------

        User usernameOwner =
                userService.findByUsername(username);

        if (usernameOwner != null
                && usernameOwner.getUserId() != userId) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=duplicate"
            );

            return;
        }


        // -----------------------------------------------------
        // UPDATE OBJECT
        // -----------------------------------------------------

        existing.setUsername(username);
        existing.setFullName(fullName);
        existing.setEmail(email);
        existing.setPhone(phone);
        existing.setRoleId(newRoleId);


        // -----------------------------------------------------
        // PASSWORD
        //
        // Empty password means keep old password.
        // -----------------------------------------------------

        if (!password.isEmpty()) {
            existing.setPassword(password);
        }


        boolean updated =
                userService.update(existing);

        if (updated) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?success=updated"
            );

        } else {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=update"
            );
        }
    }


    // =========================================================
    // TOGGLE STATUS
    // =========================================================

    private void toggleStatus(
            HttpServletRequest request,
            HttpServletResponse response,
            HttpSession session
    ) throws Exception {

        String idValue =
                clean(request.getParameter("userId"));

        if (idValue.isEmpty()) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=id"
            );

            return;
        }


        int userId;

        try {

            userId =
                    Integer.parseInt(idValue);

        } catch (NumberFormatException e) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=id"
            );

            return;
        }


        // -----------------------------------------------------
        // PREVENT ADMIN FROM DEACTIVATING OWN ACCOUNT
        // -----------------------------------------------------

        Integer currentUserId =
                (Integer) session.getAttribute("userId");

        if (currentUserId != null
                && currentUserId == userId) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=self"
            );

            return;
        }


        User user =
                userService.findById(userId);

        if (user == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=notfound"
            );

            return;
        }


        String currentStatus =
                user.getStatus();

        String newStatus;

        if ("ACTIVE".equalsIgnoreCase(currentStatus)) {

            newStatus = "INACTIVE";

        } else {

            newStatus = "ACTIVE";
        }


        boolean updated =
                userService.updateStatus(
                        userId,
                        newStatus
                );

        if (updated) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?success=status"
            );

        } else {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=status"
            );
        }
    }


    // =========================================================
    // DELETE UNUSED USER ACCOUNT
    // =========================================================

    private void deleteUser(
            HttpServletRequest request,
            HttpServletResponse response,
            HttpSession session
    ) throws Exception {

        String idValue =
                clean(request.getParameter("userId"));

        if (idValue.isEmpty()) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=id"
            );

            return;
        }


        int userId;

        try {

            userId =
                    Integer.parseInt(idValue);

        } catch (NumberFormatException ex) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=id"
            );

            return;
        }


        Integer currentUserId =
                (Integer) session.getAttribute("userId");

        if (currentUserId != null
                && currentUserId == userId) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=selfdelete"
            );

            return;
        }


        User user =
                userService.findById(userId);

        if (user == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=notfound"
            );

            return;
        }


        if (user.getRoleId() == 1) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=adminDelete"
            );

            return;
        }


        boolean deleted =
                userService.deleteIfUnused(userId);

        if (deleted) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?success=deleted"
            );

        } else {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?error=linked"
            );
        }
    }


    // =========================================================
    // VALID ROLE
    // =========================================================

    private boolean validRole(
            int roleId
    ) {

        return roleId >= 1
                && roleId <= 6;
    }


    // =========================================================
    // CLEAN INPUT
    // =========================================================

    private String clean(
            String value
    ) {

        if (value == null) {
            return "";
        }

        return value.trim();
    }
}