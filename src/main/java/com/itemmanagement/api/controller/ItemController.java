package com.itemmanagement.api.controller;

import com.itemmanagement.api.assembler.ItemResourceAssembler;
import com.itemmanagement.api.dto.ItemRequestDTO;
import com.itemmanagement.api.dto.ItemResource;
import com.itemmanagement.api.dto.ItemResponseDTO;
import com.itemmanagement.api.dto.PageResponseDTO;
import com.itemmanagement.api.service.ItemService;
import com.itemmanagement.api.util.PageableBuilder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;
    private final Optional<ItemResourceAssembler> resourceAssembler;

    @GetMapping("/")
    public String home() {
        return "Item Management API - RESTful API for item management";
    }

    @PostMapping(value = "/item", consumes = "application/json")
    public ResponseEntity<ItemResource> createNewItem(@RequestBody @Valid ItemRequestDTO request) {
        itemService.createItem(request);
        ItemResponseDTO createdItem = itemService.getItemById(request.getId());
        
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .location(linkTo(methodOn(ItemController.class).getItemById(request.getId())).toUri())
                .body(toResource(createdItem));
    }

    @DeleteMapping("/erase")
    @ResponseStatus(HttpStatus.OK)
    public void deleteAllItems() {
        itemService.deleteAllItems();
    }

    @DeleteMapping("/item/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteItemById(@PathVariable Long id) {
        itemService.deleteItemById(id);
    }

    @GetMapping("/item")
    @ResponseStatus(HttpStatus.OK)
    public PagedModel<ItemResource> getAllItems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort) {
        
        PageResponseDTO<ItemResponseDTO> response = itemService.getAllItems(
                PageableBuilder.build(page, size, sort));
        
        return resourceAssembler
                .map(assembler -> assembler.toPagedModel(response, page, size, sort))
                .orElseGet(() -> createPagedModelWithoutAssembler(response));
    }
    
    private PagedModel<ItemResource> createPagedModelWithoutAssembler(PageResponseDTO<ItemResponseDTO> response) {
        CollectionModel<ItemResource> collectionModel = CollectionModel.of(
                response.content().stream().map(ItemResource::new).toList());
        
        return PagedModel.of(
                collectionModel.getContent(),
                new PagedModel.PageMetadata(response.size(), response.page(), 
                        response.totalElements(), response.totalPages()));
    }

    @GetMapping("/item/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ItemResource getItemById(@PathVariable Long id) {
        return toResource(itemService.getItemById(id));
    }
    
    private ItemResource toResource(ItemResponseDTO dto) {
        return resourceAssembler
                .map(assembler -> assembler.toModel(dto))
                .orElse(new ItemResource(dto));
    }
}
