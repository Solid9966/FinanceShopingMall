package com.hanaro.controller;

import com.hanaro.dto.*;
import com.hanaro.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
@Tag(name = "USER API", description = "회원 인증")
public class UserAuthController {

    private final AuthService authService;

    // 회원가입
    @Operation(
            summary = "회원가입",
            description = "일반 사용자가 회원가입합니다. 가입이 완료되면 자유입출금 기본 계좌가 자동으로 생성됩니다."
    )
    @PostMapping("/signup")
    public ResponseEntity<String> signUp(@Valid @RequestBody SignUpRequest request) {
        authService.signUp(request);
        return ResponseEntity.status(HttpStatus.CREATED).body("회원가입이 완료되었습니다.");
    }

    // 로그인
    @Operation(
            summary = "로그인",
            description = "이메일과 비밀번호로 로그인하고 JWT 액세스 토큰을 발급받습니다. 이후 보호된 API 테스트 시 Authorize에 토큰을 사용합니다."
    )
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @Operation(
            summary = "토큰 재발급",
            description = "만료된 access token과 refresh token으로 새 access token을 재발급합니다. refresh token의 만료가 1시간 미만이면 refresh token도 함께 재발급합니다."
    )
    @GetMapping("/refresh")
    public ResponseEntity<RefreshTokenResponse> refresh(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam String refreshToken
    ) {
        return ResponseEntity.ok(authService.refresh(authHeader, refreshToken));
    }
}
