package com.tracker.controller;

import com.tracker.model.Expense;
import com.tracker.repository.ExpenseRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Connects browser URLs (/, /add, /delete/{id}) to MySQL and index.html.
 */
@Controller
public class ExpenseController {

    private static final List<String> CATEGORIES = List.of("Food", "Travel", "Study", "Bills", "Shopping", "Other");

    private final ExpenseRepository expenseRepository;

    public ExpenseController(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    @GetMapping("/")
    public String home(
            @RequestParam(name = "category", required = false, defaultValue = "All") String category,
            Model model) {

        List<Expense> expenses;
        if (category == null || category.isBlank() || category.equalsIgnoreCase("All")) {
            category = "All";
            expenses = expenseRepository.findAllByOrderByExpenseDateDescIdDesc();
        } else {
            expenses = expenseRepository.findByCategoryOrderByExpenseDateDescIdDesc(category);
        }

        BigDecimal totalSpent = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal highestExpense = expenses.stream()
                .map(Expense::getAmount)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        model.addAttribute("expenses", expenses);
        model.addAttribute("categories", CATEGORIES);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("totalSpent", totalSpent);
        model.addAttribute("highestExpense", highestExpense);
        model.addAttribute("expenseCount", expenses.size());
        model.addAttribute("today", LocalDate.now());

        return "index";
    }

    @PostMapping("/add")
    public String addExpense(
            @RequestParam("title") String title,
            @RequestParam("amount") BigDecimal amount,
            @RequestParam("category") String category,
            @RequestParam("expenseDate") LocalDate expenseDate) {

        if (title != null && !title.isBlank() && amount != null && amount.compareTo(BigDecimal.ZERO) > 0) {
            Expense expense = new Expense(title.trim(), amount, category, expenseDate);
            expenseRepository.save(expense);
        }

        return "redirect:/";
    }

    @GetMapping("/delete/{id}")
    public String deleteExpense(@PathVariable("id") Long id) {
        if (expenseRepository.existsById(id)) {
            expenseRepository.deleteById(id);
        }
        return "redirect:/";
    }
}
