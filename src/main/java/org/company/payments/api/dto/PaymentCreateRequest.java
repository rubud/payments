package org.company.payments.api.dto;

import org.company.payments.model.PaymentType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentCreateRequest {

    @NotNull
    @Positive
    private BigDecimal amount;

    @NotBlank
    private String currency;

    @NotBlank
    private String debtorIban;

    @NotBlank
    private String creditorIban;

    @NotNull
    private PaymentType type;

    private String details;

    private String creditorBic;
}