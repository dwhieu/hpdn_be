package com.example.HPDN.repositories;

import com.example.HPDN.models.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    List<MenuItem> findByIsAvailableTrueAndDeletedFalse();
    List<MenuItem> findByCategoryIdAndIsAvailableTrueAndDeletedFalse(Long categoryId);
    List<MenuItem> findByDeletedFalse();

    @org.springframework.data.jpa.repository.Query("SELECT m FROM MenuItem m WHERE m.isAvailable = true AND m.deleted = false " +
            "AND (:categoryId IS NULL OR m.category.id = :categoryId) " +
            "AND (:search IS NULL OR LOWER(m.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(m.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<MenuItem> searchMenu(@org.springframework.data.repository.query.Param("categoryId") Long categoryId, 
                              @org.springframework.data.repository.query.Param("search") String search);
}
