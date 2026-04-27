package com.bank.payee.dto;

import jakarta.validation.constraints.NotBlank;

public record PayeeRequest(
    @NotBlank String nickname,
    @NotBlank String bankName,
    @NotBlank String beneficiaryAccountNumber,
    @NotBlank String ifscCode
) {
}
