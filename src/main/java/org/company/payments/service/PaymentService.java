package org.company.payments.service;

import jakarta.persistence.EntityNotFoundException;
import org.company.payments.api.dto.PaymentCreateRequest;
import org.company.payments.model.Currency;
import org.company.payments.model.Payment;
import org.company.payments.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository repository;

    @Transactional
    public Payment createPayment(PaymentCreateRequest request, String clientId) {
        Currency currency = Currency.valueOf(request.getCurrency().toUpperCase());

        Payment payment = new Payment();
        payment.setAmount(request.getAmount());
        payment.setCurrency(currency);
        payment.setDebtorIban(request.getDebtorIban());
        payment.setCreditorIban(request.getCreditorIban());
        payment.setType(request.getType());
        payment.setCreatedAt(LocalDateTime.now());

        Payment savedPayment = repository.save(payment);
        return repository.save(savedPayment);
    }

    @Transactional(readOnly = true)
    public Payment getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found"));
    }

    @Transactional(readOnly = true)
    public List<Payment> findActivePayments(BigDecimal minAmount, BigDecimal maxAmount) {
        if (minAmount == null && maxAmount == null) {
            return repository.findByCancelledFalse();
        }
        if (minAmount == null) {
            minAmount = BigDecimal.ZERO;
        }
        if (maxAmount == null) {
            maxAmount = new BigDecimal("999999999999");
        }

        return repository.findByCancelledFalseAndAmountBetween(minAmount, maxAmount);
    }

}

