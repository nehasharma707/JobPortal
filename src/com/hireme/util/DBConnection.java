package com.hireme.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/hireme_db";
    private static final String USER = "root";  // update if different
    private static final String PASSWORD = "Neha@2004"; // change this

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL Driver not found!");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void main(String[] args) {
        try (Connection con = getConnection()) {
            if (con != null) {
                System.out.println("✔ Database Connected Successfully");
            } else {
                System.out.println("❌ Database Connection Failed");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
