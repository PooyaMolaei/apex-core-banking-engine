package com.bank.project.config;

import com.bank.project.model.account.Account;
import com.bank.project.model.account.AccountStatus;
import com.bank.project.model.user.Role;
import com.bank.project.model.user.User;
import com.bank.project.repository.account.AccountRepository;
import com.bank.project.repository.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository, AccountRepository accountRepository) {
        return args -> {
            // Only seed if the database is empty
            if (accountRepository.count() == 0) {

                // 1. Create a dummy user
                User user = new User();
                user.setUsername("testuser");
                user.setEmail("test@bank.com");
                user.setPassword("password123");
                user.setRole(Role.ROLE_USER);
                User savedUser = userRepository.save(user);

                // 2. Create Alice's Account (The Sender)
                Account alice = new Account();
                alice.setAccountNumber("111222");
                alice.setBalance(new BigDecimal("5000.00"));
                alice.setCurrency("CAD");
                alice.setStatus(AccountStatus.ACTIVE);
                alice.setUser(savedUser);

                // 3. Create Bob's Account (The Receiver)
                Account bob = new Account();
                bob.setAccountNumber("333444");
                bob.setBalance(new BigDecimal("500.00"));
                bob.setCurrency("CAD");
                bob.setStatus(AccountStatus.ACTIVE);
                bob.setUser(savedUser);

                accountRepository.save(alice);
                accountRepository.save(bob);

                System.out.println("=== TEST DATA INJECTED: Alice (111222) has $5000 | Bob (333444) has $500 ===");
            }
        };
    }
}