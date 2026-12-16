package org.example.bank.system.dto;

import java.math.BigDecimal;

public record ContaCorrenteRequest(
        Long numero,
        String cpfTitular,
        BigDecimal limite
) {
}
