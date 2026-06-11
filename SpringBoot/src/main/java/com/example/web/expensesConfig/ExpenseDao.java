package com.example.web.expensesConfig;

import java.util.List;
import java.util.UUID;

public interface ExpenseDao {
    int insertExpense(Expense expense);
    public List<Expense> getExpensesByCategory(String category);
    int deleteExpense(UUID id);
    List<CategoryAndAmount> getHighestCategories();
    List<CategoryAndAmount> getCategories();
    List<SubCatOfHighestCat> getSubCatOfHighestCat(String category);
    public List<CategoryName> getCategoriesNames();

    List<Expense> extractLastExpenses();
    List<Expense> extractAllExpenses();


}
