package com.example.demo.service;
import com.example.demo.client.ExchangeClient;
import com.example.demo.exceptions.NoFoundException;
import com.example.demo.model.SalaryDto;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MoneyServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ExchangeClient exchangeClient;

    @InjectMocks
    private MoneyService moneyService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setPosition("Programmer");
    }

    @Test
    void getSalaryForUser_withValidProgrammer_returnsSalaryInPLN() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(exchangeClient.exchangeCurrency(any(BigDecimal.class), any(String.class), any(String.class)))
                .thenReturn(BigDecimal.valueOf(15000));

        SalaryDto salaryDto = moneyService.getSalaryForUser(1L);

        assertEquals("Programmer", salaryDto.getPosition());
        assertEquals(15000.0, salaryDto.getSalaryAmount());
        assertEquals("PLN", salaryDto.getCurrency());
    }

    @Test
    void getSalaryForUser_withInvalidUserId_throwsNoFoundException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NoFoundException.class, () -> moneyService.getSalaryForUser(1L));
    }

    @Test
    void getSalaryForUser_withNoPosition_throwsNoFoundException() {
        user.setPosition(null);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThrows(NoFoundException.class, () -> moneyService.getSalaryForUser(1L));
    }

    @Test
    void getSalaryForUser_withUnknownPosition_throwsNoFoundException() {
        user.setPosition("Unknown");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThrows(NoFoundException.class, () -> moneyService.getSalaryForUser(1L));
    }
}