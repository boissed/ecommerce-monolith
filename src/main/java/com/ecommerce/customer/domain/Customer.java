package com.ecommerce.customer.domain;

import com.ecommerce.customer.domain.exception.CustomerValidationException;
import com.ecommerce.shared.domain.CustomerId;

public class Customer {

    private CustomerId id;
    private String email;
    private String fullName;

    private Customer() {
    }

    public static Customer create(String email, String fullName) {
        return create(null, email, fullName);
    }

    public static Customer create(CustomerId id, String email, String fullName) {
        validateEmail(email);
        validateFullName(fullName);

        Customer customer = new Customer();
        customer.id = id;
        customer.email = email;
        customer.fullName = fullName;
        return customer;
    }

    public static Customer reconstitute(CustomerId id, String email, String fullName) {
        validateIdForReconstitution(id);
        validateEmail(email);
        validateFullName(fullName);

        Customer customer = new Customer();
        customer.id = id;
        customer.email = email;
        customer.fullName = fullName;
        return customer;
    }

    private static void validateIdForReconstitution(CustomerId id) {
        if (id == null) {
            throw new CustomerValidationException("Customer ID cannot be null when reconstituting");
        }
    }

    private static void validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new CustomerValidationException("Email address cannot be null or blank");
        }
    }

    private static void validateFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new CustomerValidationException("Full name cannot be null or blank");
        }
    }

    public CustomerId id() {
        return id;
    }

    public String email() {
        return email;
    }

    public String fullName() {
        return fullName;
    }
}