package com.sunrisedental.dao;

import com.sunrisedental.model.Role;
import com.sunrisedental.pattern.DatabaseConnection;

import java.sql.*;
import java.util.*;
import java.sql.SQLException;
import java.util.List;

public interface RoleDAO {

    List<Role> findAll() throws SQLException;

    Role findById(int roleId) throws SQLException;

    Role findByName(String roleName) throws SQLException;

    boolean save(Role role) throws SQLException;

    boolean update(Role role) throws SQLException;


    // =====================================================
    // IMPLEMENTATION
    // =====================================================

    class RoleDAOImpl implements RoleDAO {

        private Role map(ResultSet r) throws SQLException {

            Role x = new Role();

            x.setRoleId(
                    r.getInt("role_id")
            );

            x.setRoleName(
                    r.getString("role_name")
            );

            x.setDescription(
                    r.getString("description")
            );

            return x;
        }


        public List<Role> findAll() throws SQLException {

            List<Role> l =
                    new ArrayList<>();

            try (
                    Connection c =
                            DatabaseConnection.getConnection();

                    PreparedStatement p =
                            c.prepareStatement(
                                    "SELECT role_id,role_name,description "
                                    + "FROM roles "
                                    + "ORDER BY role_id"
                            );

                    ResultSet r =
                            p.executeQuery()
            ) {

                while (r.next()) {
                    l.add(
                            map(r)
                    );
                }
            }

            return l;
        }


        public Role findById(int id)
                throws SQLException {

            return one(
                    "SELECT role_id,role_name,description "
                    + "FROM roles "
                    + "WHERE role_id=?",
                    id
            );
        }


        public Role findByName(String n)
                throws SQLException {

            try (
                    Connection c =
                            DatabaseConnection.getConnection();

                    PreparedStatement p =
                            c.prepareStatement(
                                    "SELECT role_id,role_name,description "
                                    + "FROM roles "
                                    + "WHERE role_name=?"
                            )
            ) {

                p.setString(
                        1,
                        n
                );

                try (
                        ResultSet r =
                                p.executeQuery()
                ) {

                    return r.next()
                            ? map(r)
                            : null;
                }
            }
        }


        private Role one(
                String sql,
                int id
        ) throws SQLException {

            try (
                    Connection c =
                            DatabaseConnection.getConnection();

                    PreparedStatement p =
                            c.prepareStatement(sql)
            ) {

                p.setInt(
                        1,
                        id
                );

                try (
                        ResultSet r =
                                p.executeQuery()
                ) {

                    return r.next()
                            ? map(r)
                            : null;
                }
            }
        }


        public boolean save(Role x)
                throws SQLException {

            try (
                    Connection c =
                            DatabaseConnection.getConnection();

                    PreparedStatement p =
                            c.prepareStatement(
                                    "INSERT INTO roles"
                                    + "(role_name,description) "
                                    + "VALUES(?,?)"
                            )
            ) {

                p.setString(
                        1,
                        x.getRoleName()
                );

                p.setString(
                        2,
                        x.getDescription()
                );

                return p.executeUpdate() > 0;
            }
        }


        public boolean update(Role x)
                throws SQLException {

            try (
                    Connection c =
                            DatabaseConnection.getConnection();

                    PreparedStatement p =
                            c.prepareStatement(
                                    "UPDATE roles "
                                    + "SET role_name=?,description=? "
                                    + "WHERE role_id=?"
                            )
            ) {

                p.setString(
                        1,
                        x.getRoleName()
                );

                p.setString(
                        2,
                        x.getDescription()
                );

                p.setInt(
                        3,
                        x.getRoleId()
                );

                return p.executeUpdate() > 0;
            }
        }
    }
}