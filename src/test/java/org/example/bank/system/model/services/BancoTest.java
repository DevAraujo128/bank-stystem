package org.example.bank.system.model.services;

import org.example.bank.system.exceptions.ClienteInvalidoException;
import org.example.bank.system.model.Cliente;
import org.example.bank.system.model.Conta;
import org.example.bank.system.model.ContaCorrente;
import org.example.bank.system.model.ContaPoupanca;
import org.example.bank.system.services.Banco;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BancoTest {

    @Test
    void deveListarSomenteAsContasDoCliente() {
        Banco banco = new Banco();

        Cliente joao = new Cliente(
                1L, "João", "98765432109", "joao@exemplo.com"
        );
        Cliente maria = new Cliente(
                2L, "Maria", "12345678909", "maria@exemplo.com"
        );

        banco.cadastrarCliente(joao);
        banco.cadastrarCliente(maria);

        ContaCorrente contaCorrenteJoao = new ContaCorrente(
                1001L, joao, new BigDecimal("1000.00")
        );
        ContaPoupanca poupancaJoao = new ContaPoupanca(
                1002L, joao, new BigDecimal("0.01")
        );
        ContaCorrente contaMaria = new ContaCorrente(
                1003L, maria, new BigDecimal("500.00")
        );

        banco.cadastrarConta(contaCorrenteJoao);
        banco.cadastrarConta(poupancaJoao);
        banco.cadastrarConta(contaMaria);

        List<Conta> contasDoJoao = banco.listarContasDoCliente(joao.getCpf());

        assertEquals(2, contasDoJoao.size());
        assertTrue(contasDoJoao.contains(contaCorrenteJoao));
        assertTrue(contasDoJoao.contains(poupancaJoao));
        assertFalse(contasDoJoao.contains(contaMaria));

    }

    @Test
    void deveRetornarListaVaziaQuandoClienteNaoTemContas() {
        Banco banco = new Banco();

        Cliente joao = new Cliente(
                1L, "João", "98765432109", "joao@exemplo.com"
        );

        banco.cadastrarCliente(joao);

        List<Conta> contas = banco.listarContasDoCliente(joao.getCpf());

        assertTrue(contas.isEmpty());
    }

    @Test
    void deveLancarExcecaoQuandoClienteNaoEstaCadastrado() {
        Banco banco = new Banco();

        assertThrows(
                ClienteInvalidoException.class,
                () -> banco.listarContasDoCliente("98765432109")
        );
    }

    @Test
    void deveRetornarListaImutavelDeClientes() {
        Banco banco = new Banco();

        List<Cliente> clientes = banco.listarClientes();

        assertThrows(
                UnsupportedOperationException.class,
                () -> clientes.add(
                        new Cliente(
                                1L,
                                "João",
                                "98765432109",
                                "ana@exemplo.com"
                        )
                )
        );
    }
}
