package org.company.payments.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import org.company.payments.model.Currency;
import org.company.payments.model.Payment;
import org.company.payments.model.PaymentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.lang.reflect.Field;
import java.math.BigDecimal;

@ExtendWith(MockitoExtension.class)
class PaymentNotificationServiceTest {

    @Mock
    private RestTemplate restTemplate;

    private PaymentNotificationService service;

    @BeforeEach
    void setUp() throws Exception {
        service = new PaymentNotificationService();

        Field field = PaymentNotificationService.class.getDeclaredField("restTemplate");
        field.setAccessible(true);
        field.set(service, restTemplate);
    }

    @Test
    void notifyIfNeeded_type3_doesNothing() {
        // given
        Payment payment = new Payment();
        payment.setId(1L);
        payment.setType(PaymentType.TYPE3);
        payment.setAmount(new BigDecimal("100.00"));
        payment.setCurrency(Currency.USD);

        // when
        service.notifyIfNeeded(payment);

        // then
        verifyNoInteractions(restTemplate);
        assertNull(payment.getNotificationSuccessful());
        assertNull(payment.getNotificationError());
    }

    @Test
    void notifyIfNeeded_type1_success_setsNotificationSuccessfulTrue() {
        // given
        Payment payment = new Payment();
        payment.setId(2L);
        payment.setType(PaymentType.TYPE1);
        payment.setAmount(new BigDecimal("123.45"));
        payment.setCurrency(Currency.EUR);

        when(restTemplate.getForEntity(eq("https://httpbin.org/status/204"), eq(String.class)))
                .thenReturn(new ResponseEntity<>("", HttpStatus.NO_CONTENT));

        // when
        service.notifyIfNeeded(payment);

        // then
        verify(restTemplate).getForEntity(eq("https://httpbin.org/status/204"), eq(String.class));
        assertEquals(Boolean.TRUE, payment.getNotificationSuccessful());
        assertNull(payment.getNotificationError());
    }

    @Test
    void notifyIfNeeded_type2_success_setsNotificationSuccessfulTrue() {
        // given
        Payment payment = new Payment();
        payment.setId(3L);
        payment.setType(PaymentType.TYPE2);
        payment.setAmount(new BigDecimal("200.00"));
        payment.setCurrency(Currency.USD);

        when(restTemplate.getForEntity(eq("https://httpbin.org/status/201"), eq(String.class)))
                .thenReturn(new ResponseEntity<>("", HttpStatus.CREATED));

        // when
        service.notifyIfNeeded(payment);

        // then
        verify(restTemplate).getForEntity(eq("https://httpbin.org/status/201"), eq(String.class));
        assertEquals(Boolean.TRUE, payment.getNotificationSuccessful());
        assertNull(payment.getNotificationError());
    }

    @Test
    void notifyIfNeeded_exception_setsNotificationFalseAndError() {
        // given
        Payment payment = new Payment();
        payment.setId(4L);
        payment.setType(PaymentType.TYPE1);
        payment.setAmount(new BigDecimal("300.00"));
        payment.setCurrency(Currency.EUR);

        when(restTemplate.getForEntity(eq("https://httpbin.org/status/204"), eq(String.class)))
                .thenThrow(new RestClientException("boom"));

        // when
        service.notifyIfNeeded(payment);

        // then
        verify(restTemplate).getForEntity(eq("https://httpbin.org/status/204"), eq(String.class));
        assertEquals(Boolean.FALSE, payment.getNotificationSuccessful());
        assertNotNull(payment.getNotificationError());
        assertTrue(payment.getNotificationError().contains("Exception during notification"));
    }
}