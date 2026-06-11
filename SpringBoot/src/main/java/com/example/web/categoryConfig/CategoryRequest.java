package com.example.web.categoryConfig;

import lombok.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
public class CategoryRequest {
    private String category;
    private String subcategory;
}
