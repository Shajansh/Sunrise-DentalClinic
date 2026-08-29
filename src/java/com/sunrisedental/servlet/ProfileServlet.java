package com.sunrisedental.servlet;

import com.sunrisedental.dao.DoctorDAO;
import com.sunrisedental.dao.PatientDAO;
import com.sunrisedental.dao.StaffDAO;
import com.sunrisedental.model.Doctor;
import com.sunrisedental.model.Patient;
import com.sunrisedental.model.Staff;
import com.sunrisedental.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

    private final DoctorDAO doctorDAO =
            new DoctorDAO.DoctorDAOImpl();

    private final StaffDAO staffDAO =
            new StaffDAO.StaffDAOImpl();

    private final PatientDAO patientDAO =
            new PatientDAO.PatientDAOImpl();


    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        HttpSession session =
                request.getSession(false);


        if (session == null
                || session.getAttribute("user") == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp"
            );

            return;
        }


        User user =
                (User) session.getAttribute("user");


        request.setAttribute(
                "profileUser",
                user
        );


        int roleId =
                user.getRoleId();


        if (roleId <= 0
                && session.getAttribute("roleId") instanceof Integer) {

            roleId =
                    (Integer) session.getAttribute("roleId");
        }


        try {

            if (roleId == 3) {

                Doctor doctor =
                        doctorDAO.findByUserId(
                                user.getUserId()
                        );

                request.setAttribute(
                        "doctorProfile",
                        doctor
                );

            } else if (roleId == 6) {

                Patient patient =
                        patientDAO.findByUserId(
                                user.getUserId()
                        );

                request.setAttribute(
                        "patientProfile",
                        patient
                );

            } else {

                Staff staff =
                        staffDAO.findByUserId(
                                user.getUserId()
                        );

                request.setAttribute(
                        "staffProfile",
                        staff
                );
            }

        } catch (SQLException ex) {

            // Account profile remains available even when optional role metadata cannot be loaded.
            request.setAttribute(
                    "profileDataWarning",
                    "Role-specific profile details are temporarily unavailable."
            );
        }


        request.getRequestDispatcher(
                "/profile.jsp"
        ).forward(
                request,
                response
        );
    }
}