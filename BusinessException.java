package com.financeiro.dto;

public record AuthResponse(
        String token,
        String tipo,
        Long userId,
        String nome,
        String email
) {
    public AuthResponse(String token, Long userId, String nome, String email) {
        this(token, "Bearer", userId, nome, email);
    }
}
