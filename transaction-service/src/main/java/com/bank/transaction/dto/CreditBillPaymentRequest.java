package com.bank.transaction.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CreditBillPaymentRequest(
    @NotBlank String sourceAccountNumber,
    @NotBlank String cardNumber,
    @NotNull @DecimalMin("1.00") BigDecimal amount
) {
}
