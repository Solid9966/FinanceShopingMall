package com.hanaro.dto;

import com.hanaro.entity.ProductType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class ProductRequest {

        @Schema(description = "상품명", example = "올림픽 예적금")
        @NotBlank(message = "상품명은 필수입니다")
        @Size(max = 100, message = "상품명은 100자 이하여야 합니다")
        private String name;

        @Schema(description = "상품 종류", example = "DEPOSIT", allowableValues = {"DEPOSIT", "SAVING"})
        @NotNull(message = "상품 종류는 필수입니다")
        private ProductType productType;

        @Schema(description = "납입 금액", example = "4300000")
        @NotNull(message = "납입 금액은 필수입니다")
        @Positive(message = "납입 금액은 0보다 커야 합니다")
        private Long depositAmount;

        @Schema(description = "적금 납입 주기. 예금은 비워두고, 적금만 MONTH 또는 WEEK 사용", example = "MONTH", nullable = true)
        @Size(max = 10, message = "납입 주기는 10자 이하여야 합니다")
        private String paymentCycle;

        @Schema(description = "가입 기간(개월)", example = "24")
        @NotNull(message = "가입 기간은 필수입니다")
        @Min(value = 1, message = "가입 기간은 1개월 이상이어야 합니다")
        @Max(value = 120, message = "가입 기간은 120개월 이하여야 합니다")
        private Integer period;

        @Schema(description = "만기 수익률", example = "3.2")
        @NotNull(message = "만기 수익률은 필수입니다")
        @DecimalMin(value = "0.0", inclusive = false, message = "만기 수익률은 0보다 커야 합니다")
        @DecimalMax(value = "100.0", message = "만기 수익률은 100 이하여야 합니다")
        private Double maturityInterestRate;

        @Schema(description = "중도 해지 수익률", example = "1.5")
        @NotNull(message = "해지 수익률은 필수입니다")
        @DecimalMin(value = "0.0", message = "해지 수익률은 0 이상이어야 합니다")
        @DecimalMax(value = "100.0", message = "해지 수익률은 100 이하여야 합니다")
        private Double cancelInterestRate;

        @Schema(description = "대표 이미지 파일", type = "string", format = "binary", nullable = true)
        private MultipartFile file;

        public void setFile(MultipartFile file) {
                this.file = file;
        }

        public void setFile(String ignored) {
                this.file = null;
        }

        @Hidden
        @JsonIgnore
        @AssertTrue(message = "예금은 납입 주기를 비워야 하고, 적금은 MONTH 또는 WEEK만 사용할 수 있습니다")
        public boolean isValidPaymentCycle() {
                if (productType == null) {
                        return true;
                }

                if (productType == ProductType.DEPOSIT) {
                        return paymentCycle == null || paymentCycle.isBlank();
                }

                if (paymentCycle == null || paymentCycle.isBlank()) {
                        return false;
                }

                return "MONTH".equalsIgnoreCase(paymentCycle)
                        || "WEEK".equalsIgnoreCase(paymentCycle);
        }

        @Hidden
        @JsonIgnore
        @AssertTrue(message = "해지 수익률은 만기 수익률보다 클 수 없습니다")
        public boolean isValidInterestRateRange() {
                if (maturityInterestRate == null || cancelInterestRate == null) {
                        return true;
                }
                return cancelInterestRate <= maturityInterestRate;
        }

}
