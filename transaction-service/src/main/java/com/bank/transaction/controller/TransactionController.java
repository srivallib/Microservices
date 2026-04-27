package com.bank.transaction.controller;

import com.bank.transaction.dto.CreditBillPaymentRequest;
import com.bank.transaction.dto.TransactionResponse;
import com.bank.transaction.dto.TransferRequest;
import com.bank.transaction.service.TransactionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public List<TransactionResponse> getTransactions(@AuthenticationPrincipal Jwt jwt) {
        return transactionService.getTransactions(jwt.getClaimAsString("customerId"));
    }

    @PostMapping("/transfer")
    public TransactionResponse transfer(
        @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
        @Valid @RequestBody TransferRequest request,
        @AuthenticationPrincipal Jwt jwt
    ) {
        return transactionService.transferFunds(authorization, jwt.getClaimAsString("customerId"), request);
    }

    @PostMapping("/credit-bill")
    public TransactionResponse payCreditBill(
        @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
        @Valid @RequestBody CreditBillPaymentRequest request,
        @AuthenticationPrincipal Jwt jwt
    ) {
        return transactionService.payCreditBill(authorization, jwt.getClaimAsString("customerId"), request);
    }
}
