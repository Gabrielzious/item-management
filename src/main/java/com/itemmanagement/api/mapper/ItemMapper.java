package com.itemmanagement.api.mapper;

import com.itemmanagement.api.dto.ItemRequestDTO;
import com.itemmanagement.api.dto.ItemResponseDTO;
import com.itemmanagement.api.model.Item;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ItemMapper {

    Item toEntity(ItemRequestDTO dto);

    ItemResponseDTO toResponse(Item item);
}
