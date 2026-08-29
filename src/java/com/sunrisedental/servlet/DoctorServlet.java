/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt
 * to change this license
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

@WebServlet(
        name = "DoctorServlet",
        urlPatterns = {
            "/doctor/dashboard",
            "/doctor/profile"
        }
)
public class DoctorServlet extends HttpServlet {

    /*
     * =========================================================
     * SERVICES
     * =========================================================
     */

    private final DoctorService doctorService =
            new DoctorService.DoctorServiceImpl();

    private final AppointmentService appointmentService =
            new AppointmentService.AppointmentServiceImpl();


    /*
     * =========================================================
     * GET
     * =========================================================
     */

    private final StaffDAO staffDAO =
            new StaffDAO.StaffDAOImpl();


    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        System.out.println();

        System.out.println(
                "================================="
        );

        System.out.println(
                "DOCTOR SERVLET REQUEST"
        );

        System.out.println(
                "Servlet Path = "
                + request.getServletPath()
        );

        System.out.println(
                "Request URI = "
                + request.getRequestURI()
        );

        System.out.println(
                "================================="
        );


        /*
         * =====================================================
         * 1. GET EXISTING SESSION
         * =====================================================
         */

        HttpSession session =
                request.getSession(false);


        if (session == null) {

            System.out.println(
                    "DOCTOR SERVLET: SESSION IS NULL"
            );

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp"
            );

