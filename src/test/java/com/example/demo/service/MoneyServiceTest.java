package com.example.demo.service;

import com.example.demo.model.SalaryConfig;
import com.example.demo.model.SalaryDto;
import com.example.demo.model.User;
import com.example.demo.repository.SalaryRepository;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class MoneyServiceTest {

    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("spiceService")
            .withUsername("user_name")
            .withPassword("password");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SalaryRepository salaryRepository;

    @Autowired
    private MoneyService moneyService;

    @BeforeAll
    static void startDb() {
        postgres.start();
    }

    @AfterAll
    static void stopDb() {
        postgres.stop();
    }

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @BeforeEach
    void initData() {
        userRepository.deleteAll();
        salaryRepository.deleteAll();
        userRepository.save(new User(null, "Jan", "Nowak", "Programmer"));
        salaryRepository.save(new SalaryConfig(null, "Programmer", 3700));
    }

    @Test
    void shouldReturnSalaryInEURorPLN() {
        SalaryDto dto = moneyService.getSalaryForUser(userRepository.findAll().get(0).getId());

        assertThat(dto.getPosition()).isEqualTo("Programmer");
    }
}