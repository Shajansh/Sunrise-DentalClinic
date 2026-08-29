package com.sunrisedental.service;

import com.sunrisedental.dao.RoleDAO;
import com.sunrisedental.model.Role;

import java.sql.SQLException;
import java.util.List;

public interface RoleService {

    List<Role> findAll() throws SQLException;

    Role findById(int roleId) throws SQLException;

    Role findByName(String roleName) throws SQLException;

    boolean save(Role role) throws SQLException;

    boolean update(Role role) throws SQLException;


    // =========================================================
    // IMPLEMENTATION
    // =========================================================

    class RoleServiceImpl implements RoleService {

        private final RoleDAO.RoleDAOImpl dao;


        public RoleServiceImpl() {

            this.dao =
                    new RoleDAO.RoleDAOImpl();
        }


        @Override
        public List<Role> findAll() throws SQLException {

            return dao.findAll();
        }


        @Override
        public Role findById(int roleId) throws SQLException {

            return dao.findById(
                    roleId
            );
        }


        @Override
        public Role findByName(String roleName) throws SQLException {

            return dao.findByName(
                    roleName
            );
        }


        @Override
        public boolean save(Role role) throws SQLException {

            return dao.save(
                    role
            );
        }


        @Override
        public boolean update(Role role) throws SQLException {

            return dao.update(
                    role
            );
        }
    }
}