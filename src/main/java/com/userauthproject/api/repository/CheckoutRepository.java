package com.userauthproject.api.repository;

import  com.userauthproject.api.entity.Checkout;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.List;
import java.util.Optional;

public interface CheckoutRepository
        extends JpaRepository<Checkout,Long>
{
        Long countByUserIdAndReturnDateIsNull(Long userId);
        boolean existsByBookIdAndReturnDateIsNull(Long bookId);
Optional<Checkout> findByUserIdAndBookIdAndReturnDateIsNull(Long userId, Long bookId);
Optional<Checkout> findByBookIdAndReturnDateIsNull(Long bookId);

        List<Checkout> findByUserId(Long userId);
        Long countByUserId(Long userId);
        Long countByUserIdAndReturnDateIsNotNull(Long userId);
}