package com.financeiro.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record DashboardResponse(
        BigDecimal totalReceitas,
        BigDecimal totalDespesas,
        BigDecimal saldo,
        Map<String, BigDecimal> despesasPorCategoria,
        Map<String, BigDecimal> receitasPorCategoria,
        List<TransactionResponse> ultimasTransacoes
) {}
