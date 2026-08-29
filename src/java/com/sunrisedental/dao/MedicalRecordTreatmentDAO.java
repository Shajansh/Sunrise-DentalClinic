package com.sunrisedental.dao;

import com.sunrisedental.model.MedicalRecordTreatment;
import com.sunrisedental.pattern.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public interface MedicalRecordTreatmentDAO {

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


    class MedicalRecordTreatmentDAOImpl implements MedicalRecordTreatmentDAO {

        private MedicalRecordTreatment map(ResultSet r)
                throws SQLException {

            MedicalRecordTreatment x =
                    new MedicalRecordTreatment();

            x.setRecordTreatmentId(
                    r.getInt("record_treatment_id")
            );

            x.setMedicalRecordId(
                    r.getInt("medical_record_id")
            );

            x.setTreatmentId(
                    r.getInt("treatment_id")
            );

            x.setQuantity(
                    r.getInt("quantity")
            );

            BigDecimal unitPrice =
                    r.getBigDecimal("unit_price");

            x.setUnitPrice(
                    unitPrice
            );

            x.setTotalPrice(
                    unitPrice == null
                    ? BigDecimal.ZERO
                    : unitPrice.multiply(
                            BigDecimal.valueOf(x.getQuantity())
                    )
            );

            x.setNotes(
                    r.getString("notes")
            );

            return x;
        }


        private List<MedicalRecordTreatment> list(
                String sql,
                Object... args
        ) throws SQLException {

            List<MedicalRecordTreatment> out =
                    new ArrayList<>();

            try (
                    Connection c =
                            DatabaseConnection.getConnection();

                    PreparedStatement p =
                            c.prepareStatement(sql)
            ) {

                for (int i = 0; i < args.length; i++) {
                    p.setObject(i + 1, args[i]);
                }

                try (ResultSet r = p.executeQuery()) {

                    while (r.next()) {
                        out.add(map(r));
                    }
                }
            }

            return out;
        }


        public List<MedicalRecordTreatment> findByMedicalRecordId(int id)
                throws SQLException {

            return list(
                    "SELECT record_treatment_id,medical_record_id,treatment_id,quantity,unit_price,notes "
                    + "FROM medical_record_treatments "
                    + "WHERE medical_record_id=? "
                    + "ORDER BY record_treatment_id",
                    id
            );
        }


        public MedicalRecordTreatment findById(int id)
                throws SQLException {

            List<MedicalRecordTreatment> l =
                    list(
                            "SELECT record_treatment_id,medical_record_id,treatment_id,quantity,unit_price,notes "
                            + "FROM medical_record_treatments "
                            + "WHERE record_treatment_id=?",
                            id
                    );

            return l.isEmpty()
                    ? null
                    : l.get(0);
        }


        public boolean save(MedicalRecordTreatment x)
                throws SQLException {

            String sql =
                    "INSERT INTO medical_record_treatments"
                    + "(medical_record_id,treatment_id,quantity,unit_price,notes) "
                    + "VALUES(?,?,?,?,?)";

            try (
                    Connection c =
                            DatabaseConnection.getConnection();

                    PreparedStatement p =
                            c.prepareStatement(sql)
            ) {

                p.setInt(
                        1,
                        x.getMedicalRecordId()
                );

                p.setInt(
                        2,
                        x.getTreatmentId()
                );

                p.setInt(
                        3,
                        x.getQuantity()
                );

                p.setBigDecimal(
                        4,
                        x.getUnitPrice()
                );

                p.setString(
                        5,
                        x.getNotes()
                );

                return p.executeUpdate() > 0;
            }
        }


        public boolean update(MedicalRecordTreatment x)
                throws SQLException {

            String sql =
                    "UPDATE medical_record_treatments "
                    + "SET medical_record_id=?,treatment_id=?,quantity=?,unit_price=?,notes=? "
                    + "WHERE record_treatment_id=?";

            try (
                    Connection c =
                            DatabaseConnection.getConnection();

                    PreparedStatement p =
                            c.prepareStatement(sql)
            ) {

                p.setInt(
                        1,
                        x.getMedicalRecordId()
                );

                p.setInt(
                        2,
                        x.getTreatmentId()
                );

                p.setInt(
                        3,
                        x.getQuantity()
                );

                p.setBigDecimal(
                        4,
                        x.getUnitPrice()
                );

                p.setString(
                        5,
                        x.getNotes()
                );

                p.setInt(
                        6,
                        x.getRecordTreatmentId()
                );

                return p.executeUpdate() > 0;
            }
        }


        public boolean delete(int id)
                throws SQLException {

            try (
                    Connection c =
                            DatabaseConnection.getConnection();

                    PreparedStatement p =
                            c.prepareStatement(
                                    "DELETE FROM medical_record_treatments "
                                    + "WHERE record_treatment_id=?"
                            )
            ) {

                p.setInt(
                        1,
                        id
                );

                return p.executeUpdate() > 0;
            }
        }
    }
}