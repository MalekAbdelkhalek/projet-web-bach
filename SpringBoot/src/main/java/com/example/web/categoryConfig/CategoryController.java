package com.example.web.categoryConfig;

import com.example.web.userInfoConfiguration.UserInfo;
import com.example.web.userInfoConfiguration.UserInfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("api")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    /*@PostMapping("add/category")
    public int insertCat(@RequestBody CategoryRequest categoryRequest) {
        return categoryService.insertCat(categoryRequest);
    }*/
    @PostMapping("add/subcategory")
    public int insertSubCat(@RequestBody CategoryRequest categoryRequest) {
        return categoryService.insertCatAndSubCat(categoryRequest);
    }
    @GetMapping("get/subcategories")
    public List<CategoryResponse> getSubcategoriesGroupedByCategory(){
        return categoryService.getSubcategoriesGroupedByCategory();

    }
    @DeleteMapping("delete/subcategory/{subCategory}")
    public int deleteSubCat(@PathVariable("subCategory") String subCategory) {
        return categoryService.deleteSubCat(subCategory);
    }
    @DeleteMapping("delete/category/{category}")
    public int deleteCat(@PathVariable("category") String category) {
        return categoryService.deleteCat(category);
    }
}
