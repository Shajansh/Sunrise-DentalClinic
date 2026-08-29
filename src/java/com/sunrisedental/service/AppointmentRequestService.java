package com.sunrisedental.service;

import com.sunrisedental.dao.AppointmentDAO;
import com.sunrisedental.dao.AppointmentRequestDAO;
import com.sunrisedental.model.AppointmentRequest;
import com.sunrisedental.model.DoctorAvailabilitySlot;
import com.sunrisedental.model.DoctorOption;
import com.sunrisedental.pattern.ClinicFacade;

import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AppointmentRequestService {

    private final AppointmentRequestDAO dao =
            new AppointmentRequestDAO();

    private final AppointmentDAO appointmentDAO =
            new AppointmentDAO.AppointmentDAOImpl();

    private final ClinicFacade clinicFacade =
            new ClinicFacade();


    // Clinic scheduling policy used by the receptionist availability screen.
    private static final LocalTime OPEN_TIME =
            LocalTime.of(9, 0);

    private static final LocalTime CLOSE_TIME =
            LocalTime.of(17, 0);

    private static final LocalTime BREAK_START =
            LocalTime.of(13, 0);

    private static final LocalTime BREAK_END =
            LocalTime.of(14, 0);

    private static final int SLOT_MINUTES = 30;


    public boolean submit(AppointmentRequest request)
            throws SQLException {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Appointment request is required."
            );
        }

        if (request.getPatientId() <= 0) {
            throw new IllegalArgumentException(
                    "Patient profile is not available."
            );
        }

        if (request.getPreferredDoctorId() <= 0) {
            throw new IllegalArgumentException(
                    "Please select a doctor."
            );
        }

        if (request.getRequestedDate() == null
                || request.getRequestedDate().isBefore(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Appointment date must be today or a future date."
            );
        }

        if (request.getRequestedTime() == null) {
            throw new IllegalArgumentException(
                    "Appointment time is required."
            );
        }

        if (request.getRequestedDate().equals(LocalDate.now())
                && request.getRequestedTime().isBefore(LocalTime.now())) {

            throw new IllegalArgumentException(
                    "Appointment time cannot be in the past."
            );
        }

        request.setReason(
                clean(request.getReason())
        );

        return dao.save(request);
    }


    public List<AppointmentRequest> getForPatient(int patientId)
            throws SQLException {

        return dao.findByPatientId(patientId);
    }


    public List<AppointmentRequest> getAll()
            throws SQLException {

        return dao.findAll();
    }


    public AppointmentRequest getById(int requestId)
            throws SQLException {

        return dao.findById(requestId);
    }


    public List<DoctorOption> getDoctors()
            throws SQLException {

        return dao.findActiveDoctorOptions();
    }


    public boolean isDoctorAvailable(
            int doctorStaffId,
            LocalDate date,
            LocalTime time
    ) throws SQLException {

        if (doctorStaffId <= 0) {
            throw new IllegalArgumentException(
                    "Please select a doctor."
            );
        }

        if (date == null) {
            throw new IllegalArgumentException(
                    "Please select a date."
            );
        }

        if (time == null) {
            throw new IllegalArgumentException(
                    "Please select a time."
            );
        }

        return appointmentDAO.isDoctorAvailable(
                doctorStaffId,
                Date.valueOf(date),
                Time.valueOf(time)
        );
    }


    public boolean isSchedulableSlot(
            int doctorStaffId,
            LocalDate date,
            LocalTime time
    ) throws SQLException {

        if (date == null
                || time == null
                || date.isBefore(LocalDate.now())) {

            return false;
        }

        if (date.equals(LocalDate.now())
                && time.isBefore(LocalTime.now())) {

            return false;
        }

        if (time.isBefore(OPEN_TIME)
                || !time.isBefore(CLOSE_TIME)) {

            return false;
        }

        if (!time.isBefore(BREAK_START)
                && time.isBefore(BREAK_END)) {

            return false;
        }

        if (time.getMinute() != 0
                && time.getMinute() != 30) {

            return false;
        }

        return isDoctorAvailable(
                doctorStaffId,
                date,
                time
        );
    }


    /**
     * Builds the receptionist's daily availability board.
     * Standard appointments use 30-minute slots from 09:00 to 17:00,
     * with 13:00-14:00 reserved as the clinic break.
     */
    public List<DoctorAvailabilitySlot> getAvailabilitySlots(
            int doctorStaffId,
            LocalDate date,
            LocalTime requestedTime
    ) throws SQLException {

        if (date == null) {
            throw new IllegalArgumentException(
                    "Please select a date."
            );
        }


        List<DoctorAvailabilitySlot> slots =
                new ArrayList<>();

        LocalTime time =
                OPEN_TIME;

        LocalDate today =
                LocalDate.now();

        LocalTime now =
                LocalTime.now();


        while (time.isBefore(CLOSE_TIME)) {

            boolean breakTime =
                    !time.isBefore(BREAK_START)
                    && time.isBefore(BREAK_END);

            boolean past =
                    date.isBefore(today)
                    || (date.equals(today)
                    && time.isBefore(now));

            boolean available =
                    !breakTime
                    && !past
                    && isDoctorAvailable(
                            doctorStaffId,
                            date,
                            time
                    );

            boolean requested =
                    requestedTime != null
                    && requestedTime.equals(time);


            slots.add(
                    new DoctorAvailabilitySlot(
                            time,
                            available,
                            requested,
                            past,
                            breakTime
                    )
            );


            time =
                    time.plusMinutes(SLOT_MINUTES);
        }


        return slots;
    }


    public boolean approve(
            int requestId,
            int doctorStaffId,
            LocalDate scheduledDate,
            LocalTime scheduledTime,
            String notes
    ) throws SQLException {

        validateScheduledSlot(
                doctorStaffId,
                scheduledDate,
                scheduledTime
        );

        return clinicFacade.approveAppointmentRequest(
                requestId,
                doctorStaffId,
                scheduledDate,
                scheduledTime,
                clean(notes)
        );
    }


    /** Backward-compatible approval of the originally requested slot. */
    public boolean approve(
            int requestId,
            String notes
    ) throws SQLException {

        AppointmentRequest request =
                dao.findById(requestId);

        if (request == null) {
            throw new IllegalArgumentException(
                    "Appointment request not found."
            );
        }

        return approve(
                requestId,
                request.getPreferredDoctorId(),
                request.getRequestedDate(),
                request.getRequestedTime(),
                notes
        );
    }


    public boolean reject(
            int requestId,
            String notes
    ) throws SQLException {

        return clinicFacade.rejectAppointmentRequest(
                requestId,
                notes
        );
    }


    private void validateScheduledSlot(
            int doctorStaffId,
            LocalDate date,
            LocalTime time
    ) throws SQLException {

        if (doctorStaffId <= 0) {
            throw new IllegalArgumentException(
                    "Please select a doctor."
            );
        }

        if (date == null
                || date.isBefore(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Appointment date must be today or a future date."
            );
        }

        if (time == null) {
            throw new IllegalArgumentException(
                    "Please select an appointment time."
            );
        }

        if (date.equals(LocalDate.now())
                && time.isBefore(LocalTime.now())) {

            throw new IllegalArgumentException(
                    "Appointment time cannot be in the past."
            );
        }

        if (time.isBefore(OPEN_TIME)
                || !time.isBefore(CLOSE_TIME)) {

            throw new IllegalArgumentException(
                    "Please choose a slot between 09:00 and 17:00."
            );
        }

        if (!time.isBefore(BREAK_START)
                && time.isBefore(BREAK_END)) {

            throw new IllegalArgumentException(
                    "13:00 to 14:00 is reserved as the clinic break."
            );
        }

        if (time.getMinute() != 0
                && time.getMinute() != 30) {

            throw new IllegalArgumentException(
                    "Appointments must use 30-minute time slots."
            );
        }

        if (!isDoctorAvailable(
                doctorStaffId,
                date,
                time
        )) {

            throw new IllegalStateException(
                    "The selected doctor is no longer available at this time. Please choose another slot."
            );
        }
    }


    private String clean(String v) {

        return v == null
                || v.trim().isEmpty()
                ? null
                : v.trim();
    }
}