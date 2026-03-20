package com.hanaro.controller;

import com.hanaro.dto.LoginRequest;
import com.hanaro.dto.RefreshTokenResponse;
import com.hanaro.dto.SignUpRequest;
import com.hanaro.dto.TokenResponse;
import com.hanaro.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/auth")
@Tag(name = "ADMIN API", description = "관리자 인증")
public class AdminAuthController {

    private final AuthService authService;

    @Operation(
            summary = "관리자 문서용 회원가입",
            description = "ADMIN definition에서 회원가입 요청 형식을 테스트하기 위한 API입니다. 현재 서비스 로직은 일반 사용자 계정을 생성합니다."
    )
    @PostMapping("/signup")
    public ResponseEntity<String> signUp(@Valid @RequestBody SignUpRequest request) {
        authService.signUp(request);
        return ResponseEntity.status(HttpStatus.CREATED).body("회원가입이 완료되었습니다.");
    }

    @Operation(
            summary = "관리자 로그인",
            description = "관리자 계정 또는 일반 계정으로 로그인하여 JWT 토큰을 발급받습니다. ADMIN 계정 기본값은 hanaro / 12345678 입니다."
    )
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @Operation(
            summary = "관리자 토큰 재발급",
            description = "ADMIN definition에서 access token과 refresh token을 재발급합니다."
    )
    @GetMapping("/refresh")
    public ResponseEntity<RefreshTokenResponse> refresh(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam String refreshToken
    ) {
        return ResponseEntity.ok(authService.refresh(authHeader, refreshToken));
    }
}
