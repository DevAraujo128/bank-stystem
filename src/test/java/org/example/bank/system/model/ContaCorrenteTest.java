package org.example.bank.system.model;

import org.example.bank.system.exceptions.SaldoInsuficienteException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ContaCorrenteTest {

    @Test
    void deveCalcularSaldoDisponivelSomandoSaldoELimite() {
        Cliente joao = new Cliente(
                1L, "João", "98765432109", "joao@exemplo.com"
        );
        ContaCorrente conta = new ContaCorrente(
                1001L, joao, new BigDecimal("100.00")
        );

        conta.depositar(new BigDecimal("50.00"));

        assertEquals(
                new BigDecimal("150.00"),
                conta.getSaldoDisponivel()
        );
    }

    @Test
    void devePermitirSaqueUsandoLimite() {
        Cliente joao = new Cliente(
                1L, "João", "98765432109", "joao@exemplo.com"
        );
        ContaCorrente conta = new ContaCorrente(
                1001L, joao, new BigDecimal("100.00")
        );

        conta.depositar(new BigDecimal("50.00"));
        conta.sacar(new BigDecimal("120.00"));

        assertEquals(new BigDecimal("-70.00"), conta.getSaldo());
        assertEquals(new BigDecimal("30.00"), conta.getSaldoDisponivel());
    }

    @Test
    void deveRejeitarSaqueAcimaDoSaldoELimiteDisponiveis() {
        Cliente joao = new Cliente(
                1L, "João", "98765432109", "joao@exemplo.com"
        );
        ContaCorrente conta = new ContaCorrente(
                1001L, joao, new BigDecimal("100.00")
        );

        conta.depositar(new BigDecimal("50.00"));

        assertThrows(
                SaldoInsuficienteException.class,
                () -> conta.sacar(new BigDecimal("151.00"))
        );

        assertEquals(new BigDecimal("50.00"), conta.getSaldo());
    }
}