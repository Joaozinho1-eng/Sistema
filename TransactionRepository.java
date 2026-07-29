package com.financeiro.dto;

import com.financeiro.model.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionRequest(

        @NotBlank(message = "Descricao e obrigatoria")
        String descricao,

        @NotNull(message = "Valor e obrigatorio")
        @DecimalMin(value = "0.01", message = "Valor deve ser maior que zero")
        BigDecimal valor,

        @NotNull(message = "Tipo e obrigatorio")
        TransactionType tipo,

        @NotNull(message = "Data e obrigatoria")
        LocalDate data,

        @NotNull(message = "Categoria e obrigatoria")
        Long categoryId
) {}
