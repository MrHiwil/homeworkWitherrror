package com.example.demo.controller;

import com.example.demo.model.SalaryDto;
import com.example.demo.service.MoneyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/salary")
public class SalaryController {
    private final MoneyService moneyService;

    @GetMapping("/{userId}")
    public ResponseEntity<SalaryDto> getSalary(@PathVariable Long userId) {
        return ResponseEntity.ok(moneyService.getSalaryForUser(userId));
    }

    @GetMapping
    public ResponseEntity<List<SalaryDto>> getAllSalaries() {
        return ResponseEntity.ok(moneyService.getSalariesForAllUsers());
    }
}
