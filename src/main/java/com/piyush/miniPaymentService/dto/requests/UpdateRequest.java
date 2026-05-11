package com.piyush.miniPaymentService.dto.requests;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

@Getter
@Setter
public class UpdateRequest {
    @NonNull
    @NotBlank(message = "Username can't be empty")
    private String username;
    @NonNull
    private String password;
}
