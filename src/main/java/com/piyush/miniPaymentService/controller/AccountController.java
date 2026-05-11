package com.piyush.miniPaymentService.controller;

import com.piyush.miniPaymentService.dto.requests.CreditRequest;
import com.piyush.miniPaymentService.dto.requests.DebitRequest;
import com.piyush.miniPaymentService.dto.requests.UpdateRequest;
import com.piyush.miniPaymentService.entities.Account;
import com.piyush.miniPaymentService.exception.BadRequestHandler;
import com.piyush.miniPaymentService.services.AccountServices;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.*;

@RestController
@RequestMapping("/account")
public class AccountController {

    @Autowired
    private AccountServices accountServices;

    @GetMapping("/me")
    public ResponseEntity<Account> getMyAccount(Principal principal) {
        Account acc = accountServices.findByUsername(principal.getName());
        return ResponseEntity.ok(acc);
    }

    @PutMapping("/debit")
    public ResponseEntity<Account> withdrawMoney(@Valid @RequestBody DebitRequest request, Principal principal) throws InterruptedException {
        Account acc = accountServices.getAccountById(request.getAccountId());
        if (!acc.getUsername().equals(principal.getName())) {
            throw new BadRequestHandler("Unauthorized");
        }
        return ResponseEntity.status(HttpStatus.OK).body(accountServices.withdrawMoney(request.getKey(), request.getAccountId(), request.getAmount()));
    }

    @PutMapping("/credit")
    public ResponseEntity<Account> depositMoney(@Valid @RequestBody CreditRequest request, Principal principal) throws InterruptedException {
        Account account = accountServices.getAccountById(request.getAccountId());
        if (!account.getUsername().equals(principal.getName())) {
            throw new BadRequestHandler("Unauthorized");
        }
        return ResponseEntity.status(HttpStatus.OK).body(accountServices.depositMoney(request.getKey(), request.getAccountId(), request.getAmount()));
    }

    @GetMapping
    public ResponseEntity<List<Account>> getAllAccounts() {
        return ResponseEntity.ok().body(accountServices.getAllAccounts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getAccountById(@PathVariable String id, Principal principal) {
        Account acc = accountServices.getAccountById(id);

        if (!acc.getUsername().equals(principal.getName())) {
            throw new BadRequestHandler("Unauthorized access");
        }

        return ResponseEntity.ok(acc);
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteAccount(Principal principal) {
        String username = principal.getName();
        accountServices.deleteAccount(username);

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/update")
    public ResponseEntity<Account> updateUser(@Valid @RequestBody UpdateRequest request, Principal principal) {
        String username = principal.getName();

        Account account = accountServices.updateAccount(username, request);
        return ResponseEntity.ok().body(account);
    }
}
