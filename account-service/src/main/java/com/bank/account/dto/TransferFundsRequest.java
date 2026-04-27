package com.bank.account.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record TransferFundsRequest(
    @NotBlank String sourceAccountNumber,
    @NotBlank String targetAccountNumber,
    @NotNull @DecimalMin("1.00") BigDecimal amount
) {
}
