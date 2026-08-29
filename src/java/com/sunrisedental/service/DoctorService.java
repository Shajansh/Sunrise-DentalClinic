/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.sunrisedental.service;

import com.sunrisedental.dao.DoctorDAO;
import com.sunrisedental.model.Doctor;

import java.sql.SQLException;
import java.util.List;

public interface DoctorService {

    List<Doctor> getAllDoctors()
            throws SQLException;

    List<Doctor> getActiveDoctors()
            throws SQLException;

    Doctor getDoctorById(int doctorId)
            throws SQLException;

    Doctor getDoctorByUserId(int userId)
            throws SQLException;

    Doctor getDoctorByNumber(String doctorNumber)
            throws SQLException;

    List<Doctor> searchDoctors(String keyword)
            throws SQLException;

    boolean createDoctor(Doctor doctor)
            throws SQLException;

    boolean updateDoctor(Doctor doctor)
            throws SQLException;

    boolean activateDoctor(int doctorId)
            throws SQLException;

    boolean deactivateDoctor(int doctorId)
            throws SQLException;
    
    
    // =========================================================
    // IMPLEMENTATION
    // =========================================================

    class DoctorServiceImpl
            implements DoctorService {


        private final DoctorDAO doctorDAO;


        // =====================================================
        // CONSTRUCTOR
        // =====================================================

        public DoctorServiceImpl() {

            this.doctorDAO =
                    new DoctorDAO.DoctorDAOImpl();
        }


        // =====================================================
        // GET ALL DOCTORS
        // =====================================================

        @Override
        public List<Doctor> getAllDoctors()
                throws SQLException {

            return doctorDAO.findAll();
        }


        // =====================================================
        // GET ACTIVE DOCTORS
        // =====================================================

        @Override
        public List<Doctor> getActiveDoctors()
                throws SQLException {

            return doctorDAO.findActiveDoctors();
        }


        // =====================================================
        // GET DOCTOR BY ID
        // =====================================================

        @Override
        public Doctor getDoctorById(
                int doctorId
        ) throws SQLException {

            if (doctorId <= 0) {

                throw new IllegalArgumentException(
                        "Invalid doctor ID."
                );
            }

            return doctorDAO.findById(
                    doctorId
            );
        }


        // =====================================================
        // GET DOCTOR BY USER ID
        //
        // IMPORTANT FOR INDIVIDUAL LOGIN
        // =====================================================

        @Override
        public Doctor getDoctorByUserId(
                int userId
        ) throws SQLException {

            if (userId <= 0) {

                throw new IllegalArgumentException(
                        "Invalid user ID."
                );
            }

            return doctorDAO.findByUserId(
                    userId
            );
        }


        // =====================================================
        // GET DOCTOR BY DOCTOR NUMBER
        // =====================================================

        @Override
        public Doctor getDoctorByNumber(
                String doctorNumber
        ) throws SQLException {

            if (
                    doctorNumber == null
                    ||
                    doctorNumber.trim().isEmpty()
            ) {

                throw new IllegalArgumentException(
                        "Doctor number is required."
                );
            }

            return doctorDAO.findByDoctorNumber(
                    doctorNumber.trim()
            );
        }


        // =====================================================
        // SEARCH DOCTORS
        // =====================================================

        @Override
        public List<Doctor> searchDoctors(
                String keyword
        ) throws SQLException {

            if (
                    keyword == null
                    ||
                    keyword.trim().isEmpty()
            ) {

                return doctorDAO.findAll();
            }

            return doctorDAO.search(
                    keyword.trim()
            );
        }


        // =====================================================
        // CREATE DOCTOR
        // =====================================================

        @Override
        public boolean createDoctor(
                Doctor doctor
        ) throws SQLException {

            validateDoctor(
                    doctor
            );


            // =================================================
            // CHECK USER ID
            // =================================================

            Doctor existingByUser =
                    doctorDAO.findByUserId(
                            doctor.getUserId()
                    );


            if (existingByUser != null) {

                throw new IllegalStateException(
                        "This user is already registered as a doctor."
                );
            }


            // =================================================
            // CHECK DOCTOR NUMBER
            // =================================================

            Doctor existingByNumber =
                    doctorDAO.findByDoctorNumber(
                            doctor.getDoctorNumber()
                    );


            if (existingByNumber != null) {

                throw new IllegalStateException(
                        "Doctor number already exists."
                );
            }


            // =================================================
            // DEFAULT STATUS
            // =================================================

            if (
                    doctor.getStatus() == null
                    ||
                    doctor.getStatus()
                            .trim()
                            .isEmpty()
            ) {

                doctor.setStatus(
                        "ACTIVE"
                );
            }


            return doctorDAO.save(
                    doctor
            );
        }


        // =====================================================
        // UPDATE DOCTOR
        // =====================================================

        @Override
        public boolean updateDoctor(
                Doctor doctor
        ) throws SQLException {

            validateDoctor(
                    doctor
            );


            if (doctor.getDoctorId() <= 0) {

                throw new IllegalArgumentException(
                        "Invalid doctor ID."
                );
            }


            // =================================================
            // CHECK EXISTING DOCTOR
            // =================================================

            Doctor existing =
                    doctorDAO.findById(
                            doctor.getDoctorId()
                    );


            if (existing == null) {

                return false;
            }


            // =================================================
            // CHECK USER ID DUPLICATION
            // =================================================

            Doctor sameUser =
                    doctorDAO.findByUserId(
                            doctor.getUserId()
                    );


            if (
                    sameUser != null
                    &&
                    sameUser.getDoctorId()
                            != doctor.getDoctorId()
            ) {

                throw new IllegalStateException(
                        "This user is already assigned to another doctor."
                );
            }


            // =================================================
            // CHECK DOCTOR NUMBER DUPLICATION
            // =================================================

            Doctor sameNumber =
                    doctorDAO.findByDoctorNumber(
                            doctor.getDoctorNumber()
                    );


            if (
                    sameNumber != null
                    &&
                    sameNumber.getDoctorId()
                            != doctor.getDoctorId()
            ) {

                throw new IllegalStateException(
                        "Doctor number already belongs to another doctor."
                );
            }


            return doctorDAO.update(
                    doctor
            );
        }


        // =====================================================
        // ACTIVATE DOCTOR
        // =====================================================

        @Override
        public boolean activateDoctor(
                int doctorId
        ) throws SQLException {

            validateDoctorId(
                    doctorId
            );


            Doctor doctor =
                    doctorDAO.findById(
                            doctorId
                    );


            if (doctor == null) {

                return false;
            }


            if (
                    "ACTIVE".equalsIgnoreCase(
                            doctor.getStatus()
                    )
            ) {

                return true;
            }


            return doctorDAO.updateStatus(
                    doctorId,
                    "ACTIVE"
            );
        }


        // =====================================================
        // DEACTIVATE DOCTOR
        // =====================================================

        @Override
        public boolean deactivateDoctor(
                int doctorId
        ) throws SQLException {

            validateDoctorId(
                    doctorId
            );


            Doctor doctor =
                    doctorDAO.findById(
                            doctorId
                    );


            if (doctor == null) {

                return false;
            }


            if (
                    "INACTIVE".equalsIgnoreCase(
                            doctor.getStatus()
                    )
            ) {

                return true;
            }


            return doctorDAO.updateStatus(
                    doctorId,
                    "INACTIVE"
            );
        }


        // =====================================================
        // VALIDATE DOCTOR
        // =====================================================

        private void validateDoctor(
                Doctor doctor
        ) {

            if (doctor == null) {

                throw new IllegalArgumentException(
                        "Doctor cannot be null."
                );
            }


            // -----------------------------------------------
            // USER ID
            // -----------------------------------------------

            if (doctor.getUserId() <= 0) {

                throw new IllegalArgumentException(
                        "Valid user ID is required."
                );
            }


            // -----------------------------------------------
            // DOCTOR NUMBER
            // -----------------------------------------------

            if (
                    doctor.getDoctorNumber() == null
                    ||
                    doctor.getDoctorNumber()
                            .trim()
                            .isEmpty()
            ) {

                throw new IllegalArgumentException(
                        "Doctor number is required."
                );
            }


            // -----------------------------------------------
            // EXPERIENCE
            // -----------------------------------------------

            if (doctor.getExperienceYears() < 0) {

                throw new IllegalArgumentException(
                        "Experience years cannot be negative."
                );
            }


            // -----------------------------------------------
            // STATUS
            // -----------------------------------------------

            if (
                    doctor.getStatus() != null
                    &&
                    !doctor.getStatus()
                            .trim()
                            .isEmpty()
            ) {

                String status =
                        doctor.getStatus()
                                .trim()
                                .toUpperCase();


                if (
                        !status.equals("ACTIVE")
                        &&
                        !status.equals("INACTIVE")
                ) {

                    throw new IllegalArgumentException(
                            "Doctor status must be ACTIVE or INACTIVE."
                    );
                }

                doctor.setStatus(
                        status
                );
            }
        }


        // =====================================================
        // VALIDATE DOCTOR ID
        // =====================================================

        private void validateDoctorId(
                int doctorId
        ) {

            if (doctorId <= 0) {

                throw new IllegalArgumentException(
                        "Invalid doctor ID."
                );
            }
        }
    }
}

