package com.example.demo.repository;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.ApiUsage;

public interface ApiUsageRepository extends JpaRepository<ApiUsage, LocalDate>
{
}
