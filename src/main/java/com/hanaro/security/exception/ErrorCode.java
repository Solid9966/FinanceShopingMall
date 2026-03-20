package com.hanaro.security.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    // 공통
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "잘못된 요청입니다"),
    INVALID_TOKEN_STRING(HttpStatus.BAD_REQUEST, "Authorization 헤더 형식이 올바르지 않습니다"),
    NULL_REFRESH_TOKEN(HttpStatus.BAD_REQUEST, "리프레시 토큰이 없습니다"),
    INVALID_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED, "유효하지 않은 리프레시 토큰입니다"),

    // 사용자
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다"),

    // 상품
    PRODUCT_NOT_FOUND(HttpStatus.NOT_FOUND, "상품을 찾을 수 없습니다"),

    // 계좌
    ACCOUNT_NOT_FOUND(HttpStatus.NOT_FOUND, "계좌를 찾을 수 없습니다"),
    DUPLICATE_ACCOUNT_NUMBER(HttpStatus.BAD_REQUEST, "이미 존재하는 계좌번호입니다"),

    // 계좌 불일치
    UNAUTHORIZED_ACCOUNT(HttpStatus.NOT_FOUND, "계좌가 불일치 합니다"),

    // 가입
    SUBSCRIPTION_NOT_FOUND(HttpStatus.NOT_FOUND, "가입 내역이 없습니다"),
    SUBSCRIPTION_NOT_ACTIVE(HttpStatus.BAD_REQUEST, "활성 상태의 가입 상품만 처리할 수 있습니다"),
    SUBSCRIPTION_NOT_MATURED(HttpStatus.BAD_REQUEST, "아직 만기 처리할 수 없는 상품입니다"),

    // 이메일 중복
    DUPLICATE_EMAIL(HttpStatus.BAD_REQUEST, "이미 존재하는 이메일입니다"),

    // 해지 중복
    ALREADY_CANCELLED(HttpStatus.BAD_REQUEST, "이미 해지된 상품입니다");




    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }
}
