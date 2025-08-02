package config;

import jakarta.annotation.PostConstruct;

import org.springframework.stereotype.Component;

@Component
public class StripeConfig {

    @PostConstruct
    public void init() {
        
    }
}
