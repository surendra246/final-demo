package com.banking.creditcardapp.config;

import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.banking.creditcardapp.service.CreditCardService;

@Configuration
public class TestConfig {

    @Bean
    public CreditCardService creditCardService() {
        return Mockito.mock(CreditCardService.class);
    }
}
