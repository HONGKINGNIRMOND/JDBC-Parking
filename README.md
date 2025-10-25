# Parking Management System

## Prerequisites
- Java 8 or higher
- MySQL database server
- MySQL JDBC driver

## Setup Instructions

1. Make sure you have a MySQL server running with a database named "parking"
2. Ensure the database has the required tables:
   - `parkmaster12` (parking records)
   - `vehicle` (vehicle records)
3. Download the MySQL Connector/J JDBC driver and place it in the `lib` folder

## Running the Application

Compile the Java file:
```bash
javac ParkingManagement.java
```

Run the application:
```bash
java -cp ".;lib/*" ParkingManagement
```
