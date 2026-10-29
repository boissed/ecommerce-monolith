package com.ecommerce.customer.infrastructure.persistence;

import jakarta.persistence.*;

@Entity
@Table(name = "CUSTOMERS")
public class CustomerJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CUSTOMER_ID")
    private Long id;

    @Column(name = "EMAIL_ADDRESS", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "FULL_NAME", nullable = false, length = 255)
    private String fullName;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
}
