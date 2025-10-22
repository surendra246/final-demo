package com.banking.creditcardapp.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.modelmapper.ModelMapper;

import com.banking.creditcardapp.constants.ResponseMessages;
import com.banking.creditcardapp.dto.CreditCardApplicationKafkaMessage;
import com.banking.creditcardapp.dto.CreditCardApplicationRequest;
import com.banking.creditcardapp.dto.CreditCardApplicationResponse;
import com.banking.creditcardapp.entity.ApplicationRequest;
import com.banking.creditcardapp.entity.Customer;
import com.banking.creditcardapp.enums.ApplicationStatus;
import com.banking.creditcardapp.exception.DuplicateCustomerException;
import com.banking.creditcardapp.repository.ApplicationRequestRepository;
import com.banking.creditcardapp.repository.CustomerRepository;

class CreditCardServiceImplTest {

    private CustomerRepository customerRepository;
    private ApplicationRequestRepository applicationRequestRepository;
    private CreditCardApplicationProducer creditCardApplicationProducer;
    private ModelMapper modelMapper;
    private CreditCardServiceImpl creditCardService;

    @SuppressWarnings("unused")
    @BeforeEach
    void setUp() {
        //step-1: Create mock of Respositories
        customerRepository = mock(CustomerRepository.class);
        applicationRequestRepository = mock(ApplicationRequestRepository.class);
        creditCardApplicationProducer = mock(CreditCardApplicationProducer.class);

        modelMapper = new ModelMapper();
        creditCardService = new CreditCardServiceImpl(customerRepository, applicationRequestRepository, creditCardApplicationProducer, modelMapper);
    }

    @Test
    void applyForCreditCard_successfulFlow() {
        // Arrange mock data
        //Step -2: Prepare dummy data
        CreditCardApplicationRequest request = new CreditCardApplicationRequest();
        request.setName("John Doe");
        request.setEmail("john@example.com");
        request.setPhone("1234567890");
        request.setPanCard("ABCDE1234F");
        request.setAadharCard("123412341234");
        request.setAddress("123 Street");
        request.setDob(LocalDate.of(1990, 1, 1));
        request.setSalary(BigDecimal.valueOf(50000));

        when(customerRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(customerRepository.existsByPhone("1234567890")).thenReturn(false);

     
        Customer savedCustomer = modelMapper.map(request, Customer.class); 
        savedCustomer.setId(1L);
        //Step-3 : Call Repository method to retun stubbed response
        when(customerRepository.save(any(Customer.class))).thenReturn(savedCustomer);

        ApplicationRequest savedApplication = ApplicationRequest.builder()
                .id(100L)
                .customer(savedCustomer)
                .status(ApplicationStatus.PENDING)
                .remarks("Application submitted")
                .applicationDate(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();

        when(applicationRequestRepository.save(any(ApplicationRequest.class))).thenReturn(savedApplication);

        // Act
        // Step -4: 
        CreditCardApplicationResponse response = creditCardService.applyForCreditCard(request);

        //Step -5 
        // Assert
        assertNotNull(response); 
        assertEquals("PENDING", response.getStatus());

        // Assert using Hamcrest
        assertThat(response, is(notNullValue()));
        assertThat(response.getStatus(), equalTo("PENDING"));
        assertThat(response.getMessage(), containsString(ResponseMessages.APPLICATION_SUBMITTED));
        assertThat(response.getApplicationId(), greaterThan(0));
        verify(creditCardApplicationProducer, times(1)).sendApplicationMessage(any(CreditCardApplicationKafkaMessage.class));
    }

    @Test
    void applyForCreditCard_duplicateEmail_shouldThrowException() {
        // Arrange
        CreditCardApplicationRequest request = new CreditCardApplicationRequest();
        request.setEmail("duplicate@example.com");
        request.setPhone("1234567890");

        when(customerRepository.existsByEmail("duplicate@example.com")).thenReturn(true);

        // Act & Assert
        DuplicateCustomerException exception = assertThrows(DuplicateCustomerException.class, () ->
                creditCardService.applyForCreditCard(request));

        assertTrue(exception.getMessage().contains(ResponseMessages.DUPLICATE_EMAIL));
    }

    @Test
    void applyForCreditCard_duplicatePhone_shouldThrowException() {
        // Arrange
        CreditCardApplicationRequest request = new CreditCardApplicationRequest();
        request.setEmail("unique@example.com");
        request.setPhone("9999999999");

        when(customerRepository.existsByEmail("unique@example.com")).thenReturn(false);
        when(customerRepository.existsByPhone("9999999999")).thenReturn(true);

        // Act & Assert
        DuplicateCustomerException exception = assertThrows(DuplicateCustomerException.class, () ->
                creditCardService.applyForCreditCard(request));

        assertTrue(exception.getMessage().contains(ResponseMessages.DUPLICATE_PHONE));
    }
}

