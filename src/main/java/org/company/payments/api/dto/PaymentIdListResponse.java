package org.company.payments.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class PaymentIdListResponse {

    private List<Long> ids;
}