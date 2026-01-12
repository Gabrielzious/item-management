package com.hackerrank.sample.service;

import com.hackerrank.sample.model.Item;
import java.util.List;

public interface ItemService {
    void deleteAllItems();
    void deleteItemById(Long id);

    void createItem(Item item);

    Item getItemById(Long id);

    List<Item> getAllItems();
}
