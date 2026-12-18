package com.unionplace.customer.management.spec;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
@AllArgsConstructor
public class CustomerResponse {

    private Long id;
    private String customerNo;

    private String name;

    private String residentRegistrationNumber;

    private String email;
    private String phoneNumber;
    private LocalDate birthDate;
    private CustomerStatus status;
    private CustomerTier tier;

    public static CustomerResponse from(Customer customer) {
        return CustomerResponse.builder()
                .id(customer.getId())
                .customerNo(customer.getCustomerNo())
                .name(customer.getName())
                .residentRegistrationNumber(customer.getResidentRegistrationNumber())
                .email(customer.getEmail())
                .phoneNumber(customer.getPhoneNumber())
                .birthDate(customer.getBirthDate())
                .status(customer.getStatus())
                .tier(customer.getTier())
                .build();
    }
}
