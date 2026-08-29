/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.sunrisedental.servlet;

import com.sunrisedental.model.Doctor;
import com.sunrisedental.model.Staff;
import com.sunrisedental.dao.StaffDAO;
import com.sunrisedental.model.Patient;
import com.sunrisedental.service.DoctorService;
import com.sunrisedental.service.PatientService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/doctor/patients")
public class DoctorPatientsServlet extends HttpServlet {

    private final DoctorService doctorService =
            new DoctorService.DoctorServiceImpl();

    private final PatientService patientService =
            new PatientService.PatientServiceImpl();

    private final StaffDAO staffDAO =
            new StaffDAO.StaffDAOImpl();


    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        HttpSession session =
                request.getSession(false);


        // =================================================
        // LOGIN CHECK
        // =================================================

        if (session == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp"
            );

            return;
        }


        // =================================================
        // USER ID
        // =================================================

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


        // =================================================
        // ROLE CHECK
        // =================================================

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


        // =================================================
        // FIND DOCTOR
        // =================================================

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


            Staff doctorStaff =
                    staffDAO.findByUserId(
                            userId
                    );

            if (doctorStaff == null) {

                response.sendError(
                        HttpServletResponse.SC_CONFLICT,
                        "Doctor staff profile not found."
                );

                return;
            }


            int doctorId =
                    doctorStaff.getStaffId();


            // =================================================
            // GET THIS DOCTOR'S PATIENTS
            // =================================================

            List<Patient> patients =
                    patientService.findByDoctorId(
                            doctorId
                    );


            // =================================================
            // DEBUG
            // =================================================

            System.out.println(
                    "================================="
            );

            System.out.println(
                    "DOCTOR PATIENTS"
            );

            System.out.println(
                    "User ID = " + userId
            );

            System.out.println(
                    "Doctor ID = " + doctorId
            );

            System.out.println(
                    "Patient Count = "
                    + patients.size()
            );

            System.out.println(
                    "================================="
            );


            // =================================================
            // SEND TO JSP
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
                    "patients",
                    patients
            );


            // =================================================
            // FORWARD
            // =================================================

            request.getRequestDispatcher(
                    "/doctor/patients.jsp"
            ).forward(
                    request,
                    response
            );


        } catch (Exception e) {

            throw new ServletException(
                    "Unable to load doctor patients.",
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