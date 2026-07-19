package com.edmooney.networkdevicemanager.controller;

import com.edmooney.networkdevicemanager.model.NetworkDevice;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import com.edmooney.networkdevicemanager.service.PingService;
import com.edmooney.networkdevicemanager.repository.DeviceRepository;

import java.awt.*;

public class NetworkController {

    private final DeviceRepository repository =
            new DeviceRepository();

    @FXML
    private TableView<NetworkDevice> deviceTable;

    @FXML
    private TableColumn<NetworkDevice, String> hostnameColumn;

    @FXML
    private TableColumn<NetworkDevice, String> ipAddressColumn;

    @FXML
    private TableColumn<NetworkDevice, Boolean> onlineColumn;

    @FXML
    private TextField hostnameField;

    @FXML
    private TextField ipAddressField;

    private ObservableList<NetworkDevice> devices;

    private final PingService pingService = new PingService();

    @FXML
    public void addDevice() {

        NetworkDevice device = new NetworkDevice(
                hostnameField.getText(),
                ipAddressField.getText()
        );

        repository.save(device);

        devices.add(device);

        hostnameField.clear();
        ipAddressField.clear();
    }

    @FXML
    public void deleteDevice() {
        NetworkDevice selectedDevice =
                deviceTable.getSelectionModel().getSelectedItem();

        if (selectedDevice != null) {
            devices.remove(selectedDevice);
        }
    }

    @FXML
    public void pingDevice() {
        NetworkDevice selectedDevice =
                deviceTable.getSelectionModel().getSelectedItem();

        if (selectedDevice != null) {
            pingService.ping(selectedDevice);
            deviceTable.refresh();
        }
    }

    @FXML
    public void initialize() {
        hostnameColumn.setCellValueFactory(
                new PropertyValueFactory<>("hostname")
        );

        ipAddressColumn.setCellValueFactory(
                new PropertyValueFactory<>("ipAddress")
        );

        onlineColumn.setCellValueFactory(
                new PropertyValueFactory<>("online")
        );

       devices =
                FXCollections.observableArrayList(
                        new NetworkDevice("R1-Core", "192.168.1.1"),
                        new NetworkDevice("SW1", "192.168.1.2"),
                        new NetworkDevice("FW1", "192.168.1.254")
                );

        deviceTable.setItems(devices);
    }
}