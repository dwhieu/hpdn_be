package com.example.HPDN.controllers;

import com.example.HPDN.dto.CategoryDTO;
import com.example.HPDN.dto.MenuItemDTO;
import com.example.HPDN.models.Category;
import com.example.HPDN.models.MenuItem;
import com.example.HPDN.services.MenuService;
import com.example.HPDN.services.TableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private MenuService menuService;

    @Autowired
    private TableService tableService;

    @PostMapping("/categories")
    public ResponseEntity<Category> addCategory(@RequestBody CategoryDTO request) {
        return ResponseEntity.ok(menuService.addCategory(request));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<Category>> getAllCategories() {
        return ResponseEntity.ok(menuService.getAllCategories());
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<Category> updateCategory(@PathVariable Long id, @RequestBody CategoryDTO request) {
        return ResponseEntity.ok(menuService.updateCategory(id, request));
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        menuService.deleteCategory(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/menu-items")
    public ResponseEntity<MenuItem> addMenuItem(@RequestBody MenuItemDTO request) {
        return ResponseEntity.ok(menuService.addMenuItem(request));
    }

    @GetMapping("/menu-items")
    public ResponseEntity<List<MenuItem>> getAllMenuItems() {
        return ResponseEntity.ok(menuService.getAllMenuItems());
    }

    @PutMapping("/menu-items/{id}")
    public ResponseEntity<MenuItem> updateMenuItem(@PathVariable Long id, @RequestBody MenuItemDTO request) {
        return ResponseEntity.ok(menuService.updateMenuItem(id, request));
    }

    @DeleteMapping("/menu-items/{id}")
    public ResponseEntity<Void> deleteMenuItem(@PathVariable Long id) {
        menuService.deleteMenuItem(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/tables/{id}/reset")
    public ResponseEntity<Void> resetTable(@PathVariable Long id) {
        tableService.resetTable(id);
        return ResponseEntity.ok().build();
    }
}
