/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.sunrisedental.servlet;

import com.sunrisedental.model.Appointment;
import com.sunrisedental.model.Doctor;
import com.sunrisedental.model.Staff;
import com.sunrisedental.dao.StaffDAO;
import com.sunrisedental.service.AppointmentService;
import com.sunrisedental.service.DoctorService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/doctor/appointments")
public class DoctorAppointmentServlet extends HttpServlet {

    private final DoctorService doctorService =
            new DoctorService.DoctorServiceImpl();

    private final AppointmentService appointmentService =
            new AppointmentService.AppointmentServiceImpl();

    private final StaffDAO staffDAO =
            new StaffDAO.StaffDAOImpl();


    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        HttpSession session =
                request.getSession(false);


        // =====================================================
        // CHECK LOGIN
        // =====================================================

        if (session == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp"
            );

            return;
        }


        // =====================================================
        // GET USER ID
        // =====================================================

        Object userIdObject =
                session.getAttribute("userId");


        if (userIdObject == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp"
            );

            return;
        }


        int userId;

        try {

            userId =
                    Integer.parseInt(
                            userIdObject.toString()
                    );

        } catch (NumberFormatException e) {

            session.invalidate();

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp"
            );

            return;
        }


        // =====================================================
        // CHECK ROLE
        // =====================================================

        Object roleObject =
                session.getAttribute("role");


        if (roleObject == null
                || !"DOCTOR".equalsIgnoreCase(
                        roleObject.toString()
                )) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Doctor access only."
            );

            return;
        }


        // =====================================================
        // FIND LOGGED-IN DOCTOR
        // =====================================================

        try {

            Doctor doctor =
                    doctorService.getDoctorByUserId(
                            userId
                    );


            if (doctor == null) {

                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Doctor profile not found."
                );

                return;
            }


            // appointments.doctor_id references staff.staff_id, not doctors.doctor_id.
            Staff doctorStaff =
                    staffDAO.findByUserId(
                            userId
                    );

            if (doctorStaff == null) {

                response.sendError(
                        HttpServletResponse.SC_CONFLICT,
                        "Doctor staff profile not found. Please contact administrator."
                );

                return;
            }


            int doctorId =
                    doctorStaff.getStaffId();


            // GET ONLY THIS DOCTOR'S APPOINTMENTS USING STAFF ID
            List<Appointment> appointments =
                    appointmentService.getDoctorAppointments(
                            doctorId
                    );


            // =================================================
            // DEBUG OUTPUT
            // =================================================

            System.out.println(
                    "================================="
            );

            System.out.println(
                    "DOCTOR APPOINTMENTS"
            );

            System.out.println(
                    "User ID = " + userId
            );

            System.out.println(
                    "Doctor ID = " + doctorId
            );

            System.out.println(
                    "Appointment Count = "
                    + appointments.size()
            );

            System.out.println(
                    "================================="
            );


            // =================================================
            // SEND DATA TO JSP
            // =================================================

            request.setAttribute(
                    "doctor",
                    doctor
            );


            request.setAttribute(
                    "doctorId",
                    doctorId
            );


            request.setAttribute(
                    "appointments",
                    appointments
            );


            // =================================================
            // FORWARD
            // =================================================

            request.getRequestDispatcher(
                    "/doctor/appointments.jsp"
            ).forward(
                    request,
                    response
            );


        } catch (Exception e) {

            throw new ServletException(
                    "Unable to load doctor appointments.",
                    e
            );
        }
    }


    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        doGet(
                request,
                response
        );
    }
}