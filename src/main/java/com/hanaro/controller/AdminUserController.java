package com.hanaro.controller;

import com.hanaro.dto.AdminSubscriptionResponse;
import com.hanaro.dto.AdminUserResponse;
import com.hanaro.entity.SubscriptionStatus;
import com.hanaro.service.UserAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "ADMIN API", description = "회원 관리")
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@Validated
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserAdminService userAdminService;

    // 회원 목록 조회
    @Operation(
            summary = "회원 목록 조회 및 검색",
            description = "전체 회원 목록을 조회합니다. keyword 파라미터를 사용하면 이메일 또는 닉네임 기준으로 회원을 검색할 수 있습니다."
    )
    @GetMapping
    public List<AdminUserResponse> getUsers(
            @RequestParam(required = false) String keyword
    ) {
        return userAdminService.getAllUsers(keyword);
    }

    // 회원별 가입 내역 조회
    @Operation(
            summary = "회원별 가입 내역 조회",
            description = "특정 회원의 가입 상품 내역을 조회합니다. status 파라미터로 ACTIVE, CANCELLED, MATURED 상태를 필터링할 수 있습니다."
    )
    @GetMapping("/{userId}/subscriptions")
    public List<AdminSubscriptionResponse> getUserSubscriptions(
            @PathVariable @Positive(message = "회원 ID는 0보다 커야 합니다") Long userId,
            @RequestParam(required = false) SubscriptionStatus status
    ) {
        return userAdminService.getUserSubscriptions(userId, status);
    }

    @Operation(
            summary = "만기 처리",
            description = "관리자가 특정 가입 건을 만기 처리합니다. 활성 상태이고 만기일이 지난 가입 건만 처리할 수 있으며, 원금과 만기 이자를 계좌에 반영합니다."
    )
    @PostMapping("/subscriptions/{subscriptionId}/maturity")
    public AdminSubscriptionResponse processMaturity(
            @PathVariable @Positive(message = "가입 ID는 0보다 커야 합니다") Long subscriptionId
    ) {
        return userAdminService.processMaturity(subscriptionId);
    }
}
