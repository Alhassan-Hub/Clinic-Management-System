/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cms.db;

/**
 *
 * @author New
 */
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public class DatabaseConnection {
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=CMS;encrypt=true;trustServerCertificate=true;";
    private static final String USER = "allan"; // your SQL Server username
    private static final String PASSWORD = "Alhassan"; // your SQL Server password

    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Connected to database successfully!");
        } catch (SQLException | ClassNotFoundException e) {
            System.out.println("Database connection failed.");
            e.printStackTrace();
        }
        return conn;
    }

    public static void main(String[] args) {
        if(getConnection() != null) System.out.println("Database is ready!");
        else System.out.println("Database connection failed!");
    }
}