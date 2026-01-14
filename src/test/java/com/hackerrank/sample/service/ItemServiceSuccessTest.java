package com.hackerrank.sample.service;

import com.hackerrank.sample.builder.ItemTestBuilder;
import com.hackerrank.sample.dto.ItemResponseDTO;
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

        // Act
        itemService.createItem(defaultRequest);

        // Assert
        verify(itemValidator).validateForCreation(defaultRequest);
        verify(itemRepository).save(defaultEntity);
    }

    @Test
    @DisplayName("Should delete item by id successfully")
    void shouldDeleteItemSuccessfully() {
        // Arrange
        Long id = defaultRequest.getId();
        doNothing().when(itemValidator).validateExists(id);

        // Act
        itemService.deleteItemById(id);

        // Assert
        verify(itemValidator).validateExists(id);
        verify(itemRepository).deleteById(id);
    }

    @Test
    @DisplayName("Should delete all items successfully")
    void shouldDeleteAllItemsSuccessfully() {
        // Act
        itemService.deleteAllItems();

        // Assert
        verify(itemRepository).deleteAllInBatch();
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