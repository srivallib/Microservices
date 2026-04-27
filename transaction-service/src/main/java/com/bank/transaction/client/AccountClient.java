package com.bank.transaction.client;

import com.bank.transaction.dto.AccountResponse;
import com.bank.transaction.dto.CreditBillPaymentRequest;
import com.bank.transaction.dto.CreditCardResponse;
import com.bank.transaction.dto.TransferFundsRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "account-service")
public interface AccountClient {

    @GetMapping("/api/accounts/{accountNumber}")
    AccountResponse getAccount(
        @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
        @PathVariable String accountNumber
    );

    @PostMapping("/internal/accounts/transfer")
    AccountResponse transferFunds(
        @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
        @RequestBody TransferFundsRequest request
    );

    @PostMapping("/internal/credit-cards/pay-bill")
    CreditCardResponse payCreditBill(
        @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
        @RequestBody CreditBillPaymentRequest request
    );
}
