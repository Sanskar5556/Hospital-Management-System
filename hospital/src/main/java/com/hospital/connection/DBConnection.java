
package com.hospital.connection;

import java.sql.*;

public class DBConnection {

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found!", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/hospital";
        String username = "root";
        String password = "sanskar";

        return DriverManager.getConnection(url, username, password);
    }

    public static void closeConnection(Connection connect, PreparedStatement pstmnt) {
        if (connect != null) {
            try {
                connect.close();
                pstmnt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
