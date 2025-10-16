package banking.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Abstract class representing a bank account.
 */
public abstract class BankAccount implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String accountNumber;
    protected double balance;
    protected String customerId;
    protected List<Transaction> transactions;

    /**
     * Creates a new bank account with the specified parameters.
     *
     * @param accountNumber Account number
     * @param initialBalance Initial account balance
     * @param customerId ID of the customer who owns the account
     */
    public BankAccount(String accountNumber, double initialBalance, String customerId) {
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
        this.customerId = customerId;
        this.transactions = new ArrayList<>();

        // Record the initial deposit if initial balance is greater than 0
        if (initialBalance > 0) {
            addTransaction(TransactionType.DEPOSIT, initialBalance, TransactionStatus.SUCCESS);
        }
    }

    /**
     * Gets the account type name.
     *
     * @return The account type name
     */
    public abstract String getAccountType();

    /**
     * Deposits funds into the account.
     *
     * @param amount The amount to deposit
     * @return true if the deposit is successful, false otherwise
     */
    public boolean deposit(double amount) {
        if (amount <= 0) {
            addTransaction(TransactionType.DEPOSIT, amount, TransactionStatus.FAILED_INVALID_AMOUNT);
            return false;
        }

        balance += amount;
        addTransaction(TransactionType.DEPOSIT, amount, TransactionStatus.SUCCESS);
        return true;
    }

    /**
     * Withdraws funds from the account.
     *
     * @param amount The amount to withdraw
     * @return true if the withdrawal is successful, false otherwise
     */
    public abstract boolean withdraw(double amount);

    /**
     * Transfers funds from this account to another account.
     *
     * @param amount The amount to transfer
     * @param destinationAccount The account to transfer funds to
     * @return The status of the transfer operation
     */
    public TransactionStatus transferTo(double amount, BankAccount destinationAccount) {
        if (amount <= 0) {
            addTransaction(TransactionType.TRANSFER, amount, destinationAccount.getAccountNumber(),
                         TransactionStatus.FAILED_INVALID_AMOUNT);
            return TransactionStatus.FAILED_INVALID_AMOUNT;
        }

        if (!canWithdraw(amount)) {
            TransactionStatus status = TransactionStatus.FAILED_INSUFFICIENT_FUNDS;

            if (this instanceof SavingsAccount) {
                status = TransactionStatus.FAILED_MINIMUM_BALANCE;
            } else if (this instanceof CheckingAccount) {
                status = TransactionStatus.FAILED_OVERDRAFT_LIMIT;
            }

            addTransaction(TransactionType.TRANSFER, amount, destinationAccount.getAccountNumber(), status);
            return status;
        }

        // Withdraw from source account
        balance -= amount;

        // Deposit to destination account
        destinationAccount.deposit(amount);

        // Record successful transfer
        addTransaction(TransactionType.TRANSFER, amount, destinationAccount.getAccountNumber(),
                     TransactionStatus.SUCCESS);
        return TransactionStatus.SUCCESS;
    }

    /**
     * Checks if the specified amount can be withdrawn from the account.
     *
     * @param amount The amount to check
     * @return true if the amount can be withdrawn, false otherwise
     */
    protected abstract boolean canWithdraw(double amount);

    /**
     * Adds a transaction to the account's transaction history.
     *
     * @param type The transaction type
     * @param amount The transaction amount
     * @param status The transaction status
     */
    protected void addTransaction(TransactionType type, double amount, TransactionStatus status) {
        Transaction transaction = new Transaction(type, amount, accountNumber, status);
        transactions.add(transaction);
    }

    /**
     * Adds a transfer transaction to the account's transaction history.
     *
     * @param type The transaction type (TRANSFER)
     * @param amount The transaction amount
     * @param targetAccountNumber The target account number
     * @param status The transaction status
     */
    protected void addTransaction(TransactionType type, double amount, String targetAccountNumber,
                              TransactionStatus status) {
        Transaction transaction = new Transaction(type, amount, accountNumber, targetAccountNumber, status);
        transactions.add(transaction);
    }

    /**
     * Gets the transaction history for this account.
     *
     * @return A list of all transactions for this account
     */
    public List<Transaction> getTransactionHistory() {
        return new ArrayList<>(transactions);
    }

    // Getters
    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    public String getCustomerId() {
        return customerId;
    }
}
