package com.bank.transaction.client;

import com.bank.transaction.dto.PayeeResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "payee-service")
public interface PayeeClient {

    @GetMapping("/api/payees/{payeeId}")
    PayeeResponse getPayee(
        @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
        @PathVariable Long payeeId
    );
}
