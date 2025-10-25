import java.sql.*;
import java.util.Scanner;

public class ParkingManagement {

    private static Connection connectDB() {
        try {
            String url = "jdbc:mysql://localhost:3306/parking"; // Database name "parking"
            String user = "root";
            String password = "cAremeloo";

            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("✅ Connected to MySQL database.");
            return conn;
        } catch (SQLException e) {
            System.out.println("❌ Error connecting to MySQL: " + e.getMessage());
            System.exit(1);
        }
        return null;
    }

    private static void addRecord(Connection conn, Scanner sc) {
        try {
            System.out.print("Enter the Parking ID: ");
            int pid = sc.nextInt();
            sc.nextLine(); // Consume newline

            System.out.print("Enter the Parking Name: ");
            String pname = sc.nextLine();

            System.out.print("Enter level of parking: ");
            String level = sc.nextLine();

            System.out.print("Is there any freespace (YES/NO): ");
            String freespace = sc.nextLine().trim().toUpperCase();

            System.out.print("Enter the Vehicle Number (numeric ID): ");
            int vehicleno = sc.nextInt();

            System.out.print("Enter total number of days for parking: ");
            int nod = sc.nextInt();

            // Check if vehicle exists
            PreparedStatement checkVehicle = conn.prepareStatement(
                    "SELECT vid FROM vehicle WHERE vid = ?"
            );
            checkVehicle.setInt(1, vehicleno);
            ResultSet rs = checkVehicle.executeQuery();

            if (!rs.next()) {
                System.out.println("❌ Vehicle ID does not exist. Please add the vehicle first.");
                return;
            }

            int payment = nod * 20; // ₹20 per day

            PreparedStatement insertStmt = conn.prepareStatement(
                    "INSERT INTO parkmaster12(pid, pnm, level, freespace, vehicleno, nod, payment) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?)"
            );
            insertStmt.setInt(1, pid);
            insertStmt.setString(2, pname);
            insertStmt.setString(3, level);
            insertStmt.setString(4, freespace);
            insertStmt.setInt(5, vehicleno);
            insertStmt.setInt(6, nod);
            insertStmt.setInt(7, payment);

            insertStmt.executeUpdate();
            System.out.println("✅ Parking record added successfully!");
        } catch (SQLException e) {
            System.out.println("❌ Database Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("❌ Invalid input.");
        }
    }

    private static void recView(Connection conn, Scanner sc) {
        try {
            System.out.println("\nSelect the search criteria:");
            System.out.println("1. Parking ID");
            System.out.println("2. Parking Name");
            System.out.println("3. Level");
            System.out.println("4. View All");

            int ch = sc.nextInt();
            sc.nextLine(); // consume newline
            PreparedStatement stmt;

            switch (ch) {
                case 1:
                    System.out.print("Enter Parking ID: ");
                    int pid = sc.nextInt();
                    stmt = conn.prepareStatement("SELECT * FROM parkmaster12 WHERE pid=?");
                    stmt.setInt(1, pid);
                    break;
                case 2:
                    System.out.print("Enter Parking Name: ");
                    String pname = sc.nextLine();
                    stmt = conn.prepareStatement("SELECT * FROM parkmaster12 WHERE pnm=?");
                    stmt.setString(1, pname);
                    break;
                case 3:
                    System.out.print("Enter Level: ");
                    String level = sc.nextLine();
                    stmt = conn.prepareStatement("SELECT * FROM parkmaster12 WHERE level=?");
                    stmt.setString(1, level);
                    break;
                case 4:
                    stmt = conn.prepareStatement("SELECT * FROM parkmaster12");
                    break;
                default:
                    System.out.println("❌ Invalid choice!");
                    return;
            }

            ResultSet rs = stmt.executeQuery();
            System.out.println("\n(Parking ID, Name, Level, FreeSpace, Vehicle No, Days, Payment)");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println(
                        rs.getInt("pid") + ", " +
                        rs.getString("pnm") + ", " +
                        rs.getString("level") + ", " +
                        rs.getString("freespace") + ", " +
                        rs.getInt("vehicleno") + ", " +
                        rs.getInt("nod") + ", " +
                        rs.getInt("payment")
                );
            }
            if (!found) {
                System.out.println("⚠ No records found.");
            }
        } catch (SQLException e) {
            System.out.println("❌ Database Error: " + e.getMessage());
        }
    }

