package banking.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Represents a financial transaction within the banking system.
 */
public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;

    private String transactionId;
    private TransactionType type;
    private double amount;
    private LocalDateTime timestamp;
    private String accountNumber;
    private String targetAccountNumber; // For transfer transactions
    private TransactionStatus status;

    /**
     * Creates a new transaction with the specified parameters.
     *
     * @param type The type of transaction (DEPOSIT, WITHDRAWAL, TRANSFER)
     * @param amount The amount involved in the transaction
     * @param accountNumber The account number affected by this transaction
     * @param status The status of the transaction (SUCCESS, FAILED_*)
     */
    public Transaction(TransactionType type, double amount, String accountNumber, TransactionStatus status) {
        this.transactionId = UUID.randomUUID().toString().substring(0, 8);
        this.type = type;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
        this.accountNumber = accountNumber;
        this.targetAccountNumber = null;
        this.status = status;
    }

    /**
     * Creates a new transfer transaction with the specified parameters.
     *
     * @param type The type of transaction (TRANSFER)
     * @param amount The amount involved in the transaction
     * @param sourceAccountNumber The source account number
     * @param targetAccountNumber The target account number for transfers
     * @param status The status of the transaction (SUCCESS, FAILED_*)
     */
    public Transaction(TransactionType type, double amount, String sourceAccountNumber,
                      String targetAccountNumber, TransactionStatus status) {
        this(type, amount, sourceAccountNumber, status);
        this.targetAccountNumber = targetAccountNumber;
    }

    /**
     * Returns a string representation of the transaction.
     *
     * @return A formatted string with transaction details
     */
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedDateTime = timestamp.format(formatter);

        if (type == TransactionType.TRANSFER && targetAccountNumber != null) {
            return String.format("ID: %s | %s | $%.2f | %s | From: %s | To: %s | %s",
                    transactionId, type, amount, formattedDateTime,
                    accountNumber, targetAccountNumber, status);
        } else {
            return String.format("ID: %s | %s | $%.2f | %s | Account: %s | %s",
                    transactionId, type, amount, formattedDateTime, accountNumber, status);
        }
    }

    /**
     * Returns the transaction timestamp formatted as a readable string.
     *
     * @return A formatted date-time string
     */
    public String getFormattedDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return timestamp.format(formatter);
    }

    // Getters
    public String getTransactionId() {
        return transactionId;
    }

    public TransactionType getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getTargetAccountNumber() {
        return targetAccountNumber;
    }

    public TransactionStatus getStatus() {
        return status;
    }
}
