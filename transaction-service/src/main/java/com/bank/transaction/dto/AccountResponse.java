package com.bank.transaction.dto;

import java.math.BigDecimal;

public record AccountResponse(
    String customerId,
    String accountNumber,
    String accountType,
    BigDecimal balance,
    String currency,
    String status
) {
}
