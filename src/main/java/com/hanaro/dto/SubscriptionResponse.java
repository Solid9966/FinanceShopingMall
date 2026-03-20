package com.hanaro.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class SubscriptionResponse {

    private Long id;
    private String status;
    private Double interest;

    private Long productId;
    private String productName;
    private String accountNumber;
    private String maturityAccountNumber;
    private LocalDate startDate;
    private LocalDate maturityDate;
    private LocalDate cancelDate;

    public static SubscriptionResponse of(
            Long id,
            String status,
            Double interest,
            Long productId,
            String productName,
            String accountNumber,
            String maturityAccountNumber,
            LocalDate startDate,
            LocalDate maturityDate,
            LocalDate cancelDate
    ) {
        return SubscriptionResponse.builder()
                .id(id)
                .status(status)
                .interest(interest)
                .productId(productId)
                .productName(productName)
                .accountNumber(accountNumber)
                .maturityAccountNumber(maturityAccountNumber)
                .startDate(startDate)
                .maturityDate(maturityDate)
                .cancelDate(cancelDate)
                .build();
    }
}
