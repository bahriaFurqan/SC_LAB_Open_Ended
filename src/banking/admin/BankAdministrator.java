package banking.admin;

import banking.model.*;

import java.util.List;
import java.util.Scanner;

/**
 * Provides an administrative interface for bank management.
 */
public class BankAdministrator {
    private Bank bank;
    private Scanner scanner;
    private boolean loggedIn;

    /**
     * Creates a new bank administrator interface connected to the specified bank.
     *
     * @param bank The bank to administer
     */
    public BankAdministrator(Bank bank) {
        this.bank = bank;
        this.scanner = new Scanner(System.in);
        this.loggedIn = false;
    }

    /**
     * Starts the bank administrator interface.
     */
    public void start() {
        System.out.println("Starting Bank Administrator Interface...");

        boolean running = true;
        while (running) {
            if (!loggedIn) {
                displayLoginScreen();
                String choice = scanner.nextLine().trim();

                if (choice.equals("1")) {
                    login();
                } else if (choice.equals("2")) {
                    running = false;
                } else {
                    System.out.println("Invalid option. Please try again.");
                }
            } else {
                displayMainMenu();
                String choice = scanner.nextLine().trim();
                running = processMenuChoice(choice);
            }
        }

        System.out.println("Bank Administrator Interface closed.");
    }

    /**
     * Displays the login screen.
     */
    private void displayLoginScreen() {
        System.out.println("\n===== BANK ADMINISTRATOR LOGIN =====");
        System.out.println("1. Login");
        System.out.println("2. Exit");
        System.out.print("Please select an option: ");
    }

