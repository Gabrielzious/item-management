package com.itemmanagement.api.service;

import com.itemmanagement.api.exception.BadResourceRequestException;
import com.itemmanagement.api.exception.NoSuchResourceFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

/**
 * Failure and exception scenarios for {@link ItemServiceImpl}.
 */
class ItemServiceFailureTest extends BaseItemServiceTest {

    @Test
    @DisplayName("Should throw BadResourceRequestException when item id already exists")
    void shouldThrowExceptionWhenIdAlreadyExists() {
        // Arrange
        doThrow(BadResourceRequestException.class)
                .when(itemValidator).validateForCreation(defaultRequest);

        // Act & Assert
        assertThrows(BadResourceRequestException.class,
                () -> itemService.createItem(defaultRequest));

        verify(itemValidator).validateForCreation(defaultRequest);
        verify(itemRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw NoSuchResourceFoundException when deleting a non-existent item")
    void shouldThrowExceptionWhenDeletingNonExistentItem() {
        // Arrange
        Long id = 999L;
        doThrow(NoSuchResourceFoundException.class)
                .when(itemValidator).validateExists(id);

        // Act & Assert
        assertThrows(NoSuchResourceFoundException.class,
                () -> itemService.deleteItemById(id));

        verify(itemValidator).validateExists(id);
        verify(itemRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("Should throw NoSuchResourceFoundException when item is not found")
    void shouldThrowExceptionWhenFindingNonExistentItem() {
        // Arrange
        Long id = 1L;
        doThrow(NoSuchResourceFoundException.class)
                .when(itemValidator).validateAndGet(id);

        // Act & Assert
        assertThrows(NoSuchResourceFoundException.class,
                () -> itemService.getItemById(id));

        verify(itemValidator).validateAndGet(id);
    }
}