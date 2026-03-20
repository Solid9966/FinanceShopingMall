package com.hanaro.repository;

import com.hanaro.entity.Role;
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
class UserRepositoryTest {

    @Autowired
    private UserRepository repository;

    @Test
    void findByEmail_returnsSeedUser() {
        assertThat(repository.findByEmail("test@example.com"))
                .isPresent()
                .get()
                .extracting(User::getNickname)
                .isEqualTo("Sung");
    }

    @Test
    void existsByEmail_andExistsByNickname_workCorrectly() {
        assertThat(repository.existsByEmail("aaa@example.com")).isTrue();
        assertThat(repository.existsByEmail("missing@example.com")).isFalse();
        assertThat(repository.existsByNickname("twice")).isTrue();
        assertThat(repository.existsByNickname("nobody")).isFalse();
        assertThat(repository.isRegisteredEmail("aaa@example.com")).isTrue();
    }

    @Test
    void searchByEmailOrNickname_returnsMatchedUsers() {
        assertThat(repository.findByEmailContainingIgnoreCaseOrNicknameContainingIgnoreCase("test", "test"))
                .extracting(User::getEmail)
                .contains("test@example.com");

        assertThat(repository.findByEmailContainingIgnoreCaseOrNicknameContainingIgnoreCase("twice", "twice"))
                .extracting(User::getNickname)
                .contains("twice");
        assertThat(repository.hasSearchResult("test")).isTrue();
    }

    @Test
    void save_persistsUser() {
        User user = User.builder()
                .email("save-user@example.com")
                .password("encoded-password")
                .nickname("saveuser")
                .role(Role.ROLE_USER)
                .build();

        User saved = repository.save(user);

        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findByEmail("save-user@example.com")).isPresent();
    }

    @Test
    void findAll_containsAdminAndUsers() {
        assertThat(repository.findAll())
                .extracting(User::getRole)
                .contains(Role.ROLE_ADMIN, Role.ROLE_USER);
    }

    @Test
    void findByEmail_returnsEmptyWhenUserMissing() {
        assertThat(repository.findByEmail("missing-user@example.com")).isEmpty();
    }

    @Test
    void searchByEmailOrNickname_returnsEmptyWhenNoMatch() {
        assertThat(repository.findByEmailContainingIgnoreCaseOrNicknameContainingIgnoreCase("zzz", "zzz"))
                .isEmpty();
        assertThat(repository.hasSearchResult("zzz")).isFalse();
    }
}
