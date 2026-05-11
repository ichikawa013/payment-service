package com.piyush.miniPaymentService.entities;

import com.piyush.miniPaymentService.exception.BadRequestHandler;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Document(collection = "accounts")
public class Account {

    @Id
    private String accountId;
    @Indexed(unique = true)
    private String username;
    private String password;
    private BigDecimal balance;
    @Version
    private int version;
    private List<Role> role;


    public void credit(BigDecimal amount) {

        this.balance = this.balance.add(amount);
    }

    public void debit(BigDecimal amount) {
        if (balance.compareTo(amount) < 0)
            throw new BadRequestHandler("Insufficient Balance!!");

        this.balance = this.balance.subtract(amount);
    }

}
