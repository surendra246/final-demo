package com.banking.creditcardapp.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.banking.creditcardapp.constants.ResponseMessages;
import com.banking.creditcardapp.dto.CreditCardApplicationKafkaMessage;
import com.banking.creditcardapp.entity.ApplicationRequest;
import com.banking.creditcardapp.entity.CreditCardDetails;
import com.banking.creditcardapp.entity.Customer;
import com.banking.creditcardapp.entity.CustomerStatus;
import com.banking.creditcardapp.enums.ApplicationStatus;
import com.banking.creditcardapp.repository.ApplicationRequestRepository;
import com.banking.creditcardapp.repository.CreditCardDetailsRepository;
import com.banking.creditcardapp.repository.CustomerRepository;

class CreditCardApplicationConsumerTest {

    private ApplicationRequestRepository applicationRepo;
    private CreditCardDetailsRepository cardRepo;
    private CustomerRepository customerRepo;
    private CreditCardApplicationConsumer consumer;

    @BeforeEach
    @SuppressWarnings("unused")
    void setUp() {
        applicationRepo = mock(ApplicationRequestRepository.class);
        cardRepo = mock(CreditCardDetailsRepository.class);
        customerRepo = mock(CustomerRepository.class);
        consumer = new CreditCardApplicationConsumer(applicationRepo, cardRepo, customerRepo);
    }

    @Test
    void consumeApplication_shouldApproveAndIssueCard_whenSalaryAboveThreshold() {
        Customer customer = new Customer();
        customer.setName("Alice");
        customer.setSalary(BigDecimal.valueOf(30000));
        customer.setStatus(CustomerStatus.PENDING);

        ApplicationRequest request = new ApplicationRequest();
        request.setId(1L);
        request.setCustomer(customer);
        request.setStatus(ApplicationStatus.PENDING);

        CreditCardApplicationKafkaMessage message = new CreditCardApplicationKafkaMessage();
        message.setApplicationId(1L);
        message.setStatus("PENDING");
        message.setRemarks("Initial");

        when(applicationRepo.findById(1L)).thenReturn(Optional.of(request));

        consumer.consumeApplication(message);

        verify(applicationRepo).save(argThat(r ->
                r.getStatus() == ApplicationStatus.APPROVED &&
                        r.getRemarks().equals("Auto-approved based on salary")
        ));

        verify(cardRepo).save(any(CreditCardDetails.class));
        verify(customerRepo).save(argThat(c -> c.getStatus() == CustomerStatus.ACTIVE));
    }

    @Test
    void consumeApplication_shouldRejectAndDeactivateCustomer_whenSalaryBelowThreshold() {
        Customer customer = new Customer();
        customer.setName("Bob");
        customer.setSalary(BigDecimal.valueOf(20000));
        customer.setStatus(CustomerStatus.PENDING);

        ApplicationRequest request = new ApplicationRequest();
        request.setId(2L);
        request.setCustomer(customer);
        request.setStatus(ApplicationStatus.PENDING);

        CreditCardApplicationKafkaMessage message = new CreditCardApplicationKafkaMessage();
        message.setApplicationId(2L);
        message.setStatus("PENDING");
        message.setRemarks("Initial");

        when(applicationRepo.findById(2L)).thenReturn(Optional.of(request));

        consumer.consumeApplication(message);

        verify(applicationRepo).save(argThat(r ->
                r.getStatus() == ApplicationStatus.REJECTED &&
                        r.getRemarks().equals("Salary below approval threshold")
        ));

        verify(customerRepo).save(argThat(c -> c.getStatus() == CustomerStatus.INACTIVE));
        verify(cardRepo, never()).save(any());
    }

    @Test
    void consumeApplication_shouldDoNothing_whenApplicationNotFound() {
        CreditCardApplicationKafkaMessage message = new CreditCardApplicationKafkaMessage();
        message.setApplicationId(999L);
        message.setStatus("PENDING");
        message.setRemarks("Missing");

        when(applicationRepo.findById(999L)).thenReturn(Optional.empty());

        consumer.consumeApplication(message);

        verify(applicationRepo, never()).save(any());
        verify(customerRepo, never()).save(any());
        verify(cardRepo, never()).save(any());
    }

    @Test
    void issueCreditCard_shouldNotIssueCard_whenSalaryIsLow() {
        Customer customer = new Customer();
        customer.setName("Charlie");
        customer.setSalary(BigDecimal.valueOf(20000));

        consumer.issueCreditCard(customer);

        verify(cardRepo, never()).save(any());
        verify(customerRepo, never()).save(any());
    }

    @Test
    void issueCreditCard_shouldIssueCard_whenSalaryIsHigh() {
        Customer customer = new Customer();
        customer.setName("Dana");
        customer.setSalary(BigDecimal.valueOf(30000));

        consumer.issueCreditCard(customer);

        ArgumentCaptor<CreditCardDetails> cardCaptor = ArgumentCaptor.forClass(CreditCardDetails.class);
        verify(cardRepo).save(cardCaptor.capture());

        CreditCardDetails card = cardCaptor.getValue();
        assertEquals(customer, card.getCustomer());
        assertNotNull(card.getCardNumber());
        assertNotNull(card.getCvv());
        assertEquals(ResponseMessages.FIXED_CREDIT_LIMIT, card.getLimitAmount());
        assertEquals(LocalDateTime.now().getYear() + 5, card.getExpiryYear());

        verify(customerRepo).save(customer);
        assertEquals(CustomerStatus.ACTIVE, customer.getStatus());
    }
}
