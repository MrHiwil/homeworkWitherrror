package com.example.demo.controller;

import com.example.demo.model.SalaryConfig;
import com.example.demo.model.User;
import com.example.demo.repository.SalaryRepository;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SalaryControllerTest {

    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("spiceService")
            .withUsername("user_name")
            .withPassword("password");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SalaryRepository salaryRepository;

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
    void shouldReturnSalaryForUser() throws Exception {
        Long userId = userRepository.findAll().get(0).getId();

        mockMvc.perform(get("/api/salary/" + userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.position").value("Programmer"));
    }
}
