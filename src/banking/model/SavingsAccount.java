package banking.model;

import java.io.Serializable;

/**
 * Represents a savings account with minimum balance requirements and interest.
 */
public class SavingsAccount extends BankAccount implements Serializable {
    private static final long serialVersionUID = 1L;

    private double minimumBalance;
    private double interestRate;

    /**
     * Creates a new savings account with the specified parameters.
     *
     * @param accountNumber Account number
     * @param initialBalance Initial account balance
     * @param customerId ID of the customer who owns the account
     * @param minimumBalance Minimum balance requirement
     * @param interestRate Annual interest rate (as a decimal)
     */
    public SavingsAccount(String accountNumber, double initialBalance, String customerId,
                       double minimumBalance, double interestRate) {
        super(accountNumber, initialBalance, customerId);
        this.minimumBalance = minimumBalance;
        this.interestRate = interestRate;
    }

    /**
     * Gets the account type name.
     *
     * @return "Savings"
     */
    @Override
    public String getAccountType() {
        return "Savings";
    }

    /**
     * Withdraws funds from the account if the resulting balance would remain above
     * the minimum balance requirement.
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
            addTransaction(TransactionType.WITHDRAWAL, amount, TransactionStatus.FAILED_MINIMUM_BALANCE);
            return false;
        }

        balance -= amount;
        addTransaction(TransactionType.WITHDRAWAL, amount, TransactionStatus.SUCCESS);
        return true;
    }

    /**
     * Checks if the specified amount can be withdrawn from the account while
     * maintaining the minimum balance requirement.
     *
     * @param amount The amount to check
     * @return true if the amount can be withdrawn, false otherwise
     */
    @Override
    protected boolean canWithdraw(double amount) {
        return (balance - amount) >= minimumBalance;
    }

    /**
     * Gets the minimum balance requirement for the account.
     *
     * @return The minimum balance requirement
     */
    public double getMinimumBalance() {
        return minimumBalance;
    }

    /**
     * Gets the annual interest rate for the account.
     *
     * @return The annual interest rate (as a decimal)
     */
    public double getInterestRate() {
        return interestRate;
    }
}
