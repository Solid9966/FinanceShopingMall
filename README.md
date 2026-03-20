# hanaro

Spring Boot 기반 예적금 상품 관리 및 가입 서비스 프로젝트입니다.

## 기술 스택

- Spring Boot 4.0.3
- Java 21
- Gradle
- Spring Security + JWT
- Spring Data JPA
- MySQL 8 (Docker)
- Swagger(OpenAPI 3)
- Actuator
- Logback

## 실행 방법

### 1. MySQL 실행

```bash
docker compose up -d
```

### 2. 애플리케이션 실행

```bash
./gradlew bootRun
```

## 접속 정보

- DB schema: `hanarodb`
- DB username: `hanaro`
- DB password: `12345678`
- DB port: `3309`

## 기본 계정

- ADMIN
  - id: `hanaro`
  - password: `12345678`
- USER
  - id: `test@example.com`
  - password: `12345678`
- USER
  - id: `aaa@example.com`
  - password: `12345678`

## 주요 URL

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- Actuator Root: `http://localhost:9001/actuator`
- Actuator Health: `http://localhost:9001/actuator/health`
- Actuator Metrics: `http://localhost:9001/actuator/metrics`
- Actuator Env: `http://localhost:9001/actuator/env`
- Actuator Beans: `http://localhost:9001/actuator/beans`

## 기능 요약

- 관리자
  - 예적금 상품 등록/조회/수정/삭제
  - 회원 목록 조회
  - 회원별 가입 내역 조회
  - 만기 처리
- 사용자
  - 회원가입/로그인
  - 회원가입 즉시 자유입출금 계좌 자동 생성
  - 상품 목록/상세 조회
  - 상품 가입
  - 내 계좌 조회
  - 내 가입 내역 조회
  - 중도 해지 및 누적 이자 조회

## 파일 업로드

- 업로드 경로: `src/main/resources/static/upload`
- 날짜별 디렉터리 생성: `yyyyMMdd`
- 최대 파일 크기: `2MB`
- 최대 요청 크기: `10MB`

## 계좌번호 규칙

- 계좌번호는 숫자 11자리 입력을 허용합니다.
- 저장 및 출력 형식은 `###-####-####` 입니다.
- 희망 계좌번호를 입력하지 않으면 무작위 11자리 계좌번호가 자동 생성됩니다.

## 로그 파일

- 회원 로그: `logs/user.log`
- 상품 로그: `logs/product.log`
- 가입/해지 로그: `logs/service.log`
- 에러 로그: `logs/error.log`

## 샘플 데이터

애플리케이션 시작 시 `src/main/resources/data.sql`이 실행되어 기본 사용자, 상품, 계좌, 가입 샘플 데이터가 적재됩니다.

## 참고 사항

- Swagger의 USER / ADMIN 그룹을 분리했습니다.
- 관리자 API는 ADMIN 권한만 접근할 수 있고, 사용자 API는 인증된 사용자만 접근할 수 있습니다.
- 상품 가입 시 희망 계좌번호를 입력하면 신규 계좌를 생성하고 가입 처리합니다.
- 계좌번호를 비우면 자동으로 새 계좌번호가 생성됩니다.
- 상품 가입 시 기본 자유입출금 계좌에서 가입 금액이 차감됩니다.
- 만기 처리 시 새 자유입출금 계좌가 자동 생성되고, 원금과 이자가 해당 계좌에 입금됩니다.
