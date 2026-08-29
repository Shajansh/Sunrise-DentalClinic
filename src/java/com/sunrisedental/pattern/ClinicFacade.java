package com.sunrisedental.pattern;

import com.sunrisedental.dao.AppointmentRequestDAO;
import com.sunrisedental.dao.NotificationDAO;
import com.sunrisedental.dao.PatientDAO;
import com.sunrisedental.model.AppointmentRequest;
import com.sunrisedental.model.Patient;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * FACADE PATTERN
 * One simple entry point for the multi-step appointment request workflow.
 * It coordinates request persistence, appointment creation and patient notification.
 */
public class ClinicFacade {

    private final AppointmentRequestDAO requestDAO;
    private final PatientDAO patientDAO;
    private final NotificationDAO notificationDAO;


    public ClinicFacade() {

        this.requestDAO =
                new AppointmentRequestDAO();

        this.patientDAO =
                new PatientDAO.PatientDAOImpl();

        this.notificationDAO =
                new NotificationDAO();
    }


    public boolean approveAppointmentRequest(
            int requestId,
            int doctorStaffId,
            LocalDate scheduledDate,
            LocalTime scheduledTime,
            String notes
    ) throws SQLException {

        AppointmentRequest request =
                requestDAO.findById(requestId);

        if (request == null) {
            return false;
        }


        boolean approved =
                requestDAO.approveAndCreateAppointment(
                        requestId,
                        doctorStaffId,
                        scheduledDate,
                        scheduledTime,
                        clean(notes)
                );


        if (approved) {

            String changeText = "";


            if (!scheduledDate.equals(request.getRequestedDate())
                    || !scheduledTime.equals(request.getRequestedTime())
                    || doctorStaffId != request.getPreferredDoctorId()) {

                changeText =
                        " Reception has adjusted the schedule from your original request.";
            }


            notifyPatient(
                    request.getPatientId(),
                    "Appointment Confirmed",
                    "Your dental appointment is confirmed for "
                    + scheduledDate
                    + " at "
                    + scheduledTime
                    + "."
                    + changeText
            );
        }


        return approved;
    }


    /** Backward-compatible facade method. */
    public boolean approveAppointmentRequest(
            int requestId,
            String notes
    ) throws SQLException {

        AppointmentRequest request =
                requestDAO.findById(requestId);

        if (request == null) {
            return false;
        }


        return approveAppointmentRequest(
                requestId,
                request.getPreferredDoctorId(),
                request.getRequestedDate(),
                request.getRequestedTime(),
                notes
        );
    }


    public boolean rejectAppointmentRequest(
            int requestId,
            String notes
    ) throws SQLException {

        AppointmentRequest request =
                requestDAO.findById(requestId);

        if (request == null) {
            return false;
        }


        String cleaned =
                clean(notes);


        boolean rejected =
                requestDAO.reject(
                        requestId,
                        cleaned
                );


        if (rejected) {

            notifyPatient(
                    request.getPatientId(),
                    "Appointment Request Rejected",
                    "Your appointment request for "
                    + request.getRequestedDate()
                    + " was rejected."
                    + (cleaned == null
                            ? ""
                            : " Note: " + cleaned)
            );
        }


        return rejected;
    }


    private void notifyPatient(
            int patientId,
            String title,
            String message
    ) {

        try {

            Patient patient =
                    patientDAO.findById(patientId);


            if (patient != null
                    && patient.getUserId() > 0) {

                notificationDAO.createForUser(
                        patient.getUserId(),
                        title,
                        message,
                        "APPOINTMENT"
                );
            }

        } catch (SQLException ignored) {

            // Notification failure must not roll back a successful appointment decision.
        }
    }


    private String clean(String value) {

        if (value == null) {
            return null;
        }


        value =
                value.trim();


        return value.isEmpty()
                ? null
                : value;
    }
}