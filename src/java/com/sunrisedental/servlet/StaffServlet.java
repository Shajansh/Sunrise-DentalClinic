package com.sunrisedental.servlet;

import com.sunrisedental.model.Doctor;
import com.sunrisedental.model.Staff;
import com.sunrisedental.service.AdminStaffManagementService;
import com.sunrisedental.service.StaffService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/admin/staff")
public class StaffServlet extends HttpServlet {

    private final StaffService staffService =
            new StaffService.StaffServiceImpl();

    private final AdminStaffManagementService managementService =
            new AdminStaffManagementService();


    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        if (!isAdmin(request, response)) {
            return;
        }


        String action =
                request.getParameter("action");

        if (action == null || action.isBlank()) {
            action = "list";
        }


        try {

            switch (action) {

                case "new":

                    request.getRequestDispatcher(
                            "/admin/staff-form.jsp"
                    ).forward(
                            request,
                            response
                    );

                    break;


                case "view":

                    loadStaff(
                            request,
                            response,
                            "/admin/staff-view.jsp"
                    );

                    break;


                case "edit":

                    loadStaff(
                            request,
                            response,
                            "/admin/staff-form.jsp"
                    );

                    break;


                case "department":

                    String department =
                            trim(
                                    request.getParameter("department")
                            );

                    List<Staff> filtered =
                            department == null
                                    ? staffService.findAll()
                                    : staffService.findByDepartment(
                                            department
                                    );

                    request.setAttribute(
                            "staffList",
                            filtered
                    );

                    request.setAttribute(
                            "selectedDepartment",
                            department
                    );

                    request.getRequestDispatcher(
                            "/admin/staff.jsp"
                    ).forward(
                            request,
                            response
                    );

                    break;


                default:

                    listStaff(
                            request,
                            response
                    );
            }

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to process staff request.",
                    e
            );
        }
    }


    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        if (!isAdmin(request, response)) {
            return;
        }


        String action =
                request.getParameter("action");


        try {

            if ("create".equals(action)) {

                createStaff(
                        request,
                        response
                );

            } else if ("update".equals(action)) {

                updateStaff(
                        request,
                        response
                );

            } else {

                response.sendRedirect(
                        request.getContextPath()
                        + "/admin/staff"
                );
            }

        } catch (IllegalArgumentException e) {

            request.setAttribute(
                    "error",
                    e.getMessage()
            );

            preserveForm(
                    request
            );

            request.getRequestDispatcher(
                    "/admin/staff-form.jsp"
            ).forward(
                    request,
                    response
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to save staff information.",
                    e
            );
        }
    }


    private void listStaff(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws SQLException, ServletException, IOException {

        request.setAttribute(
                "staffList",
                staffService.findAll()
        );

        request.getRequestDispatcher(
                "/admin/staff.jsp"
        ).forward(
                request,
                response
        );
    }


    private void loadStaff(
            HttpServletRequest request,
            HttpServletResponse response,
            String jsp
    ) throws SQLException, ServletException, IOException {

        int staffId =
                parsePositive(
                        request.getParameter("staffId"),
                        "Invalid staff ID."
                );

        Staff staff =
                staffService.findById(
                        staffId
                );


        if (staff == null) {

            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Staff member not found."
            );

            return;
        }


        Doctor doctor =
                managementService.findDoctorByUserId(
                        staff.getUserId()
                );


        request.setAttribute(
                "staff",
                staff
        );

        request.setAttribute(
                "doctor",
                doctor
        );

        request.getRequestDispatcher(
                jsp
        ).forward(
                request,
                response
        );
    }


    private void createStaff(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws SQLException, IOException {

        int roleId =
                parsePositive(
                        request.getParameter("roleId"),
                        "Role is required."
                );

        int experienceYears =
                parseNonNegative(
                        request.getParameter("experienceYears")
                );


        Staff created =
                managementService.createStaffAccount(
                        request.getParameter("username"),
                        request.getParameter("password"),
                        request.getParameter("fullName"),
                        request.getParameter("email"),
                        request.getParameter("phone"),
                        roleId,
                        request.getParameter("employeeNumber"),
                        request.getParameter("specialization"),
                        request.getParameter("department"),
                        request.getParameter("qualification"),
                        request.getParameter("status"),
                        request.getParameter("doctorNumber"),
                        experienceYears
                );


        response.sendRedirect(
                request.getContextPath()
                + "/admin/staff?action=view&staffId="
                + created.getStaffId()
                + "&success=created"
        );
    }


    private void updateStaff(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws SQLException, IOException {

        int staffId =
                parsePositive(
                        request.getParameter("staffId"),
                        "Invalid staff ID."
                );

        int experienceYears =
                parseNonNegative(
                        request.getParameter("experienceYears")
                );


        managementService.updateStaffAccount(
                staffId,
                request.getParameter("fullName"),
                request.getParameter("email"),
                request.getParameter("phone"),
                request.getParameter("employeeNumber"),
                request.getParameter("specialization"),
                request.getParameter("department"),
                request.getParameter("qualification"),
                request.getParameter("status"),
                request.getParameter("doctorNumber"),
                experienceYears
        );


        response.sendRedirect(
                request.getContextPath()
                + "/admin/staff?action=view&staffId="
                + staffId
                + "&success=updated"
        );
    }


    private boolean isAdmin(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        HttpSession session =
                request.getSession(false);


        if (session == null
                || session.getAttribute("user") == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp?error=1"
            );

            return false;
        }


        Integer roleId =
                (Integer) session.getAttribute("roleId");


        if (roleId == null || roleId != 1) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Administrator access required."
            );

            return false;
        }


        return true;
    }


    private void preserveForm(
            HttpServletRequest request
    ) {

        // The JSP reads request parameters directly after validation errors.
    }


    private int parsePositive(
            String value,
            String message
    ) {

        try {

            int number =
                    Integer.parseInt(value);

            if (number <= 0) {
                throw new NumberFormatException();
            }

            return number;

        } catch (Exception e) {

            throw new IllegalArgumentException(
                    message
            );
        }
    }


    private int parseNonNegative(
            String value
    ) {

        if (value == null || value.trim().isEmpty()) {
            return 0;
        }


        try {

            return Math.max(
                    0,
                    Integer.parseInt(
                            value.trim()
                    )
            );

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Experience years must be a number."
            );
        }
    }


    private String trim(
            String value
    ) {

        return value == null
                || value.trim().isEmpty()
                ? null
                : value.trim();
    }
}