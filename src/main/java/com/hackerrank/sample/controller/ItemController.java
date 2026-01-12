package com.hackerrank.sample.controller;

import com.hackerrank.sample.model.Item;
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
     *
     * @return default application message
     */
    @GetMapping("/")
    public String home() {
        return "Default Java 21 Project Home Page";
    }

    /**
     * Creates a new item.
     *
     * @param item request payload representing the item
     */
    @PostMapping(value = "/item", consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public void createNewItem(@RequestBody @Valid Item item) {
        itemService.createItem(item);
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
     * Deletes a item by its identifier.
     *
     * @param id unique identifier of the item
     */
    @DeleteMapping("/item/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteItemById(@PathVariable Long id) {
        itemService.deleteItemById(id);
    }

    /**
     * Retrieves all items.
     *
     * @return list of items
     */
    @GetMapping("/item")
    @ResponseStatus(HttpStatus.OK)
    public List<Item> getAllItems() {
        return itemService.getAllItems();
    }

    /**
     * Retrieves a item by its identifier.
     *
     * @param id unique identifier of the item
     * @return the requested item
     */
    @GetMapping("/item/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Item getItemById(@PathVariable Long id) {
        return itemService.getItemById(id);
    }
}
