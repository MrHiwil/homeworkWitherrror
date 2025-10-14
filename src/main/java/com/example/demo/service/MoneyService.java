package com.example.demo.service;

import com.example.demo.client.ExchangeClient;
import com.example.demo.exceptions.NoFoundException;
import com.example.demo.model.SalaryDto;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Slf4j
@Service
@RequiredArgsConstructor
public class MoneyService {

    private final UserRepository userRepository;
    private final ExchangeClient exchangeClient;


    private static final Map<String, Double> SALARY_MAP = Map.of(
            "Project_Manager", 4000.0,
            "Team_Leader", 3800.0,
            "Tester", 3000.0,
            "Programmer", 3700.0
    );

    @Transactional(readOnly = true)
    public SalaryDto getSalaryForUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NoFoundException("User not found with id: " + userId));

        String position = user.getPosition();
        if (position == null) {
            throw new NoFoundException("User position is not defined for id: " + userId);
        }

        Double baseSalaryInEuro = SALARY_MAP.get(position);
        if (baseSalaryInEuro == null) {
            throw new NoFoundException("No salary defined for position: " + position);
        }

        BigDecimal baseEuro = BigDecimal.valueOf(baseSalaryInEuro);

        if (position.equalsIgnoreCase("Programmer")) {
            log.info("Calling exchangeCurrency with baseEuro: {}, currency: EUR, table: C", baseEuro);
            BigDecimal salaryPLN = exchangeClient.exchangeCurrency(baseEuro, "EUR", "C");
            return new SalaryDto(position, salaryPLN.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue(), "PLN");
        } else {
            return new SalaryDto(position, baseEuro.doubleValue(), "EUR");
        }
    }

    @Transactional(readOnly = true)
    public List<SalaryDto> getSalariesForAllUsers() {
        return userRepository.findAll().stream()
                .map(user -> getSalaryForUser(user.getId()))
                .collect(Collectors.toList());
    }
}
