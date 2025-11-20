package org.company.payments.service;

import jakarta.persistence.EntityNotFoundException;
import org.company.payments.api.dto.PaymentCreateRequest;
import org.company.payments.model.Currency;
import org.company.payments.model.Payment;
import org.company.payments.model.PaymentType;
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

        applyTypeSpecificValidationAndFields(request, payment);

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

    private void applyTypeSpecificValidationAndFields(PaymentCreateRequest request, Payment payment) {
        PaymentType type = request.getType();
        Currency currency = Currency.valueOf(request.getCurrency().toUpperCase());

        switch (type) {
            case TYPE1 -> {
                if (currency != Currency.EUR) {
                    throw new IllegalArgumentException("TYPE1 is only applicable for EUR payments");
                }
                if (request.getDetails() == null || request.getDetails().isBlank()) {
                    throw new IllegalArgumentException("details are mandatory for TYPE1");
                }
                payment.setDetails(request.getDetails());
            }
            case TYPE2 -> {
                if (currency != Currency.USD) {
                    throw new IllegalArgumentException("TYPE2 is only applicable for USD payments");
                }
                payment.setDetails(request.getDetails());
            }
            case TYPE3 -> {
                if (request.getCreditorBic() == null || request.getCreditorBic().isBlank()) {
                    throw new IllegalArgumentException("creditorBic is mandatory for TYPE3");
                }
                payment.setCreditorBic(request.getCreditorBic());
            }
            default -> throw new IllegalArgumentException("Unsupported payment type");
        }
    }

}

