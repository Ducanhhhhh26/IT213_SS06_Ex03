package springboot.ex03.dto;

import java.io.Serializable;

/**
 * Java Record representing the transaction result response from Core Banking.
 *
 * @param transactionId Unique transaction identifier.
 * @param status        Status of transaction (SUCCESS or FAILED).
 * @param message       Detailed result message.
 */
public record TransferResponse(
    String transactionId,
    TransactionStatus status,
    String message
) implements Serializable {}
