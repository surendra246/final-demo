package com.banking.creditcardapp.mapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;

import com.banking.creditcardapp.dto.CreditCardApplicationKafkaMessage;
import com.banking.creditcardapp.dto.CreditCardApplicationRequest;
import com.banking.creditcardapp.dto.CreditCardApplicationResponse;
import com.banking.creditcardapp.entity.ApplicationRequest;
import com.banking.creditcardapp.entity.Customer;
import com.banking.creditcardapp.entity.CustomerStatus;

class CreditCardMapperTest {

    private CreditCardMapper mapper;

    @BeforeEach
    @SuppressWarnings("unused")
    void setUp() {
        mapper = new CreditCardMapper();
        mapper.modelMapper = new ModelMapper();
    }

    @Test
    void toCustomer_shouldMapFieldsAndSetDefaults() {
        // Arrange
        CreditCardApplicationRequest request = new CreditCardApplicationRequest();
        request.setName("Alice");
        request.setEmail("alice@example.com");
        request.setPhone("1234567890");
        request.setSalary(BigDecimal.valueOf(30000));

        // Act
        Customer customer = mapper.toCustomer(request);

        // Assert
        assertEquals("Alice", customer.getName());
        assertEquals("alice@example.com", customer.getEmail());
        assertEquals("1234567890", customer.getPhone());
        assertEquals(BigDecimal.valueOf(30000), customer.getSalary());
        assertEquals(CustomerStatus.PENDING, customer.getStatus());
        assertNotNull(customer.getCreatedAt());
        assertNotNull(customer.getLastUpdated());
        assertTrue(customer.getCreatedAt().isBefore(LocalDateTime.now().plusSeconds(1)));
    }

    @Test
    void toApplicationResponse_shouldMapApplicationRequestToResponse() {
        // Arrange
        Customer customer = new Customer();
        customer.setName("Bob");
        customer.setEmail("bob@example.com");
        customer.setPhone("9876543210");
        customer.setPanCard("BOBPS2370R");
        customer.setSalary(BigDecimal.valueOf(25000));

        ApplicationRequest app = new ApplicationRequest();
        app.setId(101L);
        app.setCustomer(customer);

        CreditCardApplicationKafkaMessage kafkaMessage = CreditCardApplicationKafkaMessage.builder()
                .applicationId(101L)
                .status("APPROVED")
                .remarks("Auto-approved")
                .build();

        // Act
        CreditCardApplicationResponse response = mapper.toApplicationResponse(app, kafkaMessage);

        // Assert
        assertEquals(101L, response.getApplicationId());
        assertEquals("Bob", response.getCustomer().getName());
        assertEquals("bob@example.com", response.getCustomer().getEmail());
        assertEquals("9876543210", response.getCustomer().getPhone());
        assertEquals(BigDecimal.valueOf(25000), response.getCustomer().getSalary());
        assertEquals("APPROVED", response.getStatus());
        assertEquals("Auto-approved", response.getRemarks());
    }
}
