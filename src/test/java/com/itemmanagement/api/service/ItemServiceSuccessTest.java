package com.itemmanagement.api.service;

import com.itemmanagement.api.builder.ItemTestBuilder;
import com.itemmanagement.api.dto.ItemResponseDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

/**
 * Success scenarios for {@link ItemServiceImpl}.
 */
class ItemServiceSuccessTest extends BaseItemServiceTest {

    @Test
    @DisplayName("Should create item successfully")
    void shouldCreateItemSuccessfully() {
        // Arrange
        doNothing().when(itemValidator).validateForCreation(defaultRequest);
        when(itemMapper.toEntity(defaultRequest)).thenReturn(defaultEntity);
        when(itemRepository.save(defaultEntity)).thenReturn(defaultEntity);
        doNothing().when(itemProcessingService).processItemCreated(any(), any());

        // Act
        itemService.createItem(defaultRequest);

        // Assert
        verify(itemValidator).validateForCreation(defaultRequest);
        verify(itemRepository).save(defaultEntity);
        verify(itemProcessingService).processItemCreated(any(), any());
    }

    @Test
    @DisplayName("Should delete item by id successfully")
    void shouldDeleteItemSuccessfully() {
        // Arrange
        Long id = defaultRequest.getId();
        doNothing().when(itemValidator).validateExists(id);
        doNothing().when(itemProcessingService).processItemDeleted(any(), any());

        // Act
        itemService.deleteItemById(id);

        // Assert
        verify(itemValidator).validateExists(id);
        verify(itemRepository).deleteById(id);
        verify(itemProcessingService).processItemDeleted(any(), any());
    }

    @Test
    @DisplayName("Should delete all items successfully")
    void shouldDeleteAllItemsSuccessfully() {
        // Arrange
        when(itemRepository.count()).thenReturn(10L);
        doNothing().when(itemProcessingService).processBatchDeletion(anyLong(), any());

        // Act
        itemService.deleteAllItems();

        // Assert
        verify(itemRepository).deleteAllInBatch();
        verify(itemProcessingService).processBatchDeletion(anyLong(), any());
    }

    @Test
    @DisplayName("Should return item when item exists")
    void shouldReturnItemWhenItemExists() {
        // Arrange
        Long id = defaultRequest.getId();
        when(itemValidator.validateAndGet(id)).thenReturn(defaultEntity);
        when(itemMapper.toResponse(defaultEntity))
                .thenReturn(ItemTestBuilder.unusedItem().buildResponseDTO());

        // Act
        ItemResponseDTO response = itemService.getItemById(id);

        // Assert
        assertNotNull(response);
        verify(itemValidator).validateAndGet(id);
        verify(itemMapper).toResponse(defaultEntity);
    }
}