            return;
        }


        /*
         * =====================================================
         * 2. GET USER ID
         * =====================================================
         */

        Object userIdObject =
                session.getAttribute("userId");


        System.out.println(
                "Session userId = "
                + userIdObject
        );


        if (userIdObject == null) {

            System.out.println(
                    "DOCTOR SERVLET: userId NOT FOUND"
            );

            session.invalidate();

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp"
            );

            return;
        }


        /*
         * =====================================================
         * 3. CONVERT USER ID
         * =====================================================
         */

        int userId;

        try {

            if (userIdObject instanceof Integer) {

                userId =
                        (Integer) userIdObject;

            } else {

                userId =
                        Integer.parseInt(
                                userIdObject.toString()
                        );
            }

        } catch (NumberFormatException e) {

            System.out.println(
                    "DOCTOR SERVLET: INVALID USER ID = "
                    + userIdObject
            );

            session.invalidate();

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp"
            );

            return;
        }


        System.out.println(
                "Doctor User ID = "
                + userId
        );


        /*
         * =====================================================
         * 4. CHECK ROLE
         * =====================================================
         *
         * Doctor role:
         *
         * roleId = 3
         *
         * We also support role name DOCTOR.
         * =====================================================
         */

        Object roleObject =
                session.getAttribute("role");

        Object roleIdObject =
                session.getAttribute("roleId");


        System.out.println(
                "Session role = "
                + roleObject
        );

        System.out.println(
                "Session roleId = "
                + roleIdObject
        );


        boolean doctorRole = false;


        /*
         * -----------------------------------------------------
         * CHECK ROLE NAME
         * -----------------------------------------------------
         */

        if (roleObject != null) {

            String role =
                    roleObject
                            .toString()
                            .trim();

            if ("DOCTOR".equalsIgnoreCase(role)
                    || "ROLE_DOCTOR".equalsIgnoreCase(role)) {

                doctorRole = true;
            }
        }


        /*
         * -----------------------------------------------------
         * CHECK ROLE ID
         * -----------------------------------------------------
         */

        if (!doctorRole
                && roleIdObject != null) {

            try {

                int roleId =
                        Integer.parseInt(
                                roleIdObject.toString()
                        );

                if (roleId == 3) {

                    doctorRole = true;
                }

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid roleId in session: "
                        + roleIdObject
                );
            }
        }


        /*
         * =====================================================
         * 5. DENY NON-DOCTOR USERS
         * =====================================================
         */

        if (!doctorRole) {

            System.out.println(
                    "DOCTOR SERVLET: ACCESS DENIED"
            );

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Doctor access only."
            );

            return;
        }


        System.out.println(
                "DOCTOR SERVLET: ROLE CHECK PASSED"
        );


        /*
         * =====================================================
         * 6. FIND DOCTOR
         * =====================================================
         *
         * userId
         *    ↓
         * doctors.user_id
         *    ↓
         * Doctor
         * =====================================================
         */

        try {

            Doctor doctor =
                    doctorService.getDoctorByUserId(
                            userId
                    );


            /*
             * =================================================
             * DEBUG
             * =================================================
             */

            System.out.println(
                    "================================="
            );

            System.out.println(
                    "DOCTOR DASHBOARD REQUEST"
            );

            System.out.println(
                    "Session User ID = "
                    + userId
            );


            if (doctor != null) {

                System.out.println(
                        "Doctor ID = "
                        + doctor.getDoctorId()
                );

                System.out.println(
                        "Doctor User ID = "
                        + doctor.getUserId()
                );

                System.out.println(
                        "Doctor Number = "
                        + doctor.getDoctorNumber()
                );

                System.out.println(
                        "Specialization = "
                        + doctor.getSpecialization()
                );

                System.out.println(
                        "Qualification = "
                        + doctor.getQualification()
                );

                System.out.println(
                        "Experience = "
                        + doctor.getExperienceYears()
                );

                System.out.println(
                        "Status = "
                        + doctor.getStatus()
                );

            } else {

                System.out.println(
                        "DOCTOR PROFILE NOT FOUND"
                );
            }


            System.out.println(
                    "================================="
            );


            /*
             * =================================================
             * 7. CHECK DOCTOR PROFILE
             * =================================================
             */

            if (doctor == null) {

                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Doctor profile not found for user ID "
                        + userId
                );

                return;
            }


            /*
             * =================================================
             * 8. CHECK DOCTOR STATUS
             * =================================================
             */

            if (doctor.getStatus() != null
                    && !"ACTIVE".equalsIgnoreCase(
                            doctor.getStatus()
                    )) {

                System.out.println(
                        "DOCTOR SERVLET: "
                        + "DOCTOR ACCOUNT IS INACTIVE"
                );

                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "Doctor account is inactive."
                );

                return;
            }


            /*
             * =================================================
             * 9. GET DOCTOR ID
             * =================================================
             */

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


            System.out.println(
                    "Logged-in Doctor ID = "
                    + doctorId
            );


            /*
             * =================================================
             * 10. LOAD DOCTOR APPOINTMENTS
             * =================================================
             *
             * IMPORTANT:
             *
             * We use the logged-in doctor's ID.
             *
             * Therefore Doctor A cannot see
             * Doctor B's appointments.
             *
             * =================================================
             */

            List<Appointment> doctorAppointments =
                    appointmentService.getDoctorAppointments(
                            doctorId
                    );


            /*
             * =================================================
             * DEBUG APPOINTMENTS
             * =================================================
             */

            System.out.println(
                    "================================="
            );

            System.out.println(
                    "DOCTOR APPOINTMENTS"
            );

            System.out.println(
                    "Doctor ID = "
                    + doctorId
            );

            System.out.println(
                    "Appointment Count = "
                    + doctorAppointments.size()
            );


            for (Appointment appointment : doctorAppointments) {

                System.out.println(
                        "Appointment ID = "
                        + appointment.getAppointmentId()
                );

                System.out.println(
                        "Patient ID = "
                        + appointment.getPatientId()
                );

                System.out.println(
                        "Patient Name = "
                        + appointment.getPatientName()
                );

                System.out.println(
                        "Date = "
                        + appointment.getAppointmentDate()
                );

                System.out.println(
                        "Time = "
                        + appointment.getAppointmentTime()
                );

                System.out.println(
                        "Status = "
                        + appointment.getStatus()
                );

                System.out.println(
                        "Reason = "
                        + appointment.getReason()
                );

                System.out.println(
                        "---------------------------------"
                );
            }


            System.out.println(
                    "================================="
            );


            /*
             * =================================================
             * 11. STORE DOCTOR IN REQUEST
             * =================================================
             */

            request.setAttribute(
                    "doctor",
                    doctor
            );


            /*
             * =================================================
             * 12. STORE DOCTOR ID
             * =================================================
             */

            request.setAttribute(
                    "doctorId",
                    doctorId
            );


            /*
             * =================================================
             * 13. STORE APPOINTMENTS
             * =================================================
             *
             * dashboard.jsp can now use:
             *
             * request.getAttribute(
             *     "doctorAppointments"
             * );
             *
             * =================================================
             */

            request.setAttribute(
                    "doctorAppointments",
                    doctorAppointments
            );


            /*
             * =================================================
             * 14. REQUEST PATH
             * =================================================
             */

            String path =
                    request.getServletPath();


            System.out.println(
                    "Doctor servlet path = "
                    + path
            );


            /*
             * =================================================
             * 15. DOCTOR PROFILE
             * =================================================
             */

            if ("/doctor/profile".equals(path)) {

                response.sendRedirect(
                        request.getContextPath()
                        + "/profile"
                );

                return;
            }


            /*
             * =================================================
             * 16. DOCTOR DASHBOARD
             * =================================================
             */

            if ("/doctor/dashboard".equals(path)) {

                System.out.println(
                        "Forwarding to doctor/dashboard.jsp"
                );


                request.getRequestDispatcher(
                        "/doctor/dashboard.jsp"
                ).forward(
                        request,
                        response
                );

                return;
            }


            /*
             * =================================================
             * 17. UNKNOWN URL
             * =================================================
             */

            System.out.println(
                    "Unknown DoctorServlet path = "
                    + path
            );


            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Doctor page not found."
            );


        } catch (Exception e) {

            /*
             * =================================================
             * DATABASE / SERVICE ERROR
             * =================================================
             */

            System.out.println(
                    "================================="
            );

            System.out.println(
                    "DOCTOR SERVLET ERROR"
            );

            System.out.println(
                    "User ID = "
                    + userId
            );

            System.out.println(
                    "Error = "
                    + e.getMessage()
            );

            e.printStackTrace();

            System.out.println(
                    "================================="
            );


            throw new ServletException(
                    "Unable to load doctor information and appointments.",
                    e
            );
        }
    }


    /*
     * =========================================================
     * POST
     * =========================================================
     */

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