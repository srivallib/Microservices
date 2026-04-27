package com.bank.payee.repository;

import com.bank.payee.entity.Payee;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PayeeRepository extends JpaRepository<Payee, Long> {

    List<Payee> findByCustomerId(String customerId);

    Optional<Payee> findByIdAndCustomerId(Long id, String customerId);
}
