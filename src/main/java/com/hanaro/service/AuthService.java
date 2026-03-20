package com.hanaro.service;

import com.hanaro.common.util.AccountNumberGenerator;
import com.hanaro.dto.*;
import com.hanaro.entity.Role;
import com.hanaro.entity.User;
import com.hanaro.repository.UserRepository;
import com.hanaro.security.exception.CustomException;
import com.hanaro.security.exception.ErrorCode;
import com.hanaro.security.jwt.JwtTokenProvider;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.core.Authentication;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final AccountService accountService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * 회원가입
     */
    public void signUp(SignUpRequest request) {

        log.info("회원가입 시도 - email={}", request.email());
        // 이메일 중복 체크
        if (userRepository.existsByEmail(request.email())) {
            throw new CustomException(ErrorCode.DUPLICATE_EMAIL);
        }

        // 유저 생성
        User user = User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .nickname(request.nickname())
                .role(Role.ROLE_USER)
                .build();

        User savedUser = userRepository.save(user);

        // 계좌 생성
        accountService.createDefaultAccount(savedUser);

        log.info("회원가입 완료: {}", savedUser.getEmail());
    }

    /**
     * 로그인
     */
    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {

        log.info("로그인 시도 - email={}", request.email());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        String accessToken = jwtTokenProvider.generateAccessToken(authentication);
        String refreshToken = jwtTokenProvider.generateRefreshToken(authentication);

        log.info("로그인 성공 - email={}", request.email());

        return new TokenResponse(
                accessToken,
                refreshToken,
                "Bearer",
                authentication.getName(),
                authentication.getAuthorities().iterator().next().getAuthority()
        );
    }

    @Transactional(readOnly = true)
    public RefreshTokenResponse refresh(String authHeader, String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new CustomException(ErrorCode.NULL_REFRESH_TOKEN);
        }

        if (authHeader == null || authHeader.length() < 8 || !authHeader.startsWith("Bearer ")) {
            throw new CustomException(ErrorCode.INVALID_TOKEN_STRING);
        }

        String accessToken = authHeader.substring(7);

        if (jwtTokenProvider.validateToken(accessToken)) {
            return new RefreshTokenResponse(accessToken, refreshToken);
        }

        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new CustomException(ErrorCode.INVALID_REFRESH_TOKEN);
        }

        Authentication authentication = jwtTokenProvider.getAuthentication(refreshToken);
        String newAccessToken = jwtTokenProvider.generateAccessToken(authentication);
        String newRefreshToken = jwtTokenProvider.getRemainingTime(refreshToken) < 60 * 60 * 1000L
                ? jwtTokenProvider.generateRefreshToken(authentication)
                : refreshToken;

        return new RefreshTokenResponse(newAccessToken, newRefreshToken);
    }

}
