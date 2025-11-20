package org.company.payments.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class PaymentDetailsResponse {

    private Long id;
    private boolean cancelled;
    private BigDecimal cancellationFee;
    private Boolean notificationSuccessful;
    private String notificationError;
}