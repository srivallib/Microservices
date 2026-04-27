package com.bank.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
    String referenceNumber,
    String customerId,
    String transactionType,
    String sourceAccountNumber,
    String targetAccountNumber,
    BigDecimal amount,
    String remarks,
    String status,
    LocalDateTime createdAt
) {
}
