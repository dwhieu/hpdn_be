package com.example.HPDN.services;

import com.example.HPDN.dto.CategoryDTO;
import com.example.HPDN.dto.MenuItemDTO;
import com.example.HPDN.models.Category;
import com.example.HPDN.models.MenuItem;
import com.example.HPDN.repositories.CategoryRepository;
import com.example.HPDN.repositories.MenuItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MenuService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    // --- Admin Operations ---
    public Category addCategory(CategoryDTO dto) {
        Category category = Category.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .imageUrl(dto.getImageUrl())
                .isAvailable(dto.isAvailable())
                .build();
        return categoryRepository.save(category);
    }

    public MenuItem addMenuItem(MenuItemDTO dto) {
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        
        MenuItem item = MenuItem.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .imageUrl(dto.getImageUrl())
                .options(dto.getOptions())
                .isAvailable(dto.isAvailable())
                .category(category)
                .build();
        return menuItemRepository.save(item);
    }

    public Category updateCategory(Long id, CategoryDTO dto) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        category.setImageUrl(dto.getImageUrl());
        category.setAvailable(dto.isAvailable());
        return categoryRepository.save(category);
    }

    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        category.setDeleted(true);
        categoryRepository.save(category);
    }

    public MenuItem updateMenuItem(Long id, MenuItemDTO dto) {
        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("MenuItem not found"));
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        
        item.setName(dto.getName());
        item.setDescription(dto.getDescription());
        item.setPrice(dto.getPrice());
        item.setImageUrl(dto.getImageUrl());
        item.setOptions(dto.getOptions());
        item.setAvailable(dto.isAvailable());
        item.setCategory(category);
        return menuItemRepository.save(item);
    }

    public void deleteMenuItem(Long id) {
        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("MenuItem not found"));
        item.setDeleted(true);
        menuItemRepository.save(item);
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findByDeletedFalse();
    }

    public List<MenuItem> getAllMenuItems() {
        return menuItemRepository.findByDeletedFalse();
    }

    // --- Customer Operations ---
    public List<CategoryDTO> getAvailableCategories() {
        return categoryRepository.findByIsAvailableTrueAndDeletedFalse().stream().map(cat -> {
            CategoryDTO dto = new CategoryDTO();
            dto.setId(cat.getId());
            dto.setName(cat.getName());
            dto.setDescription(cat.getDescription());
            dto.setImageUrl(cat.getImageUrl());
            dto.setAvailable(cat.isAvailable());
            return dto;
        }).collect(Collectors.toList());
    }

    public List<MenuItemDTO> getAvailableMenu(Long categoryId, String search) {
        return menuItemRepository.searchMenu(categoryId, search).stream().map(item -> {
            MenuItemDTO dto = new MenuItemDTO();
            dto.setId(item.getId());
            dto.setName(item.getName());
            dto.setDescription(item.getDescription());
            dto.setPrice(item.getPrice());
            dto.setImageUrl(item.getImageUrl());
            dto.setOptions(item.getOptions());
            dto.setAvailable(item.isAvailable());
            dto.setCategoryId(item.getCategory().getId());
            return dto;
        }).collect(Collectors.toList());
    }
}
