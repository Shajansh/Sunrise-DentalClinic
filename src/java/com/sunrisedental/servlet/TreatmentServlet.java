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

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/admin/treatments")
public class TreatmentServlet extends HttpServlet {

    private TreatmentService.TreatmentServiceImpl service;

    @Override
    public void init() throws ServletException {
        service = new TreatmentService.TreatmentServiceImpl();
    }

    // =========================================================
    // GET
    // =========================================================

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String action = request.getParameter("action");
            if ("add".equalsIgnoreCase(action) || "edit".equalsIgnoreCase(action)) {
                Treatment treatment = null;
                if ("edit".equalsIgnoreCase(action)) {
                    String idParameter = request.getParameter("id");
                    if (idParameter == null || idParameter.isBlank()) {
                        response.sendRedirect(request.getContextPath() + "/admin/treatments");
                        return;
                    }
                    treatment = service.findById(Integer.parseInt(idParameter));
                    if (treatment == null) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND, "Treatment not found.");
                        return;
                    }
                }
                request.setAttribute("editTreatment", treatment);
                request.getRequestDispatcher("/admin/treatment-form.jsp").forward(request, response);
                return;
            }

            request.setAttribute("treatments", service.findAll());
            request.getRequestDispatcher("/admin/treatments.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid treatment ID.");
        } catch (SQLException e) {
            throw new ServletException("Database error while loading treatments.", e);
        }
    }


    // =========================================================
    // POST
    // =========================================================

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action =
                request.getParameter("action");

        try {

            // -------------------------------------------------
            // ACTIVATE / DEACTIVATE
            // -------------------------------------------------

            if ("status".equalsIgnoreCase(action)) {

                updateStatus(
                        request,
                        response
                );

                return;
            }


            // -------------------------------------------------
            // ADD / UPDATE
            // -------------------------------------------------

            String treatmentIdParameter =
                    request.getParameter("treatmentId");

            String treatmentName =
                    request.getParameter("treatmentName");

            String description =
                    request.getParameter("description");

            String category =
                    request.getParameter("category");

            String status =
                    request.getParameter("status");

            String priceParameter =
                    request.getParameter("price");


            // -------------------------------------------------
            // VALIDATION
            // -------------------------------------------------

            if (treatmentName == null
                    || treatmentName.isBlank()) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Treatment name is required."
                );

                return;
            }


            if (priceParameter == null
                    || priceParameter.isBlank()) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Treatment price is required."
                );

                return;
            }


            BigDecimal price;

            try {

                price =
                        new BigDecimal(
                                priceParameter
                        );

            } catch (NumberFormatException e) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid treatment price."
                );

                return;
            }


            if (price.compareTo(BigDecimal.ZERO) < 0) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Treatment price cannot be negative."
                );

                return;
            }


            if (status == null
                    || status.isBlank()) {

                status = "ACTIVE";
            }


            Treatment treatment =
                    new Treatment();

            treatment.setTreatmentName(
                    treatmentName.trim()
            );

            treatment.setDescription(
                    description == null
                            ? null
                            : description.trim()
            );

            treatment.setCategory(
                    category == null
                            ? null
                            : category.trim()
            );

            treatment.setStatus(
                    status
            );

            treatment.setPrice(
                    price
            );


            // -------------------------------------------------
            // UPDATE
            // -------------------------------------------------

            if (treatmentIdParameter != null
                    && !treatmentIdParameter.isBlank()) {

                int treatmentId;

                try {

                    treatmentId =
                            Integer.parseInt(
                                    treatmentIdParameter
                            );

                } catch (NumberFormatException e) {

                    response.sendError(
                            HttpServletResponse.SC_BAD_REQUEST,
                            "Invalid treatment ID."
                    );

                    return;
                }

                treatment.setTreatmentId(
                        treatmentId
                );

                service.update(
                        treatment
                );

            }

            // -------------------------------------------------
            // ADD
            // -------------------------------------------------

            else {

                service.save(
                        treatment
                );
            }


            // -------------------------------------------------
            // RETURN TO TREATMENT PAGE
            // -------------------------------------------------

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/treatments"
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Database error while saving treatment.",
                    e
            );
        }
    }


    // =========================================================
    // UPDATE STATUS
    // =========================================================

    private void updateStatus(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException, ServletException {

        String idParameter =
                request.getParameter("id");

        String status =
                request.getParameter("status");

        if (idParameter == null
                || idParameter.isBlank()) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Treatment ID is required."
            );

            return;
        }


        if (status == null
                || status.isBlank()) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Treatment status is required."
            );

            return;
        }


        try {

            int treatmentId =
                    Integer.parseInt(
                            idParameter
                    );

            boolean updated =
                    service.updateStatus(
                            treatmentId,
                            status
                    );

            if (!updated) {

                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Treatment not found."
                );

                return;
            }


            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/treatments"
            );

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid treatment ID."
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Database error while updating treatment status.",
                    e
            );
        }
    }
}