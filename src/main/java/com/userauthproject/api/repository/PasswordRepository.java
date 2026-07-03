package com.userauthproject.api.repository;

import com.userauthproject.api.entity.Password;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

public interface PasswordRepository
extends JpaRepository<Password, Long>
{
    Optional<Password> findByUserId(Long UserId);
}
