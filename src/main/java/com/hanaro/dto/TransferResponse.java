package com.hanaro.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TransferResponse {

    private String fromAccountNumber;
    private String toAccountNumber;
    private Long amount;
    private Long fromBalance;
    private Long toBalance;

    public static TransferResponse of(
            String fromAccountNumber,
            String toAccountNumber,
            Long amount,
            Long fromBalance,
            Long toBalance
    ) {
        return TransferResponse.builder()
                .fromAccountNumber(fromAccountNumber)
                .toAccountNumber(toAccountNumber)
                .amount(amount)
                .fromBalance(fromBalance)
                .toBalance(toBalance)
                .build();
    }
}
