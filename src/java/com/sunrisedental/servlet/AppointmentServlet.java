/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.sunrisedental.servlet;

import com.sunrisedental.model.Appointment;
import com.sunrisedental.service.AppointmentService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalTime;

@WebServlet("/admin/appointments")
public class AppointmentServlet extends HttpServlet {

    private final AppointmentService appointmentService =
            new AppointmentService.AppointmentServiceImpl();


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


        // =====================================================
        // LOGIN CHECK
        // =====================================================

        if (session == null
                || session.getAttribute("user") == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp?error=1"
            );

            return;
        }


        // =====================================================
        // ADMIN CHECK
        // =====================================================

        Integer roleId =
                (Integer) session.getAttribute("roleId");

        if (roleId == null || roleId != 1) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Administrator access required."
            );

            return;
        }


        // =====================================================
        // LOAD ALL APPOINTMENTS
        // =====================================================

        try {

            String viewId =
                    request.getParameter("viewId");

            String editId =
                    request.getParameter("editId");


            if (viewId != null
                    && !viewId.isBlank()) {

                Appointment appointment =
                        appointmentService.getAppointmentById(
                                Integer.parseInt(viewId)
                        );

                if (appointment == null) {

                    response.sendError(
                            404,
                            "Appointment not found."
                    );

                    return;
                }

                request.setAttribute(
                        "appointment",
                        appointment
                );

                request.getRequestDispatcher(
                        "/admin/appointment-view.jsp"
                ).forward(
                        request,
                        response
                );

                return;
            }


            if (editId != null
                    && !editId.isBlank()) {

                Appointment appointment =
                        appointmentService.getAppointmentById(
                                Integer.parseInt(editId)
                        );

                if (appointment == null) {

                    response.sendError(
                            404,
                            "Appointment not found."
                    );

                    return;
                }

                request.setAttribute(
                        "appointment",
                        appointment
                );

                request.getRequestDispatcher(
                        "/admin/appointment-edit.jsp"
                ).forward(
                        request,
                        response
                );

                return;
            }


            List<Appointment> appointments =
                    appointmentService.getAllAppointments();

            request.setAttribute(
                    "appointments",
                    appointments
            );


            // =================================================
            // FORWARD TO JSP
            // =================================================

            request.getRequestDispatcher(
                    "/admin/appointments.jsp"
            ).forward(
                    request,
                    response
            );


        } catch (SQLException e) {

            e.printStackTrace();

            throw new ServletException(
                    "Unable to load appointments.",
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


        // =====================================================
        // LOGIN CHECK
        // =====================================================

        if (session == null
                || session.getAttribute("user") == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp?error=1"
            );

            return;
        }


        // =====================================================
        // ADMIN CHECK
        // =====================================================

        Integer roleId =
                (Integer) session.getAttribute("roleId");

        if (roleId == null || roleId != 1) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Administrator access required."
            );

            return;
        }


        // =====================================================
        // ACTION
        // =====================================================

        String action =
                request.getParameter("action");

        String appointmentIdParameter =
                request.getParameter("appointmentId");


        if (action == null
                || appointmentIdParameter == null
                || appointmentIdParameter.trim().isEmpty()) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/appointments?error=invalid"
            );

            return;
        }


        try {

            int appointmentId =
                    Integer.parseInt(
                            appointmentIdParameter
                    );


            boolean success;


            if ("update".equalsIgnoreCase(action)) {

                Appointment existing =
                        appointmentService.getAppointmentById(
                                appointmentId
                        );

                if (existing == null) {

                    response.sendError(
                            404,
                            "Appointment not found."
                    );

                    return;
                }


                Appointment updated =
                        new Appointment();

                updated.setAppointmentId(
                        existing.getAppointmentId()
                );

                updated.setPatientId(
                        existing.getPatientId()
                );

                updated.setDoctorId(
                        existing.getDoctorId()
                );

                updated.setAppointmentDate(
                        LocalDate.parse(
                                request.getParameter("appointmentDate")
                        )
                );

                updated.setAppointmentTime(
                        LocalTime.parse(
                                request.getParameter("appointmentTime")
                        )
                );

                updated.setReason(
                        request.getParameter("reason")
                );

                updated.setNotes(
                        request.getParameter("notes")
                );

                updated.setStatus(
                        existing.getStatus()
                );


                success =
                        appointmentService.updateAppointment(
                                updated
                        );


                response.sendRedirect(
                        request.getContextPath()
                        + "/admin/appointments?"
                        + (success
                                ? "success=updated"
                                : "error=update")
                );

                return;
            }


            // =================================================
            // APPROVE
            // =================================================

            if ("approve".equalsIgnoreCase(action)) {

                success =
                        appointmentService.approveAppointment(
                                appointmentId
                        );


                if (success) {

                    response.sendRedirect(
                            request.getContextPath()
                            + "/admin/appointments?success=approved"
                    );

                } else {

                    response.sendRedirect(
                            request.getContextPath()
                            + "/admin/appointments?error=approve"
                    );
                }

                return;
            }


            // =================================================
            // REJECT
            // =================================================

            if ("reject".equalsIgnoreCase(action)) {

                success =
                        appointmentService.rejectAppointment(
                                appointmentId
                        );


                if (success) {

                    response.sendRedirect(
                            request.getContextPath()
                            + "/admin/appointments?success=rejected"
                    );

                } else {

                    response.sendRedirect(
                            request.getContextPath()
                            + "/admin/appointments?error=reject"
                    );
                }

                return;
            }


            // =================================================
            // CANCEL
            // =================================================

            if ("cancel".equalsIgnoreCase(action)) {

                success =
                        appointmentService.cancelAppointment(
                                appointmentId
                        );


                if (success) {

                    response.sendRedirect(
                            request.getContextPath()
                            + "/admin/appointments?success=cancelled"
                    );

                } else {

                    response.sendRedirect(
                            request.getContextPath()
                            + "/admin/appointments?error=cancel"
                    );
                }

                return;
            }


            // =================================================
            // UNKNOWN ACTION
            // =================================================

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/appointments?error=action"
            );


        } catch (NumberFormatException e) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/appointments?error=invalid"
            );


        } catch (IllegalArgumentException e) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/appointments?error=invalid"
            );


        } catch (IllegalStateException e) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/appointments?error="
                    + java.net.URLEncoder.encode(
                            e.getMessage(),
                            java.nio.charset.StandardCharsets.UTF_8
                    )
            );


        } catch (SQLException e) {

            e.printStackTrace();

            throw new ServletException(
                    "Unable to process appointment.",
                    e
            );
        }
    }
}