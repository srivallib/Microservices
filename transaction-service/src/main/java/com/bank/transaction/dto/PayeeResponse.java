package com.bank.transaction.dto;

import java.time.LocalDateTime;

public record PayeeResponse(
    Long id,
    String customerId,
    String nickname,
    String bankName,
    String beneficiaryAccountNumber,
    String ifscCode,
    LocalDateTime createdAt
) {
}
