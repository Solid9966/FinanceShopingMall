package com.hanaro.repository;

import com.hanaro.entity.Account;
import com.hanaro.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
class AccountRepositoryTest {

    @Autowired
    private AccountRepository repository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void findByUserEmail_returnsAccountsForUser() {
        assertThat(repository.findByUserEmail("aaa@example.com"))
                .hasSize(2)
                .extracting(Account::getAccountNumber)
                .contains("234-5678-9012", "345-6789-0123");
    }

    @Test
    void existsByAccountNumber_andFindByAccountNumber_workCorrectly() {
        assertThat(repository.existsByAccountNumber("123-4567-8901")).isTrue();
        assertThat(repository.existsByAccountNumber("999-9999-9999")).isFalse();
        assertThat(repository.findByAccountNumber("123-4567-8901")).isPresent();
        assertThat(repository.isRegisteredAccountNumber("123-4567-8901")).isTrue();
    }

    @Test
    void findByUserEmail_returnsEmptyForUnknownUser() {
        assertThat(repository.findByUserEmail("unknown@example.com")).isEmpty();
        assertThat(repository.hasAccountsByUserEmail("unknown@example.com")).isFalse();
    }

    @Test
    void save_persistsNewAccount() {
        User user = userRepository.findById(2L).orElseThrow();

        Account account = Account.builder()
                .accountNumber("999-8888-7777")
                .balance(10000L)
                .user(user)
                .build();

        Account saved = repository.save(account);

        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findByAccountNumber("999-8888-7777")).isPresent();
        assertThat(repository.hasAccountsByUserEmail(user.getEmail())).isTrue();
    }

    @Test
    void delete_removesAccount() {
        User user = userRepository.findById(2L).orElseThrow();
        Account account = repository.save(Account.builder()
                .accountNumber("555-4444-3333")
                .balance(0L)
                .user(user)
                .build());

        repository.deleteById(account.getId());

        assertThat(repository.findById(account.getId())).isEmpty();
    }
}
