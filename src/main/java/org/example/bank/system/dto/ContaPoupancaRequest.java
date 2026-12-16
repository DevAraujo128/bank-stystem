package org.example.bank.system.dto;

import java.math.BigDecimal;

public record ContaPoupancaRequest(
    Long numero,
    String cpfTitular,
    BigDecimal rendimento
) {
}
