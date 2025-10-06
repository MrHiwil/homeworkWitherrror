package com.example.demo.service;

import com.example.demo.client.ExchangeClient;
import com.example.demo.exceptions.NoFoundException;
import com.example.demo.model.SalaryConfig;
import com.example.demo.model.SalaryDto;
import com.example.demo.model.User;
import com.example.demo.repository.SalaryRepository;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MoneyService {
    private final UserRepository userRepository;
    private final SalaryRepository salaryRepository;
    private final ExchangeClient exchangeClient;


    @Transactional
    public SalaryDto getSalaryForUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NoFoundException("User no found"));

        SalaryConfig salaryConfig = salaryRepository.findByPosition(user.getPosition())
                .orElseThrow(() -> new NoFoundException(" Wrong salary config for position:" + user.getPosition()));

        BigDecimal baseEuro = BigDecimal.valueOf(salaryConfig.getSalaryInEuro());

        if (!user.getPosition().equalsIgnoreCase("programmer")) {
            return new SalaryDto(user.getPosition(), baseEuro.doubleValue(), "EUR");
        } else {
            BigDecimal salaryPLN = exchangeClient.exchangeCurrency(baseEuro, "EUR", "C");
            return new SalaryDto(user.getPosition(), salaryPLN.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue(), "PLN");
        }
    }

    @Transactional(readOnly = true)
    public List<SalaryDto> getSalariesForAllUsers() {
        return userRepository.findAll().stream()
                .map(user -> getSalaryForUser(user.getId()))
                .collect(Collectors.toList());
    }
}
