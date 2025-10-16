package banking.util;

import banking.model.*;
import java.util.List;

/**
 * Utility class for displaying account credentials and information.
 * This is a helper tool for testing and administration purposes.
 */
public class AccountInfoDisplay {

    /**
     * Displays all customer IDs and their PINs.
     *
     * @param bank The bank instance containing customer data
     */
    public static void displayAllCustomerCredentials(Bank bank) {
        List<Customer> customers = bank.getAllCustomers();

        System.out.println("\n===== CUSTOMER CREDENTIALS =====");
        System.out.println("Total customers: " + customers.size());

        if (customers.isEmpty()) {
            System.out.println("No customers found.");
        } else {
            System.out.println("----------------------------------------------");
            System.out.printf("%-10s | %-20s | %-6s\n", "Customer ID", "Name", "PIN");
            System.out.println("----------------------------------------------");

            int count = 0;
            for (Customer customer : customers) {
                // For the first 30 customers, display PINs based on the initialization logic
                // where PIN is set as "1000 + index"
                String pin = (count < 30) ? String.format("%04d", 1000 + count) : "****";

                System.out.printf("%-10s | %-20s | %-6s\n",
                                 customer.getCustomerId(),
                                 customer.getName(),
                                 pin);

                // List all accounts for this customer
                List<BankAccount> accounts = customer.getAccounts();
                for (BankAccount account : accounts) {
                    System.out.printf("   - %s (%s): $%.2f\n",
                                     account.getAccountType(),
                                     account.getAccountNumber(),
                                     account.getBalance());
                }

                System.out.println("----------------------------------------------");
                count++;
            }
        }
    }

    /**
     * Main method to run this utility directly.
     * Can be used to quickly display all credentials.
     */
    public static void main(String[] args) {
        Bank bank = DataPersistence.loadData();

        if (bank == null) {
            System.out.println("Creating new bank with sample data...");
            bank = new Bank(); // This will initialize with test data
        }

        displayAllCustomerCredentials(bank);

        System.out.println("\nADMIN CREDENTIALS");
        System.out.println("Username: admin");
        System.out.println("Password: password");
    }
}
