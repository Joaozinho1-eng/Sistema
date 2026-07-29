package com.financeiro.repository;

import com.financeiro.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByUserId(Long userId);
    boolean existsByIdAndUserId(Long id, Long userId);
}
