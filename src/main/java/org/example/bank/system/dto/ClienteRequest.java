package org.example.bank.system.dto;

public record ClienteRequest(
    Long id,
    String nome,
    String cpf,
    String email
){}

