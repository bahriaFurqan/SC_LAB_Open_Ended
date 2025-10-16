package banking.model;

import java.io.Serializable;

/**
 * Represents different possible statuses for bank transactions.
 */
public enum TransactionStatus implements Serializable {
    SUCCESS,
    FAILED_INSUFFICIENT_FUNDS,
    FAILED_MINIMUM_BALANCE,
    FAILED_OVERDRAFT_LIMIT,
    FAILED_INVALID_ACCOUNT,
    FAILED_INVALID_AMOUNT
}
