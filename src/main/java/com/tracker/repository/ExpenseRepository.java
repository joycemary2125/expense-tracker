package com.tracker.repository;

import com.tracker.model.Expense;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Automatically gives us save(), findAll(), findById(), deleteById() for MySQL.
 */
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findAllByOrderByExpenseDateDescIdDesc();

    List<Expense> findByCategoryOrderByExpenseDateDescIdDesc(String category);
}
