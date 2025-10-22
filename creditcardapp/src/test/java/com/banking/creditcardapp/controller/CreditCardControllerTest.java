package com.banking.creditcardapp.controller;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.banking.creditcardapp.config.TestConfig;
import com.banking.creditcardapp.dto.CreditCardApplicationRequest;
import com.banking.creditcardapp.dto.CreditCardApplicationResponse;
import com.banking.creditcardapp.service.CreditCardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@Import(TestConfig.class)
@WebMvcTest(CreditCardController.class)
class CreditCardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CreditCardService creditCardService;

    private final ObjectMapper objectMapper = new ObjectMapper()
        .registerModule(new JavaTimeModule());

    @Test
    void apply_shouldReturnSuccessResponse() throws Exception {
        CreditCardApplicationRequest request = new CreditCardApplicationRequest(
            "John Doe",
            "john@example.com",
            "1234567890",
            "ABCDE1234F",
            "123412341234",
            "123 Street",
            LocalDate.of(1990, 1, 1),
            BigDecimal.valueOf(50000)
        );

        CreditCardApplicationResponse response = new CreditCardApplicationResponse();
        response.setApplicationId(101);
        response.setStatus("PENDING");
        response.setMessage("Your application has been submitted successfully");

        Mockito.when(creditCardService.applyForCreditCard(any(CreditCardApplicationRequest.class)))
               .thenReturn(response);

        mockMvc.perform(post("/api/v1/creditcard/apply")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.applicationId", is(101)))
            .andExpect(jsonPath("$.status", is("PENDING")))
            .andExpect(jsonPath("$.message", containsString("submitted")));
    }
}
