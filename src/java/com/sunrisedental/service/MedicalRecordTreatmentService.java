package com.sunrisedental.service;

import com.sunrisedental.dao.MedicalRecordTreatmentDAO;
import com.sunrisedental.model.MedicalRecordTreatment;

import java.sql.SQLException;
import java.util.List;

public interface MedicalRecordTreatmentService {

    List<MedicalRecordTreatment> findByMedicalRecordId(int medicalRecordId)
            throws SQLException;

    MedicalRecordTreatment findById(int recordTreatmentId)
            throws SQLException;

    boolean save(MedicalRecordTreatment item)
            throws SQLException;

    boolean update(MedicalRecordTreatment item)
            throws SQLException;

    boolean delete(int recordTreatmentId)
            throws SQLException;


    // =========================================================
    // IMPLEMENTATION
    // =========================================================

    class MedicalRecordTreatmentServiceImpl
            implements MedicalRecordTreatmentService {

        private final MedicalRecordTreatmentDAO.MedicalRecordTreatmentDAOImpl dao;


        public MedicalRecordTreatmentServiceImpl() {

            this.dao =
                    new MedicalRecordTreatmentDAO.MedicalRecordTreatmentDAOImpl();
        }


        @Override
        public List<MedicalRecordTreatment> findByMedicalRecordId(
                int medicalRecordId
        ) throws SQLException {

            return dao.findByMedicalRecordId(
                    medicalRecordId
            );
        }


        @Override
        public MedicalRecordTreatment findById(
                int recordTreatmentId
        ) throws SQLException {

            return dao.findById(
                    recordTreatmentId
            );
        }


        @Override
        public boolean save(
                MedicalRecordTreatment item
        ) throws SQLException {

            return dao.save(
                    item
            );
        }


        @Override
        public boolean update(
                MedicalRecordTreatment item
        ) throws SQLException {

            return dao.update(
                    item
            );
        }


        @Override
        public boolean delete(
                int recordTreatmentId
        ) throws SQLException {

            return dao.delete(
                    recordTreatmentId
            );
        }
    }
}