package banking.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Represents the bank that manages customers and accounts.
 */
public class Bank implements Serializable {
    private static final long serialVersionUID = 1L;

    private Map<String, Customer> customers;
    private Map<String, BankAccount> accounts;
    private static int customerIdCounter = 1000;
    private static int accountNumberCounter = 10000;

    // Administrator credentials
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "password";

    /**
     * Creates a new bank instance.
     */
    public Bank() {
        this(true);
    }

    /**
     * Creates a new bank instance with option to initialize test data.
     *
     * @param initializeTestData whether to initialize with test data
     */
    public Bank(boolean initializeTestData) {
        customers = new HashMap<>();
        accounts = new HashMap<>();
        if (initializeTestData) {
            initializeTestData();
        }
    }

    /**
     * Loads customers and accounts into the bank.
     * Used by the data persistence utility.
     *
     * @param customerList List of customers to load
     * @param accountList List of accounts to load
     */
    public void loadCustomersAndAccounts(List<Customer> customerList, List<BankAccount> accountList) {
        // Clear existing data
        customers.clear();
        accounts.clear();

        // Load customers
        for (Customer customer : customerList) {
            customers.put(customer.getCustomerId(), customer);
        }

        // Load accounts
        for (BankAccount account : accountList) {
            accounts.put(account.getAccountNumber(), account);
        }
    }

    /**
     * Adds a new customer to the bank.
     *
     * @param name Customer's name
     * @param pin Customer's PIN
     * @return The newly created Customer object
     */
    public Customer addCustomer(String name, String pin) {
        String customerId = "C" + customerIdCounter++;
        Customer customer = new Customer(customerId, name, pin);
        customers.put(customerId, customer);
        return customer;
    }

    /**
     * Creates a new savings account for a customer.
     *
     * @param customerId The ID of the customer who will own this account
     * @param initialBalance Initial deposit amount
     * @param minimumBalance Minimum balance requirement
     * @param interestRate Annual interest rate (as a decimal)
     * @return The newly created SavingsAccount, or null if customer doesn't exist
     */
    public SavingsAccount createSavingsAccount(String customerId, double initialBalance,
                                             double minimumBalance, double interestRate) {
        Customer customer = customers.get(customerId);
        if (customer == null) return null;

        String accountNumber = "S" + accountNumberCounter++;
        SavingsAccount account = new SavingsAccount(accountNumber, initialBalance,
                                                  customerId, minimumBalance, interestRate);

        accounts.put(accountNumber, account);
        customer.addAccount(account);

        return account;
    }

    /**
     * Creates a new checking account for a customer.
     *
     * @param customerId The ID of the customer who will own this account
     * @param initialBalance Initial deposit amount
     * @param overdraftLimit Maximum overdraft allowed
     * @param transactionFee Fee for certain transactions
     * @return The newly created CheckingAccount, or null if customer doesn't exist
     */
    public CheckingAccount createCheckingAccount(String customerId, double initialBalance,
                                               double overdraftLimit, double transactionFee) {
        Customer customer = customers.get(customerId);
        if (customer == null) return null;

        String accountNumber = "C" + accountNumberCounter++;
        CheckingAccount account = new CheckingAccount(accountNumber, initialBalance,
                                                   customerId, overdraftLimit, transactionFee);

        accounts.put(accountNumber, account);
        customer.addAccount(account);

        return account;
    }

    /**
     * Gets a customer by their ID.
     *
     * @param customerId The customer's ID
     * @return The Customer object, or null if not found
     */
    public Customer getCustomer(String customerId) {
        return customers.get(customerId);
    }

    /**
     * Gets a bank account by its account number.
     *
     * @param accountNumber The account number
     * @return The BankAccount object, or null if not found
     */
    public BankAccount getAccount(String accountNumber) {
        return accounts.get(accountNumber);
    }

    /**
     * Authenticates a customer based on ID and PIN.
     *
     * @param customerId The customer's ID
     * @param pin The customer's PIN
     * @return The Customer object if authentication succeeds, null otherwise
     */
    public Customer authenticateCustomer(String customerId, String pin) {
        Customer customer = customers.get(customerId);
        if (customer != null && customer.verifyPin(pin)) {
            return customer;
        }
        return null;
    }

    /**
     * Authenticates an administrator.
     *
     * @param username The administrator's username
     * @param password The administrator's password
     * @return True if authentication succeeds, false otherwise
     */
    public boolean authenticateAdmin(String username, String password) {
        return ADMIN_USERNAME.equals(username) && ADMIN_PASSWORD.equals(password);
    }

    /**
     * Gets a list of all customers in the bank.
     *
     * @return List of all customers
     */
    public List<Customer> getAllCustomers() {
        return new ArrayList<>(customers.values());
    }

    /**
     * Gets a list of all bank accounts in the bank.
     *
     * @return List of all bank accounts
     */
    public List<BankAccount> getAllAccounts() {
        return new ArrayList<>(accounts.values());
    }

    /**
     * Unblocks a customer's account.
     *
     * @param customerId The ID of the customer to unblock
     * @return True if successful, false if customer not found
     */
    public boolean unblockCustomer(String customerId) {
        Customer customer = customers.get(customerId);
        if (customer == null) {
            return false;
        }

        customer.unblock();
        return true;
    }

