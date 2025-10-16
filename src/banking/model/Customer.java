package banking.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a bank customer with personal information and associated bank accounts.
 */
public class Customer implements Serializable {
    private static final long serialVersionUID = 1L;

    private String customerId;
    private String name;
    private String pin;
    private List<BankAccount> accounts;
    private int failedLoginAttempts;
    private boolean blocked;

    /**
     * Creates a new customer with the specified ID, name, and PIN.
     *
     * @param customerId Unique identifier for the customer
     * @param name       Customer's name
     * @param pin        Customer's PIN for ATM access
     */
    public Customer(String customerId, String name, String pin) {
        this.customerId = customerId;
        this.name = name;
        this.pin = pin;
        this.accounts = new ArrayList<>();
        this.failedLoginAttempts = 0;
        this.blocked = false;
    }

    /**
     * Adds a bank account to this customer's list of accounts.
     *
     * @param account The account to add
     */
    public void addAccount(BankAccount account) {
        accounts.add(account);
    }

    /**
     * Gets all bank accounts associated with this customer.
     *
     * @return A list of the customer's bank accounts
     */
    public List<BankAccount> getAccounts() {
        return new ArrayList<>(accounts);
    }

    /**
     * Verifies if the provided PIN matches the customer's PIN.
     *
     * @param inputPin PIN to verify
     * @return true if the PIN is correct, false otherwise
     */
    public boolean verifyPin(String inputPin) {
        if (blocked) {
            return false;
        }

        boolean isCorrect = pin.equals(inputPin);

        if (!isCorrect) {
            failedLoginAttempts++;
            if (failedLoginAttempts >= 3) {
                blocked = true;
            }
        } else {
            // Reset failed attempts on successful login
            failedLoginAttempts = 0;
        }

        return isCorrect;
    }

    /**
     * Checks if the customer's account is blocked due to too many failed login attempts.
     *
     * @return true if account is blocked, false otherwise
     */
    public boolean isBlocked() {
        return blocked;
    }

    /**
     * Blocks the customer's account (admin function).
     */
    public void block() {
        blocked = true;
    }

    /**
     * Unblocks the customer's account.
     */
    public void unblock() {
        blocked = false;
        failedLoginAttempts = 0;
    }

    // Getters
    public String getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }
}
