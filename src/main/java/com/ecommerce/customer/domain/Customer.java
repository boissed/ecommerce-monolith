package com.ecommerce.customer.domain;

import com.ecommerce.customer.domain.exception.CustomerValidationException;
import com.ecommerce.shared.domain.CustomerId;

import java.util.Objects;
import java.util.regex.Pattern;

public class Customer {

    private static final int MAX_EMAIL_LENGTH = 255;
    private static final int MAX_FULL_NAME_LENGTH = 255;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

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

    public void updateProfile(String email, String fullName) {
        validateEmail(email);
        validateFullName(fullName);

        this.email = email;
        this.fullName = fullName;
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
        if (email.length() > MAX_EMAIL_LENGTH) {
            throw new CustomerValidationException("Email address cannot exceed 255 characters");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new CustomerValidationException("Email address format is invalid");
        }
    }

    private static void validateFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new CustomerValidationException("Full name cannot be null or blank");
        }
        if (fullName.length() > MAX_FULL_NAME_LENGTH) {
            throw new CustomerValidationException("Full name cannot exceed 255 characters");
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Customer customer = (Customer) o;
        if (id == null || customer.id == null) {
            return false;
        }

        return Objects.equals(id, customer.id);
    }

    @Override
    public int hashCode() {
        return id == null ? System.identityHashCode(this) : Objects.hash(id);
    }
}