package com.edmooney.networkdevicemanager.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private static final String URL =
            "jdbc:sqlite:networkdevices.db";

    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(URL);
    }

    public static void initializeDatabase() {

        String sql = """
                CREATE TABLE IF NOT EXISTS devices (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    hostname TEXT NOT NULL,
                    ip_address TEXT NOT NULL,
                    online INTEGER NOT NULL DEFAULT 0,
                    last_checked TEXT
                )
                """;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(sql);

            // Add last_checked column to existing databases
            try {
                statement.execute("""
                        ALTER TABLE devices
                        ADD COLUMN last_checked TEXT
                        """);
            } catch (SQLException ignored) {
                // Column already exists
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}