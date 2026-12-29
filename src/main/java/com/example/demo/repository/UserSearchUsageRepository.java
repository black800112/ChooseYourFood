package com.example.demo.repository;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.UserSearchUsage;

public interface UserSearchUsageRepository extends JpaRepository<UserSearchUsage, Long>
{
    Optional<UserSearchUsage> findByUserIdAndUsageDate(Long userId, LocalDate usageDate);
}
