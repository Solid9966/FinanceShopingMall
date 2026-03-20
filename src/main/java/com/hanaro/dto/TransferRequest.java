package com.hanaro.dto;

import com.hanaro.common.validator.ValidAccountNumber;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;

@Getter
public class TransferRequest {

    @ValidAccountNumber
    private String fromAccountNumber;

    @ValidAccountNumber
    private String toAccountNumber;

    @NotNull(message = "이체 금액은 필수입니다")
    @Positive(message = "이체 금액은 0보다 커야 합니다")
    private Long amount;
}
