package com.financeiro.service;

import com.financeiro.dto.DashboardResponse;
import com.financeiro.dto.TransactionResponse;
import com.financeiro.model.Transaction;
import com.financeiro.model.TransactionType;
import com.financeiro.model.User;
import com.financeiro.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final TransactionRepository transactionRepository;

    public DashboardResponse gerarDashboard(User user, LocalDate inicio, LocalDate fim) {
        List<Transaction> transacoes = transactionRepository.findByPeriodo(user.getId(), inicio, fim);

        BigDecimal totalReceitas = somar(transacoes, TransactionType.RECEITA);
        BigDecimal totalDespesas = somar(transacoes, TransactionType.DESPESA);

        Map<String, BigDecimal> despesasPorCategoria = agruparPorCategoria(transacoes, TransactionType.DESPESA);
        Map<String, BigDecimal> receitasPorCategoria = agruparPorCategoria(transacoes, TransactionType.RECEITA);

        List<TransactionResponse> ultimas = transacoes.stream()
                .sorted(Comparator.comparing(Transaction::getData).reversed())
                .limit(10)
                .map(TransactionResponse::from)
                .toList();

        return new DashboardResponse(
                totalReceitas,
                totalDespesas,
                totalReceitas.subtract(totalDespesas),
                despesasPorCategoria,
                receitasPorCategoria,
                ultimas
        );
    }

    private BigDecimal somar(List<Transaction> transacoes, TransactionType tipo) {
        return transacoes.stream()
                .filter(t -> t.getTipo() == tipo)
                .map(Transaction::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Map<String, BigDecimal> agruparPorCategoria(List<Transaction> transacoes, TransactionType tipo) {
        return transacoes.stream()
                .filter(t -> t.getTipo() == tipo)
                .collect(Collectors.groupingBy(
                        t -> t.getCategory().getNome(),
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getValor, BigDecimal::add)
                ));
    }
}
