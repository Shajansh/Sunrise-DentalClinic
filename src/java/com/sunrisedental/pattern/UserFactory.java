/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sunrisedental.pattern;

import com.sunrisedental.model.User;

/**
 * Factory Pattern
 *
 * Creates the appropriate role handler for a logged-in user.
 *
 * Role IDs:
 * 1 - ADMIN
 * 2 - RECEPTIONIST
 * 3 - DOCTOR
 * 4 - MEDICAL ASSISTANT
 * 5 - CASHIER
 * 6 - PATIENT
 */
public final class UserFactory {

    private UserFactory() {
        // Prevent direct object creation.
    }

    /**
     * Creates a role-specific UserRole object.
     *
     * @param user authenticated user
     * @return appropriate UserRole implementation
     */
    public static UserRole createUser(User user) {

        if (user == null) {
            throw new IllegalArgumentException(
                    "User cannot be null."
            );
        }

        switch (user.getRoleId()) {

            case 1:
                return new AdminUser(user);

            case 2:
                return new ReceptionistUser(user);

            case 3:
                return new DoctorUser(user);

            case 4:
                return new MedicalAssistantUser(user);

            case 5:
                return new CashierUser(user);

            case 6:
                return new PatientUser(user);

            default:
                throw new IllegalArgumentException(
                        "Unknown role ID: "
                        + user.getRoleId()
                );
        }
    }


    // =========================================================
    // COMMON ROLE INTERFACE
    // =========================================================

    public interface UserRole {

        User getUser();

        String getRoleName();

        String getDashboardPath();
    }


    // =========================================================
    // ADMIN
    // =========================================================

    private static class AdminUser
            implements UserRole {

        private final User user;

        AdminUser(User user) {
            this.user = user;
        }

        @Override
        public User getUser() {
            return user;
        }

        @Override
        public String getRoleName() {
            return "ADMIN";
        }

        @Override
        public String getDashboardPath() {
            return "/admin/dashboard";
        }
    }


    // =========================================================
    // RECEPTIONIST
    // =========================================================

    private static class ReceptionistUser
            implements UserRole {

        private final User user;

        ReceptionistUser(User user) {
            this.user = user;
        }

        @Override
        public User getUser() {
            return user;
        }

        @Override
        public String getRoleName() {
            return "RECEPTIONIST";
        }

        @Override
        public String getDashboardPath() {
            return "/receptionist/dashboard";
        }
    }


    // =========================================================
    // DOCTOR
    // =========================================================

    private static class DoctorUser
            implements UserRole {

        private final User user;

        DoctorUser(User user) {
            this.user = user;
        }

        @Override
        public User getUser() {
            return user;
        }

        @Override
        public String getRoleName() {
            return "DOCTOR";
        }

        @Override
        public String getDashboardPath() {
            return "/doctor/dashboard";
        }
    }


    // =========================================================
    // MEDICAL ASSISTANT
    // =========================================================

    private static class MedicalAssistantUser
            implements UserRole {

        private final User user;

        MedicalAssistantUser(User user) {
            this.user = user;
        }

        @Override
        public User getUser() {
            return user;
        }

        @Override
        public String getRoleName() {
            return "MEDICAL_ASSISTANT";
        }

        @Override
        public String getDashboardPath() {
            return "/medical-assistant/dashboard";
        }
    }


    // =========================================================
    // CASHIER
    // =========================================================

    private static class CashierUser
            implements UserRole {

        private final User user;

        CashierUser(User user) {
            this.user = user;
        }

        @Override
        public User getUser() {
            return user;
        }

        @Override
        public String getRoleName() {
            return "CASHIER";
        }

        @Override
        public String getDashboardPath() {
            return "/cashier/dashboard";
        }
    }


    // =========================================================
    // PATIENT
    // =========================================================

    private static class PatientUser
            implements UserRole {

        private final User user;

        PatientUser(User user) {
            this.user = user;
        }

        @Override
        public User getUser() {
            return user;
        }

        @Override
        public String getRoleName() {
            return "PATIENT";
        }

        @Override
        public String getDashboardPath() {
            return "/patient/dashboard";
        }
    }
}