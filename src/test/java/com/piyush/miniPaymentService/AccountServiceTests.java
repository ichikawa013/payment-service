package com.piyush.miniPaymentService;

import com.piyush.miniPaymentService.dto.requests.RegisterRequest;
import com.piyush.miniPaymentService.dto.requests.UpdateRequest;
import com.piyush.miniPaymentService.entities.Account;
import com.piyush.miniPaymentService.entities.Role;
import com.piyush.miniPaymentService.entities.Transaction;
import com.piyush.miniPaymentService.repository.AccountRepository;
import com.piyush.miniPaymentService.repository.TransactionRepository;
import com.piyush.miniPaymentService.services.AccountServices;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTests {
    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AccountServices accountServices;

    private Account buildAccount(String id, BigDecimal balance){
        Account account = new Account();
        account.setAccountId(id);
        account.setUsername("piyush");
        account.setBalance(balance);
        account.setPassword("psw123");
        account.setRole(List.of(Role.ROLE_USER));

        return account;
    }

    @Test
    public void testFindByUsername() {
        Account mockAccount = buildAccount("123", BigDecimal.valueOf(1000));

        when(accountRepository.findByUsername("piyush"))
                .thenReturn(mockAccount);
        Account acc = accountServices.findByUsername("piyush");

        assertNotNull(acc);
        assertEquals("piyush", acc.getUsername());
        assertEquals(BigDecimal.valueOf(1000), acc.getBalance());
    }

    @Test
    public void createAccountSuccess_Test() {
        RegisterRequest request = new RegisterRequest();
        request.setName("piyush");
        request.setBalance(BigDecimal.valueOf(1000));
        request.setPassword("psw123");

        when(passwordEncoder.encode(any())).thenReturn("encoded");
        when(accountRepository.save(any())).thenReturn(new Account());

        accountServices.createAccount(request);

        verify(accountRepository, times(1)).save(any());
    }

    @Test
    public void testWithdrawMoney_success() throws InterruptedException {
        Account acc = buildAccount("123", BigDecimal.valueOf(500));

        when(transactionRepository.findByKey(any())).thenReturn(Optional.empty());
        when(accountRepository.findById("123")).thenReturn(Optional.of(acc));
        when(accountRepository.save(any())).thenReturn(acc);
        when(transactionRepository.save(any())).thenReturn(new Transaction());

        Account result =  accountServices.withdrawMoney("key-001", "123", BigDecimal.valueOf(200));

        assertEquals(result.getBalance(), BigDecimal.valueOf(300));
    }

    @Test
    public void testDepositMoney_success() throws InterruptedException {
        Account acc = buildAccount("123", BigDecimal.valueOf(500));

        when(transactionRepository.findByKey(any())).thenReturn(Optional.empty());
        when(accountRepository.findById("123")).thenReturn(Optional.of(acc));
        when(accountRepository.save(any())).thenReturn(acc);
        when(transactionRepository.save(any())).thenReturn(new Transaction());

        Account result =  accountServices.depositMoney("key-003", "123", BigDecimal.valueOf(200));

        assertEquals(result.getBalance(), BigDecimal.valueOf(700));
    }

    @Test
    public void testUpdateAccount_success() throws InterruptedException {
        Account acc = buildAccount("123", BigDecimal.valueOf(1000));
        acc.setUsername("piyush");
        UpdateRequest updateRequest = new UpdateRequest();
        updateRequest.setUsername("piyush");

        when(accountRepository.findByUsername("piyush")).thenReturn(acc);
        when(accountRepository.save(any())).thenReturn(acc);

        Account result = accountServices.updateAccount("piyush", updateRequest);  // ← pass username, not id

        assertEquals("piyush", result.getUsername());
        verify(accountRepository, times(1)).save(any());
    }

    @Test
    public void testDeleteAccount_success() throws InterruptedException {
        Account acc = buildAccount("123", BigDecimal.valueOf(1000));
        acc.setUsername("piyush");

        when(accountRepository.findByUsername("piyush")).thenReturn(acc);
        doNothing().when(accountRepository).delete(acc);

        accountServices.deleteAccount("piyush");

        verify(accountRepository, times(1)).delete(acc);
    }
}
