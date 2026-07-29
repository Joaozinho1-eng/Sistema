package com.financeiro.dto;

import com.financeiro.model.Category;
import com.financeiro.model.TransactionType;

public record CategoryResponse(
        Long id,
        String nome,
        TransactionType tipo
) {
    public static CategoryResponse from(Category c) {
        return new CategoryResponse(c.getId(), c.getNome(), c.getTipo());
    }
}
