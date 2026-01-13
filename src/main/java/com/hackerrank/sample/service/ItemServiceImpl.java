package com.hackerrank.sample.service;

import com.hackerrank.sample.dto.ItemRequestDTO;
import com.hackerrank.sample.dto.ItemResponseDTO;
import com.hackerrank.sample.exception.BadResourceRequestException;
import com.hackerrank.sample.exception.NoSuchResourceFoundException;
import com.hackerrank.sample.mapper.ItemMapper;
import com.hackerrank.sample.model.Item;
import com.hackerrank.sample.repository.ItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.util.List;

import org.springframework.stereotype.Service;

/**
 * Service layer responsible for handling business rules
 * related to Item operations.
 */
@Service
public class ItemServiceImpl implements ItemService {

    private static final Logger log = LoggerFactory.getLogger(ItemServiceImpl.class);
    private final ItemRepository itemRepository;
    private final ItemMapper itemMapper;

    public ItemServiceImpl(ItemRepository itemRepository,
                           ItemMapper itemMapper) {
        this.itemRepository = itemRepository;
        this.itemMapper = itemMapper;
    }

    @Override
    public void deleteAllItems() {
        log.debug("Executing delete all items operation");
        long countBefore = itemRepository.count();
        itemRepository.deleteAllInBatch();
        log.info("Deleted all items - count before deletion: {}", countBefore);
    }

    @Override
    public void deleteItemById(Long id) {
        log.debug("Checking if item exists before deletion - id: {}", id);
        if (!itemRepository.existsById(id)) {
            log.warn("Attempted to delete non-existent item - id: {}", id);
            throw new NoSuchResourceFoundException("No item with given id found");
        }
        log.debug("Item exists, proceeding with deletion - id: {}", id);
        itemRepository.deleteById(id);
        log.info("Item deleted successfully - id: {}", id);
    }

    @Override
    public void createItem(ItemRequestDTO dto) {
        Long itemId = dto.getId();
        log.debug("Validating item creation - id: {}", itemId);
        
        if (itemRepository.existsById(itemId)) {
            log.warn("Business rule violation: item with id {} already exists", itemId);
            throw new BadResourceRequestException("Item with same id exists");
        }

        log.debug("Item id is available, proceeding with creation - id: {}", itemId);
        Item item = itemMapper.toEntity(dto);
        itemRepository.save(item);
        log.info("Item created and persisted - id: {}, name: {}", itemId, item.getName());
    }

    @Override
    public ItemResponseDTO getItemById(Long id) {
        log.debug("Fetching item from repository - id: {}", id);
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Item not found in repository - id: {}", id);
                    return new NoSuchResourceFoundException("No item with given id found");
                });

        log.debug("Item found, mapping to DTO - id: {}, name: {}", id, item.getName());
        return itemMapper.toResponse(item);
    }

    @Override
    public List<ItemResponseDTO> getAllItems() {
        log.debug("Fetching all items from repository");
        List<Item> items = itemRepository.findAll();
        log.debug("Found {} items in repository, mapping to DTOs", items.size());
        
        List<ItemResponseDTO> response = items.stream()
                .map(itemMapper::toResponse)
                .toList();
        
        log.info("Retrieved and mapped {} items successfully", response.size());
        return response;
    }
}
