package com.sunrisedental.service;

import com.sunrisedental.dao.StaffDAO;
import com.sunrisedental.model.Staff;

import java.sql.SQLException;
import java.util.List;

public interface StaffService {

    List<Staff> findAll() throws SQLException;

    Staff findById(int staffId) throws SQLException;

    Staff findByUserId(int userId) throws SQLException;

    List<Staff> findByDepartment(String department)
            throws SQLException;

    boolean save(Staff staff) throws SQLException;

    boolean update(Staff staff) throws SQLException;


    // =========================================================
    // IMPLEMENTATION
    // =========================================================

    class StaffServiceImpl implements StaffService {

        private final StaffDAO.StaffDAOImpl staffDAO;


        // =====================================================
        // CONSTRUCTOR
        // =====================================================

        public StaffServiceImpl() {

            this.staffDAO =
                    new StaffDAO.StaffDAOImpl();
        }


        // =====================================================
        // FIND ALL STAFF
        // =====================================================

        @Override
        public List<Staff> findAll()
                throws SQLException {

            return staffDAO.findAll();
        }


        // =====================================================
        // FIND STAFF BY ID
        // =====================================================

        @Override
        public Staff findById(int staffId)
                throws SQLException {

            return staffDAO.findById(
                    staffId
            );
        }


        // =====================================================
        // FIND STAFF BY USER ID
        // =====================================================

        @Override
        public Staff findByUserId(int userId)
                throws SQLException {

            return staffDAO.findByUserId(
                    userId
            );
        }


        // =====================================================
        // FIND STAFF BY DEPARTMENT
        // =====================================================

        @Override
        public List<Staff> findByDepartment(
                String department
        ) throws SQLException {

            return staffDAO.findByDepartment(
                    department
            );
        }


        // =====================================================
        // SAVE STAFF
        // =====================================================

        @Override
        public boolean save(Staff staff)
                throws SQLException {

            if (staff == null) {
                return false;
            }

            return staffDAO.save(
                    staff
            );
        }


        // =====================================================
        // UPDATE STAFF
        // =====================================================

        @Override
        public boolean update(Staff staff)
                throws SQLException {

            if (staff == null) {
                return false;
            }

            return staffDAO.update(
                    staff
            );
        }
    }
}