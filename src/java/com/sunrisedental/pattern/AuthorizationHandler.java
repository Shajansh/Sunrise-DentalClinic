package com.sunrisedental.pattern;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public abstract class AuthorizationHandler {

    protected AuthorizationHandler next;

    public AuthorizationHandler setNext(
            AuthorizationHandler next) {

        this.next = next;
        return next;
    }

    public abstract boolean handle(
            HttpServletRequest request,
            HttpSession session);

    protected boolean passToNext(
            HttpServletRequest request,
            HttpSession session) {

        if (next != null) {
            return next.handle(request, session);
        }

        return false;
    }


    // =====================================================
    // AUTHENTICATION HANDLER
    // =====================================================

    public static class AuthenticationHandler
            extends AuthorizationHandler {

        @Override
        public boolean handle(
                HttpServletRequest request,
                HttpSession session) {

            // User login செய்திருக்கிறாரா?
            if (session == null
                    || session.getAttribute("user") == null) {

                return false;
            }

            // Next handler
            return passToNext(request, session);
        }
    }


    // =====================================================
    // ROLE AUTHORIZATION HANDLER
    // =====================================================

    public static class RoleAuthorizationHandler
            extends AuthorizationHandler {

        @Override
        public boolean handle(
                HttpServletRequest request,
                HttpSession session) {

            Integer roleId =
                    (Integer) session.getAttribute("roleId");

            if (roleId == null) {
                return false;
            }

            String requestURI =
                    request.getRequestURI();

            String contextPath =
                    request.getContextPath();

            String path =
                    requestURI.substring(
                            contextPath.length()
                    );

            // Shared authenticated help page
            if (path.equals("/help") || path.equals("/profile")) {
                return true;
            }

            // ADMIN
            if (path.startsWith("/admin/")) {
                return roleId == 1;
            }


            // RECEPTIONIST
            if (path.startsWith("/receptionist/")) {
                return roleId == 2;
            }


            // DOCTOR
            if (path.startsWith("/doctor/")) {
                return roleId == 3;
            }


            // MEDICAL ASSISTANT
            if (path.startsWith("/medical-assistant/")) {
                return roleId == 4;
            }


            // CASHIER
            if (path.startsWith("/cashier/")
                    || path.equals("/BillServlet")) {
                return roleId == 5;
            }


            // PATIENT
            if (path.startsWith("/patient/")) {
                return roleId == 6;
            }


            // Unknown protected path
            return false;
        }
    }
}