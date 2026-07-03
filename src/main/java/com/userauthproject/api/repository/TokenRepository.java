package com.userauthproject.api.repository;
import com.userauthproject.api.entity.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface TokenRepository extends JpaRepository<Token, Long>{
    Optional<Token> findByUserId(Long userId);
    Optional<Token> findByToken(String token);
}
