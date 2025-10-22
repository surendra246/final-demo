package com.banking.creditcardapp.dto;

import com.banking.creditcardapp.entity.Customer;
import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;

@Data
public class CreditCardApplicationResponse {
    private int applicationId;
    private String status;
    private String message;
    @JsonIgnore
    private Customer customer;
    @JsonIgnore
    private String remarks;
}
