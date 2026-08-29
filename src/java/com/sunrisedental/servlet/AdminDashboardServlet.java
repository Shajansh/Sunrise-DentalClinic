package com.sunrisedental.servlet;

import com.sunrisedental.model.Appointment;
import com.sunrisedental.model.User;
import com.sunrisedental.service.AppointmentService;
import com.sunrisedental.service.DoctorService;
import com.sunrisedental.service.PatientService;
import com.sunrisedental.service.StaffService;
import com.sunrisedental.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private final UserService.UserServiceImpl userService =
            new UserService.UserServiceImpl();

    private final StaffService.StaffServiceImpl staffService =
            new StaffService.StaffServiceImpl();

    private final PatientService.PatientServiceImpl patientService =
            new PatientService.PatientServiceImpl();

    private final DoctorService.DoctorServiceImpl doctorService =
            new DoctorService.DoctorServiceImpl();

    private final AppointmentService.AppointmentServiceImpl appointmentService =
            new AppointmentService.AppointmentServiceImpl();


    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        try {

            List<User> users =
                    userService.findAll();

            List<Appointment> appointments =
                    appointmentService.getAllAppointments();


            int activeUsers = 0;

            for (User u : users) {

                if ("ACTIVE".equalsIgnoreCase(u.getStatus())) {
                    activeUsers++;
                }
            }


            int todayAppointments = 0;
            int scheduledAppointments = 0;

            LocalDate today =
                    LocalDate.now();


            for (Appointment a : appointments) {

                if (today.equals(a.getAppointmentDate())) {
                    todayAppointments++;
                }

                if ("SCHEDULED".equalsIgnoreCase(a.getStatus())) {
                    scheduledAppointments++;
                }
            }


            List<User> recentUsers =
                    new ArrayList<>(users);

            recentUsers.sort(
                    Comparator.comparingInt(User::getUserId)
                            .reversed()
            );


            if (recentUsers.size() > 6) {

                recentUsers =
                        new ArrayList<>(
                                recentUsers.subList(0, 6)
                        );
            }


            request.setAttribute(
                    "totalUsers",
                    users.size()
            );

            request.setAttribute(
                    "activeUsers",
                    activeUsers
            );

            request.setAttribute(
                    "staffCount",
                    staffService.findAll().size()
            );

            request.setAttribute(
                    "doctorCount",
                    doctorService.getAllDoctors().size()
            );

            request.setAttribute(
                    "patientCount",
                    patientService.findAll().size()
            );

            request.setAttribute(
                    "appointmentCount",
                    appointments.size()
            );

            request.setAttribute(
                    "todayAppointments",
                    todayAppointments
            );

            request.setAttribute(
                    "scheduledAppointments",
                    scheduledAppointments
            );

            request.setAttribute(
                    "recentUsers",
                    recentUsers
            );


            request.getRequestDispatcher(
                    "/admin/dashboard.jsp"
            ).forward(
                    request,
                    response
            );

        } catch (SQLException ex) {

            throw new ServletException(
                    "Unable to load admin dashboard.",
                    ex
            );
        }
    }
}