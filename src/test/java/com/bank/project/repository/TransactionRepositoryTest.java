package com.bank.project.repository;

import com.bank.project.model.account.Account;
import com.bank.project.model.account.AccountStatus;
import com.bank.project.model.transaction.Transaction;
import com.bank.project.model.transaction.TransactionStatus;
import com.bank.project.model.transaction.TransactionType;
import com.bank.project.model.user.Role;
import com.bank.project.model.user.User;
import com.bank.project.repository.account.AccountRepository;
import com.bank.project.repository.transaction.TransactionRepository;
import com.bank.project.repository.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class TransactionRepositoryTest {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Test
    void shouldSaveTransferTransactionSuccessfully() {
        User user = new User();
        user.setUsername("ledgerboss");
        user.setEmail("boss@ledger.com");
        user.setPassword("secure123");
        user.setRole(Role.ROLE_USER);
        User savedUser = userRepository.saveAndFlush(user);

//      First Account (From)
        Account fromAccount = new Account();
        fromAccount.setAccountNumber("SENDER-001");
        fromAccount.setBalance(new BigDecimal("5000.00"));
        fromAccount.setCurrency("CAD");
        fromAccount.setStatus(AccountStatus.ACTIVE);
        fromAccount.setUser(savedUser);
        Account savedFromAccount = accountRepository.saveAndFlush(fromAccount);

//      Second Account (To)
        Account toAccount = new Account();
        toAccount.setAccountNumber("RECEIVER-002");
        toAccount.setBalance(new BigDecimal("100.00"));
        toAccount.setCurrency("CAD");
        toAccount.setStatus(AccountStatus.ACTIVE);
        toAccount.setUser(savedUser);
        Account savedToAccount = accountRepository.saveAndFlush(toAccount);

        Transaction transaction = new Transaction();
        transaction.setFromAccount(savedFromAccount);
        transaction.setToAccount(savedToAccount);
        transaction.setAmount(new BigDecimal("500.00"));
        transaction.setCurrency("CAD");
        transaction.setType(TransactionType.TRANSFER);
        transaction.setStatus(TransactionStatus.PENDING);

        Transaction savedTx = transactionRepository.saveAndFlush(transaction);

        assertThat(savedTx.getId()).isNotNull();
        assertThat(savedTx.getCreatedAt()).isNotNull();
        assertThat(savedTx.getAmount()).isEqualByComparingTo("500.00");
        assertThat(savedTx.getFromAccount().getAccountNumber()).isEqualTo("SENDER-001");
    }
}
