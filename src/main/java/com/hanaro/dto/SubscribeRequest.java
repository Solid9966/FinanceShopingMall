package com.hanaro.dto;

import com.hanaro.common.validator.ValidAccountNumber;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;

@Getter
public class SubscribeRequest {

    @NotNull(message = "상품 ID는 필수입니다")
    @Positive(message = "상품 ID는 0보다 커야 합니다")
    private Long productId;

    @ValidAccountNumber
    private String accountNumber;
}
