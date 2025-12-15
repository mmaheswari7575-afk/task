# Vehicle Rental System (JDBC) - Setup Guide

This project implements a Vehicle Rental System with CRUD operations using Java and MySQL.

## 🔴 Critical Prerequisites

**You currently do not have Java installed or configured.** The error `The term 'javac' is not recognized` means your computer does not have the Java Development Kit (JDK) ready to use.

### Step 1: Install Java (JDK)
1.  **Download**: Go to the [Oracle JDK Download Page](https://www.oracle.com/java/technologies/downloads/) or [Adoptium](https://adoptium.net/).
2.  **Install**: Run the installer.
3.  **IMPORTANT**: During installation, ensure you check the box that says **"Add to PATH"** or **"Set JAVA_HOME"**. This is often disabled by default in some installers.
4.  **Verify**: After installing, **close this terminal** and open a new one. Run `java -version`.

### Step 2: Download MySQL JDBC Driver
1.  Download the **MySQL Connector/J** JAR file (e.g., `mysql-connector-j-8.3.0.jar`).
2.  Place the `.jar` file in this folder: `c:\jap_27\Task\`.

## 🚀 How to Run

Once Java is installed and the driver is in the folder:

1.  **Compile the code**:
    ```powershell
    javac VehicleRentalSystem.java
    ```

2.  **Run the application**:
    *   *Note: Replace `mysql-connector-j-8.3.0.jar` with the actual name of the file you downloaded.*
    ```powershell
    java -cp ".;mysql-connector-j-8.3.0.jar" VehicleRentalSystem
    ```

## 🗄️ Database Setup
Ensure your MySQL server is running and you have updated the credentials in `VehicleRentalSystem.java`:
```java
private static final String JDBC_URL = "jdbc:mysql://localhost:3306/vehicle_db";
private static final String JDBC_USER = "root";
private static final String JDBC_PASSWORD = "password";
```
