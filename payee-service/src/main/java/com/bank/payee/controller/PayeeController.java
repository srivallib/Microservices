package com.bank.payee.controller;

import com.bank.payee.dto.PayeeRequest;
import com.bank.payee.dto.PayeeResponse;
import com.bank.payee.service.PayeeService;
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
@RequestMapping("/api/payees")
public class PayeeController {

    private final PayeeService payeeService;

    public PayeeController(PayeeService payeeService) {
        this.payeeService = payeeService;
    }

    @GetMapping
    public List<PayeeResponse> getPayees(@AuthenticationPrincipal Jwt jwt) {
        return payeeService.getPayees(jwt.getClaimAsString("customerId"));
    }

    @GetMapping("/{payeeId}")
    public PayeeResponse getPayee(@PathVariable Long payeeId, @AuthenticationPrincipal Jwt jwt) {
        return payeeService.getPayee(jwt.getClaimAsString("customerId"), payeeId);
    }

    @PostMapping
    public PayeeResponse addPayee(@Valid @RequestBody PayeeRequest request, @AuthenticationPrincipal Jwt jwt) {
        return payeeService.addPayee(jwt.getClaimAsString("customerId"), request);
    }
}
