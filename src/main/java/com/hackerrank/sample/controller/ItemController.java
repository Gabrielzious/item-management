package com.hackerrank.sample.controller;

import com.hackerrank.sample.dto.ItemRequestDTO;
import com.hackerrank.sample.dto.ItemResponseDTO;
import com.hackerrank.sample.service.ItemService;
import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * Sample controller representing a simplified domain used for the challenge.
 * <p>
 * This controller exposes basic endpoints that are backed by a service layer
 * and can be evolved incrementally.
 */
@RestController
@RequestMapping
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    /**
     * Root endpoint used as a simple health check.
     */
    @GetMapping("/")
    public String home() {
        return "Default Java 21 Project Home Page";
    }

    /**
     * Creates a new item.
     */
    @PostMapping(value = "/item", consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public void createNewItem(@RequestBody @Valid ItemRequestDTO request) {
        itemService.createItem(request);
    }

    /**
     * Deletes all stored items.
     */
    @DeleteMapping("/erase")
    @ResponseStatus(HttpStatus.OK)
    public void deleteAllItems() {
        itemService.deleteAllItems();
    }

    /**
     * Deletes an item by its identifier.
     */
    @DeleteMapping("/item/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteItemById(@PathVariable Long id) {
        itemService.deleteItemById(id);
    }

    /**
     * Retrieves all items.
     */
    @GetMapping("/item")
    @ResponseStatus(HttpStatus.OK)
    public List<ItemResponseDTO> getAllItems() {
        return itemService.getAllItems();
    }

    /**
     * Retrieves an item by its identifier.
     */
    @GetMapping("/item/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ItemResponseDTO getItemById(@PathVariable Long id) {
        return itemService.getItemById(id);
    }
}
