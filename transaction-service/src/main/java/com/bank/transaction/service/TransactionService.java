package com.bank.transaction.service;

import com.bank.transaction.client.AccountClient;
import com.bank.transaction.client.PayeeClient;
import com.bank.transaction.dto.CreditBillPaymentRequest;
import com.bank.transaction.dto.PayeeResponse;
import com.bank.transaction.dto.TransactionResponse;
import com.bank.transaction.dto.TransferFundsRequest;
import com.bank.transaction.dto.TransferRequest;
import com.bank.transaction.entity.TransactionRecord;
import com.bank.transaction.repository.TransactionRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountClient accountClient;
    private final PayeeClient payeeClient;

    public TransactionService(
        TransactionRepository transactionRepository,
        AccountClient accountClient,
        PayeeClient payeeClient
    ) {
        this.transactionRepository = transactionRepository;
        this.accountClient = accountClient;
        this.payeeClient = payeeClient;
    }

    public List<TransactionResponse> getTransactions(String customerId) {
        return transactionRepository.findByCustomerIdOrderByCreatedAtDesc(customerId).stream()
            .map(this::mapTransaction)
            .toList();
    }

    @CircuitBreaker(name = "accountService", fallbackMethod = "transferFallback")
    public TransactionResponse transferFunds(String authorization, String customerId, TransferRequest request) {
        PayeeResponse payee = payeeClient.getPayee(authorization, request.payeeId());

        if (!customerId.equals(payee.customerId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Payee does not belong to customer");
        }

        accountClient.transferFunds(
            authorization,
            new TransferFundsRequest(request.sourceAccountNumber(), payee.beneficiaryAccountNumber(), request.amount())
        );

        TransactionRecord saved = saveTransaction(
            customerId,
            "TRANSFER",
            request.sourceAccountNumber(),
            payee.beneficiaryAccountNumber(),
            request.amount(),
            request.remarks(),
            "SUCCESS"
        );

        return mapTransaction(saved);
    }

    @CircuitBreaker(name = "accountService", fallbackMethod = "creditBillFallback")
    public TransactionResponse payCreditBill(String authorization, String customerId, CreditBillPaymentRequest request) {
        accountClient.payCreditBill(authorization, request);

        TransactionRecord saved = saveTransaction(
            customerId,
            "CREDIT_BILL_PAYMENT",
            request.sourceAccountNumber(),
            request.cardNumber(),
            request.amount(),
            "Credit card bill payment",
            "SUCCESS"
        );

        return mapTransaction(saved);
    }

    public TransactionResponse transferFallback(String authorization, String customerId, TransferRequest request, Throwable throwable) {
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Transfer service is currently unavailable");
    }

    public TransactionResponse creditBillFallback(String authorization, String customerId, CreditBillPaymentRequest request, Throwable throwable) {
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Credit bill payment is currently unavailable");
    }

    private TransactionRecord saveTransaction(
        String customerId,
        String type,
        String sourceAccount,
        String targetAccount,
        BigDecimal amount,
        String remarks,
        String status
    ) {
        TransactionRecord record = new TransactionRecord();
        record.setReferenceNumber("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        record.setCustomerId(customerId);
        record.setTransactionType(type);
        record.setSourceAccountNumber(sourceAccount);
        record.setTargetAccountNumber(targetAccount);
        record.setAmount(amount);
        record.setRemarks(remarks);
        record.setStatus(status);
        return transactionRepository.save(record);
    }

    private TransactionResponse mapTransaction(TransactionRecord record) {
        return new TransactionResponse(
            record.getReferenceNumber(),
            record.getCustomerId(),
            record.getTransactionType(),
            record.getSourceAccountNumber(),
            record.getTargetAccountNumber(),
            record.getAmount(),
            record.getRemarks(),
            record.getStatus(),
            record.getCreatedAt()
        );
    }
}
