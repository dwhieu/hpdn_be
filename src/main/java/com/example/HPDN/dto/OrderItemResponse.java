package com.example.HPDN.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderItemResponse {
    private String menuItemName;
    private Integer quantity;
    private BigDecimal price;
    private String notes;
    private String options;
}
