package com.financeiro.repository;

import com.financeiro.model.Transaction;
import com.financeiro.model.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Page<Transaction> findByUserIdOrderByDataDesc(Long userId, Pageable pageable);

    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId " +
           "AND t.data BETWEEN :inicio AND :fim ORDER BY t.data DESC")
    List<Transaction> findByPeriodo(@Param("userId") Long userId,
                                     @Param("inicio") LocalDate inicio,
                                     @Param("fim") LocalDate fim);

    List<Transaction> findByUserIdAndTipo(Long userId, TransactionType tipo);

    boolean existsByIdAndUserId(Long id, Long userId);
}
