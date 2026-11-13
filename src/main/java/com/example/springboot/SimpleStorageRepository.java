package com.example.springboot;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SimpleStorageRepository extends JpaRepository<SimpleStorage, Integer> {
}
