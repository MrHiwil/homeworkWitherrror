package com.example.demo.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;


@Configuration
public class CacheConfig {
    @Bean
    public CacheManager cacheMenager(){
        CaffeineCacheManager cacheManager = new CaffeineCacheManager("rates");
        cacheManager.setCaffeine(
                Caffeine.newBuilder()
                        .expireAfterWrite(Duration.ofMillis(1))
                        .maximumSize(100)
        );
        return cacheManager;
    }
}
