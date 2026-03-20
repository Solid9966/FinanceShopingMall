package com.hanaro.dto;

import com.hanaro.entity.Subscription;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class AdminSubscriptionResponse {

    private Long id;
    private String status;
    private Long userId;
    private String userEmail;
    private String userNickname;
    private Long productId;
    private String productName;
    private String accountNumber;
    private String maturityAccountNumber;
    private Long principalAmount;
    private Double accumulatedInterest;
    private LocalDate startDate;
    private LocalDate maturityDate;
    private LocalDate cancelDate;

    public static AdminSubscriptionResponse from(Subscription subscription) {
        return AdminSubscriptionResponse.builder()
                .id(subscription.getId())
                .status(subscription.getStatus().name())
                .userId(subscription.getUser().getId())
                .userEmail(subscription.getUser().getEmail())
                .userNickname(subscription.getUser().getNickname())
                .productId(subscription.getProduct().getId())
                .productName(subscription.getProduct().getName())
                .accountNumber(subscription.getAccount().getAccountNumber())
                .maturityAccountNumber(subscription.getMaturityAccount() == null
                        ? null
                        : subscription.getMaturityAccount().getAccountNumber())
                .principalAmount(subscription.getPrincipalAmount())
                .accumulatedInterest(subscription.getAccumulatedInterest())
                .startDate(subscription.getStartDate())
                .maturityDate(subscription.getMaturityDate())
                .cancelDate(subscription.getCancelDate())
                .build();
    }
}
