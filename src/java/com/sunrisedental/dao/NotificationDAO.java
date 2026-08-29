package com.sunrisedental.dao;

import com.sunrisedental.model.Notification;
import com.sunrisedental.pattern.DatabaseConnection;

import java.sql.*;
import java.util.*;

public class NotificationDAO {

    private boolean hasColumn(Connection c, String columnName)
            throws SQLException {

        String sql =
                "SELECT COUNT(*) FROM information_schema.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() "
                + "AND TABLE_NAME='notifications' "
                + "AND COLUMN_NAME=?";

        try (
                PreparedStatement p =
                        c.prepareStatement(sql)
        ) {

            p.setString(
                    1,
                    columnName
            );

            try (
                    ResultSet r =
                            p.executeQuery()
            ) {

                return r.next()
                        && r.getInt(1) > 0;
            }
        }
    }


    private Integer resolvePatientId(Connection c, int userId)
            throws SQLException {

        try (
                PreparedStatement p =
                        c.prepareStatement(
                                "SELECT patient_id "
                                + "FROM patients "
                                + "WHERE user_id=? "
                                + "LIMIT 1"
                        )
        ) {

            p.setInt(
                    1,
                    userId
            );

            try (
                    ResultSet r =
                            p.executeQuery()
            ) {

                return r.next()
                        ? r.getInt("patient_id")
                        : null;
            }
        }
    }


    public void createForUser(
            int userId,
            String title,
            String message,
            String type
    ) throws SQLException {

        try (
                Connection c =
                        DatabaseConnection.getConnection()
        ) {

            boolean userBased =
                    hasColumn(c, "user_id");

            boolean hasType =
                    hasColumn(c, "type");

            boolean hasIsRead =
                    hasColumn(c, "is_read");


            if (userBased) {

                String sql;

                if (hasType && hasIsRead) {

                    sql =
                            "INSERT INTO notifications"
                            + "(user_id,title,message,type,is_read) "
                            + "VALUES(?,?,?,?,0)";

                } else {

                    // Mixed transitional schema.
                    sql =
                            "INSERT INTO notifications"
                            + "(user_id,title,message) "
                            + "VALUES(?,?,?)";
                }


                try (
                        PreparedStatement p =
                                c.prepareStatement(sql)
                ) {

                    p.setInt(
                            1,
                            userId
                    );

                    p.setString(
                            2,
                            title
                    );

                    p.setString(
                            3,
                            message
                    );

                    if (hasType && hasIsRead) {
                        p.setString(
                                4,
                                type
                        );
                    }

                    p.executeUpdate();
                }

                return;
            }


            // Legacy schema: notification belongs to a patient row.
            Integer patientId =
                    resolvePatientId(c, userId);

            if (patientId == null) {
                throw new SQLException(
                        "No patient profile exists for user_id="
                        + userId
                );
            }


            boolean legacyType =
                    hasColumn(c, "notification_type");

            boolean legacyStatus =
                    hasColumn(c, "status");

            String sql;


            if (legacyType && legacyStatus) {

                sql =
                        "INSERT INTO notifications"
                        + "(patient_id,title,message,notification_type,status) "
                        + "VALUES(?,?,?,?, 'NEW')";

            } else {

                sql =
                        "INSERT INTO notifications"
                        + "(patient_id,title,message) "
                        + "VALUES(?,?,?)";
            }


            try (
                    PreparedStatement p =
                            c.prepareStatement(sql)
            ) {

                p.setInt(
                        1,
                        patientId
                );

                p.setString(
                        2,
                        title
                );

                p.setString(
                        3,
                        message
                );

                if (legacyType && legacyStatus) {
                    p.setString(
                            4,
                            type
                    );
                }

                p.executeUpdate();
            }
        }
    }


    public List<Notification> findByUserId(int userId)
            throws SQLException {

        return findRecentByUserId(
                userId,
                Integer.MAX_VALUE
        );
    }


    public void markRead(
            int notificationId,
            int userId
    ) throws SQLException {

        try (
                Connection c =
                        DatabaseConnection.getConnection()
        ) {

            if (hasColumn(c, "user_id")) {

                try (
                        PreparedStatement p =
                                c.prepareStatement(
                                        "UPDATE notifications "
                                        + "SET is_read=1 "
                                        + "WHERE notification_id=? "
                                        + "AND user_id=?"
                                )
                ) {

                    p.setInt(
                            1,
                            notificationId
                    );

                    p.setInt(
                            2,
                            userId
                    );

                    p.executeUpdate();
                }

            } else {

                Integer patientId =
                        resolvePatientId(c, userId);

                if (patientId == null) {
                    return;
                }


                try (
                        PreparedStatement p =
                                c.prepareStatement(
                                        "UPDATE notifications "
                                        + "SET status='READ', "
                                        + "read_at=CURRENT_TIMESTAMP "
                                        + "WHERE notification_id=? "
                                        + "AND patient_id=?"
                                )
                ) {

                    p.setInt(
                            1,
                            notificationId
                    );

                    p.setInt(
                            2,
                            patientId
                    );

                    p.executeUpdate();
                }
            }
        }
    }


