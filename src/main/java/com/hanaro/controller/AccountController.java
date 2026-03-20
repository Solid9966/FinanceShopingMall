package com.hanaro.controller;

import com.hanaro.dto.AccountResponse;
import com.hanaro.dto.TransferRequest;
import com.hanaro.dto.TransferResponse;
import com.hanaro.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@Tag(name = "USER API", description = "계좌 조회")
@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class AccountController {

    private final AccountService accountService;

    // 내 계좌 조회
    @Operation(
            summary = "내 계좌 목록 조회",
            description = "로그인한 사용자의 전체 계좌 목록을 조회합니다. 상품 가입 시 생성된 계좌와 회원가입 시 자동 생성된 기본 계좌를 함께 확인할 수 있습니다."
    )
    @GetMapping
    public List<AccountResponse> myAccounts(@AuthenticationPrincipal(expression = "username") String email) {
        return accountService.getMyAccounts(email)
                .stream()
                .map(AccountResponse::from)
                .toList();
    }

    @Operation(
            summary = "계좌 이체",
            description = "로그인한 사용자의 출금 계좌에서 다른 계좌로 금액을 이체합니다. 출금 계좌는 반드시 본인 계좌여야 하며, 입금 계좌는 존재하는 계좌번호여야 합니다."
    )
    @PostMapping("/transfer")
    public TransferResponse transfer(
            @AuthenticationPrincipal(expression = "username") String email,
            @RequestBody @Valid TransferRequest request
    ) {
        return accountService.transfer(email, request);
    }
}
