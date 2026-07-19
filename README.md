# Network Device Manager

A JavaFX desktop application for managing and monitoring network devices.

## Screenshot

![Network Device Manager](screenshots/app.png)
![Network Class Diagram](screenshots/class-diagram.png)

This project was built as a practical exercise in applying Object-Oriented Programming (OOP) concepts to a real Java desktop application.

## Features

- Add network devices
- Edit existing devices
- Delete devices with confirmation
- Store devices in an SQLite database
- Search and filter devices
- Ping individual devices
- Ping all devices
- Display ONLINE / OFFLINE status
- Track the last checked time
- Display total device count
- Display online and offline device counts
- Automatically load saved devices on startup
- Persist device status between application restarts
- Run network ping operations in background threads
- Sort devices alphabetically by hostname
- Clear form and table selection

## Technologies

- Java 21
- JavaFX
- FXML
- Maven
- SQLite
- JDBC
- Git

## Project Structure

```text
src/main/java/com/edmooney/networkdevicemanager/
│
├── controller/
│   └── NetworkController.java
│
├── database/
│   └── DatabaseManager.java
│
├── model/
│   └── NetworkDevice.java
│
├── repository/
│   └── DeviceRepository.java
│
├── service/
│   └── PingService.java
│
└── MainApplication.java
```

The exact application class name may vary depending on the project configuration.

## Application Architecture

The application separates responsibilities into several layers:

```text
JavaFX UI (FXML)
       │
       ▼
NetworkController
       │
       ├──────────────► PingService
       │
       ▼
DeviceRepository
       │
       ▼
DatabaseManager
       │
       ▼
SQLite Database
```

### Model

`NetworkDevice`

Represents a network device and contains information such as:

- ID
- Hostname
- IP address
- Online status
- Last checked timestamp

### Controller

`NetworkController`

Handles interaction between the JavaFX user interface and the rest of the application.

### Service

`PingService`

Handles network connectivity checks.

### Repository

`DeviceRepository`

Handles database operations including:

- Create
- Read
- Update
- Delete
- Status updates

### Database

`DatabaseManager`

Creates and manages connections to the SQLite database.

## Running the Application

Clone the repository:

```bash
git clone <repository-url>
```

Enter the project directory:

```bash
cd NetworkDeviceMgr
```

Run with Maven:

```bash
mvn clean javafx:run
```

## Requirements

- JDK 21
- Maven

Check your Java installation:

```bash
java --version
```

Check Maven:

```bash
mvn --version
```

## Database

The application uses SQLite.

The database is automatically created when the application starts:

```text
networkdevices.db
```

The `devices` table stores:

```text
id
hostname
ip_address
online
last_checked
```

## Network Monitoring

Devices can be checked individually using **Ping**, or all devices can be checked using **Ping All**.

Network checks run in background tasks to prevent the JavaFX user interface from freezing.

Some network devices may not respond to ICMP ping because of firewall or network configuration settings. A failed ping does not always mean that a device is unavailable.

## Git Version

The first completed version of the application is tagged:

```text
v1.0
```

To view available versions:

```bash
git tag
```

## Purpose

This project demonstrates how Java OOP concepts are used in a real desktop application rather than isolated examples.

Concepts used include:

- Classes and objects
- Encapsulation
- Composition
- Separation of responsibilities
- Layered application design
- Repository pattern
- Service classes
- Database persistence
- Event-driven programming
- JavaFX controllers
- Observable collections
- Background tasks and threading

## Future Improvements

Possible future enhancements include:

- Device groups
- Automatic scheduled monitoring
- Response-time tracking
- Ping history
- Network discovery
- Charts and monitoring dashboards
- Notifications when devices go offline
- Export device reports
- Improved JavaFX CSS styling

## License

This project is for educational and personal use.