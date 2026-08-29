package com.sunrisedental.service;

import com.sunrisedental.dao.TreatmentPriceDAO;
import com.sunrisedental.model.TreatmentPrice;

import java.sql.SQLException;
import java.util.List;
import java.time.LocalDate;

public interface TreatmentPriceService {

    List<TreatmentPrice> findAll() throws SQLException;

    List<TreatmentPrice> findByTreatmentId(int treatmentId) throws SQLException;

    TreatmentPrice findActivePrice(int treatmentId, LocalDate date) throws SQLException;

    boolean save(TreatmentPrice price) throws SQLException;

    boolean update(TreatmentPrice price) throws SQLException;

    boolean closePrice(int priceId, LocalDate effectiveTo) throws SQLException;


    // =========================================================
    // IMPLEMENTATION
    // =========================================================

    class TreatmentPriceServiceImpl implements TreatmentPriceService {

        private final TreatmentPriceDAO.TreatmentPriceDAOImpl dao;


        public TreatmentPriceServiceImpl() {

            this.dao =
                    new TreatmentPriceDAO.TreatmentPriceDAOImpl();
        }


        @Override
        public List<TreatmentPrice> findAll() throws SQLException {

            return dao.findAll();
        }


        @Override
        public List<TreatmentPrice> findByTreatmentId(int treatmentId)
                throws SQLException {

            return dao.findByTreatmentId(
                    treatmentId
            );
        }


        @Override
        public TreatmentPrice findActivePrice(
                int treatmentId,
                LocalDate date
        ) throws SQLException {

            return dao.findActivePrice(
                    treatmentId,
                    date
            );
        }


        @Override
        public boolean save(TreatmentPrice price) throws SQLException {

            return dao.save(
                    price
            );
        }


        @Override
        public boolean update(TreatmentPrice price) throws SQLException {

            return dao.update(
                    price
            );
        }


        @Override
        public boolean closePrice(
                int priceId,
                LocalDate effectiveTo
        ) throws SQLException {

            return dao.closePrice(
                    priceId,
                    effectiveTo
            );
        }
    }
}