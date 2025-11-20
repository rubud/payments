package org.company.payments.api;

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

    private String extractClientIp(HttpServletRequest request) {
        String xf = request.getHeader("X-Forwarded-For");
        if (xf != null && !xf.isBlank()) {
            return xf.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}