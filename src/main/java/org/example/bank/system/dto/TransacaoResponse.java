package org.example.bank.system.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransacaoResponse(
        String tipo,
        BigDecimal valor,
        LocalDateTime data,
        boolean executada
) {
}
