package com.itemmanagement.api.controller;

import com.itemmanagement.api.builder.ItemTestBuilder;
import com.itemmanagement.api.dto.ItemRequestDTO;
import com.itemmanagement.api.exception.BadResourceRequestException;
import com.itemmanagement.api.exception.NoSuchResourceFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Failure and validation scenarios for {@link ItemController}.
 */
class ItemControllerFailureTest extends BaseItemControllerTest {

    @Test
    @DisplayName("Should return 400 Bad Request when trying to create an item with duplicated id")
    void shouldReturn400WhenCreatingDuplicatedItem() throws Exception {
        ItemRequestDTO request = ItemTestBuilder.unusedItem().buildRequestDTO();

        doThrow(new BadResourceRequestException("Item with same id exists"))
                .when(itemService).createItem(any(ItemRequestDTO.class));

        mockMvc.perform(post("/item")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Item with same id exists"));
    }

    @Test
    @DisplayName("Should return 400 Bad Request when request validation fails")
    void shouldReturn400WhenValidationFails() throws Exception {
        ItemRequestDTO invalidRequest = ItemTestBuilder.invalidNegativePrice()
                .withName("")
                .buildRequestDTO();

        mockMvc.perform(post("/item")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("Should return 404 Not Found when item does not exist")
    void shouldReturn404WhenItemNotFound() throws Exception {
        Long id = 1L;
        when(itemService.getItemById(id))
                .thenThrow(new NoSuchResourceFoundException("No item with given id found"));

        mockMvc.perform(get("/item/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No item with given id found"));
    }

    @Test
    @DisplayName("Should return 415 Unsupported Media Type when sending Plain Text")
    void shouldReturn415WhenContentTypeIsInvalid() throws Exception {
        ItemRequestDTO validRequest = ItemTestBuilder.unusedItem().buildRequestDTO();
        String jsonContent = objectMapper.writeValueAsString(validRequest);

        mockMvc.perform(post("/item")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(jsonContent))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    @DisplayName("Should return 400 Bad Request when JSON is malformed")
    void shouldReturn400WhenJsonIsMalformed() throws Exception {
        mockMvc.perform(post("/item")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ invalid json }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("Should return 400 Bad Request when path variable type is invalid")
    void shouldReturn400WhenPathVariableTypeIsInvalid() throws Exception {
        mockMvc.perform(get("/item/{id}", "not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("Should return 400 Bad Request when request parameter type is invalid")
    void shouldReturn400WhenRequestParameterTypeIsInvalid() throws Exception {
        mockMvc.perform(get("/item")
                        .param("page", "not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }
}