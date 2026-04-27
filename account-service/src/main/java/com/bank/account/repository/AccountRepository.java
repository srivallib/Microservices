package com.bank.account.repository;

import com.bank.account.entity.Account;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {

    List<Account> findByCustomerId(String customerId);

    Optional<Account> findByCustomerIdAndAccountNumber(String customerId, String accountNumber);

    Optional<Account> findByAccountNumber(String accountNumber);
}
