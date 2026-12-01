package com.coursework.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static String url = "jdbc:postgresql://localhost:5432/employee_manager_db";
    private static String username;
    private static String password;

    public static void configure(String host, String port, String dbName, String user, String pass) {
        url = String.format("jdbc:postgresql://%s:%s/%s", host, port, dbName);
        username = user;
        password = pass;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    public static void testConnection() throws SQLException {
        try (Connection conn = getConnection()) {
            if (!conn.isValid(3)) {
                throw new SQLException("Не вдалося підтвердити з'єднання з базою даних.");
            }
        }
    }
}