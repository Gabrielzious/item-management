package com.itemmanagement.api.repository;

import com.itemmanagement.api.model.Item;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository("itemRepository")
public interface ItemRepository extends JpaRepository<Item, Long> {
    @Transactional
    void deleteById(Long id);
}
