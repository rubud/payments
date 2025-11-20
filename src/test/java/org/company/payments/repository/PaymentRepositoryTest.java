package org.company.payments.repository;

import static org.junit.jupiter.api.Assertions.*;

import org.company.payments.model.Currency;
import org.company.payments.model.Payment;
import org.company.payments.model.PaymentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@DataJpaTest
class PaymentRepositoryTest {

    @Autowired
    private PaymentRepository paymentRepository;

    private Payment p50;
    private Payment p150;
    private Payment p300;
    private Payment cancelled;

    @BeforeEach
    void setUp() {
        paymentRepository.deleteAll();

        p50 = new Payment();
        p50.setAmount(new BigDecimal("50.00"));
        p50.setCurrency(Currency.EUR);
        p50.setDebtorIban("DE1");
        p50.setCreditorIban("DE2");
        p50.setType(PaymentType.TYPE1);
        p50.setCreatedAt(LocalDateTime.now());
        p50.setCancelled(false);
        p50 = paymentRepository.save(p50);

        p150 = new Payment();
        p150.setAmount(new BigDecimal("150.00"));
        p150.setCurrency(Currency.EUR);
        p150.setDebtorIban("DE3");
        p150.setCreditorIban("DE4");
        p150.setType(PaymentType.TYPE2);
        p150.setCreatedAt(LocalDateTime.now());
        p150.setCancelled(false);
        p150 = paymentRepository.save(p150);

        p300 = new Payment();
        p300.setAmount(new BigDecimal("300.00"));
        p300.setCurrency(Currency.USD);
        p300.setDebtorIban("US1");
        p300.setCreditorIban("US2");
        p300.setType(PaymentType.TYPE3);
        p300.setCreatedAt(LocalDateTime.now());
        p300.setCancelled(false);
        p300 = paymentRepository.save(p300);

        cancelled = new Payment();
        cancelled.setAmount(new BigDecimal("999.00"));
        cancelled.setCurrency(Currency.EUR);
        cancelled.setDebtorIban("DE9");
        cancelled.setCreditorIban("DE10");
        cancelled.setType(PaymentType.TYPE1);
        cancelled.setCreatedAt(LocalDateTime.now());
        cancelled.setCancelled(true);
        cancelled = paymentRepository.save(cancelled);
    }

    @Test
    void findByCancelledFalse_returnsOnlyActivePayments() {
        List<Payment> result = paymentRepository.findByCancelledFalse();

        assertEquals(3, result.size());
        assertTrue(result.stream().anyMatch(p -> p.getId().equals(p50.getId())));
        assertTrue(result.stream().anyMatch(p -> p.getId().equals(p150.getId())));
        assertTrue(result.stream().anyMatch(p -> p.getId().equals(p300.getId())));

        assertFalse(result.stream().anyMatch(p -> p.getId().equals(cancelled.getId())));
    }

    @Test
    void findByCancelledFalseAndAmountBetween_inclusiveBounds() {
        List<Payment> result = paymentRepository
                .findByCancelledFalseAndAmountBetween(
                        new BigDecimal("100.00"),
                        new BigDecimal("300.00")
                );

        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(p -> p.getId().equals(p150.getId())));
        assertTrue(result.stream().anyMatch(p -> p.getId().equals(p300.getId())));

        assertFalse(result.stream().anyMatch(p -> p.getId().equals(p50.getId())));
        assertFalse(result.stream().anyMatch(p -> p.getId().equals(cancelled.getId())));
    }
}
