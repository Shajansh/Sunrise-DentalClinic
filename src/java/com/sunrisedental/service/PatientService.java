package com.sunrisedental.service;

import com.sunrisedental.dao.PatientDAO;
import com.sunrisedental.model.Patient;
import com.sunrisedental.model.User;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;

public interface PatientService {

    List<Patient> findAll() throws SQLException;

    Patient findById(int patientId) throws SQLException;

    Patient findByUserId(int userId) throws SQLException;

    Patient findByPatientNumber(String patientNumber) throws SQLException;

    List<Patient> search(String keyword) throws SQLException;

    List<Patient> findByDoctorId(int doctorId) throws SQLException;

    boolean save(Patient patient) throws SQLException;

    boolean update(Patient patient) throws SQLException;

    boolean updateStatus(int patientId, String status) throws SQLException;

    Patient registerPatient(User user, Patient patient) throws SQLException;


    class PatientServiceImpl implements PatientService {

        private final PatientDAO.PatientDAOImpl dao =
                new PatientDAO.PatientDAOImpl();


        @Override
        public List<Patient> findAll() throws SQLException {

            return dao.findAll();
        }


        @Override
        public Patient findById(int patientId) throws SQLException {

            return dao.findById(patientId);
        }


        @Override
        public Patient findByUserId(int userId) throws SQLException {

            return dao.findByUserId(userId);
        }


        @Override
        public Patient findByPatientNumber(String patientNumber)
                throws SQLException {

            return dao.findByPatientNumber(patientNumber);
        }


        @Override
        public List<Patient> search(String keyword) throws SQLException {

            return dao.search(keyword);
        }


        @Override
        public List<Patient> findByDoctorId(int doctorId)
                throws SQLException {

            return dao.findByDoctorId(doctorId);
        }


        @Override
        public boolean save(Patient patient) throws SQLException {

            return dao.save(patient);
        }


        @Override
        public boolean update(Patient patient) throws SQLException {

            return dao.update(patient);
        }


        @Override
        public boolean updateStatus(
                int patientId,
                String status
        ) throws SQLException {

            return dao.updateStatus(
                    patientId,
                    status
            );
        }


        private static final Pattern NAME_PATTERN =
                Pattern.compile(
                        "^[\\p{L}][\\p{L} .'-]{1,149}$"
                );

        private static final Pattern USERNAME_PATTERN =
                Pattern.compile(
                        "^[A-Za-z0-9._-]{4,30}$"
                );

        private static final Pattern EMAIL_PATTERN =
                Pattern.compile(
                        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
                );


        @Override
        public Patient registerPatient(
                User user,
                Patient patient
        ) throws SQLException {

            if (user == null || patient == null) {

                throw new IllegalArgumentException(
                        "Patient information is required."
                );
            }


            String fullName =
                    clean(user.getFullName());

            String username =
                    clean(user.getUsername());

            String password =
                    clean(user.getPassword());

            String phone =
                    clean(user.getPhone());

            String email =
                    clean(user.getEmail());

            String emergencyPhone =
                    clean(patient.getEmergencyContactPhone());


            if (fullName == null) {

                throw new IllegalArgumentException(
                        "Full name is required."
                );
            }


            if (!NAME_PATTERN.matcher(fullName).matches()) {

                throw new IllegalArgumentException(
                        "Full name may contain letters, spaces, apostrophes, hyphens and periods only."
                );
            }


            if (phone == null) {

                throw new IllegalArgumentException(
                        "Phone number is required."
                );
            }


            if (!isValidPhone(phone)) {

                throw new IllegalArgumentException(
                        "Enter a valid phone number (9 to 15 digits, with optional + prefix)."
                );
            }


            if (email != null
                    && !EMAIL_PATTERN.matcher(email).matches()) {

                throw new IllegalArgumentException(
                        "Enter a valid email address."
                );
            }


            if (username == null
                    || !USERNAME_PATTERN.matcher(username).matches()) {

                throw new IllegalArgumentException(
                        "Username must be 4-30 characters using letters, numbers, dot, underscore or hyphen."
                );
            }


            if (password == null
                    || password.length() < 6) {

                throw new IllegalArgumentException(
                        "Temporary password must contain at least 6 characters."
                );
            }


            if (!containsLetterAndDigit(password)) {

                throw new IllegalArgumentException(
                        "Temporary password must contain at least one letter and one number."
                );
            }


            if (patient.getDateOfBirth() != null
                    && patient.getDateOfBirth().isAfter(LocalDate.now())) {

                throw new IllegalArgumentException(
                        "Date of birth cannot be in the future."
                );
            }


            String gender =
                    clean(patient.getGender());


            if (gender != null
                    && !(gender.equalsIgnoreCase("Male")
                    || gender.equalsIgnoreCase("Female")
                    || gender.equalsIgnoreCase("Other"))) {

                throw new IllegalArgumentException(
                        "Invalid gender value."
                );
            }


            if (emergencyPhone != null
                    && !isValidPhone(emergencyPhone)) {

                throw new IllegalArgumentException(
                        "Enter a valid emergency contact phone number."
                );
            }


            if (new com.sunrisedental.dao.UserDAO.UserDAOImpl()
                    .findByUsername(username) != null) {

                throw new IllegalArgumentException(
                        "Username already exists. Please choose another username."
                );
            }


            user.setUsername(
                    username
            );

            user.setFullName(
                    fullName
            );

            user.setEmail(
                    email
            );

            user.setPhone(
                    phone
            );

            user.setPassword(
                    password
            );

            user.setRoleId(
                    6
            );

            user.setStatus(
                    "ACTIVE"
            );


            patient.setGender(
                    gender
            );

            patient.setAddress(
                    clean(patient.getAddress())
            );

            patient.setEmergencyContactName(
                    clean(patient.getEmergencyContactName())
            );

            patient.setEmergencyContactPhone(
                    emergencyPhone
            );


            return dao.registerPatient(
                    user,
                    patient
            );
        }


        private boolean isValidPhone(String value) {

            String normalized =
                    value.replaceAll(
                            "[\\s()-]",
                            ""
                    );


            if (normalized.startsWith("+")) {

                normalized =
                        normalized.substring(1);
            }


            return normalized.matches(
                    "\\d{9,15}"
            );
        }


        private boolean containsLetterAndDigit(String value) {

            boolean letter = false;
            boolean digit = false;


            for (char c : value.toCharArray()) {

                if (Character.isLetter(c)) {
                    letter = true;
                }

                if (Character.isDigit(c)) {
                    digit = true;
                }
            }


            return letter && digit;
        }


        private boolean isBlank(String value) {

            return value == null
                    || value.trim().isEmpty();
        }


        private String clean(String value) {

            return isBlank(value)
                    ? null
                    : value.trim();
        }
    }
}