package com.piyush.miniPaymentService.controller;

import com.piyush.miniPaymentService.dto.requests.TransferRequest;
import com.piyush.miniPaymentService.entities.Account;
import com.piyush.miniPaymentService.entities.Transaction;
import com.piyush.miniPaymentService.exception.BadRequestHandler;
import com.piyush.miniPaymentService.services.AccountServices;
import com.piyush.miniPaymentService.services.PaymentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;


@RestController
@RequestMapping("/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;
    @Autowired
    private AccountServices accountServices;

    @PostMapping("/transfer")
    public ResponseEntity<Transaction> transaction(@Valid @RequestBody TransferRequest transferRequest, Principal principal) {

        Account sender = accountServices.getAccountById(transferRequest.getSenderId());
        if (!sender.getUsername().equals(principal.getName())){
            throw new BadRequestHandler("Unauthorized transfer request");
        }
            Transaction txn = paymentService.transferMoney(
                    transferRequest.getKey(),
                    transferRequest.getSenderId(),
                    transferRequest.getReceiverId(),
                    transferRequest.getAmount());

            return ResponseEntity.status(201).body(txn);

    }
}
