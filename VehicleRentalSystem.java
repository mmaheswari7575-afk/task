import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class VehicleRentalSystem {

    // Default connection settings
    private static final String BASE_URL = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "vehicle_db";
    private static final String PARAMS = "?allowPublicKeyRetrieval=true&useSSL=false";

    // Mutable credentials
    private static String USER = "root";
    private static String PASSWORD = "password";

    public static void main(String[] args) {
        // Load the MySQL JDBC driver
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC Driver not found. Please add the connector jar to your classpath.");
            return;
        }

        Scanner scanner = new Scanner(System.in);

        // 1. Establish Connection & Ensure DB Exists
        if (!setupDatabase(scanner)) {
            System.out.println("Could not establish database connection. Exiting.");
            return;
        }

        // 2. Ensure Table Exists
        createTable();

        // 3. Menu Loop
        while (true) {
            System.out.println("\n--- Vehicle Rental System ---");
            System.out.println("1. Add Vehicle");
            System.out.println("2. View All Vehicles");
            System.out.println("3. Update Vehicle");
            System.out.println("4. Delete Vehicle");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");

            int choice = -1;
            try {
                if (!scanner.hasNextLine())
                    break;
                String input = scanner.nextLine();
                if (input.trim().isEmpty())
                    continue;
                choice = Integer.parseInt(input.trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1:
                    addVehicle(scanner);
                    break;
                case 2:
                    viewVehicles();
                    break;
                case 3:
                    updateVehicle(scanner);
                    break;
                case 4:
                    deleteVehicle(scanner);
                    break;
                case 5:
                    System.out.println("Exiting...");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static boolean setupDatabase(Scanner scanner) {
        boolean connected = false;
        while (!connected) {
            try (Connection conn = DriverManager.getConnection(BASE_URL + PARAMS, USER, PASSWORD);
                    Statement stmt = conn.createStatement()) {

                System.out.println("Connected to MySQL server successfully!");
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
                System.out.println("Database '" + DB_NAME + "' checked/created.");
                connected = true;

            } catch (SQLException e) {
                System.out.println("\nFailed to connect to MySQL Server: " + e.getMessage());
                System.out.println("Please verify your MySQL password.");

                System.out.print("Do you want to enter new credentials? (y/n): ");
                if (!scanner.hasNextLine())
                    return false;
                String retry = scanner.nextLine().trim();
                if (!retry.equalsIgnoreCase("y")) {
                    return false;
                }

                System.out.print("Enter MySQL Username (default: root): ");
                if (scanner.hasNextLine()) {
                    String inputUser = scanner.nextLine().trim();
                    if (!inputUser.isEmpty())
                        USER = inputUser;
                }

                System.out.print("Enter MySQL Password: ");
                if (scanner.hasNextLine()) {
                    PASSWORD = scanner.nextLine().trim();
                }
            }
        }
        return true;
    }

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(BASE_URL + DB_NAME + PARAMS, USER, PASSWORD);
    }

    private static void executeUpdate(String sql, Object... params) {
        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            int rows = pstmt.executeUpdate();
            System.out.println(rows > 0 ? "Operation successful." : "No records found/updated.");
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }

    private static void createTable() {
        // Table: vehicle_data
        // Columns: serial_number (PK), model_name, type, daily_rate, is_available
        String createTableSQL = "CREATE TABLE IF NOT EXISTS vehicle_data ("
                + "serial_number INT AUTO_INCREMENT PRIMARY KEY, "
                + "model_name VARCHAR(100) NOT NULL, "
                + "type VARCHAR(50), "
                + "daily_rate DECIMAL(10, 2), "
                + "is_available BOOLEAN"
                + ")";

        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSQL);
            System.out.println("Table 'vehicle_data' checked/created successfully.");
        } catch (SQLException e) {
            System.err.println("Error creating table: " + e.getMessage());
        }
    }

    private static boolean readBoolean(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            if (!scanner.hasNextLine())
                return false;
            String input = scanner.nextLine().trim().toLowerCase();

            if (input.equals("y") || input.equals("yes") || input.equals("true") || input.equals("1")) {
                return true;
            } else if (input.equals("n") || input.equals("no") || input.equals("false") || input.equals("0")) {
                return false;
            } else {
                System.out.println("Invalid input. Please enter 'y' or 'n'.");
            }
        }
    }

    private static void addVehicle(Scanner scanner) {
        System.out.print("Enter Model Name: ");
        if (!scanner.hasNextLine())
            return;
        String modelName = scanner.nextLine();

        System.out.print("Enter Type (e.g., Sedan, SUV): ");
        if (!scanner.hasNextLine())
            return;
        String type = scanner.nextLine();

        double dailyRate = -1;
        while (dailyRate < 0) {
            System.out.print("Enter Daily Rate: ");
            try {
                if (!scanner.hasNextLine())
                    return;
                String input = scanner.nextLine().trim();
                if (input.isEmpty())
                    continue;
                dailyRate = Double.parseDouble(input);
                if (dailyRate < 0)
                    System.out.println("Rate cannot be negative.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid rate format.");
            }
        }

        boolean isAvailable = readBoolean(scanner, "Is Available?");

        String sql = "INSERT INTO vehicle_data (model_name, type, daily_rate, is_available) VALUES (?, ?, ?, ?)";
        executeUpdate(sql, modelName, type, dailyRate, isAvailable);
    }

    private static void viewVehicles() {
        String selectSQL = "SELECT * FROM vehicle_data";

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(selectSQL);
                ResultSet rs = pstmt.executeQuery()) {

            System.out.println("\n--- All Vehicles ---");
            System.out.printf("%-10s %-20s %-15s %-10s %-10s%n", "Serial #", "Model", "Type", "Rate", "Available");
            System.out.println("--------------------------------------------------------------------");
            while (rs.next()) {
                int serialNumber = rs.getInt("serial_number");
                String model = rs.getString("model_name");
                String type = rs.getString("type");
                double rate = rs.getDouble("daily_rate");
                boolean available = rs.getBoolean("is_available");
                String availableStr = available ? "Yes" : "No";

                System.out.printf("%-10d %-20s %-15s $%-9.2f %-10s%n", serialNumber, model, type, rate, availableStr);
            }
        } catch (SQLException e) {
            System.err.println("Error reading data: " + e.getMessage());
        }
    }

    private static void updateVehicle(Scanner scanner) {
        int serialNumber = -1;
        while (serialNumber == -1) {
            System.out.print("Enter Serial Number to update: ");
            try {
                if (!scanner.hasNextLine())
                    return;
                String input = scanner.nextLine().trim();
                if (input.isEmpty())
                    continue;
                serialNumber = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid Serial Number.");
            }
        }

        System.out.println("What do you want to update?");
        System.out.println("1. Model Name");
        System.out.println("2. Type");
        System.out.println("3. Daily Rate");
        System.out.println("4. Availability");
        System.out.println("5. Cancel");
        System.out.print("Enter choice: ");

        int choice = -1;
        try {
            if (!scanner.hasNextLine())
                return;
            String input = scanner.nextLine().trim();
            if (!input.isEmpty())
                choice = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid choice.");
            return;
        }

        switch (choice) {
            case 1:
                System.out.print("Enter New Model Name: ");
                if (!scanner.hasNextLine())
                    return;
                String model = scanner.nextLine();
                executeUpdate("UPDATE vehicle_data SET model_name = ? WHERE serial_number = ?", model, serialNumber);
                break;
            case 2:
                System.out.print("Enter New Type: ");
                if (!scanner.hasNextLine())
                    return;
                String type = scanner.nextLine();
                executeUpdate("UPDATE vehicle_data SET type = ? WHERE serial_number = ?", type, serialNumber);
                break;
            case 3:
                double rate = -1;
                while (rate < 0) {
                    System.out.print("Enter New Daily Rate: ");
                    try {
                        if (!scanner.hasNextLine())
                            return;
                        String input = scanner.nextLine().trim();
                        if (input.isEmpty())
                            continue;
                        rate = Double.parseDouble(input);
                        if (rate < 0)
                            System.out.println("Rate cannot be negative.");
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid number.");
                    }
                }
                executeUpdate("UPDATE vehicle_data SET daily_rate = ? WHERE serial_number = ?", rate, serialNumber);
                break;
            case 4:
                boolean available = readBoolean(scanner, "Is Available?");
                executeUpdate("UPDATE vehicle_data SET is_available = ? WHERE serial_number = ?", available,
                        serialNumber);
                break;
            case 5:
                System.out.println("Update cancelled.");
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private static void deleteVehicle(Scanner scanner) {
        int serialNumber = -1;
        while (serialNumber == -1) {
            System.out.print("Enter Serial Number to delete: ");
            try {
                if (!scanner.hasNextLine())
                    return;
                String input = scanner.nextLine().trim();
                if (input.isEmpty())
                    continue;
                serialNumber = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid Serial Number.");
            }
        }

        executeUpdate("DELETE FROM vehicle_data WHERE serial_number = ?", serialNumber);
    }
}
