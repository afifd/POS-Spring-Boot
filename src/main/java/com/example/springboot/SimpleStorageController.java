package com.example.springboot;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/storage")
public class SimpleStorageController {
    private final SimpleStorageService simpleStorageService;

    public SimpleStorageController(SimpleStorageService simpleStorageService) {
        this.simpleStorageService = simpleStorageService;
    }

    public record StorageRequest(
            @NotBlank(message = "itemName is required") String itemName,
            @NotNull(message = "count is required") @Min(value = 0, message = "count must be >= 0") Integer count
    ) {}

    public record StoragePatchRequest(
            @Pattern(regexp = ".*\\S.*", message = "itemName cannot be blank") String itemName,
            @Min(value = 0, message = "count must be >= 0") Integer count
    ) {}

    @GetMapping
    public ResponseEntity<ApiResponse<List<SimpleStorage>>> getAllItems() {
        return ResponseEntity.ok(ApiResponse.of("Items retrieved", simpleStorageService.getAllItems()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<SimpleStorage>> addAnItem(@Valid @RequestBody StorageRequest request) {
        SimpleStorage created = simpleStorageService.addAnItem(request.itemName(), request.count());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.of("Item created", created));
    }

    @GetMapping("{id}")
    public ResponseEntity<ApiResponse<SimpleStorage>> getItemById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(ApiResponse.of("Item retrieved", simpleStorageService.getItemById(id)));
    }

    @DeleteMapping("{id}")
    public ResponseEntity<ApiResponse<Void>> removeAnItem(@PathVariable("id") Integer id) {
        simpleStorageService.deleteItemById(id);
        return ResponseEntity.ok(ApiResponse.of("Item deleted"));
    }

    @PutMapping("{id}")
    public ResponseEntity<ApiResponse<SimpleStorage>> editAnItem(
            @PathVariable("id") Integer id,
            @Valid @RequestBody StorageRequest request
    ) {
        SimpleStorage updated = simpleStorageService.editItemById(id, request.itemName(), request.count());
        return ResponseEntity.ok(ApiResponse.of("Item updated", updated));
    }

    @PatchMapping("{id}")
    public ResponseEntity<ApiResponse<SimpleStorage>> patchAnItem(
            @PathVariable("id") Integer id,
            @Valid @RequestBody StoragePatchRequest request
    ) {
        SimpleStorage patched = simpleStorageService.patchItemById(id, request.itemName(), request.count());
        return ResponseEntity.ok(ApiResponse.of("Item patched", patched));
    }
}
