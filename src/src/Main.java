package src;

import banking.admin.BankAdministrator;
import banking.atm.ATM;
import banking.model.Bank;
import banking.util.DataPersistence;

import java.util.Scanner;

/**
 * Main entry point for the banking system application.
 * Provides options to use the ATM or Bank Administrator interfaces.
 * Handles loading and saving bank data for persistence between sessions.
 */
public class Main {
    private static Bank bank;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("Starting Banking System...");

        // Load bank data or create new bank if data doesn't exist
        bank = DataPersistence.loadData();
        if (bank == null) {
            System.out.println("Creating new bank with sample data...");
            bank = new Bank(); // This will initialize with test data
        }

        boolean running = true;
        while (running) {
            displayMainMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    // Start ATM interface
                    ATM atm = new ATM(bank);
                    atm.start();
                    break;
                case "2":
                    // Start Bank Administrator interface
                    BankAdministrator admin = new BankAdministrator(bank);
                    admin.start();
                    break;
                case "3":
                    // Save data and exit
                    if (DataPersistence.saveData(bank)) {
                        System.out.println("Data saved successfully.");
                    } else {
                        System.out.println("Error saving data. Changes may be lost.");
                    }
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }

        System.out.println("Banking System closed. Goodbye!");
    }

    /**
     * Displays the main application menu.
     */
    private static void displayMainMenu() {
        System.out.println("\n===== BANKING SYSTEM =====");
        System.out.println("1. ATM Interface");
        System.out.println("2. Bank Administrator Interface");
        System.out.println("3. Save & Exit");
        System.out.print("Please select an option: ");
    }
}
