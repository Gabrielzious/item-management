package com.itemmanagement.api.service;

import com.itemmanagement.api.dto.ItemRequestDTO;
import com.itemmanagement.api.dto.ItemResponseDTO;
import com.itemmanagement.api.dto.PageResponseDTO;
import org.springframework.data.domain.Pageable;

public interface ItemService {
    void createItem(ItemRequestDTO dto);

    ItemResponseDTO getItemById(Long id);

    PageResponseDTO<ItemResponseDTO> getAllItems(Pageable pageable);

    void deleteItemById(Long id);

    void deleteAllItems();
}
