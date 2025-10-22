package com.banking.creditcardapp;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class CreditcardappApplicationTests {

    @Test
    void contextLoads() {
        // This test ensures the Spring application context loads successfully
    }

    @Test
    void mainMethodRunsWithoutExceptions() {
        // This test explicitly invokes the main method for full coverage
        CreditcardappApplication.main(new String[] {});
    }
}
