package com.bank.account.dto;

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
