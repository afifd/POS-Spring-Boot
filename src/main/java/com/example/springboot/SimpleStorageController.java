package com.example.springboot;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/storage")
public class SimpleStorageController {
    private final SimpleStorageService simpleStorageService;

    public SimpleStorageController(SimpleStorageService simpleStorageService) {
        this.simpleStorageService = simpleStorageService;
    }

    @GetMapping
    public List<SimpleStorage> getAllItems(){
        return simpleStorageService.getAllItems();
    }

    @PostMapping
    public void addAnItem(@RequestBody SimpleStorage item) {
        simpleStorageService.addAnItem(item);
    }

    @GetMapping("{id}")
    public SimpleStorage getItemById(
            @PathVariable("id") Integer id
    ){
        return simpleStorageService.getItemById(id);
    }

    @DeleteMapping("{id}")
    public void removeAnItem(
            @PathVariable("id") Integer id
    ){
        simpleStorageService.deleteItemById(id);
    }

    @PutMapping("{id}")
    public void editAnItem(
            @PathVariable("id") Integer id,
            @RequestBody SimpleStorage item
    ){
        simpleStorageService.editItemById(id, item);
    }

    @PatchMapping("{id}")
    public void patchAnItem(
            @PathVariable("id") Integer id,
            @RequestBody SimpleStorage item
    ){
        simpleStorageService.patchItemById(id, item);
    }
}
