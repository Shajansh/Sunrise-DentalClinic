/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sunrisedental.servlet;

import com.sunrisedental.model.Treatment;
import com.sunrisedental.service.TreatmentService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/admin/treatment-prices")
public class TreatmentPriceServlet extends HttpServlet {

    private final TreatmentService.TreatmentServiceImpl service =
            new TreatmentService.TreatmentServiceImpl();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Login check
        if (session == null
                || session.getAttribute("user") == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp"
            );

            return;
        }

        // Admin check
        Integer roleId =
                (Integer) session.getAttribute("roleId");

        if (roleId == null || roleId != 1) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Administrator access required."
            );

            return;
        }

        try {

            List<Treatment> treatments =
                    service.findAll();

            request.setAttribute(
                    "treatments",
                    treatments
            );

            request.getRequestDispatcher(
                    "/admin/treatment-prices.jsp"
            ).forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to load treatment prices.",
                    e
            );
        }
    }


    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Login check
        if (session == null
                || session.getAttribute("user") == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp"
            );

            return;
        }

        // Admin check
        Integer roleId =
                (Integer) session.getAttribute("roleId");

        if (roleId == null || roleId != 1) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Administrator access required."
            );

            return;
        }

        try {

            int treatmentId =
                    Integer.parseInt(
                            request.getParameter("treatmentId")
                    );

            String priceValue =
                    request.getParameter("price");

            if (priceValue == null
                    || priceValue.trim().isEmpty()) {

                response.sendRedirect(
                        request.getContextPath()
                        + "/admin/treatment-prices?error=empty"
                );

                return;
            }

            BigDecimal price =
                    new BigDecimal(
                            priceValue.trim()
                    );

            if (price.compareTo(BigDecimal.ZERO) < 0) {

                response.sendRedirect(
                        request.getContextPath()
                        + "/admin/treatment-prices?error=negative"
                );

                return;
            }

            Treatment treatment =
                    service.findById(treatmentId);

            if (treatment == null) {

                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Treatment not found."
                );

                return;
            }

            treatment.setPrice(price);

            boolean updated =
                    service.update(treatment);

            if (updated) {

                response.sendRedirect(
                        request.getContextPath()
                        + "/admin/treatment-prices?success=1"
                );

            } else {

                response.sendRedirect(
                        request.getContextPath()
                        + "/admin/treatment-prices?error=update"
                );
            }

        } catch (NumberFormatException e) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/treatment-prices?error=invalid"
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to update treatment price.",
                    e
            );
        }
    }
}