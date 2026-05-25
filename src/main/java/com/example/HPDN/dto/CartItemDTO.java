package com.example.HPDN.dto;

import lombok.Data;

@Data
public class CartItemDTO {
    private Long menuItemId;
    private Integer quantity;
    private String notes;
    private String options;
}
