package com.example.demo.client;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

import java.math.BigDecimal;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestPropertySource(properties = {
        "nbp.url=http://localhost:8089/api/exchangerates/rates/"
})
class ExchangeClientTest {

    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("spiceService")
            .withUsername("user_name")
            .withPassword("password");

    static WireMockServer wireMockServer;

    @Autowired
    private ExchangeClient exchangeClient;

    @BeforeAll
    static void setupAll() {
        postgres.start();
        wireMockServer = new WireMockServer(8089);
        wireMockServer.start();
    }

    @AfterAll
    static void tearDownAll() {
        wireMockServer.stop();
        postgres.stop();
    }

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Test
    void shouldExchangeCurrency() {
        wireMockServer.stubFor(get("/api/exchangerates/rates/C/EUR/?format=json")
                .willReturn(okJson("""
                        {
                          "table": "C",
                          "currency": "euro",
                          "code": "EUR",
                          "rates": [
                            { "no": "001/C/NBP/2025", "effectiveDate": "2025-09-28", "bid": 4.0, "ask": 4.2 }
                          ]
                        }
                        """)));

        BigDecimal result = exchangeClient.exchangeCurrency(BigDecimal.valueOf(100), "EUR", "C");

        assertThat(result).isEqualByComparingTo("420.0");
    }
}