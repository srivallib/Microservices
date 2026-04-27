package com.bank.account.repository;

import com.bank.account.entity.CreditCard;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CreditCardRepository extends JpaRepository<CreditCard, Long> {

    List<CreditCard> findByCustomerId(String customerId);

    Optional<CreditCard> findByCustomerIdAndCardNumber(String customerId, String cardNumber);
}
