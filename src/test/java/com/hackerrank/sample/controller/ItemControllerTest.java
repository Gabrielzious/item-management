package com.hackerrank.sample.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hackerrank.sample.model.Item;
import com.hackerrank.sample.service.ItemService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ItemController.class)
class ItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ItemService itemService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateItem() throws Exception {
        Item item = new Item(1L, "Test", "Desc");

        mockMvc.perform(post("/item")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(item)))
                .andExpect(status().isCreated());

        verify(itemService).createItem(any(Item.class));
    }

    @Test
    void shouldReturnAllItems() throws Exception {
        when(itemService.getAllItems())
                .thenReturn(List.of(new Item(1L, "Test", "Desc")));

        mockMvc.perform(get("/item"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void shouldReturnItemById() throws Exception {
        when(itemService.getItemById(1L))
                .thenReturn(new Item(1L, "Test", "Desc"));

        mockMvc.perform(get("/item/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test"));
    }

    @Test
    void shouldDeleteItemById() throws Exception {
        mockMvc.perform(delete("/item/1"))
                .andExpect(status().isOk());

        verify(itemService).deleteItemById(1L);
    }
}
