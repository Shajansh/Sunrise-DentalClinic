/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java
 */

package com.sunrisedental.filter;

import com.sunrisedental.pattern.AuthorizationHandler;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter(urlPatterns = {
    "/admin/*",
    "/receptionist/*",
    "/doctor/*",
    "/medical-assistant/*",
    "/cashier/*",
    "/patient/*",
    "/help",
    "/profile",
    "/BillServlet"
})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest =
                (HttpServletRequest) request;

        HttpServletResponse httpResponse =
                (HttpServletResponse) response;

        HttpSession session =
                httpRequest.getSession(false);


        // =====================================================
        // CHAIN OF RESPONSIBILITY
        // =====================================================

        AuthorizationHandler authenticationHandler =
                new AuthorizationHandler.AuthenticationHandler();

        AuthorizationHandler roleHandler =
                new AuthorizationHandler.RoleAuthorizationHandler();

        authenticationHandler.setNext(roleHandler);


        // =====================================================
        // AUTHORIZATION CHECK
        // =====================================================

        if (!authenticationHandler.handle(
                httpRequest,
                session)) {

            // -------------------------------------------------
            // NOT AUTHORIZED
            // -------------------------------------------------

            if (session == null
                    || session.getAttribute("user") == null) {

                httpResponse.sendRedirect(
                        httpRequest.getContextPath()
                        + "/login.jsp?error=1"
                );

            } else {

                httpResponse.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "You are not authorized to access this page."
                );
            }

            return;
        }


        // =====================================================
        // PREVENT BROWSER CACHE
        // =====================================================

        httpResponse.setHeader(
                "Cache-Control",
                "no-cache, no-store, must-revalidate"
        );

        httpResponse.setHeader(
                "Pragma",
                "no-cache"
        );

        httpResponse.setDateHeader(
                "Expires",
                0
        );


        // =====================================================
        // CONTINUE REQUEST
        // =====================================================

        chain.doFilter(
                request,
                response
        );
    }
}