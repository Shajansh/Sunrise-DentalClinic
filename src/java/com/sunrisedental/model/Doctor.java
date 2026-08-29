/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package com.sunrisedental.model;

import java.time.LocalDateTime;

public class Doctor {

    private int doctorId;
    private int userId;

    private String doctorNumber;
    private String specialization;
    private String qualification;

    private int experienceYears;

    private String status;

    private LocalDateTime createdAt;

    // ============================================
    // CONSTRUCTORS
    // ============================================

    public Doctor() {
    }

    public Doctor(
            int userId,
            String doctorNumber,
            String specialization,
            String qualification,
            int experienceYears
    ) {
        this.userId = userId;
        this.doctorNumber = doctorNumber;
        this.specialization = specialization;
        this.qualification = qualification;
        this.experienceYears = experienceYears;
        this.status = "ACTIVE";
    }


    // ============================================
    // GETTERS AND SETTERS
    // ============================================

    public int getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
    }


    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }


    public String getDoctorNumber() {
        return doctorNumber;
    }

    public void setDoctorNumber(String doctorNumber) {
        this.doctorNumber = doctorNumber;
    }


    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }


    public String getQualification() {
        return qualification;
    }

    public void setQualification(String qualification) {
        this.qualification = qualification;
    }


    public int getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(int experienceYears) {
        this.experienceYears = experienceYears;
    }


    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }


    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }


    // ============================================
    // TO STRING
    // ============================================

    @Override
    public String toString() {

        return "Doctor{" +
                "doctorId=" + doctorId +
                ", userId=" + userId +
                ", doctorNumber='" + doctorNumber + '\'' +
                ", specialization='" + specialization + '\'' +
                ", qualification='" + qualification + '\'' +
                ", experienceYears=" + experienceYears +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}

