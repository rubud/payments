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
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository repository;
    private final ClientCountryLogger countryLogger;
    private final PaymentNotificationService notificationService;

    @Transactional
    public Payment createPayment(PaymentCreateRequest request, String clientIp) {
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

        countryLogger.logCountry(clientIp);
        notificationService.notifyIfNeeded(savedPayment);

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

    @Transactional
    public Payment cancelPayment(Long id) {
        Payment payment = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Payment is not found"));

        if (payment.isCancelled()) {
            throw new IllegalStateException("Payment has already been cancelled");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDate createdDate = payment.getCreatedAt().toLocalDate();

        if (!LocalDate.now().isEqual(createdDate)) {
            throw new IllegalStateException("Payment can be cancelled only on creation day");
        }

        long hoursInSystem = Duration.between(payment.getCreatedAt(), now).toHours();
        if (hoursInSystem < 0) {
            hoursInSystem = 0;
        }

        BigDecimal k = switch (payment.getType()) {
            case TYPE1 -> BigDecimal.valueOf(0.05);
            case TYPE2 -> BigDecimal.valueOf(0.10);
            case TYPE3 -> BigDecimal.valueOf(0.15);
        };

        BigDecimal cancellationFee = payment.getAmount()
                .multiply(k)
                .multiply(BigDecimal.valueOf(hoursInSystem))
                .setScale(2, RoundingMode.HALF_UP);

        payment.setCancellationFee(cancellationFee);
        payment.setCancelled(true);
        payment.setCancelledAt(now);

        return repository.save(payment);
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

