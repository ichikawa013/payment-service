package com.piyush.miniPaymentService.entities;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@ToString
@Document(collection = "transactions")
public class Transaction {

    @Id
    private String transactionId;
    @Indexed(unique = true)
    private String key;
    private String accountId;
    private String senderId;
    private String receiverId;
    private BigDecimal amount;
    private String type;
    private LocalDateTime timestamp;
    private String status;

    public Transaction(String key, String accountId, String senderId, String receiverId, BigDecimal amount, String type) {
        this.transactionId = UUID.randomUUID().toString();
        this.key = key;
        this.accountId = accountId;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.amount = amount;
        this.type = type;
        this.timestamp =LocalDateTime.now();
    }

}
