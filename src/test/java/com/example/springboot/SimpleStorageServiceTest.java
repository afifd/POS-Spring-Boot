package com.example.springboot;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

class SimpleStorageServiceTest {

    @Test
    void putOverwritesOmittedFieldsWithNull_patchKeepsThem() {
        SimpleStorageRepository repo = mock(SimpleStorageRepository.class);
        SimpleStorageService service = new SimpleStorageService(repo);

        SimpleStorage forPut = new SimpleStorage(1, "Apple", 10);
        when(repo.findById(1)).thenReturn(Optional.of(forPut));
        service.editItemById(1, new SimpleStorage(null, "Banana", null));
        assertEquals("Banana", forPut.getItemName());
        assertNull(forPut.getCount());

        SimpleStorage forPatch = new SimpleStorage(2, "Apple", 10);
        when(repo.findById(2)).thenReturn(Optional.of(forPatch));
        service.patchItemById(2, new SimpleStorage(null, "Banana", null));
        assertEquals("Banana", forPatch.getItemName());
        assertEquals(10, forPatch.getCount());
    }
}
