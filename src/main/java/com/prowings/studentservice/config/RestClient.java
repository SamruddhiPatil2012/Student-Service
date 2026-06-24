package com.prowings.studentservice.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestClient {

    @Bean
    @LoadBalanced // This annotation enables client-side load balancing
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
