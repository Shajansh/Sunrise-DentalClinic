
package com.sunrisedental.service;

import com.sunrisedental.dao.AppointmentDAO;
import com.sunrisedental.model.Appointment;

import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalTime;

public interface AppointmentService {

    List<Appointment> getAllAppointments()
            throws SQLException;

    Appointment getAppointmentById(int appointmentId)
            throws SQLException;

    List<Appointment> getPatientAppointments(int patientId)
            throws SQLException;

    List<Appointment> getDoctorAppointments(int doctorId)
            throws SQLException;

    List<Appointment> getAppointmentsByDate(LocalDate date)
            throws SQLException;

    List<Appointment> getPendingAppointments()
            throws SQLException;

    boolean isDoctorAvailable(
            int doctorId,
            LocalDate date,
            LocalTime time
    ) throws SQLException;

    boolean bookAppointment(
            Appointment appointment
    ) throws SQLException;

    boolean updateAppointment(
            Appointment appointment
    ) throws SQLException;

    boolean approveAppointment(
            int appointmentId
    ) throws SQLException;

    boolean rejectAppointment(
            int appointmentId
    ) throws SQLException;

    boolean cancelAppointment(
            int appointmentId
    ) throws SQLException;


    // =========================================================
    // IMPLEMENTATION
    // =========================================================

