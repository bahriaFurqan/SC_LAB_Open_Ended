package banking.atm;

import banking.model.*;
import java.util.List;
import java.util.Scanner;

/**
 * Represents an ATM terminal for customers to interact with the banking system.
 */
public class ATM {
    private Bank bank;
    private Scanner scanner;
    private Customer currentCustomer;
    private BankAccount currentAccount;

    /**
     * Creates a new ATM connected to the specified bank.
     *
     * @param bank The bank that this ATM connects to
     */
    public ATM(Bank bank) {
        this.bank = bank;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Starts the ATM user interface.
     */
    public void start() {
        boolean running = true;
        while (running) {
            if (currentCustomer == null) {
                displayLoginScreen();
            } else if (currentAccount == null) {
                displayAccountSelection();
            } else {
                displayMainMenu();
            }

            String choice = scanner.nextLine().trim();

            if (currentCustomer == null) {
                processLoginChoice(choice);
            } else if (currentAccount == null) {
                processAccountSelectionChoice(choice);
            } else {
                running = processMainMenuChoice(choice);
            }
        }
    }

    /**
     * Displays the login screen.
     */
    private void displayLoginScreen() {
        System.out.println("\n===== WELCOME TO THE ATM =====");
        System.out.println("1. Login");
        System.out.println("2. Exit");
        System.out.print("Please select an option: ");
    }

    /**
     * Processes the user's choice from the login screen.
     *
     * @param choice The user's choice
     */
    private void processLoginChoice(String choice) {
        switch (choice) {
            case "1":
                login();
                break;
            case "2":
                System.out.println("Thank you for using our ATM. Goodbye!");
                System.exit(0);
                break;
            default:
                System.out.println("Invalid option. Please try again.");
        }
    }

    /**
     * Handles the login process.
     */
    private void login() {
        System.out.print("Enter your customer ID: ");
        String customerId = scanner.nextLine();

        Customer customer = bank.getCustomer(customerId);
        if (customer == null) {
            System.out.println("Customer ID not found. Please try again.");
            return;
        }

        if (customer.isBlocked()) {
            System.out.println("Your account is blocked due to multiple incorrect PIN attempts.");
            System.out.println("Please contact customer service for assistance.");
            return;
        }

        System.out.print("Enter your PIN: ");
        String pin = scanner.nextLine();

        Customer authenticatedCustomer = bank.authenticateCustomer(customerId, pin);

        if (authenticatedCustomer != null) {
            currentCustomer = authenticatedCustomer;
            System.out.println("\nLogin successful! Welcome, " + currentCustomer.getName() + "!");
        } else if (customer.isBlocked()) {
            System.out.println("Your account has been blocked due to multiple incorrect PIN attempts.");
            System.out.println("Please contact customer service for assistance.");
        } else {
            System.out.println("Incorrect PIN. Please try again.");
        }
    }

    /**
     * Displays the account selection screen.
     */
    private void displayAccountSelection() {
        List<BankAccount> accounts = currentCustomer.getAccounts();

        System.out.println("\n===== ACCOUNT SELECTION =====");
        System.out.println("Select an account:");

        for (int i = 0; i < accounts.size(); i++) {
            BankAccount account = accounts.get(i);
            System.out.printf("%d. %s (%s) - Balance: $%.2f\n",
                              i + 1,
                              account.getAccountType(),
                              account.getAccountNumber(),
                              account.getBalance());
        }

        System.out.println("0. Logout");
        System.out.print("Your choice: ");
    }

    /**
     * Processes the user's choice from the account selection screen.
     *
     * @param choice The user's choice
     */
    private void processAccountSelectionChoice(String choice) {
        List<BankAccount> accounts = currentCustomer.getAccounts();

        if (choice.equals("0")) {
            logout();
            return;
        }

        try {
            int selection = Integer.parseInt(choice);
            if (selection > 0 && selection <= accounts.size()) {
                currentAccount = accounts.get(selection - 1);
                System.out.printf("Selected %s account (%s).\n",
                                 currentAccount.getAccountType(),
                                 currentAccount.getAccountNumber());
            } else {
                System.out.println("Invalid selection. Please try again.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }

    /**
     * Displays the main menu after login and account selection.
     */
    private void displayMainMenu() {
        System.out.println("\n===== ATM MENU =====");
        System.out.println("Selected Account: " + currentAccount.getAccountType() + " (" + currentAccount.getAccountNumber() + ")");
        System.out.println("1. Check Balance");
        System.out.println("2. Deposit");
        System.out.println("3. Withdraw");
        System.out.println("4. View Transaction History");
        System.out.println("5. Transfer Funds");
        System.out.println("6. Mini Statement");
        System.out.println("7. Change Account");
        System.out.println("0. Logout");
        System.out.print("Your choice: ");
    }

    /**
     * Processes the user's choice from the main menu.
     *
     * @param choice The user's choice
     * @return false if the user chooses to exit, true otherwise
     */
    private boolean processMainMenuChoice(String choice) {
        switch (choice) {
            case "1":
                checkBalance();
                return true;
            case "2":
                deposit();
                return true;
            case "3":
                withdraw();
                return true;
            case "4":
                viewTransactionHistory();
                return true;
            case "5":
                transferFunds();
                return true;
            case "6":
                showMiniStatement();
                return true;
            case "7":
                currentAccount = null;
                return true;
            case "0":
                logout();
                return true;
            default:
                System.out.println("Invalid option. Please try again.");
                return true;
        }
    }

    /**
     * Displays the current account balance.
     */
    private void checkBalance() {
        System.out.printf("\nCurrent balance: $%.2f\n", currentAccount.getBalance());

        // Show additional account-specific information
        if (currentAccount instanceof SavingsAccount) {
            SavingsAccount savingsAccount = (SavingsAccount) currentAccount;
            System.out.printf("Minimum balance requirement: $%.2f\n", savingsAccount.getMinimumBalance());
            System.out.printf("Interest rate: %.2f%%\n", savingsAccount.getInterestRate() * 100);
        } else if (currentAccount instanceof CheckingAccount) {
            CheckingAccount checkingAccount = (CheckingAccount) currentAccount;
            System.out.printf("Overdraft limit: $%.2f\n", checkingAccount.getOverdraftLimit());
            System.out.printf("Transaction fee: $%.2f\n", checkingAccount.getTransactionFee());
        }

        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }

    /**
     * Handles the deposit process.
     */
    private void deposit() {
        System.out.print("\nEnter amount to deposit: $");
        try {
            double amount = Double.parseDouble(scanner.nextLine());
            if (amount <= 0) {
                System.out.println("Amount must be positive.");
                return;
            }

            boolean success = currentAccount.deposit(amount);

            if (success) {
                System.out.printf("Successfully deposited $%.2f\n", amount);
                printReceipt("DEPOSIT", amount);
            } else {
                System.out.println("Deposit failed. Please try again.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }

        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }

    /**
     * Handles the withdrawal process.
     */
    private void withdraw() {
        System.out.print("\nEnter amount to withdraw: $");
        try {
            double amount = Double.parseDouble(scanner.nextLine());
            if (amount <= 0) {
                System.out.println("Amount must be positive.");
                return;
            }

            boolean success = currentAccount.withdraw(amount);

            if (success) {
                System.out.printf("Successfully withdrew $%.2f\n", amount);
                printReceipt("WITHDRAWAL", amount);
            } else {
                System.out.println("Withdrawal failed.");

                if (currentAccount instanceof SavingsAccount) {
                    SavingsAccount savingsAccount = (SavingsAccount) currentAccount;
                    System.out.printf("Note: Minimum balance requirement is $%.2f\n",
                                     savingsAccount.getMinimumBalance());
                } else if (currentAccount instanceof CheckingAccount) {
                    CheckingAccount checkingAccount = (CheckingAccount) currentAccount;
                    System.out.printf("Note: Overdraft limit is $%.2f\n",
                                     checkingAccount.getOverdraftLimit());
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }

        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }

    /**
     * Displays the transaction history for the current account.
     */
    private void viewTransactionHistory() {
        List<Transaction> transactions = currentAccount.getTransactionHistory();

        System.out.println("\n===== TRANSACTION HISTORY =====");

        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
        } else {
            for (Transaction transaction : transactions) {
                System.out.println(transaction.toString());
            }
        }

        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }

    /**
     * Displays a mini statement showing the last 5 transactions.
     */
    private void showMiniStatement() {
        List<Transaction> transactions = currentAccount.getTransactionHistory();

        System.out.println("\n===== MINI STATEMENT =====");
        System.out.printf("Account: %s (%s)\n",
                         currentAccount.getAccountType(),
                         currentAccount.getAccountNumber());
        System.out.printf("Current Balance: $%.2f\n", currentAccount.getBalance());
        System.out.println("-------------------------------------------------");

        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
        } else {
            System.out.println("LAST 5 TRANSACTIONS:");
            System.out.println("-------------------------------------------------");

            // Get last 5 transactions or fewer if there are less than 5
            int startIndex = Math.max(0, transactions.size() - 5);
            for (int i = transactions.size() - 1; i >= startIndex; i--) {
                Transaction transaction = transactions.get(i);
                System.out.printf("%s: $%.2f - %s\n",
                                 transaction.getType(),
                                 transaction.getAmount(),
                                 transaction.getFormattedDate());
            }
        }

        System.out.println("-------------------------------------------------");
        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }

    /**
     * Handles funds transfer between accounts.
     */
    private void transferFunds() {
        System.out.println("\n===== TRANSFER FUNDS =====");
        System.out.println("1. Transfer to my other account");
        System.out.println("2. Transfer to another customer's account");
        System.out.println("0. Back to main menu");
        System.out.print("Your choice: ");

        String choice = scanner.nextLine();

        switch (choice) {
            case "1":
                transferToOwnAccount();
                break;
            case "2":
                transferToAnotherCustomer();
                break;
            case "0":
                return;
            default:
                System.out.println("Invalid option. Please try again.");
        }
    }

    /**
     * Handles transfer to another account owned by the same customer.
     */
    private void transferToOwnAccount() {
        List<BankAccount> accounts = currentCustomer.getAccounts();

        // Check if customer has other accounts
        if (accounts.size() < 2) {
            System.out.println("You don't have any other accounts to transfer to.");
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine();
            return;
        }

        System.out.println("\nSelect destination account:");

        int index = 1;
        for (BankAccount account : accounts) {
            if (!account.getAccountNumber().equals(currentAccount.getAccountNumber())) {
                System.out.printf("%d. %s (%s) - Balance: $%.2f\n",
                                 index++,
                                 account.getAccountType(),
                                 account.getAccountNumber(),
                                 account.getBalance());
            }
        }

        System.out.print("Your choice (0 to cancel): ");
        String choice = scanner.nextLine();

        if (choice.equals("0")) {
            return;
        }

        try {
            int selection = Integer.parseInt(choice);

            // Adjust selection to account for the current account being skipped
            int actualIndex = 0;
            BankAccount destinationAccount = null;

            for (BankAccount account : accounts) {
                if (!account.getAccountNumber().equals(currentAccount.getAccountNumber())) {
                    actualIndex++;
                    if (actualIndex == selection) {
                        destinationAccount = account;
                        break;
                    }
                }
            }

            if (destinationAccount == null) {
                System.out.println("Invalid selection. Please try again.");
                return;
            }

            // Get amount to transfer
            System.out.print("Enter amount to transfer: $");
            double amount = Double.parseDouble(scanner.nextLine());

            if (amount <= 0) {
                System.out.println("Amount must be positive.");
                return;
            }

            // Perform transfer
            TransactionStatus status = currentAccount.transferTo(amount, destinationAccount);

            if (status == TransactionStatus.SUCCESS) {
                System.out.printf("Successfully transferred $%.2f to account %s\n",
                                 amount, destinationAccount.getAccountNumber());
                printTransferReceipt(amount, destinationAccount.getAccountNumber());
            } else {
                System.out.println("Transfer failed: " + status);

                if (status == TransactionStatus.FAILED_MINIMUM_BALANCE) {
                    SavingsAccount savingsAccount = (SavingsAccount) currentAccount;
                    System.out.printf("Minimum balance requirement: $%.2f\n",
                                     savingsAccount.getMinimumBalance());
                } else if (status == TransactionStatus.FAILED_OVERDRAFT_LIMIT) {
                    CheckingAccount checkingAccount = (CheckingAccount) currentAccount;
                    System.out.printf("Overdraft limit: $%.2f\n",
                                     checkingAccount.getOverdraftLimit());
                }
            }

        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }

        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }

    /**
     * Handles transfer to another customer's account.
     * Fixed to provide better guidance and handle account number formats correctly.
     */
    private void transferToAnotherCustomer() {
        System.out.print("\nEnter destination account number: ");
        String destinationAccountNumber = scanner.nextLine().trim();

        // Show example account formats if no input
        if (destinationAccountNumber.isEmpty()) {
            System.out.println("Please enter a valid account number.");
            System.out.println("Example formats: S10000 (Savings) or C10000 (Checking)");
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine();
            return;
        }

        // Try to find the account - check if the user forgot the S/C prefix
        BankAccount destinationAccount = bank.getAccount(destinationAccountNumber);

        // If account not found and doesn't start with S or C, try adding C prefix
        if (destinationAccount == null &&
            !destinationAccountNumber.startsWith("S") &&
            !destinationAccountNumber.startsWith("C")) {

            // Try both prefixes
            String checkingNumber = "C" + destinationAccountNumber;
            String savingsNumber = "S" + destinationAccountNumber;

            destinationAccount = bank.getAccount(checkingNumber);
            if (destinationAccount == null) {
                destinationAccount = bank.getAccount(savingsNumber);
            }

            if (destinationAccount != null) {
                destinationAccountNumber = destinationAccount.getAccountNumber();
                System.out.println("Using account number: " + destinationAccountNumber);
            }
        }

        if (destinationAccount == null) {
            System.out.println("Destination account not found. Please check the account number and try again.");
            System.out.println("\nValid account numbers start with 'S' for Savings or 'C' for Checking accounts.");
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine();
            return;
        }

        // Check if it's actually another customer's account
        if (destinationAccount.getCustomerId().equals(currentCustomer.getCustomerId())) {
            System.out.println("This is your own account. Please use 'Transfer to my other account' option.");
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine();
            return;
        }

        // Show account details for confirmation
        Customer destinationCustomer = bank.getCustomer(destinationAccount.getCustomerId());
        System.out.println("\nDestination Account Details:");
        System.out.printf("Account: %s (%s)\n", destinationAccount.getAccountType(), destinationAccountNumber);
        System.out.printf("Customer: %s\n", destinationCustomer.getName());

        System.out.print("\nConfirm transfer? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        if (!confirm.equals("y") && !confirm.equals("yes")) {
            System.out.println("Transfer cancelled.");
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine();
            return;
        }

        // Get amount to transfer
        System.out.print("Enter amount to transfer: $");

        try {
            double amount = Double.parseDouble(scanner.nextLine());

            if (amount <= 0) {
                System.out.println("Amount must be positive.");
                return;
            }

            // Perform transfer
            TransactionStatus status = currentAccount.transferTo(amount, destinationAccount);

            if (status == TransactionStatus.SUCCESS) {
                System.out.printf("Successfully transferred $%.2f to account %s\n",
                                 amount, destinationAccount.getAccountNumber());
                printTransferReceipt(amount, destinationAccount.getAccountNumber());
            } else {
                System.out.println("Transfer failed: " + status);

                if (status == TransactionStatus.FAILED_MINIMUM_BALANCE) {
                    SavingsAccount savingsAccount = (SavingsAccount) currentAccount;
                    System.out.printf("Minimum balance requirement: $%.2f\n",
                                     savingsAccount.getMinimumBalance());
                } else if (status == TransactionStatus.FAILED_OVERDRAFT_LIMIT) {
                    CheckingAccount checkingAccount = (CheckingAccount) currentAccount;
                    System.out.printf("Overdraft limit: $%.2f\n",
                                     checkingAccount.getOverdraftLimit());
                }
            }

        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }

        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }

    /**
     * Prints a receipt for a successful transaction.
     *
     * @param type The type of transaction
     * @param amount The amount involved in the transaction
     */
    private void printReceipt(String type, double amount) {
        System.out.println("\n===== TRANSACTION RECEIPT =====");
        System.out.println("Transaction Type: " + type);
        System.out.println("Account: " + currentAccount.getAccountType() + " (" + currentAccount.getAccountNumber() + ")");
        System.out.printf("Amount: $%.2f\n", amount);
        System.out.printf("New Balance: $%.2f\n", currentAccount.getBalance());
        System.out.println("Transaction ID: " + currentAccount.getTransactionHistory().get(
                currentAccount.getTransactionHistory().size() - 1).getTransactionId());
        System.out.println("===============================");
    }

    /**
     * Prints a receipt for a successful transfer transaction.
     *
     * @param amount The amount transferred
     * @param destinationAccount The destination account number
     */
    private void printTransferReceipt(double amount, String destinationAccount) {
        System.out.println("\n===== TRANSFER RECEIPT =====");
        System.out.println("Transaction Type: TRANSFER");
        System.out.println("From Account: " + currentAccount.getAccountType() + " (" + currentAccount.getAccountNumber() + ")");
        System.out.println("To Account: " + destinationAccount);
        System.out.printf("Amount: $%.2f\n", amount);
        System.out.printf("New Balance: $%.2f\n", currentAccount.getBalance());

        // Find the most recent transfer transaction
        List<Transaction> transactions = currentAccount.getTransactionHistory();
        for (int i = transactions.size() - 1; i >= 0; i--) {
            Transaction t = transactions.get(i);
            if (t.getType() == TransactionType.TRANSFER) {
                System.out.println("Transaction ID: " + t.getTransactionId());
                break;
            }
        }

        System.out.println("===============================");
    }

    /**
     * Logs the user out of the ATM.
     */
    private void logout() {
        currentCustomer = null;
        currentAccount = null;
        System.out.println("You have been logged out. Thank you for using our ATM!");
    }
}
