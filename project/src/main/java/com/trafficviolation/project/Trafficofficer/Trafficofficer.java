package com.trafficviolation.project.Trafficofficer;
import com.trafficviolation.project.sms.*;
import java.sql.*;
import java.util.Scanner;
import com.trafficviolation.project.App;

public class Trafficofficer {
    
    static public void officerProfile() {
        String username, password;
        System.out.println(App.CYAN + App.BOLD + "********* Traffic Officer Login ********" + App.RESET);
        Scanner din = new Scanner(System.in);
        System.out.print(App.YELLOW + "Officer Username: " + App.RESET);
        username = din.nextLine();
        System.out.print(App.YELLOW + "Password: " + App.RESET);
        password = din.nextLine();
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/Traffic_violation", 
                "root", 
                "root"
            );
            
            // Check officer credentials
            String query = "SELECT * FROM traffic_officers WHERE username = ? AND password = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, username);
            pst.setString(2, password);
            
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                int officerId = rs.getInt("officer_id");
                String fullName = rs.getString("full_name");
                System.out.println(App.GREEN + "Login Successful! Welcome Officer " + fullName + "!" + App.RESET);
                officerMenu(con, officerId);
            } else {
                System.out.println(App.RED + "Invalid credentials! Please try again." + App.RESET);
                officerProfile();
            }
            
        } catch (Exception e) {
            System.out.println(App.RED + "Error: " + e.getMessage() + App.RESET);
        }
    }
    
    static void officerMenu(Connection con, int officerId) {
        Scanner din = new Scanner(System.in);
        while (true) {
            System.out.println(App.PURPLE + App.BOLD + "\n********* Traffic Officer Menu ********" + App.RESET);
            System.out.println(App.BLUE + "1. " + App.GREEN + "Record New Violation" + App.RESET);
            System.out.println(App.BLUE + "2. " + App.GREEN + "View My Violations" + App.RESET);
            System.out.println(App.BLUE + "3. " + App.GREEN + "Search Violation by License Plate" + App.RESET);
            System.out.println(App.BLUE + "4. " + App.GREEN + "Update Violation Status" + App.RESET);
            System.out.println(App.BLUE + "5. " + App.RED + "Logout" + App.RESET);
            System.out.print(App.YELLOW + "Choose option: " + App.RESET);
            
            int choice = din.nextInt();
            din.nextLine(); // Consume newline
            
            switch (choice) {
                case 1:
                    recordNewViolation(con, officerId, din);
                    break;
                case 2:
                    viewMyViolations(con, officerId);
                    break;
                case 3:
                    searchViolationByPlate(con, din);
                    break;
                case 4:
                    updateViolationStatus(con, officerId, din);
                    break;
                case 5:
                    System.out.println(App.GREEN + "Logging out..." + App.RESET);
                    App.menu();
                    return;
                default:
                    System.out.println(App.RED + "Invalid option! Please try again." + App.RESET);
            }
        }
    }
    
 // 1. Record New Violation - Fixed version
    static void recordNewViolation(Connection con, int officerId, Scanner scanner) {
        System.out.println(App.CYAN + App.BOLD + "\n=== Record New Violation ===" + App.RESET);

        try {
            String licensePlate = "", licenseCardNo = "", vehicleType = "", ownerName = "", ownerPhone = "";

            // Keep asking until valid license plate or license card is entered
            while (true) {
                System.out.print(App.YELLOW + "Enter License Plate or License Card No: " + App.RESET);
                String input = scanner.nextLine().toUpperCase().trim();

                if (input.isEmpty()) {
                    System.out.println(App.RED + "Input cannot be empty. Please try again." + App.RESET);
                    continue;
                }

                // Search in database for either license plate or license card no
                String searchQuery = "SELECT license_plate, vehicle_type, owner_name, owner_phone, individual_license_card_no "
                        + "FROM vehicles WHERE license_plate = ? OR individual_license_card_no = ?";
                PreparedStatement searchStmt = con.prepareStatement(searchQuery);
                searchStmt.setString(1, input);
                searchStmt.setString(2, input);
                ResultSet rs = searchStmt.executeQuery();

                if (rs.next()) {
                    licensePlate = rs.getString("license_plate");
                    vehicleType = rs.getString("vehicle_type");
                    ownerName = rs.getString("owner_name");
                    ownerPhone = rs.getString("owner_phone"); // ✅ properly scoped now
                    licenseCardNo = rs.getString("individual_license_card_no");

                    System.out.println(App.GREEN + "✓ Vehicle Found: " + licensePlate + " | " + vehicleType + " | " + ownerName + App.RESET);
                    break;
                } else {
                    System.out.println(App.RED + "❌ No vehicle found with this license plate or license card number. Please try again." + App.RESET);
                }
            }

            // Violation type selection
            System.out.println(App.YELLOW + "\nSelect Violation Type:" + App.RESET);
            String[] violations = {"Speeding", "Red Light", "Illegal Parking", "No Helmet", "No Seat Belt",
                                   "Drunk Driving", "Overloading", "No Insurance", "Other"};
            double[] fines = {1000, 1000, 500, 1000, 1000, 10000, 2000, 2000, 100};

            for (int i = 0; i < violations.length; i++) {
                System.out.println(App.BLUE + (i + 1) + ". " + App.GREEN + violations[i] + " - ₹" + fines[i] + App.RESET);
            }

            System.out.print(App.YELLOW + "Choose violation type (1-9): " + App.RESET);
            int violationChoice = scanner.nextInt();
            scanner.nextLine();

            String violationType;
            double fineAmount;

            if (violationChoice >= 1 && violationChoice <= 9) {
                violationType = violations[violationChoice - 1];
                fineAmount = fines[violationChoice - 1];

                if (violationChoice == 9) {
                    System.out.print(App.YELLOW + "Enter Custom Violation Type: " + App.RESET);
                    violationType = scanner.nextLine();
                    System.out.print(App.YELLOW + "Enter Fine Amount: " + App.RESET);
                    fineAmount = scanner.nextDouble();
                    scanner.nextLine();
                }
            } else {
                violationType = "Other Violation";
                fineAmount = 100.00;
            }

            System.out.print(App.YELLOW + "Enter Location: " + App.RESET);
            String location = scanner.nextLine();

            // Generate and save violation
            String challanNo = generateChallanNumber(con);
            String insertQuery = "INSERT INTO violations (challan_no, license_plate, vehicle_type, violation_type, "
                               + "location, fine_amount, officer_id, status, individual_license_no) "
                               + "VALUES (?, ?, ?, ?, ?, ?, ?, 'Pending', ?)";

            PreparedStatement pst = con.prepareStatement(insertQuery);
            pst.setString(1, challanNo);
            pst.setString(2, licensePlate);
            pst.setString(3, vehicleType);
            pst.setString(4, violationType);
            pst.setString(5, location);
            pst.setDouble(6, fineAmount);
            pst.setInt(7, officerId);
            pst.setString(8, licenseCardNo);

            if (pst.executeUpdate() > 0) {
                System.out.println(App.GREEN + App.BOLD + "\n✓ Violation Recorded Successfully!" + App.RESET);
                System.out.println(App.GREEN + "🧾 Challan No: " + challanNo + App.RESET);
                System.out.println(App.GREEN + "🚗 Vehicle: " + licensePlate + " | " + vehicleType + App.RESET);
                System.out.println(App.GREEN + "📝 Violation: " + violationType + " | 💰 Fine: ₹" + fineAmount + App.RESET);
                System.out.println(App.GREEN + "📍 Location: " + location + App.RESET);
                System.out.println(App.CYAN + "💡 Inform citizen to use Challan No: " + challanNo + " for payment" + App.RESET);

                // ✅ Send SMS to vehicle owner
                if (ownerPhone != null && !ownerPhone.trim().isEmpty()) {
                    System.out.println(App.YELLOW + "\nSending SMS notification..." + App.RESET);
                    boolean smsSent = sms_sender.sendViolationSMS(ownerPhone, ownerName, challanNo, violationType, fineAmount, location);

                    if (smsSent) {
                        System.out.println(App.GREEN + "✅ SMS notification sent successfully!" + App.RESET);
                    } else {
                        System.out.println(App.RED + "❌ Failed to send SMS notification." + App.RESET);
                    }
                } else {
                    System.out.println(App.YELLOW + "⚠️ No phone number found for vehicle owner. SMS not sent." + App.RESET);
                }
            }

        } catch (SQLException e) {
            System.out.println(App.RED + "Database error: " + e.getMessage() + App.RESET);
        }
    }

    
    // Generate unique challan number
    static String generateChallanNumber(Connection con) throws SQLException {
        // Get the last violation ID to generate sequential challan number
        String query = "SELECT MAX(violation_id) as max_id FROM violations";
        Statement stmt = con.createStatement();
        ResultSet rs = stmt.executeQuery(query);
        
        int nextId = 1;
        if (rs.next()) {
            nextId = rs.getInt("max_id") + 1;
        }
        
        // Format: CH2024000001 (CH + YYYY + 6-digit sequential number)
        String year = java.time.Year.now().toString();
        return "CH" + year + String.format("%06d", nextId);
    }
    
    // 2. View My Violations
    static void viewMyViolations(Connection con, int officerId) {
        System.out.println(App.CYAN + App.BOLD + "\n=== My Recorded Violations ===" + App.RESET);
        
        try {
            String query = "SELECT violation_id, challan_no, license_plate, violation_type, violation_date, location, fine_amount, status FROM violations WHERE officer_id = ? ORDER BY violation_date DESC";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, officerId);
            
            ResultSet rs = pst.executeQuery();
            
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                System.out.println(App.BLUE + App.BOLD + "🧾 Challan No: " + rs.getString("challan_no") + App.RESET);
                System.out.println(App.GREEN + "   🚗 Vehicle: " + rs.getString("license_plate") + App.RESET);
                System.out.println(App.GREEN + "   📝 Violation: " + rs.getString("violation_type") + App.RESET);
                System.out.println(App.GREEN + "   📅 Date: " + rs.getTimestamp("violation_date") + App.RESET);
                System.out.println(App.GREEN + "   📍 Location: " + rs.getString("location") + App.RESET);
                System.out.println(App.YELLOW + "   💰 Fine: ₹" + rs.getDouble("fine_amount") + App.RESET);
                System.out.println(App.GREEN + "   📊 Status: " + getStatusWithColor(rs.getString("status")) + App.RESET);
                System.out.println(App.CYAN + "   ──────────────────────────" + App.RESET);
            }
            
            if (!hasData) {
                System.out.println(App.YELLOW + "No violations recorded yet." + App.RESET);
            }
            
        } catch (SQLException e) {
            System.out.println(App.RED + "Error retrieving violations: " + e.getMessage() + App.RESET);
        }
    }
    
    // 3. Search Violation by License Plate
    static void searchViolationByPlate(Connection con, Scanner scanner) {
        System.out.println(App.CYAN + App.BOLD + "\n=== Search Violation by License Plate ===" + App.RESET);
        
        try {
            System.out.print(App.YELLOW + "Enter License Plate to search: " + App.RESET);
            String licensePlate = scanner.nextLine().toUpperCase();
            
            String query = "SELECT v.violation_id, v.challan_no, v.license_plate, v.violation_type, v.violation_date, v.location, v.fine_amount, v.status, t.full_name as officer_name FROM violations v LEFT JOIN traffic_officers t ON v.officer_id = t.officer_id WHERE v.license_plate = ? ORDER BY v.violation_date DESC";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, licensePlate);
            
            ResultSet rs = pst.executeQuery();
            
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                System.out.println(App.BLUE + App.BOLD + "🧾 Challan No: " + rs.getString("challan_no") + App.RESET);
                System.out.println(App.GREEN + "   🚗 Vehicle: " + rs.getString("license_plate") + App.RESET);
                System.out.println(App.GREEN + "   📝 Violation: " + rs.getString("violation_type") + App.RESET);
                System.out.println(App.GREEN + "   📅 Date: " + rs.getTimestamp("violation_date") + App.RESET);
                System.out.println(App.GREEN + "   📍 Location: " + rs.getString("location") + App.RESET);
                System.out.println(App.YELLOW + "   💰 Fine: ₹" + rs.getDouble("fine_amount") + App.RESET);
                System.out.println(App.GREEN + "   📊 Status: " + getStatusWithColor(rs.getString("status")) + App.RESET);
                System.out.println(App.GREEN + "   👮 Officer: " + rs.getString("officer_name") + App.RESET);
                System.out.println(App.CYAN + "   ──────────────────────────" + App.RESET);
            }
            
            if (!hasData) {
                System.out.println(App.RED + "No violations found for license plate: " + licensePlate + App.RESET);
            }
            
        } catch (SQLException e) {
            System.out.println(App.RED + "Error searching violations: " + e.getMessage() + App.RESET);
        }
    }
    
    // 4. Update Violation Status
    static void updateViolationStatus(Connection con, int officerId, Scanner scanner) {
        System.out.println(App.CYAN + App.BOLD + "\n=== Update Violation Status ===" + App.RESET);
        
        try {
            System.out.print(App.YELLOW + "Enter Violation ID to update: " + App.RESET);
            int violationId = scanner.nextInt();
            scanner.nextLine(); // Consume newline
            
            // Check if violation exists and belongs to this officer
            String checkQuery = "SELECT * FROM violations WHERE violation_id = ? AND officer_id = ?";
            PreparedStatement checkStmt = con.prepareStatement(checkQuery);
            checkStmt.setInt(1, violationId);
            checkStmt.setInt(2, officerId);
            
            ResultSet rs = checkStmt.executeQuery();
            if (!rs.next()) {
                System.out.println(App.RED + "Violation not found or you don't have permission to update it." + App.RESET);
                return;
            }
            
            System.out.println(App.GREEN + "Current Status: " + getStatusWithColor(rs.getString("status")) + App.RESET);
            System.out.println(App.YELLOW + "Select New Status:" + App.RESET);
            System.out.println(App.BLUE + "1. " + App.GREEN + "Pending" + App.RESET);
            System.out.println(App.BLUE + "2. " + App.GREEN + "Paid" + App.RESET);
            System.out.println(App.BLUE + "3. " + App.GREEN + "Contested" + App.RESET);
            System.out.print(App.YELLOW + "Choose status (1-3): " + App.RESET);
            int statusChoice = scanner.nextInt();
            scanner.nextLine(); // Consume newline
            
            String newStatus = "";
            switch (statusChoice) {
                case 1:
                    newStatus = "Pending";
                    break;
                case 2:
                    newStatus = "Paid";
                    break;
                case 3:
                    newStatus = "Contested";
                    break;
                default:
                    System.out.println(App.RED + "Invalid choice. Status remains unchanged." + App.RESET);
                    return;
            }
            
            // Update status
            String updateQuery = "UPDATE violations SET status = ? WHERE violation_id = ?";
            PreparedStatement updateStmt = con.prepareStatement(updateQuery);
            updateStmt.setString(1, newStatus);
            updateStmt.setInt(2, violationId);
            
            int rowsAffected = updateStmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println(App.GREEN + App.BOLD + "✓ Violation status updated successfully to: " + getStatusWithColor(newStatus) + App.RESET);
            } else {
                System.out.println(App.RED + "Failed to update violation status." + App.RESET);
            }
            
        } catch (SQLException e) {
            System.out.println(App.RED + "Database error: " + e.getMessage() + App.RESET);
        }
    }
    
    // Helper method to get colored status
    private static String getStatusWithColor(String status) {
        switch (status) {
            case "Pending": return App.RED + "⏳ " + status + App.RESET;
            case "Paid": return App.GREEN + "✅ " + status + App.RESET;
            case "Contested": return App.YELLOW + "⚖️ " + status + App.RESET;
            default: return "📄 " + status;
        }
    }
}