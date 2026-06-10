package com.kaueg.bcradar.indicators.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.boot.autoconfigure.cache.RedisCacheManagerBuilderCustomizer;

import java.time.Duration;

@Configuration
public class CacheConfig {

    public static final String LATEST_CACHE = "indicator-latest";

    @Bean
    public RedisCacheManagerBuilderCustomizer cacheCustomizer(
            @Value("${bcradar.cache.latest-ttl-minutes}") long ttlMinutes) {
        return builder -> builder.withCacheConfiguration(
                LATEST_CACHE,
                RedisCacheConfiguration.defaultCacheConfig()
                        .entryTtl(Duration.ofMinutes(ttlMinutes)));
    }
}
