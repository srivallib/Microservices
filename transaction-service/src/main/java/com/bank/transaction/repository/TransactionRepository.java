package com.bank.transaction.repository;

import com.bank.transaction.entity.TransactionRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<TransactionRecord, Long> {

    List<TransactionRecord> findByCustomerIdOrderByCreatedAtDesc(String customerId);
}
