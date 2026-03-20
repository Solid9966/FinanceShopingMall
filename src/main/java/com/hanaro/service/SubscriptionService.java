package com.hanaro.service;

import com.hanaro.common.util.ProductScheduleUtils;
import com.hanaro.entity.Account;
import com.hanaro.entity.Product;
import com.hanaro.repository.ProductRepository;
import com.hanaro.dto.SubscribeRequest;
import com.hanaro.dto.SubscriptionResponse;
import com.hanaro.entity.Subscription;
import com.hanaro.entity.SubscriptionStatus;
import com.hanaro.repository.SubscriptionRepository;
import com.hanaro.entity.User;
import com.hanaro.repository.UserRepository;
import com.hanaro.security.exception.CustomException;
import com.hanaro.security.exception.ErrorCode;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class SubscriptionService {
    private final SubscriptionRepository subscriptionRepository;
    private final ProductRepository productRepository;
    private final AccountService accountService;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getMySubscriptions(String email) {
        return subscriptionRepository.findByUserEmail(email)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public SubscriptionResponse subscribe(String email, SubscribeRequest request) {

        log.info("상품 가입 시도 - email={}, productId={}", email, request.getProductId());

        // 1. 유저 조회
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));

        // 2. 상품 조회
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new CustomException(ErrorCode.PRODUCT_NOT_FOUND));

        // 3. 기본 자유입출금 계좌에서 가입 금액 차감
        Account primaryAccount = accountService.getPrimaryAccount(user);
        primaryAccount.withdraw(product.getDepositAmount());

        log.info("상품 가입 출금 완료 - email={}, sourceAccount={}, amount={}",
                email, primaryAccount.getAccountNumber(), product.getDepositAmount());

        // 4. 희망 계좌번호로 신규 상품 계좌 생성
        Account account = accountService.createAccount(user, request.getAccountNumber());

        // 5. 가입 생성
        Subscription subscription = Subscription.builder()
                .user(user)
                .product(product)
                .account(account)
                .status(SubscriptionStatus.ACTIVE)
                .principalAmount(product.getDepositAmount())
                .accumulatedInterest(0.0)
                .startDate(ProductScheduleUtils.calculateSubscriptionStartDate())
                .maturityDate(ProductScheduleUtils.calculateSubscriptionMaturityDate(product.getPeriod()))
                .build();

        Subscription saved = subscriptionRepository.save(subscription);

        log.info("상품 가입 완료 - subscriptionId={}, email={}", saved.getId(), email);

        return toResponse(saved);
    }

    public SubscriptionResponse cancel(String email, Long id) {

        log.info("상품 해지 시도 - subscriptionId={}, email={}", id, email);
        Subscription sub = subscriptionRepository.findByIdAndUserEmail(id, email)
                .orElseThrow(() -> new CustomException(ErrorCode.SUBSCRIPTION_NOT_FOUND));

        // 1. 이미 해지 여부 체크
        if (sub.getStatus() == SubscriptionStatus.CANCELLED) {
            log.warn("이미 해지된 상품 - subscriptionId={}", id);
            throw new CustomException(ErrorCode.ALREADY_CANCELLED);
        }

        Product product = sub.getProduct();
        Account account = sub.getAccount();

        // 2. 현재까지 누적 이자 계산
        double interest = calculateInterest(sub);
        long principal = getPrincipalAmount(sub);

        long totalAmount = principal + (long) interest;

        log.info("이자 계산 - subscriptionId={}, interest={}", id, interest);


        // 7. 계좌 반영 (핵심🔥)
        account.setBalance(account.getBalance() + totalAmount);

        log.info("계좌 반영 - accountId={}, amount={}", account.getId(), totalAmount);

        // 8. 상태 변경
        sub.cancel(interest);

        log.info("상품 해지 완료 - subscriptionId={}", id);

        return toResponse(sub);
    }

    private SubscriptionResponse toResponse(Subscription subscription) {
        return SubscriptionResponse.of(
                subscription.getId(),
                subscription.getStatus().name(),
                calculateInterest(subscription),
                subscription.getProduct().getId(),
                subscription.getProduct().getName(),
                subscription.getAccount().getAccountNumber(),
                subscription.getMaturityAccount() == null ? null : subscription.getMaturityAccount().getAccountNumber(),
                subscription.getStartDate(),
                subscription.getMaturityDate(),
                subscription.getCancelDate()
        );
    }

    private double calculateInterest(Subscription subscription) {
        if (subscription.getStatus() == SubscriptionStatus.CANCELLED
                && subscription.getAccumulatedInterest() != null) {
            return subscription.getAccumulatedInterest();
        }

        Product product = subscription.getProduct();
        long principal = getPrincipalAmount(subscription);
        long elapsedMonths = getElapsedMonths(subscription);

        boolean isMatured = elapsedMonths >= product.getPeriod();
        double rate = isMatured
                ? product.getMaturityInterestRate()
                : product.getCancelInterestRate();

        return principal * (rate / 100) * (elapsedMonths / 12.0);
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
