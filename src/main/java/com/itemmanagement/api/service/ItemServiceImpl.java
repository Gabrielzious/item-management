package com.itemmanagement.api.service;

import com.itemmanagement.api.dto.ItemRequestDTO;
import com.itemmanagement.api.dto.ItemResponseDTO;
import com.itemmanagement.api.dto.PageResponseDTO;
import com.itemmanagement.api.mapper.ItemMapper;
import com.itemmanagement.api.model.Item;
import com.itemmanagement.api.repository.ItemRepository;
import com.itemmanagement.api.service.validator.ItemValidator;
import io.micrometer.core.annotation.Timed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;

@Service
public class ItemServiceImpl implements ItemService {

    private static final Logger log = LoggerFactory.getLogger(ItemServiceImpl.class);
    private final ItemRepository itemRepository;
    private final ItemMapper itemMapper;
    private final ItemValidator itemValidator;
    private final ItemProcessingService itemProcessingService;

    public ItemServiceImpl(ItemRepository itemRepository,
                           ItemMapper itemMapper,
                           ItemValidator itemValidator,
                           ItemProcessingService itemProcessingService) {
        this.itemRepository = itemRepository;
        this.itemMapper = itemMapper;
        this.itemValidator = itemValidator;
        this.itemProcessingService = itemProcessingService;
    }

    @Override
    @Timed(value = "item.delete.all", description = "Time taken to delete all items")
    public void deleteAllItems() {
        log.debug("Executing delete all items operation");
        long countBefore = itemRepository.count();
        itemRepository.deleteAllInBatch();
        log.info("Deleted all items - count before deletion: {}", countBefore);
        
        itemProcessingService.processBatchDeletion(countBefore, MDC.get("requestId"));
    }

    @Override
    @Timed(value = "item.delete", description = "Time taken to delete an item by ID")
    public void deleteItemById(Long id) {
        itemValidator.validateExists(id);
        itemRepository.deleteById(id);
        log.info("Item deleted successfully - id: {}", id);
        
        itemProcessingService.processItemDeleted(id, MDC.get("requestId"));
    }

    @Override
    @Timed(value = "item.create", description = "Time taken to create an item")
    public void createItem(ItemRequestDTO dto) {
        itemValidator.validateForCreation(dto);
        
        Item item = itemMapper.toEntity(dto);
        itemRepository.save(item);
        log.info("Item created and persisted - id: {}, name: {}", dto.getId(), item.getName());
        
        itemProcessingService.processItemCreated(item, MDC.get("requestId"));
    }

    @Override
    @Timed(value = "item.get.by_id", description = "Time taken to get an item by ID")
    public ItemResponseDTO getItemById(Long id) {
        Item item = itemValidator.validateAndGet(id);
        return itemMapper.toResponse(item);
    }

    @Override
    @Timed(value = "item.get.all", description = "Time taken to get all items")
    public PageResponseDTO<ItemResponseDTO> getAllItems(Pageable pageable) {
        log.debug("Fetching paginated items from repository - page: {}, size: {}", 
                pageable.getPageNumber(), pageable.getPageSize());
        
        Page<Item> itemPage = itemRepository.findAll(pageable);
        log.debug("Found {} items in page {} of {} total pages", 
                itemPage.getNumberOfElements(), itemPage.getNumber(), itemPage.getTotalPages());
        
        Page<ItemResponseDTO> responsePage = itemPage.map(itemMapper::toResponse);
        
        log.info("Retrieved and mapped {} items successfully (page {} of {}, total: {} items)", 
                responsePage.getNumberOfElements(), 
                responsePage.getNumber() + 1, 
                responsePage.getTotalPages(),
                responsePage.getTotalElements());
        
        return PageResponseDTO.of(responsePage);
    }
}