    /**
     * Handles the login process.
     */
    private void login() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        if (bank.authenticateAdmin(username, password)) {
            loggedIn = true;
            System.out.println("Login successful! Welcome, Administrator.");
        } else {
            System.out.println("Invalid credentials. Please try again.");
        }
    }

    /**
     * Displays the main menu.
     */
    private void displayMainMenu() {
        System.out.println("\n===== BANK ADMINISTRATOR MENU =====");
        System.out.println("1. View All Customers");
        System.out.println("2. View All Accounts");
        System.out.println("3. Create New Account");
        System.out.println("4. Add New Customer");
        System.out.println("5. Unblock Customer");
        System.out.println("6. Block Customer Account");
        System.out.println("7. Top Up Account");
        System.out.println("0. Logout");
        System.out.print("Your choice: ");
    }

    /**
     * Processes the administrator's menu choice.
     *
     * @param choice The administrator's choice
     * @return true to continue running, false to exit
     */
    private boolean processMenuChoice(String choice) {
        switch (choice) {
            case "1":
                viewAllCustomers();
                return true;
            case "2":
                viewAllAccounts();
                return true;
            case "3":
                createNewAccount();
                return true;
            case "4":
                addNewCustomer();
                return true;
            case "5":
                unblockCustomer();
                return true;
            case "6":
                blockCustomer();
                return true;
            case "7":
                topUpAccount();
                return true;
            case "0":
                loggedIn = false;
                System.out.println("You have been logged out.");
                return true;
            default:
                System.out.println("Invalid option. Please try again.");
                return true;
        }
    }

    /**
     * Displays all customers in the bank.
     */
    private void viewAllCustomers() {
        List<Customer> customers = bank.getAllCustomers();

        System.out.println("\n===== ALL CUSTOMERS =====");
        System.out.println("Total customers: " + customers.size());

        if (customers.isEmpty()) {
            System.out.println("No customers found.");
        } else {
            System.out.println("-------------------------------------------------");
            System.out.printf("%-10s | %-20s | %-10s\n", "ID", "Name", "Status");
            System.out.println("-------------------------------------------------");

            for (Customer customer : customers) {
                System.out.printf("%-10s | %-20s | %-10s\n",
                                 customer.getCustomerId(),
                                 customer.getName(),
                                 customer.isBlocked() ? "BLOCKED" : "ACTIVE");

                List<BankAccount> accounts = customer.getAccounts();
                System.out.println("   Accounts: " + accounts.size());

                for (BankAccount account : accounts) {
                    System.out.printf("   - %s (%s): $%.2f\n",
                                     account.getAccountType(),
                                     account.getAccountNumber(),
                                     account.getBalance());
                }

                System.out.println("-------------------------------------------------");
            }
        }

        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }

    /**
     * Displays all bank accounts in the bank.
     */
    private void viewAllAccounts() {
        List<BankAccount> accounts = bank.getAllAccounts();

        System.out.println("\n===== ALL ACCOUNTS =====");
        System.out.println("Total accounts: " + accounts.size());

        if (accounts.isEmpty()) {
            System.out.println("No accounts found.");
        } else {
            System.out.println("-------------------------------------------------------------------");
            System.out.printf("%-12s | %-10s | %-10s | %-15s | %-10s\n",
                             "Account No.", "Type", "Customer ID", "Balance", "Details");
            System.out.println("-------------------------------------------------------------------");

            for (BankAccount account : accounts) {
                String details = "";
                if (account instanceof SavingsAccount) {
                    SavingsAccount savingsAccount = (SavingsAccount) account;
                    details = String.format("Min: $%.2f, Rate: %.1f%%",
                                          savingsAccount.getMinimumBalance(),
                                          savingsAccount.getInterestRate() * 100);
                } else if (account instanceof CheckingAccount) {
                    CheckingAccount checkingAccount = (CheckingAccount) account;
                    details = String.format("OD: $%.2f, Fee: $%.2f",
                                          checkingAccount.getOverdraftLimit(),
                                          checkingAccount.getTransactionFee());
                }

                System.out.printf("%-12s | %-10s | %-10s | $%-14.2f | %s\n",
                                 account.getAccountNumber(),
                                 account.getAccountType(),
                                 account.getCustomerId(),
                                 account.getBalance(),
                                 details);
            }

            System.out.println("-------------------------------------------------------------------");
        }

        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }

    /**
     * Creates a new account for an existing customer.
     */
    private void createNewAccount() {
        System.out.print("\nEnter customer ID: ");
        String customerId = scanner.nextLine().trim();

        Customer customer = bank.getCustomer(customerId);
        if (customer == null) {
            System.out.println("Customer not found: " + customerId);

            // Help user by showing available customer ID format
            System.out.println("\nCustomer IDs follow this format: C1000, C1001, etc.");

            // Provide an option to see all customers
            System.out.print("\nWould you like to view all customers? (y/n): ");
            String choice = scanner.nextLine().trim().toLowerCase();

            if (choice.equals("y") || choice.equals("yes")) {
                viewAllCustomers();
            } else {
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
            }
            return;
        }

        System.out.println("\nCustomer found: " + customer.getName());
        System.out.println("Select account type:");
        System.out.println("1. Savings Account");
        System.out.println("2. Checking Account");
        System.out.print("Your choice: ");

        String accountTypeChoice = scanner.nextLine();

        try {
            double initialBalance = 0;
            System.out.print("Enter initial balance: $");
            initialBalance = Double.parseDouble(scanner.nextLine());

            if (initialBalance < 0) {
                System.out.println("Initial balance cannot be negative.");
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
                return;
            }

            if (accountTypeChoice.equals("1")) {
                // Create savings account
                System.out.print("Enter minimum balance requirement: $");
                double minimumBalance = Double.parseDouble(scanner.nextLine());

                System.out.print("Enter interest rate (as percentage): ");
                double interestRate = Double.parseDouble(scanner.nextLine()) / 100;

                if (minimumBalance < 0 || interestRate < 0) {
                    System.out.println("Invalid parameters. Values cannot be negative.");
                    System.out.println("\nPress Enter to continue...");
                    scanner.nextLine();
                    return;
                }

                // Create the savings account
                SavingsAccount account = bank.createSavingsAccount(customerId, initialBalance,
                                                               minimumBalance, interestRate);

                if (account != null) {
                    System.out.println("\nSavings account created successfully!");
                    System.out.println("Account Number: " + account.getAccountNumber());
                    System.out.printf("Initial Balance: $%.2f\n", account.getBalance());
                    System.out.printf("Minimum Balance: $%.2f\n", account.getMinimumBalance());
                    System.out.printf("Interest Rate: %.2f%%\n", account.getInterestRate() * 100);
                } else {
                    System.out.println("\nFailed to create account. Customer may not exist.");
                }

            } else if (accountTypeChoice.equals("2")) {
                // Create checking account
                System.out.print("Enter overdraft limit: $");
                double overdraftLimit = Double.parseDouble(scanner.nextLine());

                System.out.print("Enter transaction fee: $");
                double transactionFee = Double.parseDouble(scanner.nextLine());

                if (overdraftLimit < 0 || transactionFee < 0) {
                    System.out.println("Invalid parameters. Values cannot be negative.");
                    System.out.println("\nPress Enter to continue...");
                    scanner.nextLine();
                    return;
                }

                // Create the checking account
                CheckingAccount account = bank.createCheckingAccount(customerId, initialBalance,
                                                                 overdraftLimit, transactionFee);

                if (account != null) {
                    System.out.println("\nChecking account created successfully!");
                    System.out.println("Account Number: " + account.getAccountNumber());
                    System.out.printf("Initial Balance: $%.2f\n", account.getBalance());
                    System.out.printf("Overdraft Limit: $%.2f\n", account.getOverdraftLimit());
                    System.out.printf("Transaction Fee: $%.2f\n", account.getTransactionFee());
                } else {
                    System.out.println("\nFailed to create account. Customer may not exist.");
                }

            } else {
                System.out.println("Invalid account type selection.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter numeric values.");
        }

        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }

    /**
     * Unblocks a customer's account.
     */
    private void unblockCustomer() {
        System.out.print("\nEnter customer ID to unblock: ");
        String customerId = scanner.nextLine();

        Customer customer = bank.getCustomer(customerId);
        if (customer == null) {
            System.out.println("Customer not found.");
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine();
            return;
        }

        if (!customer.isBlocked()) {
            System.out.println("Customer account is not blocked.");
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine();
            return;
        }

        boolean success = bank.unblockCustomer(customerId);

        if (success) {
            System.out.println("Customer account has been unblocked successfully.");
        } else {
            System.out.println("Failed to unblock customer account.");
        }

        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }

    /**
     * Blocks a customer's account.
     */
    private void blockCustomer() {
        System.out.print("\nEnter customer ID to block: ");
        String customerId = scanner.nextLine();

        Customer customer = bank.getCustomer(customerId);
        if (customer == null) {
            System.out.println("Customer not found.");
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine();
            return;
        }

        if (customer.isBlocked()) {
            System.out.println("Customer account is already blocked.");
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine();
            return;
        }

        System.out.println("\nAre you sure you want to block customer " + customer.getName() + "? (y/n)");
        String confirmation = scanner.nextLine().trim().toLowerCase();

        if (confirmation.equals("y") || confirmation.equals("yes")) {
            boolean success = bank.blockCustomer(customerId);

            if (success) {
                System.out.println("Customer account has been blocked successfully.");
            } else {
                System.out.println("Failed to block customer account.");
            }
        } else {
            System.out.println("Operation cancelled.");
        }

        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }

    /**
     * Tops up an account balance directly (administrator function).
     */
    private void topUpAccount() {
        System.out.print("\nEnter account number to top up: ");
        String accountNumber = scanner.nextLine().trim();

        // Check if account exists
        BankAccount account = bank.getAccount(accountNumber);
        if (account == null) {
            System.out.println("Account not found: " + accountNumber);

            // Help user by showing available account formats
            System.out.println("\nAccount numbers follow these formats:");
            System.out.println("- Checking accounts: C10000, C10001, etc.");
            System.out.println("- Savings accounts: S10000, S10001, etc.");

            // Provide an option to see all accounts
            System.out.print("\nWould you like to view all accounts? (y/n): ");
            String choice = scanner.nextLine().trim().toLowerCase();

            if (choice.equals("y") || choice.equals("yes")) {
                viewAllAccounts();
            } else {
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
            }
            return;
        }

        Customer customer = bank.getCustomer(account.getCustomerId());

        System.out.printf("\nAccount found: %s (%s)\n", account.getAccountType(), account.getAccountNumber());
        System.out.printf("Customer: %s\n", customer.getName());
        System.out.printf("Current Balance: $%.2f\n", account.getBalance());

        System.out.print("\nEnter amount to top up: $");

        try {
            double amount = Double.parseDouble(scanner.nextLine());

            if (amount <= 0) {
                System.out.println("Amount must be positive.");
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
                return;
            }

            boolean success = bank.topUpAccount(accountNumber, amount);

            if (success) {
                System.out.printf("\nSuccessfully topped up account %s with $%.2f\n",
                                 account.getAccountNumber(), amount);
                System.out.printf("New Balance: $%.2f\n", account.getBalance());
            } else {
                System.out.println("\nFailed to top up account. Please try again.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a valid number.");
        }

        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }

    /**
     * Adds a new customer to the bank.
     */
    private void addNewCustomer() {
        System.out.print("\nEnter new customer ID: ");
        String customerId = scanner.nextLine().trim();

        // Check if customer already exists
        if (bank.getCustomer(customerId) != null) {
            System.out.println("Customer ID already exists. Please try a different ID.");
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine();
            return;
        }

        System.out.print("Enter customer name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter initial balance for savings account (or 0 if none): $");
        double initialBalance = Double.parseDouble(scanner.nextLine());

        double minimumBalance = 0;
        double interestRate = 0;

        if (initialBalance > 0) {
            System.out.print("Enter minimum balance requirement: $");
            minimumBalance = Double.parseDouble(scanner.nextLine());

            System.out.print("Enter interest rate (as percentage): ");
            interestRate = Double.parseDouble(scanner.nextLine()) / 100;
        }

        // Create the customer
        Customer newCustomer = bank.addCustomer(customerId, name);

        if (newCustomer != null) {
            System.out.println("\nCustomer added successfully!");

            // If initial balance is greater than 0, create a savings account
            if (initialBalance > 0) {
                SavingsAccount account = bank.createSavingsAccount(customerId, initialBalance,
                                                               minimumBalance, interestRate);

                if (account != null) {
                    System.out.println("Savings account created for new customer.");
                    System.out.println("Account Number: " + account.getAccountNumber());
                    System.out.printf("Initial Balance: $%.2f\n", account.getBalance());
                    System.out.printf("Minimum Balance: $%.2f\n", account.getMinimumBalance());
                    System.out.printf("Interest Rate: %.2f%%\n", account.getInterestRate() * 100);
                } else {
                    System.out.println("Failed to create savings account for new customer.");
                }
            }
        } else {
            System.out.println("Failed to add new customer. Please try again.");
        }

        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }
}
