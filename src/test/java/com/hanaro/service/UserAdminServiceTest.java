package com.hanaro.service;

import com.hanaro.entity.*;
import com.hanaro.repository.SubscriptionRepository;
import com.hanaro.repository.UserRepository;
import com.hanaro.security.exception.CustomException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserAdminServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @InjectMocks
    private UserAdminService userAdminService;

    @Test
    void getAllUsers_withoutKeyword_returnsAllUsers() {
        when(userRepository.findAll()).thenReturn(List.of(
                User.builder().id(1L).email("test@example.com").nickname("tester").password("p").role(Role.ROLE_USER).build()
        ));

        assertThat(userAdminService.getAllUsers(null))
                .hasSize(1)
                .extracting("email")
                .contains("test@example.com");
    }

    @Test
    void getAllUsers_withKeyword_usesSearchRepositoryMethod() {
        when(userRepository.findByEmailContainingIgnoreCaseOrNicknameContainingIgnoreCase("test", "test"))
                .thenReturn(List.of(
                        User.builder().id(1L).email("test@example.com").nickname("tester").password("p").role(Role.ROLE_USER).build()
                ));

        assertThat(userAdminService.getAllUsers("test"))
                .hasSize(1)
                .extracting("nickname")
                .contains("tester");
    }

    @Test
    void getUserSubscriptions_withStatus_filtersByStatus() {
        Subscription subscription = Subscription.builder()
                .id(1L)
                .status(SubscriptionStatus.ACTIVE)
                .user(User.builder().id(1L).email("test@example.com").nickname("tester").password("p").role(Role.ROLE_USER).build())
                .product(Product.builder().id(1L).name("상품").productType(ProductType.DEPOSIT).depositAmount(1000L).period(12).maturityInterestRate(3.0).cancelInterestRate(1.0).build())
                .account(Account.builder().id(1L).accountNumber("123-4567-8901").balance(0L).build())
                .principalAmount(1000L)
                .accumulatedInterest(0.0)
                .startDate(LocalDate.now())
                .maturityDate(LocalDate.now().plusMonths(12))
                .build();

        when(subscriptionRepository.findByUserIdAndStatus(1L, SubscriptionStatus.ACTIVE))
                .thenReturn(List.of(subscription));

        assertThat(userAdminService.getUserSubscriptions(1L, SubscriptionStatus.ACTIVE))
                .hasSize(1)
                .extracting("status")
                .contains("ACTIVE");
    }

    @Test
    void processMaturity_throwsWhenSubscriptionMissing() {
        when(subscriptionRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userAdminService.processMaturity(1L))
                .isInstanceOf(CustomException.class);
    }
}
