package com.itemmanagement.api.builder;

import com.itemmanagement.api.dto.ItemRequestDTO;
import com.itemmanagement.api.dto.ItemResponseDTO;
import com.itemmanagement.api.model.Item;

/**
 * Test Data Builder for Item related objects.
 * Provides static factory methods for common test scenarios.
 */
public class ItemTestBuilder {

    private Long id = 1L;
    private String name = "Default Item Name";
    private String description = "A standard item description for testing purposes.";
    private Double price = 99.90;
    private Integer availableQuantity = 50;

    /**
     * Private constructor to enforce use of static factory methods.
     */
    private ItemTestBuilder() {}

    /**
     * Standard valid item scenario.
     */
    public static ItemTestBuilder unusedItem() {
        return new ItemTestBuilder();
    }

    /**
     * Pre-configured scenario for validation failure tests.
     */
    public static ItemTestBuilder invalidNegativePrice() {
        return new ItemTestBuilder()
                .withPrice(-10.0);
    }

    // --- Fluent Setters ---

    public ItemTestBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public ItemTestBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public ItemTestBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public ItemTestBuilder withPrice(Double price) {
        this.price = price;
        return this;
    }

    public ItemTestBuilder withQuantity(Integer quantity) {
        this.availableQuantity = quantity;
        return this;
    }

    // --- Build Methods ---

    /**
     * Returns an ItemRequestDTO for controller/service input.
     */
    public ItemRequestDTO buildRequestDTO() {
        return new ItemRequestDTO(id, name, description, price, availableQuantity);
    }

    /**
     * Returns an ItemResponseDTO for service/controller output.
     */
    public ItemResponseDTO buildResponseDTO() {
        return new ItemResponseDTO(id, name, description, price, availableQuantity);
    }

    /**
     * Returns an Item entity for repository/service logic.
     */
    public Item buildEntity() {
        return new Item(id, name, description, price, availableQuantity);
    }
}