package com.piyush.miniPaymentService.repository;

import com.piyush.miniPaymentService.entities.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends MongoRepository<Transaction, String> {
    //method for mongodb that creates a query, which is read like senderId == ? OR receiverId == ?
    List<Transaction> findBySenderIdOrReceiverId(String senderId, String receiverId);
    Optional<Transaction> findByKey(String key);
}
