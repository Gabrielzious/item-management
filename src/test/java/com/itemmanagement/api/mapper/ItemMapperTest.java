package com.itemmanagement.api.mapper;

import com.itemmanagement.api.builder.ItemTestBuilder;
import com.itemmanagement.api.dto.ItemRequestDTO;
import com.itemmanagement.api.dto.ItemResponseDTO;
import com.itemmanagement.api.model.Item;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ItemMapperTest {

    private ItemMapper itemMapper;

    @BeforeEach
    void setUp() {
        itemMapper = Mappers.getMapper(ItemMapper.class);
    }

    @Test
    @DisplayName("Should map ItemRequestDTO to Item entity correctly")
    void shouldMapRequestDtoToEntity() {
        ItemRequestDTO dto = ItemTestBuilder.unusedItem().buildRequestDTO();

        Item entity = itemMapper.toEntity(dto);

        assertNotNull(entity);
        assertEquals(dto.getId(), entity.getId());
        assertEquals(dto.getName(), entity.getName());
        assertEquals(dto.getPrice(), entity.getPrice());
    }

    @Test
    @DisplayName("Should map Item entity to ItemResponseDTO correctly")
    void shouldMapEntityToResponseDto() {
        Item entity = ItemTestBuilder.unusedItem().buildEntity();

        ItemResponseDTO response = itemMapper.toResponse(entity);

        assertNotNull(response);
        assertEquals(entity.getId(), response.getId());
        assertEquals(entity.getName(), response.getName());
    }
}