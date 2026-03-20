package com.hanaro.repository;

import com.hanaro.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    List<Account> findByUserEmail(String email);

    Optional<Account> findFirstByUserIdOrderByIdAsc(Long userId);

    boolean existsByAccountNumber(String accountNumber);

    Optional<Account> findByAccountNumber(String accountNumber); // ✅ 이거 추가

    default boolean hasAccountsByUserEmail(String email) {
        return !findByUserEmail(email).isEmpty();
    }

    default boolean isRegisteredAccountNumber(String accountNumber) {
        return existsByAccountNumber(accountNumber);
    }
}
