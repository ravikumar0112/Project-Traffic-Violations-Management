package com.trafficviolation.project.Admin;


import java.sql.*;
import java.util.Scanner;

import com.trafficviolation.project.App;
import com.trafficviolation.project.PdfGenerator.PdfGenerator;

public class Admin {
    
    static public void adminProfile() {
        String username, password;
        System.out.println("********* Admin Login ********");
        Scanner din = new Scanner(System.in);
        System.out.println("Admin UserName:");
        username = din.next();
        System.out.println("Admin Password:");
        password = din.next();
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/Traffic_violation", 
                "root", 
                "root" // Replace with your MySQL password
            );
            
            String query = "SELECT * FROM adminlogin WHERE ausername = ? AND apassword = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, username);
            pst.setString(2, password);
            
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                System.out.println("Login Successful! Welcome Admin.");
                adminMenu(con);
            } else {
                System.out.println("Invalid credentials! Please try again.");
                adminProfile();
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    static void adminMenu(Connection con) {
        Scanner din = new Scanner(System.in);
        while (true) {
            System.out.println(App.PURPLE + App.BOLD + "\n********* Admin Menu ********" + App.RESET);
            System.out.println(App.BLUE + "1. " + App.GREEN + "Add Traffic Officer" + App.RESET);
            System.out.println(App.BLUE + "2. " + App.GREEN + "View All Traffic Officers" + App.RESET);
            System.out.println(App.BLUE + "3. " + App.GREEN + "View All Violations" + App.RESET);
            System.out.println(App.BLUE + "4. " + App.GREEN + "Generate Reports" + App.RESET);
            System.out.println(App.BLUE + "5. " + App.GREEN + "Print Violation Report" + App.RESET);
            System.out.println(App.BLUE + "6. " + App.RED + "Logout" + App.RESET);
            System.out.print(App.YELLOW + "Choose option: " + App.RESET);
            
            int choice = din.nextInt();
            din.nextLine(); // Consume newline
            
            switch (choice) {
                case 1:
                    addTrafficofficer(con, din);
                    break;
                case 2:
                    viewAllOfficers(con);
                    break;
                case 3:
                    viewViolations(con);
                    break;
                case 4:
                    generateReports(con);
                    break;
                case 5:
                    System.out.print(App.YELLOW + "Enter Violation ID: " + App.RESET);
                    int violationId = din.nextInt();
                    PdfGenerator.generateViolationReport(violationId);
                    break;
                case 6:
                    System.out.println(App.GREEN + "Logging out..." + App.RESET);
                    App.menu();
                    return;
                default:
                    System.out.println(App.RED + "Invalid option! Please try again." + App.RESET);
            }
        }
    }
     static void addTrafficofficer(Connection con,Scanner scanner) {
        System.out.println(App.CYAN + App.BOLD + "\n=== Add New Traffic Officer ===" + App.RESET);
        
        try {
        	System.out.print(App.YELLOW + "Enter Officer Username: " + App.RESET);
        	String username = scanner.nextLine().trim();  // trim spaces
        	while (username.isEmpty()) {  // prevent empty username
        	    System.out.print(App.RED + "Username cannot be empty. Enter again: " + App.RESET);
        	    username = scanner.nextLine().trim();
        	}

            
            System.out.print(App.YELLOW + "Enter Officer Password: " + App.RESET);
            String password = scanner.nextLine();
            
            System.out.print(App.YELLOW + "Enter Full Name: " + App.RESET);
            String fullName = scanner.nextLine();
            
            System.out.print(App.YELLOW + "Enter Badge Number: " + App.RESET);
            String badgeNumber = scanner.nextLine();
            
            System.out.print(App.YELLOW + "Enter Station: " + App.RESET);
            String station = scanner.nextLine();
            
            // Check if username already exists
            String checkQuery = "SELECT * FROM traffic_officers WHERE username = ? OR badge_number = ?";
            PreparedStatement checkStmt = con.prepareStatement(checkQuery);
            checkStmt.setString(1, username);
            checkStmt.setString(2, badgeNumber);
            
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next()) {
                System.out.println(App.RED + "Error: Username or Badge Number already exists!" + App.RESET);
                return;
            }
            
            // Insert new officer
            String insertQuery = "INSERT INTO traffic_officers (username, password, full_name, badge_number, station) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(insertQuery);
            pst.setString(1, username);
            pst.setString(2, password);
            pst.setString(3, fullName);
            pst.setString(4, badgeNumber);
            pst.setString(5, station);
            
            int rowsAffected = pst.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println(App.GREEN + "✓ Traffic Officer added successfully!" + App.RESET);
                System.out.println(App.GREEN + "Officer Details:" + App.RESET);
                System.out.println(App.GREEN + "- Username: " + username + App.RESET);
                System.out.println(App.GREEN + "- Name: " + fullName + App.RESET);
                System.out.println(App.GREEN + "- Badge: " + badgeNumber + App.RESET);
                System.out.println(App.GREEN + "- Station: " + station + App.RESET);
            } else {
                System.out.println(App.RED + "Failed to add traffic officer. Please try again." + App.RESET);
            }
            
        } catch (SQLException e) {
            System.out.println(App.RED + "Database error: " + e.getMessage() + App.RESET);
        }
    }    
    static void viewAllOfficers(Connection con) {
        System.out.println(App.CYAN + App.BOLD + "\n=== All Traffic Officers ===" + App.RESET);
        
        try {
            String query = "SELECT officer_id, username, full_name, badge_number, station FROM traffic_officers ORDER BY officer_id";
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                System.out.println(App.BLUE + "Officer ID: " + rs.getInt("officer_id") + App.RESET);
                System.out.println(App.GREEN + "- Username: " + rs.getString("username") + App.RESET);
                System.out.println(App.GREEN + "- Name: " + rs.getString("full_name") + App.RESET);
                System.out.println(App.GREEN + "- Badge: " + rs.getString("badge_number") + App.RESET);
                System.out.println(App.GREEN + "- Station: " + rs.getString("station") + App.RESET);
                System.out.println(App.WHITE + "──────────────────────────────" + App.RESET);
            }
            
            if (!hasData) {
                System.out.println(App.YELLOW + "No traffic officers found in the system." + App.RESET);
            }
            
        } catch (SQLException e) {
            System.out.println(App.RED + "Error retrieving officers: " + e.getMessage() + App.RESET);
        }
    }
    
    // View Violations Method
    static void viewViolations(Connection con) {
        System.out.println(App.CYAN + App.BOLD + "\n=== All Violations ===" + App.RESET);
        
        try {
            String query = "SELECT v.violation_id, v.license_plate, v.violation_type, v.violation_date, " +
                          "v.location, v.fine_amount, v.status, t.full_name as officer_name " +
                          "FROM violations v LEFT JOIN traffic_officers t ON v.officer_id = t.officer_id " +
                          "ORDER BY v.violation_date DESC";
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                System.out.println(App.BLUE + "Violation ID: " + rs.getInt("violation_id") + App.RESET);
                System.out.println(App.GREEN + "- License Plate: " + rs.getString("license_plate") + App.RESET);
                System.out.println(App.GREEN + "- Violation: " + rs.getString("violation_type") + App.RESET);
                System.out.println(App.GREEN + "- Date: " + rs.getTimestamp("violation_date") + App.RESET);
                System.out.println(App.GREEN + "- Location: " + rs.getString("location") + App.RESET);
                System.out.println(App.GREEN + "- Fine: $" + rs.getDouble("fine_amount") + App.RESET);
                System.out.println(App.GREEN + "- Status: " + rs.getString("status") + App.RESET);
                System.out.println(App.GREEN + "- Officer: " + rs.getString("officer_name") + App.RESET);
                System.out.println(App.WHITE + "──────────────────────────────" + App.RESET);
            }
            
            if (!hasData) {
                System.out.println(App.YELLOW + "No violations found in the system." + App.RESET);
            }
            
        } catch (SQLException e) {
            System.out.println(App.RED + "Error retrieving violations: " + e.getMessage() + App.RESET);
        }
    }
    
    // Generate Reports Method
    static void generateReports(Connection con) {
        System.out.println(App.CYAN + App.BOLD + "\n=== System Reports ===" + App.RESET);
        
        try {
            // Total violations report
            String totalQuery = "SELECT COUNT(*) as total_violations, " +
                              "SUM(CASE WHEN status = 'Paid' THEN 1 ELSE 0 END) as paid_violations, " +
                              "SUM(CASE WHEN status = 'Pending' THEN 1 ELSE 0 END) as pending_violations, " +
                              "SUM(CASE WHEN status = 'Paid' THEN fine_amount ELSE 0 END) as total_revenue " +
                              "FROM violations";
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(totalQuery);
            
            if (rs.next()) {
                System.out.println(App.GREEN + "📊 System Statistics:" + App.RESET);
                System.out.println(App.GREEN + "- Total Violations: " + rs.getInt("total_violations") + App.RESET);
                System.out.println(App.GREEN + "- Paid Violations: " + rs.getInt("paid_violations") + App.RESET);
                System.out.println(App.GREEN + "- Pending Violations: " + rs.getInt("pending_violations") + App.RESET);
                System.out.println(App.GREEN + "- Total Revenue: $" + rs.getDouble("total_revenue") + App.RESET);
            }
            
            // Officers count
            String officerQuery = "SELECT COUNT(*) as total_officers FROM traffic_officers";
            ResultSet rs2 = stmt.executeQuery(officerQuery);
            if (rs2.next()) {
                System.out.println(App.GREEN + "- Total Traffic Officers: " + rs2.getInt("total_officers") + App.RESET);
            }
            
        } catch (SQLException e) {
            System.out.println(App.RED + "Error generating reports: " + e.getMessage() + App.RESET);
        }
    }
}