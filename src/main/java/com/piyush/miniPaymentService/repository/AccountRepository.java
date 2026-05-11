package com.piyush.miniPaymentService.repository;

import com.piyush.miniPaymentService.entities.Account;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AccountRepository extends MongoRepository<Account, String>{
    Account findByUsername(String username);
}
