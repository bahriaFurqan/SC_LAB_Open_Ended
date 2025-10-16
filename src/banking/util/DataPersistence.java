package banking.util;

import banking.model.*;
import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Provides data persistence functionality for the banking system.
 * Handles saving and loading bank data to/from files.
 */
public class DataPersistence {
    private static final String DATA_DIRECTORY = "bank_data";
    private static final String CUSTOMER_FILE = DATA_DIRECTORY + "/customers.dat";
    private static final String ACCOUNT_FILE = DATA_DIRECTORY + "/accounts.dat";
    private static final String COUNTER_FILE = DATA_DIRECTORY + "/counters.dat";

    /**
     * Saves the bank data to files.
     *
     * @param bank The bank instance to save
     * @return true if saving was successful, false otherwise
     */
    public static boolean saveData(Bank bank) {
        try {
            // Create data directory if it doesn't exist
            File directory = new File(DATA_DIRECTORY);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            // Save customers
            try (ObjectOutputStream out = new ObjectOutputStream(
                    new FileOutputStream(CUSTOMER_FILE))) {
                out.writeObject(bank.getAllCustomers());
            }

            // Save accounts
            try (ObjectOutputStream out = new ObjectOutputStream(
                    new FileOutputStream(ACCOUNT_FILE))) {
                out.writeObject(bank.getAllAccounts());
            }

            // Save counters
            try (ObjectOutputStream out = new ObjectOutputStream(
                    new FileOutputStream(COUNTER_FILE))) {
                Map<String, Integer> counters = new HashMap<>();
                counters.put("customerIdCounter", Bank.getCustomerIdCounter());
                counters.put("accountNumberCounter", Bank.getAccountNumberCounter());
                out.writeObject(counters);
            }

            System.out.println("Bank data saved successfully.");
            return true;
        } catch (IOException e) {
            System.err.println("Error saving bank data: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Loads the bank data from files.
     *
     * @return A new Bank instance populated with the loaded data, or null if loading fails
     */
    @SuppressWarnings("unchecked")
    public static Bank loadData() {
        try {
            File customerFile = new File(CUSTOMER_FILE);
            File accountFile = new File(ACCOUNT_FILE);
            File counterFile = new File(COUNTER_FILE);

            // Check if all required data files exist
            if (!customerFile.exists() || !accountFile.exists() || !counterFile.exists()) {
                System.out.println("Some data files not found. Creating a new bank with sample data.");
                return null;
            }

            Bank bank = new Bank(false); // Create empty bank without initializing test data

            // Load counters first
            Map<String, Integer> counters;
            try (ObjectInputStream in = new ObjectInputStream(
                    new FileInputStream(COUNTER_FILE))) {
                counters = (Map<String, Integer>) in.readObject();
            }

            Bank.setCustomerIdCounter(counters.get("customerIdCounter"));
            Bank.setAccountNumberCounter(counters.get("accountNumberCounter"));

            // Load customers
            List<Customer> customers;
            try (ObjectInputStream in = new ObjectInputStream(
                    new FileInputStream(CUSTOMER_FILE))) {
                customers = (List<Customer>) in.readObject();
            }

            // Load accounts
            List<BankAccount> accounts;
            try (ObjectInputStream in = new ObjectInputStream(
                    new FileInputStream(ACCOUNT_FILE))) {
                accounts = (List<BankAccount>) in.readObject();
            }

            // Rebuild the bank data structures
            bank.loadCustomersAndAccounts(customers, accounts);

            System.out.println("Bank data loaded successfully.");
            return bank;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading bank data: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}
