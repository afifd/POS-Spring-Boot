package com.example.springboot;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SimpleStorageService {
    private final SimpleStorageRepository simpleStorageRepository;

    public SimpleStorageService(SimpleStorageRepository simpleStorageRepository) {
        this.simpleStorageRepository = simpleStorageRepository;
    }

    public List<SimpleStorage> getAllItems() {
        return simpleStorageRepository.findAll();
    }

    public SimpleStorage addAnItem(String itemName, Integer count) {
        return simpleStorageRepository.save(new SimpleStorage(null, itemName, count));
    }

    public SimpleStorage getItemById(Integer id) {
        return simpleStorageRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item " + id + " not found"));
    }

    public void deleteItemById(Integer id) {
        getItemById(id);
        simpleStorageRepository.deleteById(id);
    }

    public SimpleStorage editItemById(Integer id, String itemName, Integer count) {
        SimpleStorage existing = getItemById(id);
        existing.setItemName(itemName);
        existing.setCount(count);
        return simpleStorageRepository.save(existing);
    }

    public SimpleStorage patchItemById(Integer id, String itemName, Integer count) {
        SimpleStorage existing = getItemById(id);
        if (itemName != null) {
            existing.setItemName(itemName);
        }
        if (count != null) {
            existing.setCount(count);
        }
        return simpleStorageRepository.save(existing);
    }
}
