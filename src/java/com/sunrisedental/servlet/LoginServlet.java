/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt
 * to change this license
 */

package com.sunrisedental.servlet;

import com.sunrisedental.model.User;
import com.sunrisedental.pattern.UserFactory;
import com.sunrisedental.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final UserService.UserServiceImpl userService =
            new UserService.UserServiceImpl();


    // =========================================================
    // POST - LOGIN
    // =========================================================

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        // =====================================================
        // GET LOGIN INPUT
        // =====================================================

        String username =
                request.getParameter("username");

        String password =
                request.getParameter("password");


        // =====================================================
        // TRIM INPUT
        // =====================================================

        if (username != null) {
            username = username.trim();
        }

        if (password != null) {
            password = password.trim();
        }


        // =====================================================
        // VALIDATION
        // =====================================================

        if (username == null
                || username.isEmpty()
                || password == null
                || password.isEmpty()) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp?error=empty"
            );

            return;
        }


        try {

            // =================================================
            // AUTHENTICATE
            // =================================================

            User user =
                    userService.authenticate(
                            username,
                            password
                    );


            // =================================================
            // INVALID LOGIN
            // =================================================

            if (user == null) {

                System.out.println(
                        "LOGIN FAILED: " + username
                );

                response.sendRedirect(
                        request.getContextPath()
                        + "/login.jsp?error=invalid"
                );

                return;
            }


            // =================================================
            // CHECK USER STATUS
            // =================================================

            if (user.getStatus() == null
                    || !"ACTIVE".equalsIgnoreCase(
                            user.getStatus()
                    )) {

                System.out.println(
                        "LOGIN FAILED - INACTIVE USER: "
                        + username
                );

                response.sendRedirect(
                        request.getContextPath()
                        + "/login.jsp?error=inactive"
                );

                return;
            }


            // =================================================
            // FACTORY PATTERN
            // =================================================

            UserFactory.UserRole userRole =
                    UserFactory.createUser(user);


            String roleName =
                    userRole.getRoleName();


            String dashboardPath =
                    userRole.getDashboardPath();


            // =================================================
            // INVALID ROLE SAFETY CHECK
            // =================================================

            if (roleName == null
                    || dashboardPath == null) {

                System.out.println(
                        "LOGIN FAILED - INVALID ROLE"
                );

                response.sendRedirect(
                        request.getContextPath()
                        + "/login.jsp?error=role"
                );

                return;
            }


            // =================================================
            // INVALIDATE OLD SESSION
            // =================================================

            HttpSession oldSession =
                    request.getSession(false);

            if (oldSession != null) {

                oldSession.invalidate();
            }


            // =================================================
            // CREATE NEW SESSION
            // =================================================

            HttpSession session =
                    request.getSession(true);


            // =================================================
            // STORE USER OBJECT
            // =================================================

            session.setAttribute(
                    "user",
                    user
            );


            // =================================================
            // STORE USER ID
            // =================================================

            session.setAttribute(
                    "userId",
                    user.getUserId()
            );


            // =================================================
            // STORE USERNAME
            // =================================================

            session.setAttribute(
                    "username",
                    user.getUsername()
            );


            // =================================================
            // STORE FULL NAME
            // =================================================

            session.setAttribute(
                    "fullName",
                    user.getFullName()
            );


            // =================================================
            // STORE ROLE ID
            // =================================================

            session.setAttribute(
                    "roleId",
                    user.getRoleId()
            );


            // =================================================
            // STORE ROLE NAME
            // =================================================

            session.setAttribute(
                    "role",
                    roleName
            );


            // =================================================
            // SESSION TIMEOUT
            // =================================================

            session.setMaxInactiveInterval(
                    30 * 60
            );


            // =================================================
            // LOGIN SUCCESS OUTPUT
            // =================================================

            System.out.println();
            System.out.println(
                    "========================================"
            );

            System.out.println(
                    "             LOGIN SUCCESS"
            );

            System.out.println(
                    "========================================"
            );

            System.out.println(
                    "User ID       = "
                    + user.getUserId()
            );

            System.out.println(
                    "Username      = "
                    + user.getUsername()
            );

            System.out.println(
                    "Full Name     = "
                    + user.getFullName()
            );

            System.out.println(
                    "Role ID       = "
                    + user.getRoleId()
            );

            System.out.println(
                    "Role          = "
                    + roleName
            );

            System.out.println(
                    "Dashboard     = "
                    + dashboardPath
            );

            System.out.println(
                    "Status        = "
                    + user.getStatus()
            );

            System.out.println(
                    "========================================"
            );


            // =================================================
            // FACTORY-BASED REDIRECTION
            // =================================================

            response.sendRedirect(
                    request.getContextPath()
                    + dashboardPath
            );

        } catch (IllegalArgumentException e) {

            // =================================================
            // INVALID ROLE
            // =================================================

            System.out.println(
                    "LOGIN FAILED - INVALID ROLE"
            );

            System.out.println(
                    "Username = " + username
            );

            System.out.println(
                    "Error = " + e.getMessage()
            );

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp?error=role"
            );

        } catch (Exception e) {

            // =================================================
            // LOGIN ERROR
            // =================================================

            System.out.println();
            System.out.println(
                    "========================================"
            );

            System.out.println(
                    "              LOGIN ERROR"
            );

            System.out.println(
                    "========================================"
            );

            System.out.println(
                    "Username = " + username
            );

            System.out.println(
                    "Error = " + e.getMessage()
            );

            System.out.println(
                    "========================================"
            );

            e.printStackTrace();

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp?error=database"
            );
        }
    }


    // =========================================================
    // GET - LOGIN PAGE
    // =========================================================

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        response.sendRedirect(
                request.getContextPath()
                + "/login.jsp"
        );
    }
}