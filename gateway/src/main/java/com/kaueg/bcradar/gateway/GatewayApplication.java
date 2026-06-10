package com.kaueg.bcradar.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Single entry point (port 8080). Routes by path prefix; JWT validation
 * happens in each resource server (defense in depth could add a global
 * JWT filter here later - see ADR 0001).
 */
@SpringBootApplication
public class GatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
