package com.bank.project.service;

import com.bank.project.model.account.Account;
import com.bank.project.model.account.AccountStatus;
import com.bank.project.model.transaction.Transaction;
import com.bank.project.model.transaction.TransactionStatus;
import com.bank.project.model.transaction.TransactionType;
import com.bank.project.model.user.User;
import com.bank.project.repository.account.AccountRepository;
import com.bank.project.repository.transaction.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TransactionServiceTest {
    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void shouldTransferFundsSuccessfully() {
        Account sender = new Account();
        sender.setUser(owner("alice"));
        sender.setAccountNumber("12345");
        sender.setBalance(new BigDecimal("1000.00"));
        sender.setStatus(AccountStatus.ACTIVE);

        Account receiver = new Account();
        receiver.setAccountNumber("56789");
        receiver.setBalance(new BigDecimal("500.00"));
        receiver.setStatus(AccountStatus.ACTIVE);

        when(accountRepository.findByAccountNumber("12345")).thenReturn(Optional.of(sender));
        when(accountRepository.findByAccountNumber("56789")).thenReturn(Optional.of(receiver));

        when(transactionRepository.save(any(Transaction.class))).thenAnswer(i-> i.getArguments()[0]);

        Transaction result = transactionService.transferFunds("alice","12345", "56789", new BigDecimal("200.00"));

        assertThat(sender.getBalance()).isEqualByComparingTo("800.00");
        assertThat(receiver.getBalance()).isEqualByComparingTo("700.00");
        assertThat(result.getAmount()).isEqualTo(new BigDecimal("200.00"));
        assertThat(result.getStatus()).isEqualTo(TransactionStatus.COMPLETED);
        assertThat(result.getType()).isEqualTo(TransactionType.TRANSFER);

        verify(accountRepository,times(2)).save(any(Account.class));
        verify(transactionRepository,times(1)).save(any(Transaction.class));
    }

    @Test
    void shouldFailWhenInsufficientFunds() {
        Account sender = new Account();
        sender.setUser(owner("alice"));
        sender.setAccountNumber("12345");
        sender.setBalance(new BigDecimal("100.00"));

        when(accountRepository.findByAccountNumber("12345")).thenReturn(Optional.of(sender));
        when(accountRepository.findByAccountNumber("56789")).thenReturn(Optional.of(new Account()));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            transactionService.transferFunds("alice", "12345", "56789", new BigDecimal("500.00"));
        });

        assertThat(exception.getMessage()).isEqualTo("Insufficient Funds");
    }

    @Test
    void shouldDepositFundsSuccessfully() {
        Account receiver  = new Account();
        receiver.setUser(owner("alice"));
        receiver.setAccountNumber("56789");
        receiver.setBalance(new BigDecimal("1000.00"));
        receiver.setStatus(AccountStatus.ACTIVE);

        when(accountRepository.findByAccountNumber("56789")).thenReturn(Optional.of(receiver));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(i-> i.getArguments()[0]);

        Transaction result = transactionService.depositFunds("alice","56789", new BigDecimal("500.00"));

        assertThat(receiver.getBalance()).isEqualByComparingTo("1500.00");
        assertThat(result.getType()).isEqualTo(TransactionType.DEPOSIT);
        assertThat(result.getFromAccount()).isNull();
        assertThat(result.getToAccount().getAccountNumber()).isEqualTo("56789");

        verify(accountRepository,times(1)).save(receiver);
    }

    @Test
    void shouldWithdrawFundsSuccessfully() {
        Account sender = new Account();
        sender.setUser(owner("alice"));
        sender.setAccountNumber("12345");
        sender.setBalance(new BigDecimal("1000.00"));
        sender.setStatus(AccountStatus.ACTIVE);

        when(accountRepository.findByAccountNumber("12345")).thenReturn(Optional.of(sender));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(i-> i.getArguments()[0]);

        Transaction result = transactionService.withdrawFunds("alice", "12345", new BigDecimal("200.00"));

        assertThat(sender.getBalance()).isEqualByComparingTo("800.00");
        assertThat(result.getType()).isEqualTo(TransactionType.WITHDRAWAL);
        assertThat(result.getToAccount()).isNull();
        assertThat(result.getFromAccount().getAccountNumber()).isEqualTo("12345");

        verify(accountRepository, times(1)).save(sender);
    }

    @Test
    void shouldFailWithdrawalWhenInsufficientFunds() {
        Account sender = new Account();
        sender.setUser(owner("alice"));
        sender.setAccountNumber("321");
        sender.setBalance(new BigDecimal("100.00"));

        when(accountRepository.findByAccountNumber("12345")).thenReturn(Optional.of(sender));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            transactionService.withdrawFunds("alice", "12345", new BigDecimal("500.00"));
        });

        assertThat(exception.getMessage()).isEqualTo("Insufficient funds");
    }

    private static User owner(String username) {
        User user = new User();
        user.setUsername(username);
        return user;
    }
}