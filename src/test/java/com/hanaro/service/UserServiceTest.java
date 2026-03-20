package com.hanaro.service;

import com.hanaro.entity.Role;
import com.hanaro.entity.User;
import com.hanaro.repository.UserRepository;
import com.hanaro.security.exception.CustomException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void findAll_returnsUsers() {
        when(userRepository.findAll()).thenReturn(List.of(
                User.builder().id(1L).email("a@test.com").nickname("a").role(Role.ROLE_USER).password("p").build(),
                User.builder().id(2L).email("b@test.com").nickname("b").role(Role.ROLE_USER).password("p").build()
        ));

        assertThat(userService.findAll()).hasSize(2);
    }

    @Test
    void findById_returnsUser() {
        User user = User.builder()
                .id(1L)
                .email("a@test.com")
                .nickname("a")
                .password("p")
                .role(Role.ROLE_USER)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThat(userService.findById(1L).getEmail()).isEqualTo("a@test.com");
    }

    @Test
    void findById_throwsWhenMissing() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.findById(99L))
                .isInstanceOf(CustomException.class);
    }
}
