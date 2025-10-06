package com.example.demo.client;

import com.example.demo.model.Currency;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Slf4j
@Component
@RequiredArgsConstructor
public class ExchangeClient {

    @Value("${nbp.url}")
    private String nbpUrl;

    private final RestTemplate restTemplate;

@Cacheable(value = "rates", key = "#currencyToExchange", cacheManager = "cacheManager")
public BigDecimal getRate(String currencyToExchange, String table) {
        String finalUrl = nbpUrl + table + '/' + currencyToExchange + "/?format=json";
        log.info("Request to NBP URL {}", finalUrl);

        ResponseEntity<Currency> result = restTemplate.getForEntity(finalUrl, Currency.class);
        if (result.hasBody()) {
            return BigDecimal.valueOf(result.getBody().getRates().getFirst().getAsk());
        }
        throw new IllegalArgumentException("Error fetching currency");
    }

  public BigDecimal exchangeCurrency(BigDecimal amount,String currencyToExchange, String table ){
    BigDecimal rate = getRate(currencyToExchange,table);
    return amount.multiply(rate);
  }
}
