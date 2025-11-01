package com.trafficviolation.project.sms;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;

public class sms_sender {

    // Twilio credentials from your Twilio console
    public static final String ACCOUNT_SID = " ";
    public static final String AUTH_TOKEN = " ";
    public static final String TWILIO_PHONE_NUMBER = " ";

    // If you are still in trial, set this to true
    private static final boolean IS_TRIAL_ACCOUNT = true;

    static {
        // Silence SLF4J warnings (optional)
        System.setProperty("org.slf4j.simpleLogger.defaultLogLevel", "off");
        Twilio.init(ACCOUNT_SID, AUTH_TOKEN);
    }

    // 🔒 Mask phone number for logs
    public static String maskPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.length() < 6) {
            return phoneNumber;
        }
        String cleanNumber = phoneNumber.replaceAll("[^0-9+]", "");

        if (cleanNumber.startsWith("+")) {
            String countryCode = cleanNumber.substring(0, 3);
            return countryCode + "******" + cleanNumber.substring(cleanNumber.length() - 4);
        } else {
            return "******" + cleanNumber.substring(cleanNumber.length() - 4);
        }
    }

    // 📨 Send Traffic Violation SMS
    public static boolean sendViolationSMS(String toPhoneNumber, String ownerName,
                                           String challanNo, String violationType,
                                           double fineAmount, String location) {
        try {
            String formattedNumber = formatPhoneNumber(toPhoneNumber);

            if (formattedNumber == null) {
                System.out.println("❌ Invalid phone number format: " + toPhoneNumber);
                return false;
            }

            // ✂️ Choose message version
            String messageBody;
            if (IS_TRIAL_ACCOUNT) {
                // Short message for trial accounts (to avoid 30044 error)
                messageBody = String.format(
                    "Violation: %s | Challan: %s | Fine ₹%.2f | %s",
                    violationType, challanNo, fineAmount, location
                );
            } else {
                // Full detailed message for production
                messageBody = String.format(
                    "🚨 Traffic Violation Alert 🚨\n" +
                    "Dear %s,\n" +
                    "Challan No: %s\n" +
                    "Violation: %s\n" +
                    "Location: %s\n" +
                    "Fine: ₹%.2f\n" +
                    "Pay online or visit traffic office.\n" +
                    "- Traffic Police",
                    ownerName, challanNo, violationType, location, fineAmount
                );
            }

            // Send SMS via Twilio
            Message twilioMessage = Message.creator(
                new com.twilio.type.PhoneNumber(formattedNumber),
                new com.twilio.type.PhoneNumber(TWILIO_PHONE_NUMBER),
                messageBody
            ).create();

            System.out.println("✅ SMS sent to " + maskPhoneNumber(toPhoneNumber));
            System.out.println("✅ SMS notification sent successfully!");
            return true;

        } catch (Exception e) {
            System.out.println("❌ Failed to send SMS: " + e.getMessage());
            return false;
        }
    }

    // 📞 Format phone number for Twilio
    private static String formatPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return null;
        }

        String cleanNumber = phoneNumber.replaceAll("[^0-9+]", "");

        if (cleanNumber.startsWith("+")) {
            return cleanNumber;
        }
        if (cleanNumber.matches("^[6-9]\\d{9}$")) {
            return "+91" + cleanNumber;  // Default to India
        }
        if (cleanNumber.matches("^91[6-9]\\d{9}$")) {
            return "+" + cleanNumber;
        }
        return null;
    }
}
