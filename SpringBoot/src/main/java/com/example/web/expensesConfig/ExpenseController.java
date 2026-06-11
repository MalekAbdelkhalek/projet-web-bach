package com.example.web.expensesConfig;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("api")
@RequiredArgsConstructor
public class ExpenseController {
    private final ExpenseService expenseService;

    @Value("${application.security.jwt.secret-key}")
    private String jwtSecretKey;

    @PostMapping("add/expense")
    public int insertExpense(@RequestBody Expense expense) {
        return expenseService.insertExpense(expense);
    }
    @DeleteMapping("delete/expense/{id}")
    public int deleteExpense(@PathVariable("id") UUID id) {
        return expenseService.deleteExpense(id);
    }
    @GetMapping("get/mostCategories")
    public List<CategoryAndAmount> getHighestCategories() {
        return expenseService.getHighestCategories();
    }
    @GetMapping("get/categories")
    public List<CategoryAndAmount> getCategories() {
        return expenseService.getCategories();
    }
    @GetMapping("get/subCategories/{category}")
    public List<SubCatOfHighestCat> getSubCatOfHighestCat(@PathVariable("category") String category) {
        return expenseService.getSubCatOfHighestCat(category);
    }
    @GetMapping("get/expenses/{category}")
    public List<Expense> getExpensesByCategory(@PathVariable("category") String category){
        return expenseService.getExpensesByCategory(category);
    }
    @GetMapping("get/categoriesNames")

    public List<CategoryName> getCategoriesNames() {
        return expenseService.getCategoriesNames();
    }
    @GetMapping("get/lastExpenses")
    public List<Expense> extractLastExpenses() {
        return expenseService.extractLastExpenses();
    }
    @GetMapping("get/allExpenses")
    public List<Expense> extractAllExpenses() {
        return expenseService.extractAllExpenses();
    }
}

