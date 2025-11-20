package org.company.payments.repository;

import org.company.payments.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByCancelledFalse();

    List<Payment> findByCancelledFalseAndAmountBetween(BigDecimal min, BigDecimal max);
}