    class AppointmentServiceImpl
            implements AppointmentService {

        private final AppointmentDAO appointmentDAO;


        // =====================================================
        // CONSTRUCTOR
        // =====================================================

        public AppointmentServiceImpl() {

            this.appointmentDAO =
                    new AppointmentDAO.AppointmentDAOImpl();
        }


        // =====================================================
        // GET ALL
        // =====================================================

        @Override
        public List<Appointment> getAllAppointments()
                throws SQLException {

            return appointmentDAO.findAll();
        }


        // =====================================================
        // GET BY ID
        // =====================================================

        @Override
        public Appointment getAppointmentById(
                int appointmentId
        ) throws SQLException {

            if (appointmentId <= 0) {

                throw new IllegalArgumentException(
                        "Invalid appointment ID."
                );
            }

            return appointmentDAO.findById(
                    appointmentId
            );
        }


        // =====================================================
        // PATIENT APPOINTMENTS
        // =====================================================

        @Override
        public List<Appointment> getPatientAppointments(
                int patientId
        ) throws SQLException {

            if (patientId <= 0) {

                throw new IllegalArgumentException(
                        "Invalid patient ID."
                );
            }

            return appointmentDAO.findByPatientId(
                    patientId
            );
        }


        // =====================================================
        // DOCTOR APPOINTMENTS
        // =====================================================

        @Override
        public List<Appointment> getDoctorAppointments(
                int doctorId
        ) throws SQLException {

            if (doctorId <= 0) {

                throw new IllegalArgumentException(
                        "Invalid doctor ID."
                );
            }

            return appointmentDAO.findByDoctorId(
                    doctorId
            );
        }


        // =====================================================
        // APPOINTMENTS BY DATE
        // =====================================================

        @Override
        public List<Appointment> getAppointmentsByDate(
                LocalDate date
        ) throws SQLException {

            if (date == null) {

                throw new IllegalArgumentException(
                        "Appointment date is required."
                );
            }

            return appointmentDAO.findByDate(
                    Date.valueOf(date)
            );
        }


        // =====================================================
        // PENDING APPOINTMENTS
        // =====================================================

        @Override
        public List<Appointment> getPendingAppointments()
                throws SQLException {

            return appointmentDAO.findPending();
        }


        // =====================================================
        // DOCTOR AVAILABILITY
        // =====================================================

        @Override
        public boolean isDoctorAvailable(
                int doctorId,
                LocalDate date,
                LocalTime time
        ) throws SQLException {

            if (doctorId <= 0) {

                throw new IllegalArgumentException(
                        "Valid doctor is required."
                );
            }

            if (date == null) {

                throw new IllegalArgumentException(
                        "Appointment date is required."
                );
            }

            if (time == null) {

                throw new IllegalArgumentException(
                        "Appointment time is required."
                );
            }

            return appointmentDAO.isDoctorAvailable(
                    doctorId,
                    Date.valueOf(date),
                    Time.valueOf(time)
            );
        }


        // =====================================================
        // BOOK APPOINTMENT
        // =====================================================

        @Override
        public boolean bookAppointment(
                Appointment appointment
        ) throws SQLException {

            validateAppointment(
                    appointment
            );


            boolean available =
                    isDoctorAvailable(
                            appointment.getDoctorId(),
                            appointment.getAppointmentDate(),
                            appointment.getAppointmentTime()
                    );


            if (!available) {

                throw new IllegalStateException(
                        "Doctor is not available at the selected date and time."
                );
            }


            // Every new appointment starts as PENDING.

            appointment.setStatus(
                    "PENDING"
            );


            return appointmentDAO.save(
                    appointment
            );
        }


        // =====================================================
        // UPDATE APPOINTMENT
        // =====================================================

        @Override
        public boolean updateAppointment(
                Appointment appointment
        ) throws SQLException {

            validateAppointment(
                    appointment
            );


            if (appointment.getAppointmentId() <= 0) {

                throw new IllegalArgumentException(
                        "Invalid appointment ID."
                );
            }


            Appointment existing =
                    appointmentDAO.findById(
                            appointment.getAppointmentId()
                    );


            if (existing == null) {

                return false;
            }


            String oldStatus =
                    existing.getStatus();


            // Completed/cancelled/rejected appointments
            // cannot be changed.

            if (
                    "COMPLETED".equalsIgnoreCase(oldStatus)
                    ||
                    "CANCELLED".equalsIgnoreCase(oldStatus)
                    ||
                    "REJECTED".equalsIgnoreCase(oldStatus)
            ) {

                throw new IllegalStateException(
                        "This appointment cannot be updated."
                );
            }


            boolean changed =
                    existing.getDoctorId()
                            != appointment.getDoctorId()

                    ||

                    !existing.getAppointmentDate()
                            .equals(
                                    appointment.getAppointmentDate()
                            )

                    ||

                    !existing.getAppointmentTime()
                            .equals(
                                    appointment.getAppointmentTime()
                            );


            // If doctor/date/time changed,
            // check availability again.

            if (changed) {

                boolean available =
                        isDoctorAvailable(
                                appointment.getDoctorId(),
                                appointment.getAppointmentDate(),
                                appointment.getAppointmentTime()
                        );


                if (!available) {

                    throw new IllegalStateException(
                            "Doctor is not available at the selected date and time."
                    );
                }


                // Changed appointment must go back
                // to PENDING for approval.

                appointment.setStatus(
                        "PENDING"
                );
            }


            return appointmentDAO.update(
                    appointment
            );
        }


        // =====================================================
        // APPROVE APPOINTMENT
        // =====================================================

        @Override
        public boolean approveAppointment(
                int appointmentId
        ) throws SQLException {

            if (appointmentId <= 0) {

                throw new IllegalArgumentException(
                        "Invalid appointment ID."
                );
            }


            Appointment appointment =
                    appointmentDAO.findById(
                            appointmentId
                    );


            if (appointment == null) {

                return false;
            }


            // Only PENDING appointments can be approved.

            if (
                    !"PENDING".equalsIgnoreCase(
                            appointment.getStatus()
                    )
            ) {

                return false;
            }


            // Check availability one more time
            // before approval.

            boolean available =
                    isDoctorAvailable(
                            appointment.getDoctorId(),
                            appointment.getAppointmentDate(),
                            appointment.getAppointmentTime()
                    );


            if (!available) {

                throw new IllegalStateException(
                        "Doctor is no longer available for this appointment."
                );
            }


            return appointmentDAO.updateStatus(
                    appointmentId,
                    "APPROVED"
            );
        }


        // =====================================================
        // REJECT APPOINTMENT
        // =====================================================

        @Override
        public boolean rejectAppointment(
                int appointmentId
        ) throws SQLException {

            if (appointmentId <= 0) {

                throw new IllegalArgumentException(
                        "Invalid appointment ID."
                );
            }


            Appointment appointment =
                    appointmentDAO.findById(
                            appointmentId
                    );


            if (appointment == null) {

                return false;
            }


            // Only PENDING appointments can be rejected.

            if (
                    !"PENDING".equalsIgnoreCase(
                            appointment.getStatus()
                    )
            ) {

                return false;
            }


            return appointmentDAO.updateStatus(
                    appointmentId,
                    "REJECTED"
            );
        }


        // =====================================================
        // CANCEL APPOINTMENT
        // =====================================================

        @Override
        public boolean cancelAppointment(
                int appointmentId
        ) throws SQLException {

            if (appointmentId <= 0) {

                throw new IllegalArgumentException(
                        "Invalid appointment ID."
                );
            }


            Appointment appointment =
                    appointmentDAO.findById(
                            appointmentId
                    );


            if (appointment == null) {

                return false;
            }


            String status =
                    appointment.getStatus();


            // These appointments cannot be cancelled.

            if (
                    "COMPLETED".equalsIgnoreCase(status)
                    ||
                    "REJECTED".equalsIgnoreCase(status)
                    ||
                    "CANCELLED".equalsIgnoreCase(status)
            ) {

                return false;
            }


            return appointmentDAO.updateStatus(
                    appointmentId,
                    "CANCELLED"
            );
        }


        // =====================================================
        // VALIDATE APPOINTMENT
        // =====================================================

        private void validateAppointment(
                Appointment appointment
        ) {

            if (appointment == null) {

                throw new IllegalArgumentException(
                        "Appointment cannot be null."
                );
            }


            if (appointment.getPatientId() <= 0) {

                throw new IllegalArgumentException(
                        "Valid patient is required."
                );
            }


            if (appointment.getDoctorId() <= 0) {

                throw new IllegalArgumentException(
                        "Valid doctor is required."
                );
            }


            if (appointment.getAppointmentDate() == null) {

                throw new IllegalArgumentException(
                        "Appointment date is required."
                );
            }


            if (appointment.getAppointmentTime() == null) {

                throw new IllegalArgumentException(
                        "Appointment time is required."
                );
            }


            if (
                    appointment.getReason() == null
                    ||
                    appointment.getReason()
                            .trim()
                            .isEmpty()
            ) {

                throw new IllegalArgumentException(
                        "Appointment reason is required."
                );
            }
        }
    }
}

