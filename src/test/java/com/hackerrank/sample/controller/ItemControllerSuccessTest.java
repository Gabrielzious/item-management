package com.hackerrank.sample.controller;

import com.hackerrank.sample.builder.ItemTestBuilder;
import com.hackerrank.sample.dto.ItemRequestDTO;
import com.hackerrank.sample.dto.ItemResponseDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Success scenarios for {@link ItemController}.
 */
class ItemControllerSuccessTest extends BaseItemControllerTest {

    @Test
    @DisplayName("Should return home message with status 200 OK")
    void shouldReturnHomeMessage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string("Default Java 21 Project Home Page"));
    }

    @Test
    @DisplayName("Should create item successfully and return 201 Created")
    void shouldCreateItem() throws Exception {
        ItemRequestDTO request = ItemTestBuilder.unusedItem().buildRequestDTO();

        mockMvc.perform(post("/item")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        verify(itemService).createItem(any(ItemRequestDTO.class));
    }

    @Test
    @DisplayName("Should return all items with status 200 OK")
    void shouldReturnAllItems() throws Exception {
        ItemResponseDTO response = ItemTestBuilder.unusedItem().buildResponseDTO();
        when(itemService.getAllItems()).thenReturn(List.of(response));

        mockMvc.perform(get("/item"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(response.getId()))
                .andExpect(jsonPath("$[0].name").value(response.getName()));
    }

    @Test
    @DisplayName("Should return item by id with status 200 OK")
    void shouldReturnItemById() throws Exception {
        ItemResponseDTO response = ItemTestBuilder.unusedItem().buildResponseDTO();
        when(itemService.getItemById(response.getId())).thenReturn(response);

        mockMvc.perform(get("/item/{id}", response.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(response.getId()));
    }

    @Test
    @DisplayName("Should delete item by id and return 200 OK")
    void shouldDeleteItemById() throws Exception {
        mockMvc.perform(delete("/item/{id}", 1L))
                .andExpect(status().isOk());

        verify(itemService).deleteItemById(1L);
    }

    @Test
    @DisplayName("Should delete all items and return 200 OK")
    void shouldDeleteAllItems() throws Exception {
        mockMvc.perform(delete("/erase"))
                .andExpect(status().isOk());

        verify(itemService).deleteAllItems();
    }
}