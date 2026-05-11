package com.piyush.miniPaymentService.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class TransferRequest {
    private String key;
    @NotBlank(message = "Account ID can't be empty")
    @NonNull
    private String senderId;
    @NotBlank(message = "Account ID can't be empty")
    @NonNull
    private String receiverId;
    @Positive
    private BigDecimal amount;
}
