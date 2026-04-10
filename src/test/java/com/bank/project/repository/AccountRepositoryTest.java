package com.bank.project.repository;

import com.bank.project.model.account.Account;
import com.bank.project.model.account.AccountStatus;
import com.bank.project.model.user.Role;
import com.bank.project.model.user.User;
import com.bank.project.repository.account.AccountRepository;
import com.bank.project.repository.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

@DataJpaTest
public class AccountRepositoryTest {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Test
    void shouldSaveAccountWithUserAndAuditing() {
        User user = new User();
        user.setUsername("janesmith");
        user.setEmail("janesmith@example.com");
        user.setPassword("secure123");
        user.setRole(Role.ROLE_USER);
        User savedUser = userRepository.saveAndFlush(user);

        Account account = new Account();
        account.setAccountNumber("100200300400");
        account.setBalance(new BigDecimal("1500.50"));
        account.setCurrency("CAD");
        account.setStatus(AccountStatus.ACTIVE);
        account.setUser(savedUser);

        Account savedAccount = accountRepository.saveAndFlush(account);

        assertThat(savedAccount.getId()).isNotNull();
        assertThat(savedAccount.getCreatedAt()).isNotNull();
        assertThat(savedAccount.getBalance()).isEqualByComparingTo("1500.50");
        assertThat(savedAccount.getUser().getUsername()).isEqualTo("janesmith");
    }
}
