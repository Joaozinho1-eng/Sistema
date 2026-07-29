package com.financeiro.dto;

import com.financeiro.model.Transaction;
import com.financeiro.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionResponse(
        Long id,
        String descricao,
        BigDecimal valor,
        TransactionType tipo,
        LocalDate data,
        String categoria
) {
    public static TransactionResponse from(Transaction t) {
        return new TransactionResponse(
                t.getId(),
                t.getDescricao(),
                t.getValor(),
                t.getTipo(),
                t.getData(),
                t.getCategory().getNome()
        );
    }
}
