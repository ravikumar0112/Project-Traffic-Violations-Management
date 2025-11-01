package com.trafficviolation.project.Citizen;

import java.sql.*;
import java.util.Scanner;
import java.util.Random;

import com.trafficviolation.project.App;

public class Citizen {
    
    static public void citizenProfile() {
        System.out.println(App.CYAN + App.BOLD + "********* Citizen Portal ********" + App.RESET);
        Scanner din = new Scanner(System.in);
        
        while (true) {
            System.out.println(App.BLUE + "1. " + App.GREEN + "Check Violations by Challan/Vehicle No" + App.RESET);
            System.out.println(App.BLUE + "2. " + App.GREEN + "Pay Fine" + App.RESET);
            System.out.println(App.BLUE + "3. " + App.YELLOW + "View Payment History" + App.RESET);
            System.out.println(App.BLUE + "4. " + App.RED + "Back to Main Menu" + App.RESET);
            System.out.print(App.YELLOW + "Choose option: " + App.RESET);
            
            int choice = din.nextInt();
            din.nextLine(); // Consume newline
            
            switch (choice) {
                case 1:
                    checkViolations(din);
                    break;
                case 2:
                    payFine(din);
                    break;
                case 3:
                    viewPaymentHistory(din);
                    break;
                case 4:
                    System.out.println(App.GREEN + "Returning to main menu..." + App.RESET);
                    App.menu();
                    return;
                default:
                    System.out.println(App.RED + "Invalid option! Please try again." + App.RESET);
            }
        }
    }
    
