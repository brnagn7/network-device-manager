package com.edmooney.networkdevicemanager.controller;

import com.edmooney.networkdevicemanager.model.NetworkDevice;
import com.edmooney.networkdevicemanager.repository.DeviceRepository;
import com.edmooney.networkdevicemanager.service.PingService;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class NetworkController {

    private final DeviceRepository repository =
            new DeviceRepository();

    private final PingService pingService =
            new PingService();

    private ObservableList<NetworkDevice> devices;

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss");


    @FXML
    private TableView<NetworkDevice> deviceTable;

    @FXML
    private TableColumn<NetworkDevice, String> hostnameColumn;

    @FXML
    private TableColumn<NetworkDevice, String> ipAddressColumn;

    @FXML
    private TableColumn<NetworkDevice, Boolean> onlineColumn;

    @FXML
    private TableColumn<NetworkDevice, String> lastCheckedColumn;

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

        lastCheckedColumn.setCellValueFactory(
                new PropertyValueFactory<>("lastChecked")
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


        FilteredList<NetworkDevice> filteredDevices =
                new FilteredList<>(devices, device -> true);


        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> {

                    filteredDevices.setPredicate(device -> {

                        if (newValue == null || newValue.isBlank()) {
                            return true;
                        }

                        String search =
                                newValue.toLowerCase();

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
                .addListener(
                        (observable, oldDevice, newDevice) -> {

                            if (newDevice != null) {

                                hostnameField.setText(
                                        newDevice.getHostname()
                                );

                                ipAddressField.setText(
                                        newDevice.getIpAddress()
                                );
                            }
                        }
                );


        updateDeviceCount();

        updateStatusCounts();
    }


    @FXML
    public void addDevice() {

        String hostname =
                hostnameField.getText().trim();

        String ipAddress =
                ipAddressField.getText().trim();


        if (hostname.isEmpty() || ipAddress.isEmpty()) {
            return;
        }


        NetworkDevice device =
                new NetworkDevice(
                        hostname,
                        ipAddress
                );


        repository.save(device);

        devices.add(device);


        updateDeviceCount();

        updateStatusCounts();


        clearForm();
    }


    @FXML
    public void deleteDevice() {

        NetworkDevice selectedDevice =
                deviceTable
                        .getSelectionModel()
                        .getSelectedItem();

        if (selectedDevice == null) {
            return;
        }

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        alert.setTitle("Delete Device");

        alert.setHeaderText(
                "Delete " + selectedDevice.getHostname() + "?"
        );

        alert.setContentText(
                "This device will be permanently deleted."
        );

        if (alert.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            repository.delete(selectedDevice);

            devices.remove(selectedDevice);

            updateDeviceCount();
            updateStatusCounts();

            clearForm();
        }
    }


    @FXML
    public void editDevice() {

        NetworkDevice selectedDevice =
                deviceTable
                        .getSelectionModel()
                        .getSelectedItem();


        if (selectedDevice == null) {
            return;
        }


        String hostname =
                hostnameField.getText().trim();

        String ipAddress =
                ipAddressField.getText().trim();


        if (hostname.isEmpty() || ipAddress.isEmpty()) {
            return;
        }


        selectedDevice.setHostname(hostname);

        selectedDevice.setIpAddress(ipAddress);


        repository.update(selectedDevice);


        deviceTable.refresh();


        clearForm();
    }


    @FXML
    public void pingDevice() {

        NetworkDevice selectedDevice =
                deviceTable
                        .getSelectionModel()
                        .getSelectedItem();

        if (selectedDevice == null) {
            return;
        }

        Task<Void> task = new Task<>() {

            @Override
            protected Void call() {

                pingService.ping(selectedDevice);

                selectedDevice.setLastChecked(
                        LocalDateTime.now()
                                .format(dateFormatter)
                );

                repository.updateStatus(selectedDevice);

                return null;
            }
        };

        task.setOnSucceeded(event -> {

            deviceTable.refresh();

            updateStatusCounts();
        });

        new Thread(task).start();
    }


    @FXML
    public void pingAllDevices() {

        Task<Void> task = new Task<>() {

            @Override
            protected Void call() {

                for (NetworkDevice device : devices) {

                    pingService.ping(device);

                    device.setLastChecked(
                            LocalDateTime.now()
                                    .format(dateFormatter)
                    );

                    repository.updateStatus(device);

                    Platform.runLater(() -> {
                        deviceTable.refresh();
                        updateStatusCounts();
                    });
                }

                return null;
            }
        };

        new Thread(task).start();
    }


    @FXML
    public void clearForm() {

        deviceTable
                .getSelectionModel()
                .clearSelection();


        hostnameField.clear();

        ipAddressField.clear();
    }


    private void updateDeviceCount() {

        deviceCountLabel.setText(
                "Devices: " + devices.size()
        );
    }


    private void updateStatusCounts() {

        long onlineCount =
                devices.stream()
                        .filter(NetworkDevice::isOnline)
                        .count();


        long offlineCount =
                devices.size() - onlineCount;


        onlineCountLabel.setText(
                "Online: " + onlineCount
        );

        offlineCountLabel.setText(
                "Offline: " + offlineCount
        );
    }
}