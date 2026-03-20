package com.hanaro.service;

import com.hanaro.common.util.AccountNumberGenerator;
import com.hanaro.dto.TransferRequest;
import com.hanaro.dto.TransferResponse;
import com.hanaro.entity.Account;
import com.hanaro.repository.AccountRepository;
import com.hanaro.entity.User;
import com.hanaro.security.exception.CustomException;
import com.hanaro.security.exception.ErrorCode;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AccountService {

    private static final long DEFAULT_ACCOUNT_INITIAL_BALANCE = 10_000_000L;

    private final AccountRepository accountRepository;

    /**
     * 내 계좌 조회
     */
    @Transactional(readOnly = true)
    public List<Account> getMyAccounts(String email) {
        return accountRepository.findByUserEmail(email);
    }

    /**
     * 회원가입 시 기본 계좌 생성
     */
    public Account createDefaultAccount(User user) {
        return createAccount(user, null, DEFAULT_ACCOUNT_INITIAL_BALANCE);
    }

    public Account createMaturityAccount(User user) {
        return createAccount(user, null, 0L);
    }

    public Account createAccount(User user, String desiredAccountNumber) {
        return createAccount(user, desiredAccountNumber, 0L);
    }

    public Account getPrimaryAccount(User user) {
        return accountRepository.findFirstByUserIdOrderByIdAsc(user.getId())
                .orElseThrow(() -> new CustomException(ErrorCode.ACCOUNT_NOT_FOUND));
    }

    public TransferResponse transfer(String email, TransferRequest request) {
        String fromAccountNumber = AccountNumberGenerator.normalize(request.getFromAccountNumber());
        String toAccountNumber = AccountNumberGenerator.normalize(request.getToAccountNumber());

        Account fromAccount = accountRepository.findByAccountNumber(fromAccountNumber)
                .orElseThrow(() -> new CustomException(ErrorCode.ACCOUNT_NOT_FOUND));

        Account toAccount = accountRepository.findByAccountNumber(toAccountNumber)
                .orElseThrow(() -> new CustomException(ErrorCode.ACCOUNT_NOT_FOUND));

        if (!fromAccount.getUser().getEmail().equals(email)) {
            throw new CustomException(ErrorCode.UNAUTHORIZED_ACCOUNT);
        }

        fromAccount.withdraw(request.getAmount());
        toAccount.deposit(request.getAmount());

        log.info("계좌 이체 완료 - email={}, from={}, to={}, amount={}",
                email, fromAccountNumber, toAccountNumber, request.getAmount());

        return TransferResponse.of(
                fromAccount.getAccountNumber(),
                toAccount.getAccountNumber(),
                request.getAmount(),
                fromAccount.getBalance(),
                toAccount.getBalance()
        );
    }

    private Account createAccount(User user, String desiredAccountNumber, long initialBalance) {
        String accountNumber = resolveAccountNumber(desiredAccountNumber);

        Account account = Account.builder()
                .accountNumber(accountNumber)
                .balance(initialBalance)
                .user(user)
                .build();

        accountRepository.save(account);

        log.info("계좌 생성 완료: {}, initialBalance={}", accountNumber, initialBalance);

        return account;
    }

    /**
     * 계좌번호 생성 (중복 방지)
     */
    private String createUniqueAccountNumber() {

        String accountNumber;

        do {
            accountNumber = AccountNumberGenerator.generate();
        } while (accountRepository.existsByAccountNumber(accountNumber));

        return accountNumber;
    }

    private String resolveAccountNumber(String desiredAccountNumber) {
        if (desiredAccountNumber == null || desiredAccountNumber.isBlank()) {
            return createUniqueAccountNumber();
        }

        String normalized = AccountNumberGenerator.normalize(desiredAccountNumber);

        boolean duplicated = accountRepository.findAll()
                .stream()
                .map(Account::getAccountNumber)
                .map(AccountNumberGenerator::normalize)
                .anyMatch(normalized::equals);

        if (duplicated) {
            throw new CustomException(ErrorCode.DUPLICATE_ACCOUNT_NUMBER);
        }

        return normalized;
    }
}
