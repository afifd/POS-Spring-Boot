package com.example.springboot;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SimpleStorageService {
    private final SimpleStorageRepository simpleStorageRepository;

    public SimpleStorageService(SimpleStorageRepository s2Repository) {
        this.simpleStorageRepository = s2Repository;
    }

    public List<SimpleStorage> getAllItems() {
        return simpleStorageRepository.findAll();
    }

    public void addAnItem(SimpleStorage item) {
        simpleStorageRepository.save(item);
    }

    public SimpleStorage getItemById(Integer id) {
        return simpleStorageRepository.findById(id).orElseThrow(() -> new IllegalStateException(id + " not found"));
    }

    public void deleteItemById(Integer id) {
        simpleStorageRepository.deleteById(id);
    }

    public void editItemById(Integer id, SimpleStorage item) {
        SimpleStorage existing = getItemById(id);
        existing.setItemName(item.getItemName());
        existing.setCount(item.getCount());
        simpleStorageRepository.save(existing);
    }

    public void patchItemById(Integer id, SimpleStorage item) {
        SimpleStorage existing = getItemById(id);
        if (item.getItemName() != null) {
            existing.setItemName(item.getItemName());
        }
        if (item.getCount() != null) {
            existing.setCount(item.getCount());
        }
        simpleStorageRepository.save(existing);
    }
}
