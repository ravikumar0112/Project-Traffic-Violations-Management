package com.trafficviolation.project;

import com.trafficviolation.project.Admin.Admin;
import com.trafficviolation.project.Citizen.Citizen;
import com.trafficviolation.project.Trafficofficer.Trafficofficer;

/**
 * Traffic Violation Management System
 * 
 */
public class App {
    // Color codes for console output
    public static final String RESET = "\u001B[0m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String PURPLE = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";
    
    // Bold and underline
    public static final String BOLD = "\u001B[1m";
    public static final String UNDERLINE = "\u001B[4m";
    
    public static void main(String[] args) {
        menu();
    }
    
    public static void menu() {
        System.out.println(PURPLE + BOLD + "********* Traffic Violation Management System **********" + RESET);
        System.out.println(BLUE + "1. " + GREEN + "Admin Login" + RESET);
        System.out.println(BLUE + "2. " + YELLOW + "Traffic Officer Login" + RESET);
        System.out.println(BLUE + "3. " + CYAN + "Citizen Login" + RESET);
        System.out.println(BLUE + "4. " + RED + " Exit " + RESET);
        
        System.out.println(PURPLE + BOLD + "********************************************" + RESET);
        System.out.println("Select Your Option");
        
        int option;
        java.util.Scanner din = new java.util.Scanner(System.in);
        option = din.nextInt();
        
        switch(option) {
            case 1:
                Admin.adminProfile();
                break;
            case 2:
                Trafficofficer.officerProfile();
                break;
            case 3:
                Citizen.citizenProfile();
                break;
            case 4: 
                System.out.println("Application - End Successfully!");
                System.exit(0);
                break;
            default:
                System.out.println("Invalid Option! Please try again.");
                menu();
        }
    }
}