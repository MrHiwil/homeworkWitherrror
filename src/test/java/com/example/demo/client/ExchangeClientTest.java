package com.example.demo.client;

import com.example.demo.model.Currency;
import com.example.demo.model.Rate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class ExchangeClientTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ExchangeClient exchangeClient;

    @Value("${nbp.url}")
    private String nbpUrl = "http://api.nbp.pl/api/exchangerates/rates/";

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        when(restTemplate.getForEntity(any(String.class), eq(Currency.class)))
                .thenReturn(mockResponseEntity());
    }

    private ResponseEntity<Currency> mockResponseEntity() {
        Rate rate = new Rate();
        rate.setAsk(4.5);
        Currency currency = new Currency();
        currency.setRates(Collections.singletonList(rate));
        return ResponseEntity.ok(currency);
    }

    @Test
    void testGetRate() {
        BigDecimal rate = exchangeClient.getRate("USD", "A");
        assertEquals(BigDecimal.valueOf(4.5), rate);
    }

    @Test
    void testGetRateThrowsException() {
        when(restTemplate.getForEntity(any(String.class), eq(Currency.class)))
                .thenReturn(ResponseEntity.noContent().build());

        assertThrows(IllegalArgumentException.class,
                () -> exchangeClient.getRate("USD", "A"));
    }

    @Test
    void testExchangeCurrency() {
        BigDecimal result = exchangeClient.exchangeCurrency(BigDecimal.TEN, "USD", "A");
        assertEquals(BigDecimal.valueOf(45.0), result);
    }
}