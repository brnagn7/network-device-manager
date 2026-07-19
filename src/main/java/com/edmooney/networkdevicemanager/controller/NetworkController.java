package com.edmooney.networkdevicemanager.controller;

import com.edmooney.networkdevicemanager.model.NetworkDevice;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.control.TableView;
import javafx.scene.control.TableCell;
import javafx.scene.control.Label;
import javafx.scene.control.cell.PropertyValueFactory;

import com.edmooney.networkdevicemanager.service.PingService;
import com.edmooney.networkdevicemanager.repository.DeviceRepository;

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

    @FXML
    private TextField searchField;

    @FXML
    private Label deviceCountLabel;

    @FXML
    private Label onlineCountLabel;

    @FXML
    private Label offlineCountLabel;

    private ObservableList<NetworkDevice> devices;

    private final PingService pingService = new PingService();

    private void updateDeviceCount() {
        deviceCountLabel.setText(
                "Devices: " + devices.size()
        );
    }

    private void updateStatusCounts() {

        long onlineCount = devices.stream()
                .filter(NetworkDevice::isOnline)
                .count();

        long offlineCount = devices.size() - onlineCount;

        onlineCountLabel.setText("Online: " + onlineCount);
        offlineCountLabel.setText("Offline: " + offlineCount);
    }

    @FXML
    public void addDevice() {

        String hostname = hostnameField.getText().trim();
        String ipAddress = ipAddressField.getText().trim();

        if (hostname.isEmpty() || ipAddress.isEmpty()) {
            return;
        }

        NetworkDevice device = new NetworkDevice(
                hostname,
                ipAddress
        );

        repository.save(device);

        devices.add(device);

        updateDeviceCount();

        hostnameField.clear();

        ipAddressField.clear();
    }

    @FXML
    public void deleteDevice() {

        NetworkDevice selectedDevice =
                deviceTable.getSelectionModel().getSelectedItem();

        if (selectedDevice != null) {

            repository.delete(selectedDevice);

            devices.remove(selectedDevice);

            updateDeviceCount();
        }
    }

    @FXML
    public void editDevice() {

        NetworkDevice selectedDevice =
                deviceTable.getSelectionModel().getSelectedItem();

        if (selectedDevice == null) {
            return;
        }

        String hostname = hostnameField.getText().trim();
        String ipAddress = ipAddressField.getText().trim();

        if (hostname.isEmpty() || ipAddress.isEmpty()) {
            return;
        }

        selectedDevice.setHostname(hostname);
        selectedDevice.setIpAddress(ipAddress);

        repository.update(selectedDevice);

        deviceTable.refresh();

        hostnameField.clear();
        ipAddressField.clear();
    }

    @FXML
    public void pingDevice() {

        NetworkDevice selectedDevice =
                deviceTable.getSelectionModel().getSelectedItem();

        if (selectedDevice != null) {

            pingService.ping(selectedDevice);

            repository.updateStatus(selectedDevice);

            deviceTable.refresh();

            updateStatusCounts();
        }
    }

    @FXML
    public void pingAllDevices() {

        for (NetworkDevice device : devices) {

            boolean online = pingService.ping(device);

            device.setOnline(online);

            repository.updateStatus(device);
        }

        deviceTable.refresh();
        updateStatusCounts();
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

        onlineColumn.setCellFactory(column -> new TableCell<>() {

            @Override
            protected void updateItem(Boolean online, boolean empty) {
                super.updateItem(online, empty);

                if (empty || online == null) {
                    setText(null);
                } else {
                    setText(online ? "ONLINE" : "OFFLINE");
                }
            }
        });

        devices = FXCollections.observableArrayList(
                repository.findAll()
        );

        updateDeviceCount();

        updateStatusCounts();

        FilteredList<NetworkDevice> filteredDevices =
                new FilteredList<>(devices, device -> true);

        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> {

                    filteredDevices.setPredicate(device -> {

                        if (newValue == null || newValue.isBlank()) {
                            return true;
                        }

                        String search = newValue.toLowerCase();

                        return device.getHostname()
                                .toLowerCase()
                                .contains(search)
                                ||
                                device.getIpAddress()
                                        .contains(search);
                    });
                });

        deviceTable.setItems(filteredDevices);

        deviceTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldDevice, newDevice) -> {

                    if (newDevice != null) {
                        hostnameField.setText(newDevice.getHostname());
                        ipAddressField.setText(newDevice.getIpAddress());
                    }
                });
    }

    @FXML
    public void clearForm() {
        deviceTable.getSelectionModel().clearSelection();

        hostnameField.clear();
        ipAddressField.clear();
    }
}