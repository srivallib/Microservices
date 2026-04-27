package com.bank.transaction.dto;

import java.math.BigDecimal;

public record TransferFundsRequest(
    String sourceAccountNumber,
    String targetAccountNumber,
    BigDecimal amount
) {
}
