package com.hanaro.repository;

import com.hanaro.entity.Subscription;
import com.hanaro.entity.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    List<Subscription> findByUserId(Long userId);

    List<Subscription> findByUserEmail(String email);

    List<Subscription> findByUserIdAndStatus(Long userId, com.hanaro.entity.SubscriptionStatus status);

    Optional<Subscription> findByIdAndUserEmail(Long id, String email);

    default boolean hasActiveSubscription(Long userId) {
        return !findByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE).isEmpty();
    }

    default int countSubscriptionsByUserEmail(String email) {
        return findByUserEmail(email).size();
    }
}
