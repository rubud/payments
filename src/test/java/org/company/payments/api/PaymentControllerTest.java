package org.company.payments.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.company.payments.model.Payment;
import org.company.payments.model.PaymentType;
import org.company.payments.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PaymentController.class)
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PaymentService paymentService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createPayment_returnsId() throws Exception {
        Payment payment = new Payment();
        payment.setId(10L);

        Mockito.when(paymentService.createPayment(any(), any()))
                .thenReturn(payment);

        String requestBody = """
                {
                  "amount": 100,
                  "currency": "EUR",
                  "debtorIban": "DE123",
                  "creditorIban": "DE999",
                  "type": "TYPE1",
                  "details": "Test"
                }
                """;

        mockMvc.perform(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10L));
    }

    @Test
    void getPaymentById_returnsDetails() throws Exception {
        Payment payment = new Payment();
        payment.setId(5L);
        payment.setType(PaymentType.TYPE1);
        payment.setAmount(new BigDecimal("100.00"));
        payment.setCancelled(false);

        Mockito.when(paymentService.getById(5L)).thenReturn(payment);

        mockMvc.perform(get("/api/payments/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5L))
                .andExpect(jsonPath("$.cancelled").value(false));
    }

    @Test
    void listActivePayments_returnsIds() throws Exception {
        Payment p1 = new Payment();
        p1.setId(1L);
        Payment p2 = new Payment();
        p2.setId(2L);

        Mockito.when(paymentService.findActivePayments(null, null))
                .thenReturn(List.of(p1, p2));

        mockMvc.perform(get("/api/payments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ids", hasSize(2)))
                .andExpect(jsonPath("$.ids", containsInAnyOrder(1, 2)));
    }

    @Test
    void cancelPayment_returnsUpdatedDetails() throws Exception {
        Payment p = new Payment();
        p.setId(7L);
        p.setCancelled(true);
        p.setCancellationFee(new BigDecimal("12.50"));

        Mockito.when(paymentService.cancelPayment(7L)).thenReturn(p);

        mockMvc.perform(post("/api/payments/7/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7L))
                .andExpect(jsonPath("$.cancelled").value(true))
                .andExpect(jsonPath("$.cancellationFee").value(12.50));
    }

    @Test
    void getPaymentById_notFound_returns404() throws Exception {
        Mockito.when(paymentService.getById(999L))
                .thenThrow(new jakarta.persistence.EntityNotFoundException("Not found"));

        mockMvc.perform(get("/api/payments/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("not_found"));
    }

    @Test
    void createPayment_missingRequiredField_returnsValidationError() throws Exception {
        // missing amount
        String badRequestBody = """
                {
                  "currency": "EUR",
                  "debtorIban": "DE123",
                  "creditorIban": "DE999",
                  "type": "TYPE1"
                }
                """;

        mockMvc.perform(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badRequestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("validation_failed"));
    }

    @Test
    void createPayment_illegalArgumentException_returnsBadRequest() throws Exception {
        Mockito.when(paymentService.createPayment(any(), any()))
                .thenThrow(new IllegalArgumentException("Test bad request"));

        String requestBody = """
            {
              "amount": 100,
              "currency": "EUR",
              "debtorIban": "DE123",
              "creditorIban": "DE999",
              "type": "TYPE1"
            }
            """;

        mockMvc.perform(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("bad_request"))
                .andExpect(jsonPath("$.message").value("Test bad request"));
    }
}
