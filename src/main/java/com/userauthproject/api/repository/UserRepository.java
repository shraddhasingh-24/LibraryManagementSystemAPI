package com.userauthproject.api.repository;

import com.userauthproject.api.entity.user;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<user, Long> {

    user findByEmail(String email);
    List<user> findByActiveTrue();


}