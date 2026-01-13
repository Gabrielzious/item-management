package com.hackerrank.sample.controller;

import com.hackerrank.sample.dto.ItemRequestDTO;
import com.hackerrank.sample.dto.ItemResponseDTO;
import com.hackerrank.sample.service.ItemService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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

    private static final Logger log = LoggerFactory.getLogger(ItemController.class);
    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    /**
     * Root endpoint used as a simple health check.
     */
    @GetMapping("/")
    public String home() {
        log.info("Health check request received");
        return "Default Java 21 Project Home Page";
    }

    /**
     * Creates a new item.
     */
    @PostMapping(value = "/item", consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public void createNewItem(@RequestBody @Valid ItemRequestDTO request) {
        log.info("Creating new item - id: {}, name: {}, price: {}, quantity: {}", 
                request.getId(), request.getName(), request.getPrice(), request.getAvailableQuantity());
        
        itemService.createItem(request);
        
        log.info("Item created successfully - id: {}", request.getId());
    }

    /**
     * Deletes all stored items.
     */
    @DeleteMapping("/erase")
    @ResponseStatus(HttpStatus.OK)
    public void deleteAllItems() {
        log.info("Deleting all items");
        itemService.deleteAllItems();
        log.info("All items deleted successfully");
    }

    /**
     * Deletes an item by its identifier.
     */
    @DeleteMapping("/item/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteItemById(@PathVariable Long id) {
        log.info("Deleting item - id: {}", id);
        itemService.deleteItemById(id);
        log.info("Item deleted successfully - id: {}", id);
    }

    /**
     * Retrieves all items.
     */
    @GetMapping("/item")
    @ResponseStatus(HttpStatus.OK)
    public List<ItemResponseDTO> getAllItems() {
        log.info("Retrieving all items");
        List<ItemResponseDTO> items = itemService.getAllItems();
        log.info("Retrieved {} items successfully", items.size());
        return items;
    }

    /**
     * Retrieves an item by its identifier.
     */
    @GetMapping("/item/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ItemResponseDTO getItemById(@PathVariable Long id) {
        log.info("Retrieving item - id: {}", id);
        ItemResponseDTO item = itemService.getItemById(id);
        log.info("Item retrieved successfully - id: {}, name: {}", id, item.getName());
        return item;
    }
}
