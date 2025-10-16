package banking;

import banking.atm.ATM;
import banking.admin.BankAdministrator;
import banking.model.Bank;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("Starting Banking System...");

        // Initialize the Bank with test data
        Bank bank = new Bank();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while(running) {
            // Display interface selection menu
            System.out.println("\n===== BANKING SYSTEM =====");
            System.out.println("Select an interface:");
            System.out.println("1. ATM (Customer)");
            System.out.println("2. Bank Administrator");
            System.out.println("3. Exit");
            System.out.print("Your choice: ");

            String choice = scanner.nextLine().trim();

            switch(choice) {
                case "1":
                    // Start the ATM interface
                    ATM atm = new ATM(bank);
                    atm.start();
                    break;

                case "2":
                    // Start the Bank Administrator interface
                    BankAdministrator admin = new BankAdministrator(bank);
                    admin.start();
                    break;

                case "3":
                    // Exit the application
                    System.out.println("Thank you for using the Banking System. Goodbye!");
                    running = false;
                    break;

                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }

        scanner.close();
    }
}
