package com.piyush.miniPaymentService.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class RegisterRequest {
    @NonNull
    @NotBlank(message = "User name can't be empty")
    private String name;
    @NonNull
    private String password;
    @Positive
    private BigDecimal balance;
}
