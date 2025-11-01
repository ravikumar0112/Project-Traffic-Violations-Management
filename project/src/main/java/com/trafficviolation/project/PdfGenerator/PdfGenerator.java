package com.trafficviolation.project.PdfGenerator;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.FileOutputStream;
import java.sql.*;
import java.util.Date;

public class PdfGenerator {
    
    
    public static void generatePaymentReceipt(String transactionId, String paymentMethod, String bankName) {
        try {
            Document document = new Document();
            String fileName = "Receipt_" + transactionId + ".pdf";
            PdfWriter.getInstance(document, new FileOutputStream(fileName));
            
            document.open();
            
            
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, BaseColor.BLUE);
            Font headerFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
            Font normalFont = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL);
            
            
            document.add(new Paragraph("TRAFFIC FINE PAYMENT RECEIPT", titleFont));
            document.add(new Paragraph(" "));
            
            
            document.add(new Paragraph("Transaction Details:", headerFont));
            document.add(new Paragraph("Transaction ID: " + transactionId, normalFont));
            document.add(new Paragraph("Date: " + new Date(), normalFont));
            document.add(new Paragraph("Status: PAID", normalFont));
            document.add(new Paragraph(" "));
            
            
            document.add(new Paragraph("Payment Details:", headerFont));
            document.add(new Paragraph("Payment Method: " + paymentMethod, normalFont));
            document.add(new Paragraph("Bank Name: " + bankName, normalFont));
            document.add(new Paragraph(" "));
            
            
            document.add(new Paragraph("Thank you for your payment!", normalFont));
            document.add(new Paragraph("Keep this receipt for your records.", normalFont));
            
            document.close();
            
            System.out.println("📄 PDF Receipt saved: " + fileName);
            
        } catch (Exception e) {
            System.out.println("Error creating PDF: " + e.getMessage());
        }
    }
    
    
    public static void generatePaymentReceipt(String transactionId) {
        generatePaymentReceipt(transactionId, "Not Specified", "Not Specified");
    }
    
    
    public static void generateViolationReport(int violationId) {
        try {
            Connection con = getConnection();
            
            String query = "SELECT v.challan_no, v.license_plate, v.violation_type, " +
                         "v.fine_amount, v.status, t.full_name as officer_name " +
                         "FROM violations v LEFT JOIN traffic_officers t ON v.officer_id = t.officer_id " +
                         "WHERE v.violation_id = ?";
            
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, violationId);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                Document document = new Document();
                String fileName = "Violation_" + rs.getString("challan_no") + ".pdf";
                PdfWriter.getInstance(document, new FileOutputStream(fileName));
                
                document.open();
                
                
                document.add(new Paragraph("VIOLATION REPORT"));
                document.add(new Paragraph(" "));
                document.add(new Paragraph("Challan No: " + rs.getString("challan_no")));
                document.add(new Paragraph("Vehicle: " + rs.getString("license_plate")));
                document.add(new Paragraph("Violation: " + rs.getString("violation_type")));
                document.add(new Paragraph("Fine: ₹" + rs.getDouble("fine_amount")));
                document.add(new Paragraph("Status: " + rs.getString("status")));
                document.add(new Paragraph("Officer: " + rs.getString("officer_name")));
                document.add(new Paragraph(" "));
                document.add(new Paragraph("Report Date: " + new Date()));
                
                document.close();
                
                System.out.println("📄 PDF Report saved: " + fileName);
            }
            
            con.close();
            
        } catch (Exception e) {
            System.out.println("Error creating PDF: " + e.getMessage());
        }
    }
    
    private static Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/Traffic_violation", 
            "root", 
            "root"
        );
    }
}