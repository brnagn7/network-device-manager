package com.edmooney.networkdevicemanager.repository;

import com.edmooney.networkdevicemanager.database.DatabaseManager;
import com.edmooney.networkdevicemanager.model.NetworkDevice;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.ArrayList;
import java.util.List;


public class DeviceRepository {


    public void save(NetworkDevice device) {

        String sql = """
                INSERT INTO devices (
                    hostname,
                    ip_address,
                    online,
                    last_checked
                )
                VALUES (?, ?, ?, ?)
                """;


        try (Connection connection =
                     DatabaseManager.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS
                     )) {


            statement.setString(
                    1,
                    device.getHostname()
            );

            statement.setString(
                    2,
                    device.getIpAddress()
            );

            statement.setBoolean(
                    3,
                    device.isOnline()
            );

            statement.setString(
                    4,
                    device.getLastChecked()
            );


            statement.executeUpdate();


            try (ResultSet keys =
                         statement.getGeneratedKeys()) {

                if (keys.next()) {

                    device.setId(
                            keys.getInt(1)
                    );
                }
            }


        } catch (SQLException e) {

            e.printStackTrace();
        }
    }


    public List<NetworkDevice> findAll() {

        List<NetworkDevice> devices =
                new ArrayList<>();


        String sql = """
                SELECT
                    id,
                    hostname,
                    ip_address,
                    online,
                    last_checked
                FROM devices
                """;


        try (Connection connection =
                     DatabaseManager.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet resultSet =
                     statement.executeQuery()) {


            while (resultSet.next()) {


                NetworkDevice device =
                        new NetworkDevice(
                                resultSet.getInt("id"),
                                resultSet.getString("hostname"),
                                resultSet.getString("ip_address")
                        );


                device.setOnline(
                        resultSet.getBoolean("online")
                );


                device.setLastChecked(
                        resultSet.getString("last_checked")
                );


                devices.add(device);
            }


        } catch (SQLException e) {

            e.printStackTrace();
        }


        return devices;
    }


    public void update(NetworkDevice device) {

        String sql = """
                UPDATE devices
                SET
                    hostname = ?,
                    ip_address = ?
                WHERE id = ?
                """;


        try (Connection connection =
                     DatabaseManager.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {


            statement.setString(
                    1,
                    device.getHostname()
            );

            statement.setString(
                    2,
                    device.getIpAddress()
            );

            statement.setInt(
                    3,
                    device.getId()
            );


            statement.executeUpdate();


        } catch (SQLException e) {

            e.printStackTrace();
        }
    }


    public void updateStatus(NetworkDevice device) {

        String sql = """
                UPDATE devices
                SET
                    online = ?,
                    last_checked = ?
                WHERE id = ?
                """;


        try (Connection connection =
                     DatabaseManager.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {


            statement.setBoolean(
                    1,
                    device.isOnline()
            );

            statement.setString(
                    2,
                    device.getLastChecked()
            );

            statement.setInt(
                    3,
                    device.getId()
            );


            statement.executeUpdate();


        } catch (SQLException e) {

            e.printStackTrace();
        }
    }


    public void delete(NetworkDevice device) {

        String sql = """
                DELETE FROM devices
                WHERE id = ?
                """;


        try (Connection connection =
                     DatabaseManager.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {


            statement.setInt(
                    1,
                    device.getId()
            );


            statement.executeUpdate();


        } catch (SQLException e) {

            e.printStackTrace();
        }
    }
}