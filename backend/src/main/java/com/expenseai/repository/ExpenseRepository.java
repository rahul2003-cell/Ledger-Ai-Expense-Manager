package com.expenseai.repository;

import com.expenseai.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByExpenseDateBetweenOrderByExpenseDateDesc(LocalDate start, LocalDate end);

    List<Expense> findByCategoryIgnoreCaseAndExpenseDateBetween(String category, LocalDate start, LocalDate end);

    List<Expense> findAllByOrderByExpenseDateDesc();
}
