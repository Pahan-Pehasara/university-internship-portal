package com.internshipportal.placementservice.placement.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class ClockConfig {

    // Injected Clock lets tests fix the time and check the 7-day boundary.
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
