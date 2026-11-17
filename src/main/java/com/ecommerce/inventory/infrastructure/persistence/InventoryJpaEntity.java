package com.ecommerce.inventory.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
        name = "INVENTORY",
        uniqueConstraints = {
                @UniqueConstraint(name = "INVENTORY_STORE_PRODUCT_U", columnNames = {"STORE_ID", "PRODUCT_ID"})
        }
)
@Getter
@Setter
public class InventoryJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "INVENTORY_ID")
    private Long id;

    @Column(name = "STORE_ID", nullable = false)
    private Long storeId;

    @Column(name = "PRODUCT_ID", nullable = false)
    private Long productId;

    @Column(name = "PRODUCT_INVENTORY", nullable = false)
    private int productInventory;
}