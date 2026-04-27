package com.bank.account.controller;

import com.bank.account.dto.AccountResponse;
import com.bank.account.dto.CreditBillPaymentRequest;
import com.bank.account.dto.CreditCardResponse;
import com.bank.account.dto.TransferFundsRequest;
import com.bank.account.service.AccountService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/api/accounts")
    public List<AccountResponse> getAccounts(@AuthenticationPrincipal Jwt jwt) {
        return accountService.getAccounts(jwt.getClaimAsString("customerId"));
    }

    @GetMapping("/api/accounts/{accountNumber}")
    public AccountResponse getAccount(@PathVariable String accountNumber, @AuthenticationPrincipal Jwt jwt) {
        return accountService.getAccount(jwt.getClaimAsString("customerId"), accountNumber);
    }

    @GetMapping("/api/accounts/credit-cards")
    public List<CreditCardResponse> getCreditCards(@AuthenticationPrincipal Jwt jwt) {
        return accountService.getCreditCards(jwt.getClaimAsString("customerId"));
    }

    @PostMapping("/internal/accounts/transfer")
    public AccountResponse transferFunds(@Valid @RequestBody TransferFundsRequest request, @AuthenticationPrincipal Jwt jwt) {
        return accountService.transferFunds(jwt.getClaimAsString("customerId"), request);
    }

    @PostMapping("/internal/credit-cards/pay-bill")
    public CreditCardResponse payCreditBill(@Valid @RequestBody CreditBillPaymentRequest request, @AuthenticationPrincipal Jwt jwt) {
        return accountService.payCreditBill(jwt.getClaimAsString("customerId"), request);
    }
}
