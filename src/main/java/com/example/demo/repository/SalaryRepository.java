package com.example.demo.repository;

import com.example.demo.model.SalaryConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SalaryRepository extends JpaRepository<SalaryConfig, Long> {
    Optional<SalaryConfig> findByPosition(String position);
}
