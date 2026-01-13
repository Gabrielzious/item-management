package com.hackerrank.sample.service;

import com.hackerrank.sample.dto.ItemRequestDTO;
import com.hackerrank.sample.dto.ItemResponseDTO;
import com.hackerrank.sample.exception.BadResourceRequestException;
import com.hackerrank.sample.exception.NoSuchResourceFoundException;
import com.hackerrank.sample.mapper.ItemMapper;
import com.hackerrank.sample.model.Item;
import com.hackerrank.sample.repository.ItemRepository;
import io.micrometer.core.annotation.Timed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import org.springframework.stereotype.Service;

/**
 * Service implementation for managing Item domain operations.
 * <p>
 * This service layer encapsulates all business logic related to item management,
 * including creation, retrieval, and deletion operations. It acts as an intermediary
 * between the controller layer and the repository layer, ensuring proper data transformation
 * and business rule enforcement.
 * </p>
 * <p>
 * All operations are instrumented with Micrometer metrics using the {@link Timed} annotation,
 * which automatically tracks execution time and provides observability capabilities.
 * </p>
 *
 * @author Gabriel Furlan
 * @since 1.0.0
 */
@Service
public class ItemServiceImpl implements ItemService {

    private static final Logger log = LoggerFactory.getLogger(ItemServiceImpl.class);
    private final ItemRepository itemRepository;
    private final ItemMapper itemMapper;

    /**
     * Constructs a new ItemServiceImpl with the required dependencies.
     *
     * @param itemRepository the repository for item data access operations
     * @param itemMapper the mapper for converting between DTOs and entities
     */
    public ItemServiceImpl(ItemRepository itemRepository,
                           ItemMapper itemMapper) {
        this.itemRepository = itemRepository;
        this.itemMapper = itemMapper;
    }

    /**
     * Deletes all items from the repository.
     * <p>
     * This operation performs a batch deletion of all items in the system.
     * The operation is logged with the count of items before deletion for audit purposes.
     * </p>
     *
     * @see ItemRepository#deleteAllInBatch()
     */
    @Override
    @Timed(value = "item.delete.all", description = "Time taken to delete all items")
    public void deleteAllItems() {
        log.debug("Executing delete all items operation");
        long countBefore = itemRepository.count();
        itemRepository.deleteAllInBatch();
        log.info("Deleted all items - count before deletion: {}", countBefore);
    }

    /**
     * Deletes an item by its unique identifier.
     * <p>
     * This method first validates that the item exists before attempting deletion.
     * If the item does not exist, a {@link NoSuchResourceFoundException} is thrown.
     * </p>
     *
     * @param id the unique identifier of the item to be deleted
     * @throws NoSuchResourceFoundException if no item with the given ID exists in the repository
     * @see ItemRepository#existsById(Object) 
     * @see ItemRepository#deleteById(Long)
     */
    @Override
    @Timed(value = "item.delete", description = "Time taken to delete an item by ID")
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

    /**
     * Creates a new item in the system.
     * <p>
     * This method validates that the item ID does not already exist before creating a new item.
     * The DTO is converted to an entity using the mapper, and then persisted to the repository.
     * </p>
     * <p>
     * Business rule: Each item must have a unique ID. If an item with the same ID already exists,
     * a {@link BadResourceRequestException} is thrown.
     * </p>
     *
     * @param dto the data transfer object containing item information to be created
     * @throws BadResourceRequestException if an item with the same ID already exists
     * @see ItemMapper#toEntity(ItemRequestDTO)
     * @see ItemRepository#save(Object)
     */
    @Override
    @Timed(value = "item.create", description = "Time taken to create an item")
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

    /**
     * Retrieves an item by its unique identifier.
     * <p>
     * This method fetches an item from the repository and converts it to a response DTO.
     * If the item is not found, a {@link NoSuchResourceFoundException} is thrown.
     * </p>
     *
     * @param id the unique identifier of the item to retrieve
     * @return the item response DTO containing the item information
     * @throws NoSuchResourceFoundException if no item with the given ID exists in the repository
     * @see ItemRepository#findById(Object)
     * @see ItemMapper#toResponse(Item)
     */
    @Override
    @Timed(value = "item.get.by_id", description = "Time taken to get an item by ID")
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

    /**
     * Retrieves all items from the repository.
     * <p>
     * This method fetches all items from the repository and converts them to response DTOs.
     * The operation returns an empty list if no items exist in the repository.
     * </p>
     *
     * @return a list of item response DTOs containing all items in the system
     * @see ItemRepository#findAll()
     * @see ItemMapper#toResponse(Item)
     */
    @Override
    @Timed(value = "item.get.all", description = "Time taken to get all items")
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
