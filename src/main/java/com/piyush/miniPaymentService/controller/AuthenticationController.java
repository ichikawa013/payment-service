package com.piyush.miniPaymentService.controller;

import com.piyush.miniPaymentService.dto.requests.LoginRequest;
import com.piyush.miniPaymentService.dto.requests.RegisterRequest;
import com.piyush.miniPaymentService.dto.responses.AuthResponse;
import com.piyush.miniPaymentService.entities.Account;
import com.piyush.miniPaymentService.exception.BadRequestHandler;
import com.piyush.miniPaymentService.services.AccountServices;
import com.piyush.miniPaymentService.services.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    @Autowired
    private AccountServices accountServices;

    @Autowired
    private AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<?> createAccount(@Valid @RequestBody RegisterRequest request) {
        accountServices.createAccount(request);
        return ResponseEntity.status(201).body(request);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        if (refreshToken == null) {
            throw new BadRequestHandler("Refresh token is required");
        }
        return ResponseEntity.ok(authService.refresh(refreshToken));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(Principal principal) {
        authService.logout(principal.getName());
        return ResponseEntity.noContent().build();   // 204 No Content
    }
}
