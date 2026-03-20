package com.hanaro.entity;

import com.hanaro.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor
public class Product extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProductType productType;

    @Column(nullable = false)
    private Long depositAmount;

    private String paymentCycle;

    @Column(nullable = false)
    private Integer period;

    // 요구사항상 만기/해지 수익률 분리 필요
    @Column(nullable = false)
    private Double maturityInterestRate;

    @Column(nullable = false)
    private Double cancelInterestRate;

    private String imageUrl;

    public void update(
            String name,
            ProductType productType,
            Long depositAmount,
            String paymentCycle,
            Integer period,
            Double maturityInterestRate,
            Double cancelInterestRate,
            String imageUrl
    ) {
        this.name = name;
        this.productType = productType;
        this.depositAmount = depositAmount;
        this.paymentCycle = paymentCycle;
        this.period = period;
        this.maturityInterestRate = maturityInterestRate;
        this.cancelInterestRate = cancelInterestRate;
        this.imageUrl = imageUrl;
    }
}