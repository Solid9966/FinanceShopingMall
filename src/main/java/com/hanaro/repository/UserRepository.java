package com.hanaro.repository;

import com.hanaro.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    List<User> findAll(); // 회원 조회용

    Optional<User> findByEmail(String email);

    List<User> findByEmailContainingIgnoreCaseOrNicknameContainingIgnoreCase(String email, String nickname);

    boolean existsByEmail(String email);

    boolean existsByNickname(String nickname);

    default boolean isRegisteredEmail(String email) {
        return existsByEmail(email);
    }

    default boolean hasSearchResult(String keyword) {
        return !findByEmailContainingIgnoreCaseOrNicknameContainingIgnoreCase(keyword, keyword).isEmpty();
    }
}
