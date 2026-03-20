package com.hanaro.dto;

import com.hanaro.entity.Product;
import com.hanaro.common.util.ProductScheduleUtils;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class ProductResponse {

    private Long id;
    private String name;
    private String productType;
    private Long depositAmount;
    private String paymentCycle;
    private Integer period;
    private Double maturityInterestRate;
    private Double cancelInterestRate;
    private String imageUrl;
    private LocalDate subscriptionStartDate;
    private LocalDate subscriptionMaturityDate;

    public static ProductResponse from(Product p) {
        return ProductResponse.builder()
                .id(p.getId())
                .name(p.getName())
                .productType(p.getProductType().name())
                .depositAmount(p.getDepositAmount())
                .paymentCycle(p.getPaymentCycle())
                .period(p.getPeriod())
                .maturityInterestRate(p.getMaturityInterestRate())
                .cancelInterestRate(p.getCancelInterestRate())
                .imageUrl(p.getImageUrl())
                .subscriptionStartDate(ProductScheduleUtils.calculateSubscriptionStartDate())
                .subscriptionMaturityDate(ProductScheduleUtils.calculateSubscriptionMaturityDate(p.getPeriod()))
                .build();
    }
}
