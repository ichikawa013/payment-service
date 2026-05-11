package com.piyush.miniPaymentService.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CreditRequest {
    private String key;
    @NotBlank(message = "Account ID can't be empty")
    private String accountId;
    @Positive
    private BigDecimal amount;
}
