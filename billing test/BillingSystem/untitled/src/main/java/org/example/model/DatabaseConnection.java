package org.example.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class DatabaseConnection {
    private static final String URL = "jdbc:sqlserver://172.20.10.91:1433;databaseName=BillingSystem;encrypt=false;trustServerCertificate=true";
    private static final String USER = "sa";
    private static final String PASSWORD = "Aass@20042004";

    public static Connection getConnection() throws SQLException {
        try {
            // تحميل Driver SQL Server
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("SQL Server JDBC Driver not found.", e);
        }

        return DriverManager.getConnection(URL, USER, PASSWORD);


    }}