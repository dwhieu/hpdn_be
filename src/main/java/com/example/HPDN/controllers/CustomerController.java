package com.example.HPDN.controllers;

import com.example.HPDN.dto.CategoryDTO;
import com.example.HPDN.dto.MenuItemDTO;
import com.example.HPDN.dto.OrderRequest;
import com.example.HPDN.dto.OrderResponse;
import com.example.HPDN.services.MenuService;
import com.example.HPDN.services.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/table")
public class CustomerController {

    @Autowired
    private MenuService menuService;

    @Autowired
    private OrderService orderService;

    @GetMapping("/categories")
    public ResponseEntity<List<CategoryDTO>> getCategories() {
        return ResponseEntity.ok(menuService.getAvailableCategories());
    }

    @GetMapping("/menu")
    public ResponseEntity<List<MenuItemDTO>> getMenu(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(menuService.getAvailableMenu(categoryId, search));
    }

    @PostMapping("/order")
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody OrderRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String tableNumber = auth.getName(); // the subject in JWT is tableNumber
        
        OrderResponse response = orderService.createOrder(tableNumber, request);
        return ResponseEntity.ok(response);
    }
}
