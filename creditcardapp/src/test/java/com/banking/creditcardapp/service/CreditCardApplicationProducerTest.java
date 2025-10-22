package com.banking.creditcardapp.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import org.springframework.kafka.core.KafkaTemplate;

import com.banking.creditcardapp.dto.CreditCardApplicationKafkaMessage;

class CreditCardApplicationProducerTest {

    private KafkaTemplate<String, CreditCardApplicationKafkaMessage> kafkaTemplate;
    private CreditCardApplicationProducer producer;

    @SuppressWarnings("unchecked")
    @BeforeEach
    void setUp() {
        kafkaTemplate = mock(KafkaTemplate.class);
        producer = new CreditCardApplicationProducer();
        // Inject mock manually since field is private
        var field = CreditCardApplicationProducer.class.getDeclaredFields()[0];
        field.setAccessible(true);
        try {
            field.set(producer, kafkaTemplate);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void sendApplicationMessage_shouldSendKafkaMessage() {
        // Arrange
        CreditCardApplicationKafkaMessage message = new CreditCardApplicationKafkaMessage();
        message.setApplicationId(123L);
        message.setStatus("PENDING");
        message.setRemarks("Test message");

        // Act
        producer.sendApplicationMessage(message);

        // Assert
        verify(kafkaTemplate).send("creditcard_application", message);
    }
}
