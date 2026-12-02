package com.example.springboot;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SimpleStorageServiceTest {

    @Test
    void putReplacesAllFields_patchKeepsOmittedFields_missingReturns404() {
        SimpleStorageRepository repo = mock(SimpleStorageRepository.class);
        when(repo.save(any(SimpleStorage.class))).thenAnswer(i -> i.getArgument(0));
        SimpleStorageService service = new SimpleStorageService(repo);

        SimpleStorage forPut = new SimpleStorage(1, "Apple", 10);
        when(repo.findById(1)).thenReturn(Optional.of(forPut));
        SimpleStorage updated = service.editItemById(1, "Banana", 0);
        assertEquals("Banana", updated.getItemName());
        assertEquals(0, updated.getCount());

        SimpleStorage forPatch = new SimpleStorage(2, "Apple", 10);
        when(repo.findById(2)).thenReturn(Optional.of(forPatch));
        SimpleStorage patched = service.patchItemById(2, "Banana", null);
        assertEquals("Banana", patched.getItemName());
        assertEquals(10, patched.getCount());

        when(repo.findById(99)).thenReturn(Optional.empty());
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.getItemById(99));
        assertEquals(404, ex.getStatusCode().value());
    }
}
