package com.sunrisedental.dao;

import com.sunrisedental.model.BillingReadyRecord;
import com.sunrisedental.pattern.DatabaseConnection;

import java.sql.*;
import java.util.*;

public class BillingQueueDAO {

    public List<BillingReadyRecord> findReadyForBilling() throws SQLException {

        String sql =
                "SELECT mr.medical_record_id,mr.patient_id,p.patient_number,pu.full_name AS patient_name,"
                + "mr.appointment_id,du.full_name AS doctor_name,mr.diagnosis,mr.updated_at,"
                + "COUNT(mrt.record_treatment_id) AS treatment_count,"
                + "COALESCE(SUM(mrt.quantity*mrt.unit_price),0) AS estimated_total "
                + "FROM medical_records mr "
                + "JOIN patients p ON p.patient_id=mr.patient_id "
                + "JOIN users pu ON pu.user_id=p.user_id "
                + "JOIN staff ds ON ds.staff_id=mr.doctor_id "
                + "JOIN users du ON du.user_id=ds.user_id "
                + "JOIN medical_record_treatments mrt ON mrt.medical_record_id=mr.medical_record_id "
                + "WHERE mr.approval_status='APPROVED' "
                + "AND NOT EXISTS (SELECT 1 FROM bills b WHERE b.medical_record_id=mr.medical_record_id) "
                + "GROUP BY mr.medical_record_id,mr.patient_id,p.patient_number,pu.full_name,"
                + "mr.appointment_id,du.full_name,mr.diagnosis,mr.updated_at "
                + "ORDER BY mr.updated_at ASC";


        List<BillingReadyRecord> out =
                new ArrayList<>();


        try (
                Connection c =
                        DatabaseConnection.getConnection();

                PreparedStatement ps =
                        c.prepareStatement(sql);

                ResultSet rs =
                        ps.executeQuery()
        ) {

            while (rs.next()) {

                BillingReadyRecord x =
                        new BillingReadyRecord();


                x.setMedicalRecordId(
                        rs.getInt("medical_record_id")
                );

                x.setPatientId(
                        rs.getInt("patient_id")
                );

                x.setPatientNumber(
                        rs.getString("patient_number")
                );

                x.setPatientName(
                        rs.getString("patient_name")
                );

                x.setAppointmentId(
                        rs.getInt("appointment_id")
                );

                x.setDoctorName(
                        rs.getString("doctor_name")
                );

                x.setDiagnosis(
                        rs.getString("diagnosis")
                );

                x.setTreatmentCount(
                        rs.getInt("treatment_count")
                );

                x.setEstimatedTotal(
                        rs.getBigDecimal("estimated_total")
                );


                Timestamp t =
                        rs.getTimestamp("updated_at");

                if (t != null) {
                    x.setApprovedAt(
                            t.toLocalDateTime()
                    );
                }


                out.add(x);
            }
        }


        return out;
    }
}