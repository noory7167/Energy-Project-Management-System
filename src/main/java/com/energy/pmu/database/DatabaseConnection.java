package com.energy.pmu.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/energy_pmu_db";

    private static final String USER = "postgres";

    public static Connection getConnection() throws SQLException {

        String password = System.getenv("DB_PASSWORD");

        return DriverManager.getConnection(URL, USER, password);
    }
}