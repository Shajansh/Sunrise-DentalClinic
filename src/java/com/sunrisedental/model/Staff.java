package com.sunrisedental.model;

import java.time.LocalDateTime;

public class Staff {

    private int staffId;
    private int userId;

    private String employeeNumber;
    private String specialization;
    private String department;
    private String qualification;
    private String status;

    private LocalDateTime createdAt;

    private User user;


    // =========================================================
    // CONSTRUCTORS
    // =========================================================

    public Staff() {
    }


    public Staff(
            int staffId,
            int userId,
            String employeeNumber,
            String specialization,
            String department,
            String qualification,
            String status,
            LocalDateTime createdAt
    ) {

        this.staffId = staffId;
        this.userId = userId;
        this.employeeNumber = employeeNumber;
        this.specialization = specialization;
        this.department = department;
        this.qualification = qualification;
        this.status = status;
        this.createdAt = createdAt;
    }


    // =========================================================
    // STAFF ID
    // =========================================================

    public int getStaffId() {
        return staffId;
    }

    public void setStaffId(int staffId) {
        this.staffId = staffId;
    }


    // =========================================================
    // USER ID
    // =========================================================

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }


    // =========================================================
    // EMPLOYEE NUMBER
    // =========================================================

    public String getEmployeeNumber() {
        return employeeNumber;
    }

    public void setEmployeeNumber(String employeeNumber) {
        this.employeeNumber = employeeNumber;
    }


    // =========================================================
    // SPECIALIZATION
    // =========================================================

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }


    // =========================================================
    // DEPARTMENT
    // =========================================================

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }


    // =========================================================
    // QUALIFICATION
    // =========================================================

    public String getQualification() {
        return qualification;
    }

    public void setQualification(String qualification) {
        this.qualification = qualification;
    }


    // =========================================================
    // STATUS
    // =========================================================

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }


    // =========================================================
    // CREATED AT
    // =========================================================

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }


    // =========================================================
    // USER
    // =========================================================

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }


    // =========================================================
    // TO STRING
    // =========================================================

    @Override
    public String toString() {

        return "Staff{" +
                "staffId=" + staffId +
                ", userId=" + userId +
                ", employeeNumber='" + employeeNumber + '\'' +
                ", specialization='" + specialization + '\'' +
                ", department='" + department + '\'' +
                ", qualification='" + qualification + '\'' +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}