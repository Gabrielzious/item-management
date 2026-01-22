package com.itemmanagement.api.service.validator;

import com.itemmanagement.api.dto.ItemRequestDTO;
import com.itemmanagement.api.exception.BadResourceRequestException;
import com.itemmanagement.api.exception.NoSuchResourceFoundException;
import com.itemmanagement.api.model.Item;
import com.itemmanagement.api.repository.ItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class ItemValidator {

    private static final Logger log = LoggerFactory.getLogger(ItemValidator.class);
    private final ItemRepository itemRepository;

    public ItemValidator(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public void validateForCreation(ItemRequestDTO dto) {
        log.debug("Validating item for creation - id: {}", dto.getId());
        validateIdUniqueness(dto.getId());
        log.debug("Item validation passed - id: {}", dto.getId());
    }

    public void validateExists(Long id) {
        log.debug("Validating item exists - id: {}", id);
        if (!itemRepository.existsById(id)) {
            log.warn("Item not found - id: {}", id);
            throw new NoSuchResourceFoundException("No item with given id found");
        }
    }

    public Item validateAndGet(Long id) {
        log.debug("Validating and fetching item - id: {}", id);
        Optional<Item> item = itemRepository.findById(id);
        if (item.isEmpty()) {
            log.warn("Item not found - id: {}", id);
            throw new NoSuchResourceFoundException("No item with given id found");
        }
        return item.get();
    }

    private void validateIdUniqueness(Long id) {
        if (itemRepository.existsById(id)) {
            log.warn("Business rule violation: item with id {} already exists", id);
            throw new BadResourceRequestException("Item with same id exists");
        }
    }
}

