package org.company.payments.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.company.payments.api.dto.PaymentCreateRequest;
import org.company.payments.model.Currency;
import org.company.payments.model.Payment;
import org.company.payments.model.PaymentType;
import org.company.payments.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.persistence.EntityNotFoundException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private ClientCountryLogger clientCountryLogger;

    @Mock
    private PaymentNotificationService paymentNotificationService;

    @InjectMocks
    private PaymentService paymentService;

    private PaymentCreateRequest baseRequest;

    @BeforeEach
    void setUp() {
        baseRequest = new PaymentCreateRequest();
        baseRequest.setAmount(new BigDecimal("100.00"));
        baseRequest.setCurrency("EUR");
        baseRequest.setDebtorIban("DE123");
        baseRequest.setCreditorIban("DE999");
        baseRequest.setType(PaymentType.TYPE1);
        baseRequest.setDetails("Invoice 1");
    }

    @Test
    void createPayment_type1_eur_savesAndNotifies() {
        // given
        Payment saved = new Payment();
        saved.setId(1L);
        saved.setAmount(baseRequest.getAmount());
        saved.setCurrency(Currency.EUR);
        saved.setType(PaymentType.TYPE1);
        saved.setCreatedAt(LocalDateTime.now());

        when(paymentRepository.save(any(Payment.class))).thenReturn(saved);
        doAnswer(invocation -> {
            Payment p = invocation.getArgument(0);
            p.setNotificationSuccessful(true);
            return null;
        }).when(paymentNotificationService).notifyIfNeeded(any(Payment.class));

        // when
        Payment result = paymentService.createPayment(baseRequest, "78.58.0.1");

        // then
        assertNotNull(result.getId());
        assertEquals(PaymentType.TYPE1, result.getType());
        assertEquals(Currency.EUR, result.getCurrency());
        assertEquals(new BigDecimal("100.00"), result.getAmount());
        assertEquals(Boolean.TRUE, result.getNotificationSuccessful());

        verify(paymentRepository, times(2)).save(any(Payment.class));
        verify(clientCountryLogger).logCountry("78.58.0.1");
        verify(paymentNotificationService).notifyIfNeeded(any(Payment.class));
    }

    @Test
    void createPayment_type1_withNonEur_throwsError() {
        baseRequest.setCurrency("USD");

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.createPayment(baseRequest, "78.58.0.1")
        );

        assertTrue(ex.getMessage().contains("TYPE1 is only applicable for EUR payments"));
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void cancelPayment_sameDay_calculatesFeeAndCancels() {
        // given
        Payment payment = new Payment();
        payment.setId(10L);
        payment.setType(PaymentType.TYPE1);
        payment.setAmount(new BigDecimal("100.00"));
        payment.setCreatedAt(LocalDateTime.now().minusHours(2)); // in system for 2 hours
        payment.setCancelled(false);

        when(paymentRepository.findById(10L)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        Payment result = paymentService.cancelPayment(10L);

        // then
        assertTrue(result.isCancelled());
        assertNotNull(result.getCancellationFee());

        assertEquals(new BigDecimal("10.00"), result.getCancellationFee());
    }

    @Test
    void findActivePayments_noFilters_returnsAllActivePayments() {
        // given
        Payment p1 = new Payment();
        p1.setId(1L);
        p1.setCancelled(false);

        Payment p2 = new Payment();
        p2.setId(2L);
        p2.setCancelled(false);

        List<Payment> activePayments = List.of(p1, p2);

        when(paymentRepository.findByCancelledFalse()).thenReturn(activePayments);

        // when
        List<Payment> result = paymentService.findActivePayments(null, null);

        // then
        assertEquals(2, result.size());
        assertTrue(result.contains(p1));
        assertTrue(result.contains(p2));

        verify(paymentRepository).findByCancelledFalse();
        verify(paymentRepository, never()).findByCancelledFalseAndAmountBetween(any(BigDecimal.class), any(BigDecimal.class));
    }

    @Test
    void cancelPayment_nextDay_throwsError() {
        Payment payment = new Payment();
        payment.setId(11L);
        payment.setType(PaymentType.TYPE1);
        payment.setAmount(new BigDecimal("100.00"));
        payment.setCreatedAt(LocalDateTime.now().minusDays(1));
        payment.setCancelled(false);

        when(paymentRepository.findById(11L)).thenReturn(Optional.of(payment));

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> paymentService.cancelPayment(11L)
        );

        assertTrue(ex.getMessage().contains("Payment can be cancelled only on creation day"));
    }

    @Test
    void getById_notFound_throwsError() {
        when(paymentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> paymentService.getById(99L));
    }
}
