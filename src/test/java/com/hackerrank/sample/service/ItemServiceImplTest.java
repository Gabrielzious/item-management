package com.hackerrank.sample.service;

import com.hackerrank.sample.exception.BadResourceRequestException;
import com.hackerrank.sample.exception.NoSuchResourceFoundException;
import com.hackerrank.sample.model.Item;
import com.hackerrank.sample.repository.ItemRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceImplTest {

    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private ItemServiceImpl itemService;

    private Item item;

    @BeforeEach
    void setUp() {
        item = new Item(1L, "Test Item", "Test description");
    }

    @Test
    void shouldCreateItemSuccessfully() {
        when(itemRepository.existsById(item.getId())).thenReturn(false);

        itemService.createItem(item);

        verify(itemRepository).save(item);
    }

    @Test
    void shouldThrowExceptionWhenCreatingItemWithExistingId() {
        when(itemRepository.existsById(item.getId())).thenReturn(true);

        assertThrows(BadResourceRequestException.class,
                () -> itemService.createItem(item));

        verify(itemRepository, never()).save(any());
    }

    @Test
    void shouldReturnItemWhenIdExists() {
        when(itemRepository.findById(item.getId()))
                .thenReturn(Optional.of(item));

        Item result = itemService.getItemById(item.getId());

        assertNotNull(result);
        assertEquals(item.getId(), result.getId());
    }

    @Test
    void shouldThrowExceptionWhenItemNotFound() {
        when(itemRepository.findById(item.getId()))
                .thenReturn(Optional.empty());

        assertThrows(NoSuchResourceFoundException.class,
                () -> itemService.getItemById(item.getId()));
    }

    @Test
    void shouldDeleteItemWhenIdExists() {
        when(itemRepository.existsById(item.getId())).thenReturn(true);

        itemService.deleteItemById(item.getId());

        verify(itemRepository).deleteById(item.getId());
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingItem() {
        when(itemRepository.existsById(item.getId())).thenReturn(false);

        assertThrows(NoSuchResourceFoundException.class,
                () -> itemService.deleteItemById(item.getId()));

        verify(itemRepository, never()).deleteById(any());
    }

    @Test
    void shouldReturnAllItems() {
        when(itemRepository.findAll()).thenReturn(List.of(item));

        List<Item> items = itemService.getAllItems();

        assertEquals(1, items.size());
    }
}
