package com.bank.account.service;

import com.bank.account.dto.AccountResponse;
import com.bank.account.dto.CreditBillPaymentRequest;
import com.bank.account.dto.CreditCardResponse;
import com.bank.account.dto.TransferFundsRequest;
import com.bank.account.entity.Account;
import com.bank.account.entity.CreditCard;
import com.bank.account.repository.AccountRepository;
import com.bank.account.repository.CreditCardRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CreditCardRepository creditCardRepository;

    public AccountService(AccountRepository accountRepository, CreditCardRepository creditCardRepository) {
        this.accountRepository = accountRepository;
        this.creditCardRepository = creditCardRepository;
    }

    public List<AccountResponse> getAccounts(String customerId) {
        return accountRepository.findByCustomerId(customerId).stream()
            .map(this::mapAccount)
            .toList();
    }

    public AccountResponse getAccount(String customerId, String accountNumber) {
        return mapAccount(findOwnedAccount(customerId, accountNumber));
    }

    public List<CreditCardResponse> getCreditCards(String customerId) {
        return creditCardRepository.findByCustomerId(customerId).stream()
            .map(this::mapCreditCard)
            .toList();
    }

    @Transactional
    public AccountResponse transferFunds(String customerId, TransferFundsRequest request) {
        if (request.sourceAccountNumber().equals(request.targetAccountNumber())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Source and target account cannot be the same");
        }

        Account source = findOwnedAccount(customerId, request.sourceAccountNumber());
        Account target = accountRepository.findByAccountNumber(request.targetAccountNumber())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Target account not found"));

        if (source.getBalance().compareTo(request.amount()) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient account balance");
        }

        source.setBalance(source.getBalance().subtract(request.amount()));
        target.setBalance(target.getBalance().add(request.amount()));

        accountRepository.save(source);
        accountRepository.save(target);

        return mapAccount(source);
    }

    @Transactional
    public CreditCardResponse payCreditBill(String customerId, CreditBillPaymentRequest request) {
        Account source = findOwnedAccount(customerId, request.sourceAccountNumber());
        CreditCard creditCard = creditCardRepository.findByCustomerIdAndCardNumber(customerId, request.cardNumber())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Credit card not found"));

        if (source.getBalance().compareTo(request.amount()) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient account balance");
        }

        if (creditCard.getOutstandingBill().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No outstanding credit card bill");
        }

        if (request.amount().compareTo(creditCard.getOutstandingBill()) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment amount exceeds outstanding bill");
        }

        source.setBalance(source.getBalance().subtract(request.amount()));
        creditCard.setOutstandingBill(creditCard.getOutstandingBill().subtract(request.amount()));
        creditCard.setAvailableLimit(creditCard.getAvailableLimit().add(request.amount()));

        accountRepository.save(source);
        creditCardRepository.save(creditCard);

        return mapCreditCard(creditCard);
    }

    private Account findOwnedAccount(String customerId, String accountNumber) {
        return accountRepository.findByCustomerIdAndAccountNumber(customerId, accountNumber)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    private AccountResponse mapAccount(Account account) {
        return new AccountResponse(
            account.getCustomerId(),
            account.getAccountNumber(),
            account.getAccountType(),
            account.getBalance(),
            account.getCurrency(),
            account.getStatus()
        );
    }

    private CreditCardResponse mapCreditCard(CreditCard creditCard) {
        return new CreditCardResponse(
            creditCard.getCustomerId(),
            creditCard.getCardNumber(),
            creditCard.getAvailableLimit(),
            creditCard.getOutstandingBill(),
            creditCard.getDueDate(),
            creditCard.getStatus()
        );
    }
}
