package com.hackerrank.sample.service;

import com.hackerrank.sample.dto.ItemRequestDTO;
import com.hackerrank.sample.dto.ItemResponseDTO;
import com.hackerrank.sample.exception.BadResourceRequestException;
import com.hackerrank.sample.exception.NoSuchResourceFoundException;
import com.hackerrank.sample.mapper.ItemMapper;
import com.hackerrank.sample.model.Item;
import com.hackerrank.sample.repository.ItemRepository;

import java.util.List;

import org.springframework.stereotype.Service;

/**
 * Service layer responsible for handling business rules
 * related to Item operations.
 */
@Service
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final ItemMapper itemMapper;

    public ItemServiceImpl(ItemRepository itemRepository,
                           ItemMapper itemMapper) {
        this.itemRepository = itemRepository;
        this.itemMapper = itemMapper;
    }

    @Override
    public void deleteAllItems() {
        itemRepository.deleteAllInBatch();
    }

    @Override
    public void deleteItemById(Long id) {
        if (!itemRepository.existsById(id)) {
            throw new NoSuchResourceFoundException("No item with given id found");
        }
        itemRepository.deleteById(id);
    }

    @Override
    public void createItem(ItemRequestDTO dto) {
        if (itemRepository.existsById(dto.getId())) {
            throw new BadResourceRequestException("Item with same id exists");
        }

        Item item = itemMapper.toEntity(dto);
        itemRepository.save(item);
    }

    @Override
    public ItemResponseDTO getItemById(Long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() ->
                        new NoSuchResourceFoundException("No item with given id found"));

        return itemMapper.toResponse(item);
    }

    @Override
    public List<ItemResponseDTO> getAllItems() {
        return itemRepository.findAll()
                .stream()
                .map(itemMapper::toResponse)
                .toList();
    }
}
