package com.itemmanagement.api.dto;

import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

/**
 * HATEOAS resource representation of an Item.
 * Extends RepresentationModel to include hypermedia links.
 */
@Relation(collectionRelation = "items", itemRelation = "item")
public class ItemResource extends RepresentationModel<ItemResource> {

    private Long id;
    private String name;
    private String description;
    private Double price;
    private Integer availableQuantity;

    public ItemResource() {
    }

    public ItemResource(ItemResponseDTO dto) {
        this.id = dto.getId();
        this.name = dto.getName();
        this.description = dto.getDescription();
        this.price = dto.getPrice();
        this.availableQuantity = dto.getAvailableQuantity();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Integer getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(Integer availableQuantity) {
        this.availableQuantity = availableQuantity;
    }
}

