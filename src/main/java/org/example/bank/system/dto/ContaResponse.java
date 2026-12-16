package org.example.bank.system.dto;

import java.math.BigDecimal;

public record ContaResponse(
    Long numero,
    String titular,
    BigDecimal saldo
) {
}
