package com.example.HPDN.repositories;

import com.example.HPDN.models.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByIsAvailableTrueAndDeletedFalse();
    List<Category> findByDeletedFalse();
}
