package com.hackerrank.sample.service;

import com.hackerrank.sample.exception.BadResourceRequestException;
import com.hackerrank.sample.exception.NoSuchResourceFoundException;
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
        when(itemRepository.existsById(defaultRequest.getId())).thenReturn(true);

        // Act & Assert
        assertThrows(BadResourceRequestException.class,
                () -> itemService.createItem(defaultRequest));

        verify(itemRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw NoSuchResourceFoundException when deleting a non-existent item")
    void shouldThrowExceptionWhenDeletingNonExistentItem() {
        // Arrange
        Long id = 999L;
        when(itemRepository.existsById(id)).thenReturn(false);

        // Act & Assert
        assertThrows(NoSuchResourceFoundException.class,
                () -> itemService.deleteItemById(id));

        verify(itemRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("Should throw NoSuchResourceFoundException when item is not found")
    void shouldThrowExceptionWhenFindingNonExistentItem() {
        // Arrange
        Long id = 1L;
        when(itemRepository.findById(id)).thenReturn(java.util.Optional.empty());

        // Act & Assert
        assertThrows(NoSuchResourceFoundException.class,
                () -> itemService.getItemById(id));
    }
}