package banking.model;

import java.io.Serializable;

/**
 * Represents different types of bank transactions.
 */
public enum TransactionType implements Serializable {
    DEPOSIT,
    WITHDRAWAL,
    TRANSFER,
    FEE
}
