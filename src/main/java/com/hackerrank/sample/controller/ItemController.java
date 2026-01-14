package com.hackerrank.sample.controller;

import com.hackerrank.sample.dto.ItemRequestDTO;
import com.hackerrank.sample.dto.ItemResponseDTO;
import com.hackerrank.sample.dto.PageResponseDTO;
import com.hackerrank.sample.service.ItemService;
import com.hackerrank.sample.util.PageableBuilder;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class ItemController {

    private static final Logger log = LoggerFactory.getLogger(ItemController.class);
    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping("/")
    public String home() {
        log.info("Health check request received");
        return "Default Java 21 Project Home Page";
    }

    @PostMapping(value = "/item", consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public void createNewItem(@RequestBody @Valid ItemRequestDTO request) {
        log.info("Creating new item - id: {}, name: {}, price: {}, quantity: {}", 
                request.getId(), request.getName(), request.getPrice(), request.getAvailableQuantity());
        
        itemService.createItem(request);
        
        log.info("Item created successfully - id: {}", request.getId());
    }

    @DeleteMapping("/erase")
    @ResponseStatus(HttpStatus.OK)
    public void deleteAllItems() {
        log.info("Deleting all items");
        itemService.deleteAllItems();
        log.info("All items deleted successfully");
    }

    @DeleteMapping("/item/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteItemById(@PathVariable Long id) {
        log.info("Deleting item - id: {}", id);
        itemService.deleteItemById(id);
        log.info("Item deleted successfully - id: {}", id);
    }

    @GetMapping("/item")
    @ResponseStatus(HttpStatus.OK)
    public PageResponseDTO<ItemResponseDTO> getAllItems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort) {
        
        Pageable pageable = PageableBuilder.build(page, size, sort);
        
        log.info("Retrieving paginated items - page: {}, size: {}, sort: {}", 
                pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort());
        
        PageResponseDTO<ItemResponseDTO> response = itemService.getAllItems(pageable);
        
        log.info("Retrieved {} items successfully (page {} of {}, total: {} items)", 
                response.content().size(), 
                response.page() + 1, 
                response.totalPages(),
                response.totalElements());
        
        return response;
    }

    @GetMapping("/item/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ItemResponseDTO getItemById(@PathVariable Long id) {
        log.info("Retrieving item - id: {}", id);
        ItemResponseDTO item = itemService.getItemById(id);
        log.info("Item retrieved successfully - id: {}, name: {}", id, item.getName());
        return item;
    }
}
