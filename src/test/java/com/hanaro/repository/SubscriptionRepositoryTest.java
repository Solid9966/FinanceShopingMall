package com.hanaro.repository;

import com.hanaro.entity.Subscription;
import com.hanaro.entity.SubscriptionStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
class SubscriptionRepositoryTest {

    @Autowired
    private SubscriptionRepository repository;

    @Test
    void findByUserId_returnsSubscriptions() {
        assertThat(repository.findByUserId(2L))
                .extracting(Subscription::getStatus)
                .contains(SubscriptionStatus.ACTIVE);
        assertThat(repository.hasActiveSubscription(2L)).isTrue();
    }

    @Test
    void findByUserEmail_returnsSubscriptions() {
        assertThat(repository.findByUserEmail("aaa@example.com"))
                .extracting(Subscription::getStatus)
                .contains(SubscriptionStatus.CANCELLED);
        assertThat(repository.countSubscriptionsByUserEmail("aaa@example.com")).isEqualTo(1);
    }

    @Test
    void findByIdAndUserEmail_matchesOwnedSubscription() {
        assertThat(repository.findByIdAndUserEmail(1L, "test@example.com")).isPresent();
        assertThat(repository.findByIdAndUserEmail(1L, "aaa@example.com")).isEmpty();
    }

    @Test
    void findByUserIdAndStatus_filtersByStatus() {
        assertThat(repository.findByUserIdAndStatus(3L, SubscriptionStatus.CANCELLED))
                .hasSize(1);
        assertThat(repository.findByUserIdAndStatus(3L, SubscriptionStatus.ACTIVE))
                .isEmpty();
    }

    @Test
    void findByUserId_returnsEmptyForUnknownUser() {
        assertThat(repository.findByUserId(9999L)).isEmpty();
    }

    @Test
    void findByUserEmail_returnsEmptyForUnknownEmail() {
        assertThat(repository.findByUserEmail("nobody@example.com")).isEmpty();
        assertThat(repository.countSubscriptionsByUserEmail("nobody@example.com")).isZero();
    }

    @Test
    void save_updatesSubscriptionStatus() {
        Subscription subscription = repository.findById(1L).orElseThrow();
        subscription.setStatus(SubscriptionStatus.MATURED);

        Subscription saved = repository.save(subscription);

        assertThat(saved.getStatus()).isEqualTo(SubscriptionStatus.MATURED);
    }
}
