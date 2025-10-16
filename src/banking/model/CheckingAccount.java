package banking.model;

import java.io.Serializable;

/**
 * Represents a checking account with overdraft capabilities and transaction fees.
 */
public class CheckingAccount extends BankAccount implements Serializable {
    private static final long serialVersionUID = 1L;

    private double overdraftLimit;
    private double transactionFee;

    /**
     * Creates a new checking account with the specified parameters.
     *
     * @param accountNumber Account number
     * @param initialBalance Initial account balance
     * @param customerId ID of the customer who owns the account
     * @param overdraftLimit Maximum overdraft amount allowed
     * @param transactionFee Fee for certain transactions
     */
    public CheckingAccount(String accountNumber, double initialBalance, String customerId,
                        double overdraftLimit, double transactionFee) {
        super(accountNumber, initialBalance, customerId);
        this.overdraftLimit = overdraftLimit;
        this.transactionFee = transactionFee;
    }

    /**
     * Gets the account type name.
     *
     * @return "Checking"
     */
    @Override
    public String getAccountType() {
        return "Checking";
    }

    /**
     * Withdraws funds from the account if the resulting balance would remain above
     * the negative overdraft limit.
     *
     * @param amount The amount to withdraw
     * @return true if the withdrawal is successful, false otherwise
     */
    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            addTransaction(TransactionType.WITHDRAWAL, amount, TransactionStatus.FAILED_INVALID_AMOUNT);
            return false;
        }

        if (!canWithdraw(amount)) {
            addTransaction(TransactionType.WITHDRAWAL, amount, TransactionStatus.FAILED_OVERDRAFT_LIMIT);
            return false;
        }

        // Apply withdrawal and transaction fee
        balance -= amount;
        balance -= transactionFee;

        // Record the withdrawal and fee
        addTransaction(TransactionType.WITHDRAWAL, amount, TransactionStatus.SUCCESS);
        addTransaction(TransactionType.FEE, transactionFee, TransactionStatus.SUCCESS);

        return true;
    }

    /**
     * Checks if the specified amount can be withdrawn from the account while
     * respecting the overdraft limit.
     *
     * @param amount The amount to check
     * @return true if the amount can be withdrawn, false otherwise
     */
    @Override
    protected boolean canWithdraw(double amount) {
        return (balance - amount - transactionFee) >= -overdraftLimit;
    }

    /**
     * Gets the maximum overdraft limit for the account.
     *
     * @return The overdraft limit
     */
    public double getOverdraftLimit() {
        return overdraftLimit;
    }

    /**
     * Gets the transaction fee for the account.
     *
     * @return The transaction fee
     */
    public double getTransactionFee() {
        return transactionFee;
    }
}
