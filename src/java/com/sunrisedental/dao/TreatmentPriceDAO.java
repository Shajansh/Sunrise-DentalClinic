package com.sunrisedental.dao;

import com.sunrisedental.model.TreatmentPrice;
import com.sunrisedental.pattern.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public interface TreatmentPriceDAO {

    List<TreatmentPrice> findAll()
            throws SQLException;

    List<TreatmentPrice> findByTreatmentId(
            int treatmentId)
            throws SQLException;

    TreatmentPrice findActivePrice(
            int treatmentId,
            LocalDate date)
            throws SQLException;

    boolean save(TreatmentPrice price)
            throws SQLException;

    boolean update(TreatmentPrice price)
            throws SQLException;

    boolean closePrice(
            int priceId,
            LocalDate effectiveTo)
            throws SQLException;


    // =========================================================
    // IMPLEMENTATION
    // =========================================================

    class TreatmentPriceDAOImpl
            implements TreatmentPriceDAO {

        private TreatmentPrice map(
                ResultSet r)
                throws SQLException {

            TreatmentPrice x =
                    new TreatmentPrice();

            x.setPriceId(
                    r.getInt("price_id")
            );

            x.setTreatmentId(
                    r.getInt("treatment_id")
            );

            x.setPrice(
                    r.getBigDecimal("price")
            );

            java.sql.Date a =
                    r.getDate("effective_from");

            java.sql.Date b =
                    r.getDate("effective_to");

            if (a != null) {

                x.setEffectiveFrom(
                        a.toLocalDate()
                );
            }

            if (b != null) {

                x.setEffectiveTo(
                        b.toLocalDate()
                );
            }

            x.setStatus(
                    r.getString("status")
            );

            return x;
        }


        private List<TreatmentPrice> list(
                String sql,
                Object... parameters)
                throws SQLException {

            List<TreatmentPrice> list =
                    new ArrayList<>();

            try (
                Connection c =
                        DatabaseConnection.getConnection();

                PreparedStatement p =
                        c.prepareStatement(sql)
            ) {

                for (int i = 0;
                     i < parameters.length;
                     i++) {

                    p.setObject(
                            i + 1,
                            parameters[i]
                    );
                }

                try (ResultSet r =
                             p.executeQuery()) {

                    while (r.next()) {

                        list.add(
                                map(r)
                        );
                    }
                }
            }

            return list;
        }


        @Override
        public List<TreatmentPrice> findAll()
                throws SQLException {

            return list(
                    "SELECT * FROM treatment_prices " +
                    "ORDER BY treatment_id," +
                    "effective_from DESC"
            );
        }


        @Override
        public List<TreatmentPrice>
                findByTreatmentId(int id)
                throws SQLException {

            return list(
                    "SELECT * FROM treatment_prices " +
                    "WHERE treatment_id=? " +
                    "ORDER BY effective_from DESC",
                    id
            );
        }


        @Override
        public TreatmentPrice findActivePrice(
                int id,
                LocalDate date)
                throws SQLException {

            List<TreatmentPrice> list =
                    list(
                        "SELECT * FROM treatment_prices " +
                        "WHERE treatment_id=? " +
                        "AND status='ACTIVE' " +
                        "AND effective_from<=? " +
                        "AND (" +
                        "effective_to IS NULL " +
                        "OR effective_to>=?" +
                        ") " +
                        "ORDER BY effective_from DESC " +
                        "LIMIT 1",

                        id,

                        java.sql.Date.valueOf(
                                date
                        ),

                        java.sql.Date.valueOf(
                                date
                        )
                    );

            return list.isEmpty()
                    ? null
                    : list.get(0);
        }


        @Override
        public boolean save(
                TreatmentPrice x)
                throws SQLException {

            String sql =
                    "INSERT INTO treatment_prices(" +
                    "treatment_id," +
                    "price," +
                    "effective_from," +
                    "effective_to," +
                    "status" +
                    ") VALUES(?,?,?,?,?)";

            try (
                Connection c =
                        DatabaseConnection.getConnection();

                PreparedStatement p =
                        c.prepareStatement(sql)
            ) {

                p.setInt(
                        1,
                        x.getTreatmentId()
                );

                p.setBigDecimal(
                        2,
                        x.getPrice()
                );

                p.setDate(
                        3,
                        java.sql.Date.valueOf(
                                x.getEffectiveFrom()
                        )
                );

                if (x.getEffectiveTo() != null) {

                    p.setDate(
                            4,
                            java.sql.Date.valueOf(
                                    x.getEffectiveTo()
                            )
                    );

                } else {

                    p.setNull(
                            4,
                            Types.DATE
                    );
                }

                p.setString(
                        5,
                        x.getStatus()
                );

                return p.executeUpdate() > 0;
            }
        }


        @Override
        public boolean update(
                TreatmentPrice x)
                throws SQLException {

            String sql =
                    "UPDATE treatment_prices SET " +
                    "treatment_id=?," +
                    "price=?," +
                    "effective_from=?," +
                    "effective_to=?," +
                    "status=? " +
                    "WHERE price_id=?";

            try (
                Connection c =
                        DatabaseConnection.getConnection();

                PreparedStatement p =
                        c.prepareStatement(sql)
            ) {

                p.setInt(
                        1,
                        x.getTreatmentId()
                );

                p.setBigDecimal(
                        2,
                        x.getPrice()
                );

                p.setDate(
                        3,
                        java.sql.Date.valueOf(
                                x.getEffectiveFrom()
                        )
                );

                if (x.getEffectiveTo() != null) {

                    p.setDate(
                            4,
                            java.sql.Date.valueOf(
                                    x.getEffectiveTo()
                            )
                    );

                } else {

                    p.setNull(
                            4,
                            Types.DATE
                    );
                }

                p.setString(
                        5,
                        x.getStatus()
                );

                p.setInt(
                        6,
                        x.getPriceId()
                );

                return p.executeUpdate() > 0;
            }
        }


        @Override
        public boolean closePrice(
                int id,
                LocalDate date)
                throws SQLException {

            String sql =
                    "UPDATE treatment_prices " +
                    "SET effective_to=?," +
                    "status='INACTIVE' " +
                    "WHERE price_id=?";

            try (
                Connection c =
                        DatabaseConnection.getConnection();

                PreparedStatement p =
                        c.prepareStatement(sql)
            ) {

                p.setDate(
                        1,
                        java.sql.Date.valueOf(
                                date
                        )
                );

                p.setInt(
                        2,
                        id
                );

                return p.executeUpdate() > 0;
            }
        }
    }
}