    public int countUnread(int userId)
            throws SQLException {

        try (
                Connection c =
                        DatabaseConnection.getConnection()
        ) {

            if (hasColumn(c, "user_id")) {

                try (
                        PreparedStatement p =
                                c.prepareStatement(
                                        "SELECT COUNT(*) "
                                        + "FROM notifications "
                                        + "WHERE user_id=? "
                                        + "AND is_read=0"
                                )
                ) {

                    p.setInt(
                            1,
                            userId
                    );

                    try (
                            ResultSet r =
                                    p.executeQuery()
                    ) {

                        return r.next()
                                ? r.getInt(1)
                                : 0;
                    }
                }
            }


            Integer patientId =
                    resolvePatientId(c, userId);

            if (patientId == null) {
                return 0;
            }


            try (
                    PreparedStatement p =
                            c.prepareStatement(
                                    "SELECT COUNT(*) "
                                    + "FROM notifications "
                                    + "WHERE patient_id=? "
                                    + "AND (status IS NULL "
                                    + "OR UPPER(status) <> 'READ')"
                            )
            ) {

                p.setInt(
                        1,
                        patientId
                );

                try (
                        ResultSet r =
                                p.executeQuery()
                ) {

                    return r.next()
                            ? r.getInt(1)
                            : 0;
                }
            }
        }
    }


    public List<Notification> findRecentByUserId(
            int userId,
            int limit
    ) throws SQLException {

        List<Notification> list =
                new ArrayList<>();

        int safeLimit =
                Math.max(1, limit);


        try (
                Connection c =
                        DatabaseConnection.getConnection()
        ) {

            if (hasColumn(c, "user_id")) {

                String sql =
                        "SELECT notification_id,user_id,title,message,type,is_read,created_at "
                        + "FROM notifications "
                        + "WHERE user_id=? "
                        + "ORDER BY created_at DESC "
                        + "LIMIT ?";


                try (
                        PreparedStatement p =
                                c.prepareStatement(sql)
                ) {

                    p.setInt(
                            1,
                            userId
                    );

                    p.setInt(
                            2,
                            safeLimit
                    );


                    try (
                            ResultSet r =
                                    p.executeQuery()
                    ) {

                        while (r.next()) {
                            list.add(
                                    mapNew(r)
                            );
                        }
                    }
                }

                return list;
            }


            Integer patientId =
                    resolvePatientId(c, userId);

            if (patientId == null) {
                return list;
            }


            String sql =
                    "SELECT notification_id,title,message,notification_type,status,created_at "
                    + "FROM notifications "
                    + "WHERE patient_id=? "
                    + "ORDER BY created_at DESC "
                    + "LIMIT ?";


            try (
                    PreparedStatement p =
                            c.prepareStatement(sql)
            ) {

                p.setInt(
                        1,
                        patientId
                );

                p.setInt(
                        2,
                        safeLimit
                );


                try (
                        ResultSet r =
                                p.executeQuery()
                ) {

                    while (r.next()) {

                        Notification n =
                                new Notification();

                        n.setNotificationId(
                                r.getInt("notification_id")
                        );

                        n.setUserId(
                                userId
                        );

                        n.setTitle(
                                r.getString("title")
                        );

                        n.setMessage(
                                r.getString("message")
                        );

                        n.setType(
                                r.getString("notification_type")
                        );


                        String status =
                                r.getString("status");

                        n.setRead(
                                status != null
                                && "READ".equalsIgnoreCase(status)
                        );


                        Timestamp t =
                                r.getTimestamp("created_at");

                        if (t != null) {
                            n.setCreatedAt(
                                    t.toLocalDateTime()
                            );
                        }


                        list.add(n);
                    }
                }
            }
        }

        return list;
    }


    public void markAllRead(int userId)
            throws SQLException {

        try (
                Connection c =
                        DatabaseConnection.getConnection()
        ) {

            if (hasColumn(c, "user_id")) {

                try (
                        PreparedStatement p =
                                c.prepareStatement(
                                        "UPDATE notifications "
                                        + "SET is_read=1 "
                                        + "WHERE user_id=? "
                                        + "AND is_read=0"
                                )
                ) {

                    p.setInt(
                            1,
                            userId
                    );

                    p.executeUpdate();
                }

            } else {

                Integer patientId =
                        resolvePatientId(c, userId);

                if (patientId == null) {
                    return;
                }


                try (
                        PreparedStatement p =
                                c.prepareStatement(
                                        "UPDATE notifications "
                                        + "SET status='READ', "
                                        + "read_at=CURRENT_TIMESTAMP "
                                        + "WHERE patient_id=? "
                                        + "AND (status IS NULL "
                                        + "OR UPPER(status)<>'READ')"
                                )
                ) {

                    p.setInt(
                            1,
                            patientId
                    );

                    p.executeUpdate();
                }
            }
        }
    }


    private Notification mapNew(ResultSet r)
            throws SQLException {

        Notification n =
                new Notification();

        n.setNotificationId(
                r.getInt("notification_id")
        );

        n.setUserId(
                r.getInt("user_id")
        );

        n.setTitle(
                r.getString("title")
        );

        n.setMessage(
                r.getString("message")
        );

        n.setType(
                r.getString("type")
        );

        n.setRead(
                r.getBoolean("is_read")
        );


        Timestamp t =
                r.getTimestamp("created_at");

        if (t != null) {
            n.setCreatedAt(
                    t.toLocalDateTime()
            );
        }


        return n;
    }
}