package com.bank.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreditCardResponse(
    String customerId,
    String cardNumber,
    BigDecimal availableLimit,
    BigDecimal outstandingBill,
    LocalDate dueDate,
    String status
) {
}
