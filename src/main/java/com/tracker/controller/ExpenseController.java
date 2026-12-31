package com.tracker.controller;

import com.tracker.model.Expense;
import com.tracker.repository.ExpenseRepository;
import jakarta.servlet.http.HttpSession;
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
 * Requires login so each user only sees and manages their own expenses.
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
            HttpSession session,
            Model model) {

        Long userId = (Long) session.getAttribute(AuthController.SESSION_USER_ID);
        if (userId == null) {
            return "redirect:/login";
        }

        List<Expense> expenses;
        if (category == null || category.isBlank() || category.equalsIgnoreCase("All")) {
            category = "All";
            expenses = expenseRepository.findByUserIdOrderByExpenseDateDescIdDesc(userId);
        } else {
            expenses = expenseRepository.findByUserIdAndCategoryOrderByExpenseDateDescIdDesc(userId, category);
        }

        BigDecimal totalSpent = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal highestExpense = expenses.stream()
                .map(Expense::getAmount)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        model.addAttribute("userName", session.getAttribute(AuthController.SESSION_USER_NAME));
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
            @RequestParam("expenseDate") LocalDate expenseDate,
            HttpSession session) {

        Long userId = (Long) session.getAttribute(AuthController.SESSION_USER_ID);
        if (userId == null) {
            return "redirect:/login";
        }

        if (title != null && !title.isBlank() && amount != null && amount.compareTo(BigDecimal.ZERO) > 0) {
            Expense expense = new Expense(title.trim(), amount, category, expenseDate, userId);
            expenseRepository.save(expense);
        }

        return "redirect:/";
    }

    @GetMapping("/delete/{id}")
    public String deleteExpense(@PathVariable("id") Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute(AuthController.SESSION_USER_ID);
        if (userId == null) {
            return "redirect:/login";
        }

        Expense expense = expenseRepository.findById(id).orElse(null);
        // Only allow a user to delete their own expense
        if (expense != null && userId.equals(expense.getUserId())) {
            expenseRepository.deleteById(id);
        }
        return "redirect:/";
    }
}
