package com.bank.project.repository;

import com.bank.project.model.user.User;
import com.bank.project.repository.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class UserRepositoryTest {
    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldAutoGenerateIdAndAuditTimestamps(){
        User newUser = new User();
        newUser.setUsername("johndue");
        newUser.setEmail("john@example.com");
        newUser.setPassword("securePassword123");

        User savedUser = userRepository.saveAndFlush(newUser);

        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getCreatedAt()).isNotNull();
        assertThat(savedUser.getUpdatedAt()).isNotNull();
        assertThat(savedUser.getUsername()).isEqualTo("johndue");
    }
}
