package com.tracker.repository;

import com.tracker.model.Expense;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Automatically gives us save(), findAll(), findById(), deleteById() for MySQL.
 * Queries are scoped to the logged-in userId so each user only sees their own expenses.
 */
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByUserIdOrderByExpenseDateDescIdDesc(Long userId);

    List<Expense> findByUserIdAndCategoryOrderByExpenseDateDescIdDesc(Long userId, String category);
}
