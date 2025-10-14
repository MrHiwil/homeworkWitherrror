package com.example.demo.controller;

import com.example.demo.model.SalaryDto;
import com.example.demo.service.MoneyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class SalaryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MoneyService moneyService;

    @Container
    public static PostgreSQLContainer<?> postgreSQLContainer = new PostgreSQLContainer<>("postgres:15.0")
            .withDatabaseName("test")
            .withUsername("test")
            .withPassword("test");

    @BeforeEach
    void setUp() {
        postgreSQLContainer.start();
    }

    @Test
    void testGetSalary() throws Exception {
        Long userId = 1L;
        SalaryDto salaryDto = new SalaryDto("Programmer", 3700.0, "EUR");
        when(moneyService.getSalaryForUser(userId)).thenReturn(salaryDto);

        mockMvc.perform(get("/api/salary/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.position").value("Programmer"))
                .andExpect(jsonPath("$.salaryAmount").value(3700.0))
                .andExpect(jsonPath("$.currency").value("EUR"));
    }

    @Test
    void testGetAllSalaries() throws Exception {
        List<SalaryDto> salaries = Arrays.asList(
                new SalaryDto("Programmer", 3700.0, "EUR"),
                new SalaryDto("Tester", 3000.0, "EUR")
        );
        when(moneyService.getSalariesForAllUsers()).thenReturn(salaries);

        mockMvc.perform(get("/api/salary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].position").value("Programmer"))
                .andExpect(jsonPath("$[1].position").value("Tester"));
    }
}