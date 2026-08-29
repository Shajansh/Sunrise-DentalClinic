package com.sunrisedental.service;

import com.sunrisedental.dao.TreatmentDAO;
import com.sunrisedental.model.Treatment;

import java.sql.SQLException;
import java.util.List;

public interface TreatmentService {

    List<Treatment> findAll()
            throws SQLException;

    Treatment findById(int treatmentId)
            throws SQLException;

    boolean save(Treatment treatment)
            throws SQLException;

    boolean update(Treatment treatment)
            throws SQLException;

    boolean updateStatus(
            int treatmentId,
            String status)
            throws SQLException;


    class TreatmentServiceImpl
            implements TreatmentService {

        private final TreatmentDAO.TreatmentDAOImpl dao;


        public TreatmentServiceImpl() {

            this.dao =
                    new TreatmentDAO.TreatmentDAOImpl();
        }


        @Override
        public List<Treatment> findAll()
                throws SQLException {

            return dao.findAll();
        }


        @Override
        public Treatment findById(int treatmentId)
                throws SQLException {

            return dao.findById(
                    treatmentId
            );
        }


        @Override
        public boolean save(Treatment treatment)
                throws SQLException {

            return dao.save(
                    treatment
            );
        }


        @Override
        public boolean update(Treatment treatment)
                throws SQLException {

            return dao.update(
                    treatment
            );
        }


        @Override
        public boolean updateStatus(
                int treatmentId,
                String status)
                throws SQLException {

            return dao.updateStatus(
                    treatmentId,
                    status
            );
        }
    }
}