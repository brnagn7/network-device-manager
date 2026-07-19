package com.edmooney.networkdevicemanager.repository;

import com.edmooney.networkdevicemanager.database.DatabaseManager;
import com.edmooney.networkdevicemanager.model.NetworkDevice;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DeviceRepository {

    public void save(NetworkDevice device) {

        String sql = """
                INSERT INTO devices (hostname, ip_address, online)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, device.getHostname());
            statement.setString(2, device.getIpAddress());
            statement.setBoolean(3, device.isOnline());

            statement.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}