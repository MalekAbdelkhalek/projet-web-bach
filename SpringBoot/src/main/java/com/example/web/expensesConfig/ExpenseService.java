package com.example.web.expensesConfig;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class ExpenseService {
    private final ExpenseDao expenseDao;


    public ExpenseService(ExpenseDao expenseDao) {
        this.expenseDao = expenseDao;
    }
    public int insertExpense(Expense expense) {
        log.info("Saving  {} to the database", expense.getAmount());
        int result = expenseDao.insertExpense(expense);
        if (result != 1) {
            throw new IllegalStateException("oops something went wrong");
        }
        return result;
    }
    public int deleteExpense(UUID id) {
        return expenseDao.deleteExpense(id);
    }
    public List<CategoryAndAmount> getHighestCategories() {
        return expenseDao.getHighestCategories();
    }
    public List<CategoryAndAmount> getCategories() {
        return expenseDao.getCategories();
    }
    public List<SubCatOfHighestCat> getSubCatOfHighestCat(String category) {
        return expenseDao.getSubCatOfHighestCat(category);
    }
    public List<Expense> getExpensesByCategory(String category){
        return expenseDao.getExpensesByCategory(category);
    }
    public List<CategoryName> getCategoriesNames() {
        return expenseDao.getCategoriesNames();
    }


    public List<Expense> extractLastExpenses() {
        return expenseDao.extractLastExpenses();
    }
    public List<Expense> extractAllExpenses() {
        return expenseDao.extractAllExpenses();
    }

}
