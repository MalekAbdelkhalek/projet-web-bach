package com.example.web.categoryConfig;

import com.example.web.userInfoConfiguration.UserInfo;
import com.example.web.userInfoConfiguration.UserInfoDao;
import com.example.web.userInfoConfiguration.UserInfoToShow;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class CategoryService {
    private final CategoryDao categoryDao;

    @Autowired
    public CategoryService(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }
    public int insertCat(Category category) {
        return categoryDao.insertCat(category);

    }

    public int insertCatAndSubCat(CategoryRequest categoryRequest){
        return categoryDao.insertCatAndSubCat(categoryRequest);
    }

    public List<CategoryResponse> getSubcategoriesGroupedByCategory(){
        return categoryDao.getSubcategoriesGroupedByCategory();
    }
    public int deleteCat(String category) {
        return categoryDao.deleteCategory(category);

    }
    public int deleteSubCat(String subCategory) {
        return categoryDao.deleteSubCategory(subCategory);

    }
}
