package com.hackerrank.sample.service;

import com.hackerrank.sample.exception.BadResourceRequestException;
import com.hackerrank.sample.exception.NoSuchResourceFoundException;
import com.hackerrank.sample.model.Item;
import com.hackerrank.sample.repository.ItemRepository;

import java.util.List;

import org.springframework.stereotype.Service;

/**
 * Service layer responsible for handling business rules
 * related to {@link Item} operations.
 */
@Service("ItemService")
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;

    public ItemServiceImpl(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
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
    public void createItem(Item item) {
        if (itemRepository.existsById(item.getId())) {
            throw new BadResourceRequestException("Item with same id exists");
        }
        itemRepository.save(item);
    }

    @Override
    public Item getItemById(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() ->
                        new NoSuchResourceFoundException("No item with given id found"));
    }

    @Override
    public List<Item> getAllItems() {
        return itemRepository.findAll();
    }
}
