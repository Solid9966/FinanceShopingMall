package com.hanaro.entity;

import com.hanaro.common.entity.BaseEntity;
import com.hanaro.entity.Account;
import com.hanaro.entity.Product;
import com.hanaro.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Subscription extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private SubscriptionStatus status;

    private Long principalAmount;
    private Double accumulatedInterest;

    private LocalDate startDate;
    private LocalDate maturityDate;
    private LocalDate cancelDate;

    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maturity_account_id")
    private Account maturityAccount;

    public void cancel(double interest) {
        this.status = SubscriptionStatus.CANCELLED;
        this.accumulatedInterest = interest;
        this.cancelDate = LocalDate.now();
    }

    public void mature(double interest, Account maturityAccount) {
        this.status = SubscriptionStatus.MATURED;
        this.accumulatedInterest = interest;
        this.maturityAccount = maturityAccount;
    }
}
