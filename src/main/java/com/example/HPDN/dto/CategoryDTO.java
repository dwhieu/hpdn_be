package com.example.HPDN.dto;

import lombok.Data;

@Data
public class CategoryDTO {
    private Long id;
    private String name;
    private String description;
    private String imageUrl;
    private boolean available;
}
