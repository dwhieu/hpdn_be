package com.example.HPDN.services;

import com.example.HPDN.dto.CartItemDTO;
import com.example.HPDN.dto.OrderRequest;
import com.example.HPDN.dto.OrderItemResponse;
import com.example.HPDN.dto.OrderResponse;
import com.example.HPDN.models.*;
import com.example.HPDN.repositories.MenuItemRepository;
import com.example.HPDN.repositories.OrderRecordRepository;
import com.example.HPDN.repositories.RestaurantTableRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRecordRepository orderRepository;

    @Autowired
    private RestaurantTableRepository tableRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Transactional
    public OrderResponse createOrder(String tableNumber, OrderRequest request) {
        RestaurantTable table = tableRepository.findByTableNumber(tableNumber)
                .orElseThrow(() -> new RuntimeException("Table not found"));

        if (table.getStatus() != TableStatus.ORDERING) {
            throw new RuntimeException("Table is not in ORDERING status");
        }

        java.math.BigDecimal total = java.math.BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        OrderRecord orderRecord = new OrderRecord();
        orderRecord.setRestaurantTable(table);
        orderRecord.setStatus(OrderStatus.PENDING);
        orderRecord.setCreatedAt(LocalDateTime.now());

        for (CartItemDTO cartItem : request.getItems()) {
            MenuItem menuItem = menuItemRepository.findById(cartItem.getMenuItemId())
                    .orElseThrow(() -> new RuntimeException("Menu item not found"));

            if (!menuItem.isAvailable()) {
                throw new RuntimeException("Item " + menuItem.getName() + " is not available");
            }

            java.math.BigDecimal itemPrice = menuItem.getPrice();
            java.math.BigDecimal itemTotal = itemPrice.multiply(new java.math.BigDecimal(cartItem.getQuantity()));
            total = total.add(itemTotal);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrderRecord(orderRecord);
            orderItem.setMenuItem(menuItem);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(itemPrice); // Price recorded from DB
            orderItem.setNotes(cartItem.getNotes());
            orderItem.setOptions(cartItem.getOptions());

            orderItems.add(orderItem);
        }

        // VAT-inclusive calculation (10%)
        java.math.BigDecimal subtotal = total.divide(new java.math.BigDecimal("1.10"), 2, java.math.RoundingMode.HALF_UP);
        java.math.BigDecimal vat = total.subtract(subtotal);

        orderRecord.setSubtotal(subtotal);
        orderRecord.setVat(vat);
        orderRecord.setTotal(total);
        orderRecord.setOrderItems(orderItems);

        OrderRecord savedOrder = orderRepository.save(orderRecord);
        return mapToResponse(savedOrder);
    }

    private OrderResponse mapToResponse(OrderRecord order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setTableNumber(order.getRestaurantTable().getTableNumber());
        response.setSubtotal(order.getSubtotal());
        response.setVat(order.getVat());
        response.setTotal(order.getTotal());
        response.setStatus(order.getStatus());
        response.setCreatedAt(order.getCreatedAt());

        List<OrderItemResponse> itemResponses = new ArrayList<>();
        for (OrderItem item : order.getOrderItems()) {
            OrderItemResponse ir = new OrderItemResponse();
            ir.setMenuItemName(item.getMenuItem().getName());
            ir.setQuantity(item.getQuantity());
            ir.setPrice(item.getPrice());
            ir.setNotes(item.getNotes());
            ir.setOptions(item.getOptions());
            itemResponses.add(ir);
        }
        response.setItems(itemResponses);

        return response;
    }
}
