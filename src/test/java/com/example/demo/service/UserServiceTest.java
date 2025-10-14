package com.example.demo.service;

import com.example.demo.exceptions.NoFoundException;
import com.example.demo.model.CreateUserRequest;
import com.example.demo.model.UserDto;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
public class UserServiceTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void shouldCreateUser() {
        CreateUserRequest request = new CreateUserRequest("John", "Doe", "Tester");

        UserDto dto = userService.createUser(request);

        assertThat(dto.getFirstName()).isEqualTo("John");
        assertThat(userRepository.findAll()).hasSize(1);
    }

    @Test
    void shouldFindAll() {
        userRepository.save(new com.example.demo.model.User(null, "John", "Doe", "Tester"));

        List<UserDto> all = userService.findAll();

        assertThat(all).hasSize(1);
    }

    @Test
    void shouldFindByPosition() {
        userRepository.save(new com.example.demo.model.User(null, "John", "Doe", "Tester"));

        UserDto dto = userService.findByPosition("Tester");

        assertThat(dto.getPosition()).isEqualTo("Tester");
    }

    @Test
    void shouldThrowIfNotFoundByPosition() {
        assertThatThrownBy(() -> userService.findByPosition("Unknown"))
                .isInstanceOf(NoFoundException.class);
    }

    @Test
    void shouldFindById() {
        com.example.demo.model.User user = userRepository.save(new com.example.demo.model.User(null, "John", "Doe", "Tester"));

        UserDto dto = userService.findById(user.getId());

        assertThat(dto.getFirstName()).isEqualTo("John");
    }

    @Test
    void shouldDeleteUser() {
        com.example.demo.model.User user = userRepository.save(new com.example.demo.model.User(null, "John", "Doe", "Tester"));

        userService.deleteUser(user.getId());

        assertThat(userRepository.findById(user.getId())).isEmpty();
    }
}