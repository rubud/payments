package org.company.payments.api;

import java.math.BigDecimal;
import java.util.List;

import org.company.payments.api.dto.PaymentCreateRequest;
import org.company.payments.api.dto.PaymentCreateResponse;
import org.company.payments.api.dto.PaymentDetailsResponse;
import org.company.payments.api.dto.*;
import org.company.payments.model.Payment;
import org.company.payments.service.PaymentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentCreateResponse create(@Valid @RequestBody PaymentCreateRequest request,
                                        HttpServletRequest httpRequest) {
        String ip = extractClientIp(httpRequest);
        Payment payment = service.createPayment(request, ip);

        return new PaymentCreateResponse(payment.getId());
    }

    @GetMapping("/{id}")
    public PaymentDetailsResponse getById(@PathVariable(name = "id") Long id) {
        Payment payment = service.getById(id);

        return new PaymentDetailsResponse(
                payment.getId(),
                payment.isCancelled(),
                payment.getCancellationFee(),
                payment.getNotificationSuccessful(),
                payment.getNotificationError()
        );
    }

    @GetMapping
    public PaymentIdListResponse listActivePayments(@RequestParam(name = "minAmount", required = false) BigDecimal minAmount,
                                                    @RequestParam(name = "maxAmount", required = false) BigDecimal maxAmount) {
        List<Payment> payments = service.findActivePayments(minAmount, maxAmount);
        List<Long> ids = payments.stream().map(Payment::getId).toList();

        return new PaymentIdListResponse(ids);
    }

    @PostMapping("/{id}/cancel")
    public PaymentDetailsResponse cancel(@PathVariable(name = "id") Long id) {
        Payment payment = service.cancelPayment(id);
        return new PaymentDetailsResponse(
                payment.getId(),
                payment.isCancelled(),
                payment.getCancellationFee(),
                payment.getNotificationSuccessful(),
                payment.getNotificationError()
        );
    }

    private String extractClientIp(HttpServletRequest request) {
        String xf = request.getHeader("X-Forwarded-For");
        if (xf != null && !xf.isBlank()) {
            return xf.split(",")[0].trim();
        }

        return request.getRemoteAddr();
    }
}