package com.piyush.miniPaymentService.dto.requests;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateRequest {
    @NotBlank(message = "Username can't be empty")
    private String username;
    @NotBlank
    private String password;
}
