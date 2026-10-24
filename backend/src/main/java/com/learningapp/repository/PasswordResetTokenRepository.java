package com.learningapp.repository;

import com.learningapp.model.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    List<PasswordResetToken> findAllByUser_IdOrderByCreatedAtDesc(Long userId);

    void deleteAllByUser_Id(Long userId);

    void deleteAllByUser_IdAndIdNot(Long userId, Long id);
}
