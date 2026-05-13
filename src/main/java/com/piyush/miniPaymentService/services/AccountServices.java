package com.piyush.miniPaymentService.services;

import com.piyush.miniPaymentService.dto.requests.RegisterRequest;
import com.piyush.miniPaymentService.dto.requests.UpdateRequest;
import com.piyush.miniPaymentService.entities.Account;
import com.piyush.miniPaymentService.entities.Role;
import com.piyush.miniPaymentService.entities.Transaction;
import com.piyush.miniPaymentService.exception.BadRequestHandler;
import com.piyush.miniPaymentService.exception.ResourceNotFoundHandler;
import com.piyush.miniPaymentService.repository.AccountRepository;
import com.piyush.miniPaymentService.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class AccountServices {

    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(AccountServices.class);

    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private TransactionRepository transactionRepository;

    //Account setup methods
    @Cacheable(value = "account", key = "#id")
    public Account getAccountById(String id){

        return accountRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Account not found with id: {}", id);
                    return new ResourceNotFoundHandler("Not found");
                });
    }

    public List<Account> getAllAccounts(){
        logger.info("Fetching from DB...");
        return accountRepository.findAll();
    }

    @CacheEvict(value = "accounts", allEntries = true)
    public void createAccount(RegisterRequest request){
        Account acc = new Account();
        if (request.getBalance() != null && request.getBalance().compareTo(BigDecimal.ZERO) < 0) {
            logger.warn("Account balance cannot be negative");
            throw new BadRequestHandler("Account balance cannot be negative");
        }

        acc.setUsername(request.getName());
        acc.setPassword(passwordEncoder.encode(request.getPassword()));
        acc.setBalance(
                request.getBalance() != null ? request.getBalance() : BigDecimal.ZERO
        );
        acc.setRole(List.of(Role.ROLE_USER));
        accountRepository.save(acc);
        logger.info("Account created with id {}" , request.getName());
    }

    @CacheEvict(value = "accounts", allEntries = true)
    public void createMultipleAccount(List<Account> accounts){
        if(accounts == null || accounts.isEmpty()){
            throw new BadRequestHandler("Account list not provided");
        }

        accountRepository.saveAll(accounts);
    }

    //Public Action Methods

    @Transactional
    @CachePut(value = "account", key = "#result.accountId")
    public Account withdrawMoney(String key, String id, BigDecimal amount) throws InterruptedException {
        for (int i = 0; i < 3; i++) {
            try {
                validateAmount(amount);

                Account duplicate = handleDuplicateSuccess(key, id, amount);
                if (duplicate != null) return duplicate;

                Account acc = accountRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundHandler("Account not found"));

                Transaction txn = new Transaction(key, id, null, null, amount, "WITHDRAW");
                txn.setStatus("PENDING");
                transactionRepository.save(txn);

                try {
                    acc.debit(amount);
                    accountRepository.save(acc);

                    logger.info("Debit success for account {}" , acc.getAccountId());
                    txn.setStatus("SUCCESS");

                    return acc;

                } catch (BadRequestHandler e) {
                    logger.info("Debit failed for account {}" , acc.getAccountId());
                    txn.setStatus("FAILED");
                    throw new BadRequestHandler(e.getMessage());
                } finally {
                    transactionRepository.save(txn);
                }
            } catch (OptimisticLockingFailureException e){
                if (i == 2){
                    throw e;
                }

                Thread.sleep(50);
            }

        }
        throw new BadRequestHandler("Transaction Failed");
    }

    @Transactional
    @CachePut(value = "account", key = "#result.accountId")
    public Account depositMoney(String key, String id, BigDecimal amount) throws InterruptedException {
        for (int i = 0; i < 3; i++) {
            try {
                validateAmount(amount);

                Account duplicate = handleDuplicateSuccess(key, id, amount);
                if (duplicate != null) return duplicate;

                Account acc = accountRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundHandler("Account not found"));

                Transaction txn = new Transaction(key, id, null, null, amount, "DEPOSIT");
                txn.setStatus("PENDING");
                transactionRepository.save(txn);
                try {
                    acc.credit(amount);
                    accountRepository.save(acc);

                    logger.info("Credit success for account {}" , acc.getAccountId());
                    txn.setStatus("SUCCESS");
                    return acc;
                } catch (BadRequestHandler e) {
                    logger.info("Credit failed for account {}" , acc.getAccountId());
                    txn.setStatus("FAILED");
                    throw new BadRequestHandler(e.getMessage());
                } finally {
                    transactionRepository.save(txn);
                }
            } catch (OptimisticLockingFailureException e){

                if (i == 2){
                    throw new BadRequestHandler("Too many requests, try again");
                }
                Thread.sleep(50);
            }
        }
        throw new BadRequestHandler("Transaction Failed");
    }

    //Private Helper Methods
    public void validateAmount(BigDecimal amount){
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            logger.warn("Amount should be greater than 0");
            throw new BadRequestHandler("Amount should be greater than 0");
        }
    }


    private Account handleDuplicateSuccess(String key, String id, BigDecimal amount) {
        Optional<Transaction> existing = transactionRepository.findByKey(key);

        logger.info("Duplicate check — key: {}, found: {}", key, existing.isPresent());

        if (existing.isPresent()) {
            Transaction txn = existing.get();
            logger.info("Existing txn — status: {}, amount: {}", txn.getStatus(), txn.getAmount());

            if ("PENDING".equals(txn.getStatus())) {
                throw new BadRequestHandler("Transaction already in progress for key: " + key);
            }

            if ("FAILED".equals(txn.getStatus())) {
                logger.info("Previous attempt FAILED — allowing retry for key: {}", key);
                return null; // allow retry
            }

            if (txn.getAccountId().equals(id) &&
                    txn.getAmount().compareTo(amount) == 0 &&
                    "SUCCESS".equals(txn.getStatus())) {
                logger.info("Duplicate SUCCESS — returning existing result for key: {}", key);
                return accountRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundHandler("Account not found"));
            }
        }

        return null;
    }

    @Caching(evict =  {
            @CacheEvict(value = "accounts", allEntries = true),
            @CacheEvict(value = "account", key = "#username")
    })
    public void deleteAccount(String username) {
        Account acc = accountRepository.findByUsername(username);
        if (acc == null){
            logger.info("Account not found with username {}" , username);
            throw new ResourceNotFoundHandler("User Not Found");
        }
        accountRepository.delete(acc);
        logger.info("Account deleted with username {}" , username);
    }


    @Caching(evict = {
            @CacheEvict(value = "account", key = "#username"),
            @CacheEvict(value = "accounts", allEntries = true)
    })
    public Account updateAccount(String username, UpdateRequest request) {
        Account account = accountRepository.findByUsername(username);
        if (account == null){
            logger.info("Account not found with username {}", username);
            throw new ResourceNotFoundHandler("User not Found");
        }
        logger.info("Account username changed from {} with username {}", username, request.getUsername());
        account.setUsername(request.getUsername());
        return accountRepository.save(account);
    }

    public Account findByUsername(String name) {
        return accountRepository.findByUsername(name);
    }
}
