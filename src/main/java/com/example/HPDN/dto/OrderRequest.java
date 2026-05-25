package com.example.HPDN.dto;

import lombok.Data;
import java.util.List;

@Data
public class OrderRequest {
    private List<CartItemDTO> items;
}