    private static void addVehicle(Connection conn, Scanner sc) {
        try {
            System.out.print("Enter Vehicle ID: ");
            int vid = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter Vehicle Name/Model Name: ");
            String vnm = sc.nextLine();

            System.out.print("Enter Date of Purchase (YYYY-MM-DD): ");
            String date = sc.nextLine();

            PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO vehicle(vid, vnm, dateofpur) VALUES (?, ?, ?)"
            );
            stmt.setInt(1, vid);
            stmt.setString(2, vnm);
            stmt.setString(3, date);

            stmt.executeUpdate();
            System.out.println("✅ Vehicle record added successfully!");
        } catch (SQLException e) {
            System.out.println("❌ Database Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("❌ Invalid input.");
        }
    }

    private static void vehicleView(Connection conn, Scanner sc) {
        try {
            System.out.print("Enter Vehicle ID to view details: ");
            int vid = sc.nextInt();
            sc.nextLine();

            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT v.vid, v.vnm, v.dateofpur, p.pid, p.pnm, p.vehicleno " +
                            "FROM vehicle AS v " +
                            "LEFT JOIN parkmaster12 AS p ON v.vid = p.vehicleno " +
                            "WHERE v.vid = ?"
            );
            stmt.setInt(1, vid);

            ResultSet rs = stmt.executeQuery();
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println(
                        "Vehicle ID: " + rs.getInt("vid") +
                        ", Name: " + rs.getString("vnm") +
                        ", Purchase Date: " + rs.getString("dateofpur") +
                        ", Parking ID: " + rs.getInt("pid") +
                        ", Parking Name: " + rs.getString("pnm") +
                        ", Vehicle Number in Parking: " + rs.getInt("vehicleno")
                );
            }
            if (!found) {
                System.out.println("⚠ No matching records found.");
            }
        } catch (SQLException e) {
            System.out.println("❌ Database Error: " + e.getMessage());
        }
    }

    private static void removeVehicle(Connection conn, Scanner sc) {
        try {
            System.out.print("Enter Vehicle ID to delete: ");
            int vid = sc.nextInt();

            PreparedStatement stmt = conn.prepareStatement("DELETE FROM vehicle WHERE vid=?");
            stmt.setInt(1, vid);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Vehicle record removed successfully.");
            } else {
                System.out.println("⚠ No record found with that Vehicle ID.");
            }
        } catch (SQLException e) {
            System.out.println("❌ Database Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Connection conn = connectDB();

        while (true) {
            System.out.println("\n====== 🚗 Parking Management System ======");
            System.out.println("1. Add Parking Detail");
            System.out.println("2. View Parking Detail");
            System.out.println("3. Add Vehicle Detail");
            System.out.println("4. Remove Vehicle Record");
            System.out.println("5. View Vehicle Details");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");

            int choice;
            try {
                choice = sc.nextInt();
            } catch (Exception e) {
                System.out.println("❌ Invalid input.");
                sc.nextLine();
                continue;
            }

            switch (choice) {
                case 1 -> addRecord(conn, sc);
                case 2 -> recView(conn, sc);
                case 3 -> addVehicle(conn, sc);
                case 4 -> removeVehicle(conn, sc);
                case 5 -> vehicleView(conn, sc);
                case 6 -> {
                    System.out.println("👋 Exiting... Goodbye!");
                    try {
                        if (conn != null && !conn.isClosed()) {
                            conn.close();
                            System.out.println("🔒 Database connection closed.");
                        }
                    } catch (SQLException e) {
                        System.out.println("❌ Error closing connection: " + e.getMessage());
                    }
                    System.exit(0);
                }
                default -> System.out.println("❌ Invalid choice, please try again.");
            }
        }
    }
}
