package com.hackerrank.sample.service;

import com.hackerrank.sample.dto.ItemRequestDTO;
import com.hackerrank.sample.dto.ItemResponseDTO;
import com.hackerrank.sample.dto.PageResponseDTO;
import org.springframework.data.domain.Pageable;

public interface ItemService {
    void createItem(ItemRequestDTO dto);

    ItemResponseDTO getItemById(Long id);

    PageResponseDTO<ItemResponseDTO> getAllItems(Pageable pageable);

    void deleteItemById(Long id);

    void deleteAllItems();
}
