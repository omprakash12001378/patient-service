package com.hcs.patientService.config;

import feign.Request;
import feign.Retryer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Feign Client Configuration
 * Configures timeouts and retry logic to prevent connection reset errors
 */
@Configuration
public class FeignConfig {

    /**
     * Configure Feign request options with increased timeouts
     * 10 second connect timeout, 60 second read timeout
     */
    @Bean
    public Request.Options feignOptions() {
        return new Request.Options(10, TimeUnit.SECONDS, 60, TimeUnit.SECONDS, true);
    }

    /**
     * Configure retry logic - retry up to 3 times with 1 second interval
     */
    @Bean
    public Retryer feignRetryer() {
        return new Retryer.Default(1000, 1000, 3);
    }
}
