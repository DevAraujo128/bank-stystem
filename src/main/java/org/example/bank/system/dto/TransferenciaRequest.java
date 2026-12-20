package org.example.bank.system.dto;

import java.math.BigDecimal;

public record TransferenciaRequest(
        Long numeroContaOrigem,
        Long numeroContaDestino,
        BigDecimal valor
) {
}
