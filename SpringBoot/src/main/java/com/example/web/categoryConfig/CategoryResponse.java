package com.example.web.categoryConfig;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
@AllArgsConstructor
public class CategoryResponse {
    private String category;
    private List<String> subcategories;
    // Default constructor
    public CategoryResponse() {
    }
}
