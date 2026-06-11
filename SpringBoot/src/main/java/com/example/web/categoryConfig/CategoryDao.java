package com.example.web.categoryConfig;

import java.util.List;

public interface CategoryDao {
    int insertCat(Category category);
    int insertCatAndSubCat (CategoryRequest categoryRequest);
    List<CategoryResponse> getSubcategoriesGroupedByCategory();
    int deleteCategory(String category);
    int deleteSubCategory(String subCategory);





}
