package com.hanaro.service;

import com.hanaro.dto.AdminSubscriptionResponse;
import com.hanaro.dto.AdminUserResponse;
import com.hanaro.entity.Account;
import com.hanaro.entity.Product;
import com.hanaro.entity.Subscription;
import com.hanaro.entity.SubscriptionStatus;
import com.hanaro.entity.User;
import com.hanaro.repository.SubscriptionRepository;
import com.hanaro.repository.UserRepository;
import com.hanaro.security.exception.CustomException;
import com.hanaro.security.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class UserAdminService {

    private final UserRepository userRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final AccountService accountService;

    // 전체 회원 조회
    @Transactional(readOnly = true)
    public List<AdminUserResponse> getAllUsers(String keyword) {
        log.info("관리자 회원 조회 - keyword={}", keyword);
        List<User> users = (keyword == null || keyword.isBlank())
                ? userRepository.findAll()
                : userRepository.findByEmailContainingIgnoreCaseOrNicknameContainingIgnoreCase(keyword, keyword);

        return users.stream()
                .map(AdminUserResponse::from)
                .toList();
    }

    // 회원별 가입 내역 조회
    @Transactional(readOnly = true)
    public List<AdminSubscriptionResponse> getUserSubscriptions(Long userId, SubscriptionStatus status) {
        log.info("관리자 가입 내역 조회 - userId={}, status={}", userId, status);
        List<Subscription> subscriptions = status == null
                ? subscriptionRepository.findByUserId(userId)
                : subscriptionRepository.findByUserIdAndStatus(userId, status);

        return subscriptions.stream()
                .map(AdminSubscriptionResponse::from)
                .toList();
    }

    public AdminSubscriptionResponse processMaturity(Long subscriptionId) {
        log.info("관리자 만기 처리 시도 - subscriptionId={}", subscriptionId);
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new CustomException(ErrorCode.SUBSCRIPTION_NOT_FOUND));

        if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new CustomException(ErrorCode.SUBSCRIPTION_NOT_ACTIVE);
        }

        Product product = subscription.getProduct();
        long principal = getPrincipalAmount(subscription);
        double interest = calculateMaturityInterest(subscription);
        long totalAmount = principal + (long) interest;
        Account maturityAccount = accountService.createMaturityAccount(subscription.getUser());

        maturityAccount.deposit(totalAmount);
        subscription.mature(interest, maturityAccount);

        log.info("관리자 만기 처리 완료 - subscriptionId={}, amount={}, interest={}, maturityAccount={}",
                subscriptionId, totalAmount, interest, maturityAccount.getAccountNumber());

        return AdminSubscriptionResponse.from(subscription);
    }

    private double calculateMaturityInterest(Subscription subscription) {
        Product product = subscription.getProduct();
        long principal = getPrincipalAmount(subscription);
        long elapsedMonths = getElapsedMonths(subscription);
        long applicableMonths = Math.max(elapsedMonths, product.getPeriod());

        return principal * (product.getMaturityInterestRate() / 100) * (applicableMonths / 12.0);
    }

    private long getPrincipalAmount(Subscription subscription) {
        if (subscription.getPrincipalAmount() != null) {
            return subscription.getPrincipalAmount();
        }
        return subscription.getProduct().getDepositAmount();
    }

    private long getElapsedMonths(Subscription subscription) {
        LocalDateTime createdAt = subscription.getCreatedAt();
        if (createdAt == null) {
            return 0L;
        }
        return Math.max(0L, ChronoUnit.MONTHS.between(createdAt, LocalDateTime.now()));
    }
}