    // 1. Check Violations by Challan No or Vehicle No
    static void checkViolations(Scanner scanner) {
        System.out.println(App.CYAN + App.BOLD + "\n=== Check Violations ===" + App.RESET);
        
        try {
            Connection con = getConnection();
            
            System.out.println(App.YELLOW + "Search by:" + App.RESET);
            System.out.println(App.BLUE + "1. " + App.GREEN + "Challan Number" + App.RESET);
            System.out.println(App.BLUE + "2. " + App.GREEN + "Vehicle Number" + App.RESET);
            System.out.print(App.YELLOW + "Choose option (1-2): " + App.RESET);
            
            int searchType = scanner.nextInt();
            scanner.nextLine(); // Consume newline
            
            String query = "";
            String searchParam = "";
            
            if (searchType == 1) {
                System.out.print(App.YELLOW + "Enter Challan Number: " + App.RESET);
                searchParam = scanner.nextLine().toUpperCase().trim();
                query = "SELECT v.violation_id, v.challan_no, v.license_plate, v.vehicle_type, v.violation_type, " +
                       "v.violation_date, v.location, v.fine_amount, v.status, " +
                       "t.full_name as officer_name " +
                       "FROM violations v " +
                       "LEFT JOIN traffic_officers t ON v.officer_id = t.officer_id " +
                       "WHERE v.challan_no = ? " +
                       "ORDER BY v.violation_date DESC";
            } else if (searchType == 2) {
                System.out.print(App.YELLOW + "Enter Vehicle License Plate: " + App.RESET);
                searchParam = scanner.nextLine().toUpperCase().trim();
                query = "SELECT v.violation_id, v.challan_no, v.license_plate, v.vehicle_type, v.violation_type, " +
                       "v.violation_date, v.location, v.fine_amount, v.status, " +
                       "t.full_name as officer_name " +
                       "FROM violations v " +
                       "LEFT JOIN traffic_officers t ON v.officer_id = t.officer_id " +
                       "WHERE v.license_plate = ? " +
                       "ORDER BY v.violation_date DESC";
            } else {
                System.out.println(App.RED + "Invalid option!" + App.RESET);
                return;
            }
            
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, searchParam);
            ResultSet rs = pst.executeQuery();
            
            boolean hasViolations = false;
            double totalPendingFines = 0;
            double totalPaidFines = 0;
            int violationCount = 0;
            
            System.out.println(App.PURPLE + App.BOLD + "\n📋 Violation Report" + App.RESET);
            System.out.println(App.WHITE + "==========================================" + App.RESET);
            
            while (rs.next()) {
                hasViolations = true;
                violationCount++;
                
                String status = rs.getString("status");
                double fineAmount = rs.getDouble("fine_amount");
                
                if ("Pending".equals(status)) {
                    totalPendingFines += fineAmount;
                } else if ("Paid".equals(status)) {
                    totalPaidFines += fineAmount;
                }
                
                System.out.println(App.BLUE + App.BOLD + "🧾 Challan No: " + rs.getString("challan_no") + App.RESET);
                System.out.println(App.GREEN + "   🚗 Vehicle: " + rs.getString("license_plate") + App.RESET);
                System.out.println(App.GREEN + "   📝 Type: " + rs.getString("violation_type") + App.RESET);
                System.out.println(App.GREEN + "   🚙 Vehicle Type: " + rs.getString("vehicle_type") + App.RESET);
                System.out.println(App.GREEN + "   📅 Date: " + rs.getTimestamp("violation_date") + App.RESET);
                System.out.println(App.GREEN + "   📍 Location: " + rs.getString("location") + App.RESET);
                System.out.println(App.GREEN + "   💰 Fine: ₹" + fineAmount + App.RESET);
                System.out.println(App.GREEN + "   📊 Status: " + getStatusWithColor(status) + App.RESET);
                System.out.println(App.GREEN + "   👮 Officer: " + rs.getString("officer_name") + App.RESET);
                System.out.println(App.CYAN + "   ──────────────────────────" + App.RESET);
            }
            
            if (!hasViolations) {
                System.out.println(App.RED + "❌ No violations found!" + App.RESET);
            } else {
                System.out.println(App.PURPLE + App.BOLD + "📊 Summary:" + App.RESET);
                System.out.println(App.CYAN + "   • Total Violations: " + violationCount + App.RESET);
                System.out.println(App.YELLOW + "   • Pending Fines: ₹" + totalPendingFines + App.RESET);
                System.out.println(App.GREEN + "   • Paid Fines: ₹" + totalPaidFines + App.RESET);
                
                if (totalPendingFines > 0) {
                    System.out.println(App.RED + App.BOLD + "   ⚠️  You have pending fines that need to be paid!" + App.RESET);
                } else {
                    System.out.println(App.GREEN + App.BOLD + "   ✅ All fines are paid!" + App.RESET);
                }
            }
            
            con.close();
            
        } catch (Exception e) {
            System.out.println(App.RED + "❌ Error checking violations: " + e.getMessage() + App.RESET);
        }
    }
    
 // 2. Pay Fine with Transaction ID
    static void payFine(Scanner scanner) {
        System.out.println(App.CYAN + App.BOLD + "\n=== Pay Fine ===" + App.RESET);
        
        try {
            Connection con = getConnection();
            
            System.out.println(App.YELLOW + "Pay by:" + App.RESET);
            System.out.println(App.BLUE + "1. " + App.GREEN + "Challan Number" + App.RESET);
            System.out.println(App.BLUE + "2. " + App.GREEN + "Vehicle Number" + App.RESET);
            System.out.print(App.YELLOW + "Choose option (1-2): " + App.RESET);
            
            int payType = scanner.nextInt();
            scanner.nextLine(); // Consume newline
            
            String query = "";
            String searchParam = "";
            
            if (payType == 1) {
                System.out.print(App.YELLOW + "Enter Challan Number: " + App.RESET);
                searchParam = scanner.nextLine().toUpperCase().trim();
                query = "SELECT violation_id, challan_no, license_plate, violation_type, fine_amount, status " +
                       "FROM violations WHERE challan_no = ? AND status = 'Pending'";
            } else if (payType == 2) {
                System.out.print(App.YELLOW + "Enter Vehicle License Plate: " + App.RESET);
                searchParam = scanner.nextLine().toUpperCase().trim();
                query = "SELECT violation_id, challan_no, license_plate, violation_type, fine_amount, status " +
                       "FROM violations WHERE license_plate = ? AND status = 'Pending'";
            } else {
                System.out.println(App.RED + "Invalid option!" + App.RESET);
                return;
            }
            
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, searchParam);
            ResultSet rs = pst.executeQuery();
            
            boolean hasPendingFines = false;
            double totalPendingAmount = 0;
            int violationCount = 0;
            
            System.out.println(App.PURPLE + App.BOLD + "\n💰 Pending Fines" + App.RESET);
            System.out.println(App.WHITE + "==========================================" + App.RESET);
            
            while (rs.next()) {
                hasPendingFines = true;
                violationCount++;
                double fineAmount = rs.getDouble("fine_amount");
                totalPendingAmount += fineAmount;
                
                System.out.println(App.BLUE + "🧾 Challan No: " + rs.getString("challan_no") + App.RESET);
                System.out.println(App.GREEN + "   🚗 Vehicle: " + rs.getString("license_plate") + App.RESET);
                System.out.println(App.GREEN + "   📝 Type: " + rs.getString("violation_type") + App.RESET);
                System.out.println(App.YELLOW + "   💰 Amount: ₹" + fineAmount + App.RESET);
                System.out.println(App.CYAN + "   ──────────────────────────" + App.RESET);
            }
            
            if (!hasPendingFines) {
                System.out.println(App.GREEN + App.BOLD + "✅ No pending fines found!" + App.RESET);
                con.close();
                return;
            }
            
            System.out.println(App.PURPLE + App.BOLD + "💵 Total Amount Due: ₹" + totalPendingAmount + App.RESET);
            System.out.print(App.YELLOW + "Do you want to pay all pending fines? (yes/no): " + App.RESET);
            String confirm = scanner.nextLine().toLowerCase();
            
            if ("yes".equals(confirm) || "y".equals(confirm)) {
                System.out.println(App.YELLOW + "\n💳 Select Payment Method:" + App.RESET);
                System.out.println(App.BLUE + "1. " + App.GREEN + "Credit Card" + App.RESET);
                System.out.println(App.BLUE + "2. " + App.GREEN + "Debit Card" + App.RESET);
                System.out.println(App.BLUE + "3. " + App.GREEN + "UPI" + App.RESET);
                System.out.println(App.BLUE + "4. " + App.GREEN + "Net Banking" + App.RESET);
                System.out.print(App.YELLOW + "Choose payment method (1-4): " + App.RESET);
                int paymentMethod = scanner.nextInt();
                scanner.nextLine(); // Consume newline
                
                String paymentMethodStr = "";
                String bankName = "";
                
                switch (paymentMethod) {
                    case 1: 
                        paymentMethodStr = "Credit Card";
                        bankName = getRandomBank();
                        break;
                    case 2: 
                        paymentMethodStr = "Debit Card";
                        bankName = getRandomBank();
                        break;
                    case 3: 
                        paymentMethodStr = "UPI";
                        bankName = getRandomBank();
                        break;
                    case 4: 
                        paymentMethodStr = "Net Banking";
                        bankName = getRandomBank();
                        break;
                    default: 
                        paymentMethodStr = "Other";
                        bankName = "Other Bank";
                }
                
                // Generate random transaction ID
                String transactionId = "TXN" + System.currentTimeMillis() + new Random().nextInt(1000);
                
                // Update violation status to Paid and record payment with transaction ID
                String updateQuery = "UPDATE violations SET status = 'Paid' WHERE " + 
                                   (payType == 1 ? "challan_no = ?" : "license_plate = ?") + " AND status = 'Pending'";
                PreparedStatement updateStmt = con.prepareStatement(updateQuery);
                updateStmt.setString(1, searchParam);
                int updatedRows = updateStmt.executeUpdate();
                
                // Record payment with transaction ID and bank name
                String paymentQuery = "INSERT INTO payments (violation_id, amount_paid, payment_method, transaction_id, bank_name) " +
                                    "SELECT violation_id, fine_amount, ?, ?, ? FROM violations WHERE " + 
                                    (payType == 1 ? "challan_no = ?" : "license_plate = ?") + " AND status = 'Paid'";
                PreparedStatement paymentStmt = con.prepareStatement(paymentQuery);
                paymentStmt.setString(1, paymentMethodStr);
                paymentStmt.setString(2, transactionId);
                paymentStmt.setString(3, bankName);
                paymentStmt.setString(4, searchParam);
                paymentStmt.executeUpdate();
                
                if (updatedRows > 0) {
                    System.out.println(App.GREEN + App.BOLD + "\n✅ Payment successful! " + updatedRows + " fines paid." + App.RESET);
                    System.out.println(App.GREEN + "💰 Total Paid: ₹" + totalPendingAmount + App.RESET);
                    System.out.println(App.GREEN + "💳 Payment Method: " + paymentMethodStr + App.RESET);
                    System.out.println(App.GREEN + "🏦 Bank Name: " + bankName + App.RESET);
                    System.out.println(App.GREEN + "🔢 Transaction ID: " + transactionId + App.RESET);
                    
                    // Update the PDF generator call to include payment method and bank name
                    com.trafficviolation.project.PdfGenerator.PdfGenerator.generatePaymentReceipt(transactionId, paymentMethodStr, bankName);
                    System.out.println(App.GREEN + "📧 Receipt has been generated." + App.RESET);
                    System.out.println(App.CYAN + "💾 Save Transaction ID for reference: " + transactionId + App.RESET);
                }
                
            } else {
                System.out.println(App.YELLOW + "❌ Payment cancelled." + App.RESET);
            }
            
            con.close();
            
        } catch (Exception e) {
            System.out.println(App.RED + "❌ Error processing payment: " + e.getMessage() + App.RESET);
        }
    }

    //helper method
    private static String getRandomBank() {
        String[] banks = {
            "State Bank of India (SBI)","HDFC Bank","ICICI Bank","Axis Bank","Punjab National Bank (PNB)","Bank of Baroda","Canara Bank","Union Bank of India",
            "Bank of India","IndusInd Bank","Kotak Mahindra Bank","Yes Bank","IDBI Bank","Central Bank of India"
        };
        Random random = new Random();
        return banks[random.nextInt(banks.length)];
    }

    // Also update the viewPaymentHistory method to show bank name
    static void viewPaymentHistory(Scanner scanner) {
        System.out.println(App.CYAN + App.BOLD + "\n=== Payment History ===" + App.RESET);
        
        try {
            Connection con = getConnection();
            
            System.out.print(App.YELLOW + "Enter License Plate Number: " + App.RESET);
            String licensePlate = scanner.nextLine().toUpperCase().trim();
            
            String query = "SELECT p.payment_id, p.payment_date, p.amount_paid, p.payment_method, p.transaction_id, " +
                          "p.bank_name, v.violation_type, v.violation_date " +
                          "FROM payments p " +
                          "JOIN violations v ON p.violation_id = v.violation_id " +
                          "WHERE v.license_plate = ? " +
                          "ORDER BY p.payment_date DESC";
            
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, licensePlate);
            ResultSet rs = pst.executeQuery();
            
            boolean hasPayments = false;
            double totalPaid = 0;
            int paymentCount = 0;
            
            System.out.println(App.PURPLE + App.BOLD + "\n💰 Payment History for: " + licensePlate + App.RESET);
            System.out.println(App.WHITE + "==========================================" + App.RESET);
            
            while (rs.next()) {
                hasPayments = true;
                paymentCount++;
                double amountPaid = rs.getDouble("amount_paid");
                totalPaid += amountPaid;
                
                System.out.println(App.BLUE + App.BOLD + "🔢 Transaction ID: " + rs.getString("transaction_id") + App.RESET);
                System.out.println(App.GREEN + "   📝 Violation: " + rs.getString("violation_type") + App.RESET);
                System.out.println(App.GREEN + "   📅 Violation Date: " + rs.getTimestamp("violation_date") + App.RESET);
                System.out.println(App.YELLOW + "   💰 Paid: ₹" + amountPaid + App.RESET);
                System.out.println(App.GREEN + "   📅 Payment Date: " + rs.getTimestamp("payment_date") + App.RESET);
                System.out.println(App.CYAN + "   💳 Method: " + getPaymentMethodWithIcon(rs.getString("payment_method")) + App.RESET);
                System.out.println(App.CYAN + "   🏦 Bank: " + rs.getString("bank_name") + App.RESET);
                System.out.println(App.CYAN + "   ──────────────────────────" + App.RESET);
            }
            
            if (!hasPayments) {
                System.out.println(App.YELLOW + "📭 No payment history found for license plate: " + licensePlate + App.RESET);
            } else {
                System.out.println(App.PURPLE + App.BOLD + "📊 Payment Summary:" + App.RESET);
                System.out.println(App.CYAN + "   • Total Payments: " + paymentCount + App.RESET);
                System.out.println(App.GREEN + "   • Total Amount Paid: ₹" + totalPaid + App.RESET);
                System.out.println(App.GREEN + App.BOLD + "   ✅ All payments are completed successfully!" + App.RESET);
            }
            
            con.close();
            
        } catch (Exception e) {
            System.out.println(App.RED + "❌ Error retrieving payment history: " + e.getMessage() + App.RESET);
        }
    }
    
    // Helper method to get database connection
    private static Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/Traffic_violation", 
            "root", 
            "root"
        );
    }
    // Helper method to get colored status with emojis
    private static String getStatusWithColor(String status) {
        switch (status) {
            case "Pending": return App.RED + "⏳ " + status + App.RESET;
            case "Paid": return App.GREEN + "✅ " + status + App.RESET;
            case "Contested": return App.YELLOW + "⚖️ " + status + App.RESET;
            default: return "📄 " + status;
        }
    }
    // Helper method to get payment method with icons
    private static String getPaymentMethodWithIcon(String method) {
        switch (method) {
            case "Credit Card": return "💳 " + method;
            case "Debit Card": return "💳 " + method;
            case "UPI": return "📱 " + method;
            case "Net Banking": return "🏦 " + method;
            default: return "💸 " + method;
        }
    }
}