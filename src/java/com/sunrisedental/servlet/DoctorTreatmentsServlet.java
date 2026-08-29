package com.sunrisedental.servlet;

import com.sunrisedental.model.Doctor;
import com.sunrisedental.model.Treatment;
import com.sunrisedental.service.DoctorService;
import com.sunrisedental.service.TreatmentService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet(
        name = "DoctorTreatmentsServlet",
        urlPatterns = {"/doctor/treatments"}
)
public class DoctorTreatmentsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final DoctorService doctorService =
            new DoctorService.DoctorServiceImpl();

    private final TreatmentService treatmentService =
            new TreatmentService.TreatmentServiceImpl();


    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        System.out.println();
        System.out.println("========================================");
        System.out.println("DOCTOR TREATMENTS SERVLET");
        System.out.println("========================================");


        /*
         * =====================================================
         * 1. GET EXISTING SESSION
         * =====================================================
         */

        HttpSession session =
                request.getSession(false);


        if (session == null) {

            System.out.println(
                    "TREATMENTS: SESSION IS NULL"
            );

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp"
            );

            return;
        }


        /*
         * =====================================================
         * 2. GET USER ID FROM SESSION
         * =====================================================
         *
         * This is the important part.
         *
         * DoctorServlet already uses:
         *
         * session.getAttribute("userId")
         *
         * So we use the SAME session value here.
         *
         * =====================================================
         */

        Object userIdObject =
                session.getAttribute("userId");


        System.out.println(
                "Treatment page session userId = "
                + userIdObject
        );


        if (userIdObject == null) {

            System.out.println(
                    "TREATMENTS: userId NOT FOUND"
            );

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
                    "TREATMENTS: Invalid userId = "
                    + userIdObject
            );

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp"
            );

            return;
        }


        System.out.println(
                "Treatment page User ID = "
                + userId
        );


        /*
         * =====================================================
         * 4. CHECK DOCTOR ROLE
         * =====================================================
         */

        Object roleIdObject =
                session.getAttribute("roleId");


        Object roleObject =
                session.getAttribute("role");


        System.out.println(
                "Treatment page roleId = "
                + roleIdObject
        );

        System.out.println(
                "Treatment page role = "
                + roleObject
        );


        boolean doctorRole = false;


        /*
         * Check role name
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
         * Check role ID
         *
         * Doctor = 3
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
                        "Invalid roleId = "
                        + roleIdObject
                );
            }
        }


        /*
         * =====================================================
         * 5. DENY NON-DOCTOR
         * =====================================================
         */

        if (!doctorRole) {

            System.out.println(
                    "TREATMENTS: ACCESS DENIED"
            );

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Doctor access only."
            );

            return;
        }


        /*
         * =====================================================
         * 6. LOAD DOCTOR USING USER ID
         * =====================================================
         */

        try {

            Doctor doctor =
                    doctorService.getDoctorByUserId(
                            userId
                    );


            System.out.println(
                    "Doctor found = "
                    + (doctor != null)
            );


            /*
             * =================================================
             * Doctor profile does not exist
             * =================================================
             */

            if (doctor == null) {

                System.out.println(
                        "TREATMENTS: Doctor profile not found"
                );

                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Doctor profile not found for user ID "
                        + userId
                );

                return;
            }


            /*
             * =================================================
             * 7. CHECK DOCTOR STATUS
             * =================================================
             */

            if (doctor.getStatus() != null
                    && !"ACTIVE".equalsIgnoreCase(
                            doctor.getStatus()
                    )) {

                System.out.println(
                        "TREATMENTS: Doctor account inactive"
                );

                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "Doctor account is inactive."
                );

                return;
            }


            /*
             * =================================================
             * 8. GET DOCTOR ID
             * =================================================
             */

            int doctorId =
                    doctor.getDoctorId();


            System.out.println(
                    "Treatment page Doctor ID = "
                    + doctorId
            );


            /*
             * =================================================
             * 9. LOAD TREATMENTS
             * =================================================
             */

            List<Treatment> treatments =
                    treatmentService.findAll();


            System.out.println(
                    "Treatment count = "
                    + treatments.size()
            );


            /*
             * =================================================
             * 10. STORE DATA IN REQUEST
             * =================================================
             */

            request.setAttribute(
                    "doctor",
                    doctor
            );


            request.setAttribute(
                    "doctorId",
                    doctorId
            );


            request.setAttribute(
                    "treatments",
                    treatments
            );


            /*
             * =================================================
             * 11. FORWARD TO JSP
             * =================================================
             */

            System.out.println(
                    "Forwarding to doctor/treatments.jsp"
            );


            request.getRequestDispatcher(
                    "/doctor/treatments.jsp"
            ).forward(
                    request,
                    response
            );


        } catch (Exception e) {

            System.out.println();

            System.out.println(
                    "========================================"
            );

            System.out.println(
                    "DOCTOR TREATMENTS ERROR"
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
                    "========================================"
            );


            throw new ServletException(
                    "Unable to load doctor treatments.",
                    e
            );
        }
    }


    /*
     * =========================================================
     * POST
     * =========================================================
     *
     * Currently treatments page is view-only.
     *
     * Later POST can handle:
     *
     * - Treatment selection
     * - Treatment approval
     * - Treatment rejection
     * - Treatment assignment
     *
     * =========================================================
     */

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        response.sendRedirect(
                request.getContextPath()
                + "/doctor/treatments"
        );
    }
}