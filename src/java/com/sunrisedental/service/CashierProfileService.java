package com.sunrisedental.service;

import com.sunrisedental.dao.StaffDAO;
import com.sunrisedental.dao.UserDAO;
import com.sunrisedental.model.Staff;
import com.sunrisedental.model.User;

import java.sql.SQLException;

/**
 * Keeps cashier account data consistent with the staff table.
 * Legacy seed data contains a CASHIER user without a staff row; payments
 * require payments.cashier_id -> staff.staff_id, so this service repairs that
 * legacy profile safely the first time the cashier portal is used.
 */
public class CashierProfileService {

    private final StaffDAO staffDAO = new StaffDAO.StaffDAOImpl();
    private final UserDAO userDAO = new UserDAO.UserDAOImpl();

    public Staff resolveOrCreateCashierStaff(int userId) throws SQLException {
        if (userId <= 0) {
            return null;
        }

        Staff existing = staffDAO.findByUserId(userId);
        if (existing != null) {
            return existing;
        }

        User user = userDAO.findById(userId);
        if (user == null || user.getRoleId() != 5) {
            return null;
        }

        Staff staff = new Staff();
        staff.setUserId(userId);
        staff.setEmployeeNumber(String.format("CASH%03d", userId));
        staff.setSpecialization("Billing and Payments");
        staff.setDepartment("Accounts");
        staff.setQualification("Cashier");
        staff.setStatus("ACTIVE");

        try {
            staffDAO.save(staff);
        } catch (SQLException ex) {
            // Another request may have created it at the same time.
            Staff concurrent = staffDAO.findByUserId(userId);
            if (concurrent != null) {
                return concurrent;
            }
            throw ex;
        }

        return staffDAO.findByUserId(userId);
    }
}
