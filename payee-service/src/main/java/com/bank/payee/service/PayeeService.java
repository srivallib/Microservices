package com.bank.payee.service;

import com.bank.payee.dto.PayeeRequest;
import com.bank.payee.dto.PayeeResponse;
import com.bank.payee.entity.Payee;
import com.bank.payee.repository.PayeeRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PayeeService {

    private final PayeeRepository payeeRepository;

    public PayeeService(PayeeRepository payeeRepository) {
        this.payeeRepository = payeeRepository;
    }

    public List<PayeeResponse> getPayees(String customerId) {
        return payeeRepository.findByCustomerId(customerId).stream()
            .map(this::mapPayee)
            .toList();
    }

    public PayeeResponse getPayee(String customerId, Long payeeId) {
        return mapPayee(payeeRepository.findByIdAndCustomerId(payeeId, customerId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payee not found")));
    }

    public PayeeResponse addPayee(String customerId, PayeeRequest request) {
        Payee payee = new Payee();
        payee.setCustomerId(customerId);
        payee.setNickname(request.nickname());
        payee.setBankName(request.bankName());
        payee.setBeneficiaryAccountNumber(request.beneficiaryAccountNumber());
        payee.setIfscCode(request.ifscCode());
        return mapPayee(payeeRepository.save(payee));
    }

    private PayeeResponse mapPayee(Payee payee) {
        return new PayeeResponse(
            payee.getId(),
            payee.getCustomerId(),
            payee.getNickname(),
            payee.getBankName(),
            payee.getBeneficiaryAccountNumber(),
            payee.getIfscCode(),
            payee.getCreatedAt()
        );
    }
}
