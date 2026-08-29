package com.sunrisedental.service;

import com.sunrisedental.dao.BillItemDAO;
import com.sunrisedental.model.BillItem;

import java.sql.SQLException;
import java.util.List;

public interface BillItemService {

    List<BillItem> findByBillId(int billId) throws SQLException;

    BillItem findById(int billItemId) throws SQLException;

    boolean save(BillItem item) throws SQLException;

    boolean update(BillItem item) throws SQLException;

    boolean delete(int billItemId) throws SQLException;


    // =========================================================
    // IMPLEMENTATION
    // =========================================================

    class BillItemServiceImpl implements BillItemService {

        private final BillItemDAO.BillItemDAOImpl dao;


        public BillItemServiceImpl() {
            this.dao = new BillItemDAO.BillItemDAOImpl();
        }


        @Override
        public List<BillItem> findByBillId(int billId) throws SQLException {
            return dao.findByBillId(billId);
        }


        @Override
        public BillItem findById(int billItemId) throws SQLException {
            return dao.findById(billItemId);
        }


        @Override
        public boolean save(BillItem item) throws SQLException {
            return dao.save(item);
        }


        @Override
        public boolean update(BillItem item) throws SQLException {
            return dao.update(item);
        }


        @Override
        public boolean delete(int billItemId) throws SQLException {
            return dao.delete(billItemId);
        }
    }
}