    /**
     * Blocks a customer's account.
     *
     * @param customerId The ID of the customer to block
     * @return True if successful, false if customer not found
     */
    public boolean blockCustomer(String customerId) {
        Customer customer = customers.get(customerId);
        if (customer == null) {
            return false;
        }

        // Set customer as blocked
        if (!customer.isBlocked()) {
            customer.block();
        }
        return true;
    }

    /**
     * Tops up (adds funds to) a bank account.
     *
     * @param accountNumber The account number to top up
     * @param amount The amount to add to the account
     * @return True if successful, false if account not found or amount is invalid
     */
    public boolean topUpAccount(String accountNumber, double amount) {
        BankAccount account = accounts.get(accountNumber);
        if (account == null || amount <= 0) {
            return false;
        }

        // Add amount directly to account and record as admin transaction
        account.deposit(amount);
        return true;
    }

    /**
     * Performs a transfer between accounts.
     *
     * @param sourceAccountNumber The source account number
     * @param destinationAccountNumber The destination account number
     * @param amount The amount to transfer
     * @return The status of the transfer operation
     */
    public TransactionStatus transferFunds(String sourceAccountNumber, String destinationAccountNumber, double amount) {
        BankAccount sourceAccount = accounts.get(sourceAccountNumber);
        BankAccount destinationAccount = accounts.get(destinationAccountNumber);

        if (sourceAccount == null) {
            return TransactionStatus.FAILED_INVALID_ACCOUNT;
        }

        if (destinationAccount == null) {
            return TransactionStatus.FAILED_INVALID_ACCOUNT;
        }

        return sourceAccount.transferTo(amount, destinationAccount);
    }

    /**
     * Gets the current customer ID counter value.
     *
     * @return The customer ID counter
     */
    public static int getCustomerIdCounter() {
        return customerIdCounter;
    }

    /**
     * Sets the customer ID counter value.
     * Used when loading saved data.
     *
     * @param value The new customer ID counter value
     */
    public static void setCustomerIdCounter(int value) {
        customerIdCounter = value;
    }

    /**
     * Gets the current account number counter value.
     *
     * @return The account number counter
     */
    public static int getAccountNumberCounter() {
        return accountNumberCounter;
    }

    /**
     * Sets the account number counter value.
     * Used when loading saved data.
     *
     * @param value The new account number counter value
     */
    public static void setAccountNumberCounter(int value) {
        accountNumberCounter = value;
    }

    /**
     * Initializes the bank with sample data for testing.
     * Creates 30 customers with various accounts and transactions.
     */
    private void initializeTestData() {
        System.out.println("Initializing bank with test data...");
        Random random = new Random();
        String[] firstNames = {"John", "Jane", "Michael", "Sarah", "Robert", "Emily", "David", "Emma", "James",
                              "Olivia", "William", "Sophia", "Daniel", "Ava", "Matthew", "Isabella", "Joseph",
                              "Mia", "Andrew", "Charlotte", "Ethan", "Amelia", "Christopher", "Harper", "Joshua",
                              "Abigail", "Ryan", "Elizabeth", "Jonathan", "Sofia"};
        String[] lastNames = {"Smith", "Johnson", "Williams", "Jones", "Brown", "Davis", "Miller", "Wilson", "Moore",
                             "Taylor", "Anderson", "Thomas", "Jackson", "White", "Harris", "Martin", "Thompson",
                             "Garcia", "Martinez", "Robinson", "Clark", "Rodriguez", "Lewis", "Lee", "Walker",
                             "Hall", "Allen", "Young", "Hernandez", "King"};

        // Create 30 customers with varied account combinations
        for (int i = 0; i < 30; i++) {
            String fullName = firstNames[i] + " " + lastNames[i];
            String pin = String.format("%04d", 1000 + i);
            Customer customer = addCustomer(fullName, pin);

            // Add a random number of accounts (1-3) for each customer
            int numAccounts = random.nextInt(3) + 1;

            for (int j = 0; j < numAccounts; j++) {
                if (random.nextBoolean()) {
                    // Create savings account
                    double balance = 1000 + random.nextDouble() * 9000;
                    double minBalance = 50 + random.nextDouble() * 500;
                    double interestRate = 0.01 + (random.nextDouble() * 0.05);
                    SavingsAccount savingsAccount = createSavingsAccount(
                        customer.getCustomerId(), balance, minBalance, interestRate);

                    // Add some sample transactions
                    addSampleTransactions(savingsAccount, random);
                } else {
                    // Create checking account
                    double balance = 500 + random.nextDouble() * 5000;
                    double overdraftLimit = 100 + random.nextDouble() * 900;
                    double transactionFee = 0.5 + random.nextDouble() * 3;
                    CheckingAccount checkingAccount = createCheckingAccount(
                        customer.getCustomerId(), balance, overdraftLimit, transactionFee);

                    // Add some sample transactions
                    addSampleTransactions(checkingAccount, random);
                }
            }
        }

        System.out.println("Test data initialized with 30 customers and their accounts.");
    }

    /**
     * Adds sample transactions to an account for testing purposes.
     *
     * @param account The account to add transactions to
     * @param random Random generator for transaction amounts
     */
    private void addSampleTransactions(BankAccount account, Random random) {
        // Add 5-15 random transactions
        int numTransactions = 5 + random.nextInt(11);

        for (int i = 0; i < numTransactions; i++) {
            double amount = 10 + random.nextDouble() * 490; // $10-$500

            // 70% deposits, 30% withdrawals
            if (random.nextDouble() < 0.7) {
                account.deposit(amount);
            } else {
                account.withdraw(amount);
            }
        }
    }
}
