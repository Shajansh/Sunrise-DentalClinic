/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.sunrisedental.servlet;

import com.sunrisedental.model.Appointment;
import com.sunrisedental.service.AppointmentService;
import com.sunrisedental.service.AppointmentService.AppointmentServiceImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;

@WebServlet("/reception/appointment")
public class ReceptionAppointmentServlet extends HttpServlet {

    private AppointmentService appointmentService;

    @Override
    public void init() throws ServletException {

        appointmentService =
                new AppointmentServiceImpl();
    }


    // =====================================================
    // GET
    // =====================================================

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.getRequestDispatcher(
                "/reception/appointment.jsp"
        ).forward(
                request,
                response
        );
    }


    // =====================================================
    // POST
    // =====================================================

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        try {

            // =============================================
            // GET FORM VALUES
            // =============================================

            String patientIdValue =
                    request.getParameter("patientId");

            String doctorIdValue =
                    request.getParameter("doctorId");

            String dateValue =
                    request.getParameter("appointmentDate");

            String timeValue =
                    request.getParameter("appointmentTime");

            String reason =
                    request.getParameter("reason");

            String notes =
                    request.getParameter("notes");


            // =============================================
            // VALIDATION
            // =============================================

            if (
                patientIdValue == null ||
                doctorIdValue == null ||
                dateValue == null ||
                timeValue == null
            ) {

                request.setAttribute(
                        "error",
                        "Please fill all required fields."
                );

                doGet(
                        request,
                        response
                );

                return;
            }


            // =============================================
            // CONVERT VALUES
            // =============================================

            int patientId =
                    Integer.parseInt(
                            patientIdValue
                    );

            int doctorId =
                    Integer.parseInt(
                            doctorIdValue
                    );

            LocalDate appointmentDate =
                    LocalDate.parse(
                            dateValue
                    );

            LocalTime appointmentTime =
                    LocalTime.parse(
                            timeValue
                    );


            // =============================================
            // CREATE APPOINTMENT
            // =============================================

            Appointment appointment =
                    new Appointment();

            appointment.setPatientId(
                    patientId
            );

            appointment.setDoctorId(
                    doctorId
            );

            appointment.setAppointmentDate(
                    appointmentDate
            );

            appointment.setAppointmentTime(
                    appointmentTime
            );

            appointment.setReason(
                    reason
            );

            appointment.setNotes(
                    notes
            );

            appointment.setStatus(
                    "PENDING"
            );


            // =============================================
            // BOOK
            // =============================================

            boolean success =
                    appointmentService.bookAppointment(
                            appointment
                    );


            if (success) {

                request.setAttribute(
                        "success",
                        "Appointment booked successfully."
                );

            } else {

                request.setAttribute(
                        "error",
                        "Appointment could not be booked."
                );
            }


            doGet(
                    request,
                    response
            );


        } catch (IllegalStateException e) {

            // Doctor already booked

            request.setAttribute(
                    "error",
                    e.getMessage()
            );

            doGet(
                    request,
                    response
            );


        } catch (IllegalArgumentException e) {

            request.setAttribute(
                    "error",
                    e.getMessage()
            );

            doGet(
                    request,
                    response
            );


        } catch (Exception e) {

            e.printStackTrace();

            request.setAttribute(
                    "error",
                    "System error: "
                    + e.getMessage()
            );

            doGet(
                    request,
                    response
            );
        }
    }
}

