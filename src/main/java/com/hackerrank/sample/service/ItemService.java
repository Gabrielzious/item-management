package com.hackerrank.sample.service;

import com.hackerrank.sample.dto.ItemRequestDTO;
import com.hackerrank.sample.dto.ItemResponseDTO;
import com.hackerrank.sample.model.Item;
import java.util.List;

public interface ItemService {
    void createItem(ItemRequestDTO dto);

    ItemResponseDTO getItemById(Long id);

    List<ItemResponseDTO> getAllItems();

    void deleteItemById(Long id);

    void deleteAllItems();
}
