package com.example.springboot;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LockedController {

    @GetMapping("/api/locked")
    public String locked() {
        return "Auth success";
    }
}
