package com.hanaro.controller;

import com.hanaro.dto.SubscribeRequest;
import com.hanaro.dto.SubscriptionResponse;
import com.hanaro.service.SubscriptionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "USER API", description = "상품 가입 및 해지")
@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
@Validated
@PreAuthorize("isAuthenticated()")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @Operation(
            summary = "내 가입 내역 조회",
            description = "로그인한 사용자의 전체 가입 내역을 조회합니다. 계좌번호, 상품명, 현재 상태와 누적 이자를 함께 확인할 수 있습니다."
    )
    @GetMapping
    public java.util.List<SubscriptionResponse> mySubscriptions(
            @AuthenticationPrincipal(expression = "username") String email
    ) {
        return subscriptionService.getMySubscriptions(email);
    }

    // 상품 가입
    @Operation(
            summary = "상품 가입",
            description = "로그인한 사용자가 상품에 가입합니다. accountNumber를 입력하면 희망 계좌번호로 신규 계좌를 생성하고, 비워두면 계좌번호를 자동 생성한 뒤 해당 계좌로 가입 처리합니다."
    )
    @PostMapping
    public SubscriptionResponse subscribe(
            @AuthenticationPrincipal(expression = "username") String email,
            @RequestBody @Valid SubscribeRequest request
    ) {
        return subscriptionService.subscribe(email, request);
    }

    // 중도 해지
    @Operation(
            summary = "상품 중도 해지",
            description = "로그인한 사용자의 가입 상품을 해지합니다. 지금까지 누적된 이자를 계산하고 계좌에 반영한 뒤 상태를 CANCELLED로 변경합니다."
    )
    @DeleteMapping("/{id}")
    public SubscriptionResponse cancel(
            @AuthenticationPrincipal(expression = "username") String email,
            @PathVariable @Positive(message = "가입 ID는 0보다 커야 합니다") Long id
    ) {
        return subscriptionService.cancel(email, id);
    }
}
