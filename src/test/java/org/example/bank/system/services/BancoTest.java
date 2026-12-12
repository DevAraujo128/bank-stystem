package org.example.bank.system.services;

import org.example.bank.system.exceptions.*;
import org.example.bank.system.model.Cliente;
import org.example.bank.system.model.Conta;
import org.example.bank.system.model.ContaCorrente;
import org.example.bank.system.model.ContaPoupanca;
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

    @Test
    void deveRealizarDepositoERegistrarTransacao() {
        Banco banco = new Banco();

        Cliente joao = new Cliente(
                1L,
                "João",
                "98765432109",
                "joao@exemplo.com"
        );

        ContaCorrente conta = new ContaCorrente(
                1001L,
                joao,
                new BigDecimal("1000.00")
        );

        banco.cadastrarCliente(joao);
        banco.cadastrarConta(conta);

        banco.realizarDeposito(
                conta.getNumero(),
                new BigDecimal("250.0")
        );

        assertEquals(new BigDecimal("250.0"), conta.getSaldo());
        assertEquals(1, conta.getTransacoes().size());
        assertTrue(conta.getTransacoes().get(0).isExecutada());
    }

    @Test
    void deveRejeitarSaqueAcimaDoSaldoDisponivel() {
        Banco banco = new Banco();

        Cliente joao = new Cliente(
                1L, "João", "98765432109", "joao@exemplo.com"
        );

        ContaCorrente conta = new ContaCorrente(
                1001L, joao, new BigDecimal("100.00")
        );

        banco.cadastrarCliente(joao);
        banco.cadastrarConta(conta);

        banco.realizarDeposito(conta.getNumero(), new BigDecimal("200.00"));

        assertThrows(
                SaldoInsuficienteException.class,
                () -> banco.realizarSaque(
                        conta.getNumero(),
                        new BigDecimal("301.00")
                )
        );

        assertEquals(new BigDecimal("200.00"), conta.getSaldo());
        assertEquals(1, conta.getTransacoes().size());
    }

    @Test
    void deveRealizarTransferenciaERegistrarNasDuasContas() {
        Banco banco = new Banco();

        Cliente joao = new Cliente(
                1L, "João", "98765432109", "joao@exemplo.com"
        );
        Cliente maria = new Cliente(
                2L, "Maria", "12345678909", "maria@exemplo.com"
        );

        ContaCorrente contaJoao = new ContaCorrente(
                1001L, joao, new BigDecimal("100.00")
        );
        ContaCorrente contaMaria = new ContaCorrente(
                1002L, maria, new BigDecimal("100.00")
        );

        banco.cadastrarCliente(joao);
        banco.cadastrarConta(contaJoao);
        banco.cadastrarCliente(maria);
        banco.cadastrarConta(contaMaria);

        banco.realizarDeposito(contaJoao.getNumero(), new BigDecimal("200.00"));
        banco.realizarTransferencia(
                contaJoao.getNumero(),
                contaMaria.getNumero(),
                new BigDecimal("50.00")
        );

        assertEquals(new BigDecimal("150.00"), contaJoao.getSaldo());
        assertEquals(new BigDecimal("50.00"), contaMaria.getSaldo());
        assertEquals(2, contaJoao.getTransacoes().size());
        assertEquals(1, contaMaria.getTransacoes().size());
    }

    @Test
    void deveRejeitarTransferenciaAcimaDoSaldoDisponivel() {
        Banco banco = new Banco();

        Cliente joao = new Cliente(
                1L, "João", "98765432109", "joao@exemplo.com"
        );
        Cliente maria = new Cliente(
                2L, "Maria", "12345678909", "maria@exemplo.com"
        );

        ContaCorrente contaJoao = new ContaCorrente(
                1001L, joao, new BigDecimal("100.00")
        );
        ContaCorrente contaMaria = new ContaCorrente(
                1002L, maria, new BigDecimal("100.00")
        );

        banco.cadastrarCliente(joao);
        banco.cadastrarCliente(maria);
        banco.cadastrarConta(contaJoao);
        banco.cadastrarConta(contaMaria);

        banco.realizarDeposito(contaJoao.getNumero(), new BigDecimal("200.00"));

        assertThrows(
                SaldoInsuficienteException.class,
                () -> banco.realizarTransferencia(
                        contaJoao.getNumero(),
                        contaMaria.getNumero(),
                        new BigDecimal("301.00")
                )
        );

        assertEquals(new BigDecimal("200.00"), contaJoao.getSaldo());
        assertEquals(BigDecimal.ZERO, contaMaria.getSaldo());
        assertEquals(1, contaJoao.getTransacoes().size());
        assertEquals(0, contaMaria.getTransacoes().size());
    }

    @Test
    void deveRejeitarTransferenciaParaMesmaConta() {
        Banco banco = new Banco();

        Cliente joao = new Cliente(
                1L, "João", "98765432109", "joao@exemplo.com"
        );
        ContaCorrente conta = new ContaCorrente(
                1001L, joao, new BigDecimal("100.00")
        );

        banco.cadastrarCliente(joao);
        banco.cadastrarConta(conta);
        banco.realizarDeposito(conta.getNumero(), new BigDecimal("200.00"));

        assertThrows(
                TransferenciaInvalidaException.class,
                () -> banco.realizarTransferencia(
                        conta.getNumero(),
                        conta.getNumero(),
                        new BigDecimal("50.00")
                )
        );

        assertEquals(new BigDecimal("200.00"), conta.getSaldo());
        assertEquals(1, conta.getTransacoes().size());
    }

    @Test
    void deveRejeitarTransferenciaQuandoContaDeOrigemNaoExiste() {
        Banco banco = new Banco();

        Cliente maria = new Cliente(
                2L, "Maria", "12345678909", "maria@exemplo.com"
        );
        ContaCorrente contaMaria = new ContaCorrente(
                1002L, maria, new BigDecimal("100.00")
        );

        banco.cadastrarCliente(maria);
        banco.cadastrarConta(contaMaria);

        assertThrows(
                ContaInvalidaException.class,
                () -> banco.realizarTransferencia(
                        9999L,
                        contaMaria.getNumero(),
                        new BigDecimal("50.00")
                )
        );

        assertEquals(BigDecimal.ZERO, contaMaria.getSaldo());
        assertTrue(contaMaria.getTransacoes().isEmpty());
    }

    @Test
    void deveRejeitarTransferenciaQuandoContaDeDestinoNaoExiste() {
        Banco banco = new Banco();

        Cliente joao = new Cliente(
                1L, "João", "98765432109", "joao@exemplo.com"
        );
        ContaCorrente contaJoao = new ContaCorrente(
                1001L, joao, new BigDecimal("100.00")
        );

        banco.cadastrarCliente(joao);
        banco.cadastrarConta(contaJoao);
        banco.realizarDeposito(contaJoao.getNumero(), new BigDecimal("200.00"));

        assertThrows(
                ContaInvalidaException.class,
                () -> banco.realizarTransferencia(
                        contaJoao.getNumero(),
                        9999L,
                        new BigDecimal("50.00")
                )
        );

        assertEquals(new BigDecimal("200.00"), contaJoao.getSaldo());
        assertEquals(1, contaJoao.getTransacoes().size());
    }

    @Test
    void deveAplicarRendimentoNaContaPoupanca() {
        Banco banco = new Banco();

        Cliente joao = new Cliente(
                1L, "João", "98765432109", "joao@exemplo.com"
        );
        ContaPoupanca poupanca = new ContaPoupanca(
                1001L, joao, new BigDecimal("0.01")
        );

        banco.cadastrarCliente(joao);
        banco.cadastrarConta(poupanca);

        banco.realizarDeposito(poupanca.getNumero(), new BigDecimal("1000.00"));
        banco.realizarRendimento(poupanca.getNumero());


        assertEquals(new BigDecimal("1010.00"), poupanca.getSaldo());
        assertEquals(2, poupanca.getTransacoes().size());
        assertTrue(poupanca.getTransacoes().get(1).isExecutada());

    }

    @Test
    void deveRejeitarRendimentoEmContaCorrente() {
        Banco banco = new Banco();

        Cliente joao = new Cliente(
                1L, "João", "98765432109", "joao@exemplo.com"
        );
        ContaCorrente conta = new ContaCorrente(
                1001L, joao, new BigDecimal("100.00")
        );

        banco.cadastrarCliente(joao);
        banco.cadastrarConta(conta);
        banco.realizarDeposito(conta.getNumero(), new BigDecimal("200.00"));

        assertThrows(
                ContaInvalidaException.class,
                () -> banco.realizarRendimento(conta.getNumero())
        );

        assertEquals(new BigDecimal("200.00"), conta.getSaldo());
        assertEquals(1, conta.getTransacoes().size());
    }

    @Test
    void deveRejeitarRendimentoQuandoContaNaoExiste() {
        Banco banco = new Banco();

        assertThrows(
                ContaInvalidaException.class,
                () -> banco.realizarRendimento(9999L)
        );
    }

    @Test
    void deveRejeitarDepositoComValorNulo() {
        Banco banco = new Banco();

        Cliente joao = new Cliente(
                1L, "João", "98765432109", "joao@exemplo.com"
        );
        ContaCorrente conta = new ContaCorrente(
                1001L, joao, new BigDecimal("100.00")
        );

        banco.cadastrarCliente(joao);
        banco.cadastrarConta(conta);

        assertThrows(
                ValorInvalidoException.class,
                () -> banco.realizarDeposito(conta.getNumero(), null)
        );

        assertEquals(BigDecimal.ZERO, conta.getSaldo());
        assertTrue(conta.getTransacoes().isEmpty());
    }

    @Test
    void deveRejeitarDepositoComValorZero() {
        Banco banco = new Banco();

        Cliente joao = new Cliente(
                1L, "João", "98765432109", "joao@exemplo.com"
        );
        ContaCorrente conta = new ContaCorrente(
                1001L, joao, new BigDecimal("100.00")
        );

        banco.cadastrarCliente(joao);
        banco.cadastrarConta(conta);

        assertThrows(
                ValorInvalidoException.class,
                () -> banco.realizarDeposito(
                        conta.getNumero(),
                        BigDecimal.ZERO
                )
        );

        assertEquals(BigDecimal.ZERO, conta.getSaldo());
        assertTrue(conta.getTransacoes().isEmpty());
    }

    @Test
    void deveRejeitarDepositoComValorNegativo() {
        Banco banco = new Banco();

        Cliente joao = new Cliente(
                1L, "João", "98765432109", "joao@exemplo.com"
        );
        ContaCorrente conta = new ContaCorrente(
                1001L, joao, new BigDecimal("100.00")
        );

        banco.cadastrarCliente(joao);
        banco.cadastrarConta(conta);

        assertThrows(
                ValorInvalidoException.class,
                () -> banco.realizarDeposito(
                        conta.getNumero(),
                        new BigDecimal("-10.00")
                )
        );

        assertEquals(BigDecimal.ZERO, conta.getSaldo());
        assertTrue(conta.getTransacoes().isEmpty());
    }

    @Test
    void deveRejeitarSaqueComValorNulo() {
        Banco banco = new Banco();

        Cliente joao = new Cliente(
                1L, "João", "98765432109", "joao@exemplo.com"
        );
        ContaCorrente conta = new ContaCorrente(
                1001L, joao, new BigDecimal("100.00")
        );

        banco.cadastrarCliente(joao);
        banco.cadastrarConta(conta);

        assertThrows(
                ValorInvalidoException.class,
                () -> banco.realizarSaque(conta.getNumero(), null)
        );

        assertEquals(BigDecimal.ZERO, conta.getSaldo());
        assertTrue(conta.getTransacoes().isEmpty());
    }

    @Test
    void deveRejeitarSaqueComValorZero() {
        Banco banco = new Banco();

        Cliente joao = new Cliente(
                1L, "João", "98765432109", "joao@exemplo.com"
        );
        ContaCorrente conta = new ContaCorrente(
                1001L, joao, new BigDecimal("100.00")
        );

        banco.cadastrarCliente(joao);
        banco.cadastrarConta(conta);

        assertThrows(
                ValorInvalidoException.class,
                () -> banco.realizarSaque(
                        conta.getNumero(),
                        BigDecimal.ZERO
                )
        );

        assertEquals(BigDecimal.ZERO, conta.getSaldo());
        assertTrue(conta.getTransacoes().isEmpty());
    }

    @Test
    void deveRejeitarSaqueComValorNegativo() {
        Banco banco = new Banco();

        Cliente joao = new Cliente(
                1L, "João", "98765432109", "joao@exemplo.com"
        );
        ContaCorrente conta = new ContaCorrente(
                1001L, joao, new BigDecimal("100.00")
        );

        banco.cadastrarCliente(joao);
        banco.cadastrarConta(conta);

        assertThrows(
                ValorInvalidoException.class,
                () -> banco.realizarSaque(
                        conta.getNumero(),
                        new BigDecimal("-10.00")
                )
        );

        assertEquals(BigDecimal.ZERO, conta.getSaldo());
        assertTrue(conta.getTransacoes().isEmpty());
    }

    @Test
    void deveRejeitarTransferenciaComValorZero() {
        Banco banco = new Banco();

        Cliente joao = new Cliente(
                1L, "João", "98765432109", "joao@exemplo.com"
        );
        Cliente maria = new Cliente(
                2L, "Maria", "12345678909", "maria@exemplo.com"
        );

        ContaCorrente contaJoao = new ContaCorrente(
                1001L, joao, new BigDecimal("100.00")
        );
        ContaCorrente contaMaria = new ContaCorrente(
                1002L, maria, new BigDecimal("100.00")
        );

        banco.cadastrarCliente(joao);
        banco.cadastrarCliente(maria);
        banco.cadastrarConta(contaJoao);
        banco.cadastrarConta(contaMaria);

        assertThrows(

                ValorInvalidoException.class,
                () -> banco.realizarTransferencia(
                        contaJoao.getNumero(),
                        contaMaria.getNumero(),
                        BigDecimal.ZERO

                )
        );

        assertTrue(contaJoao.getTransacoes().isEmpty());
        assertTrue(contaMaria.getTransacoes().isEmpty());
    }

    @Test
    void deveRejeitarTransferenciaComValorNegativo() {
        Banco banco = new Banco();

        Cliente joao = new Cliente(
                1L, "João", "98765432109", "joao@exemplo.com"
        );
        Cliente maria = new Cliente(
                2L, "Maria", "12345678909", "maria@exemplo.com"
        );

        ContaCorrente contaJoao = new ContaCorrente(
                1001L, joao, new BigDecimal("100.00")
        );
        ContaCorrente contaMaria = new ContaCorrente(
                1002L, maria, new BigDecimal("100.00")
        );

        banco.cadastrarCliente(joao);
        banco.cadastrarCliente(maria);
        banco.cadastrarConta(contaJoao);
        banco.cadastrarConta(contaMaria);

        assertThrows(
                ValorInvalidoException.class,
                () -> banco.realizarTransferencia(
                        contaJoao.getNumero(),
                        contaMaria.getNumero(),
                        new BigDecimal("-10.00")
                )
        );

        assertTrue(contaJoao.getTransacoes().isEmpty());
        assertTrue(contaMaria.getTransacoes().isEmpty());
    }

    @Test
    void deveRejeitarTransferenciaComValorNulo() {
        Banco banco = new Banco();

        Cliente joao = new Cliente(
                1L, "João", "98765432109", "joao@exemplo.com"
        );
        Cliente maria = new Cliente(
                2L, "Maria", "12345678909", "maria@exemplo.com"
        );

        ContaCorrente contaJoao = new ContaCorrente(
                1001L, joao, new BigDecimal("100.00")
        );
        ContaCorrente contaMaria = new ContaCorrente(
                1002L, maria, new BigDecimal("100.00")
        );

        banco.cadastrarCliente(joao);
        banco.cadastrarCliente(maria);
        banco.cadastrarConta(contaJoao);
        banco.cadastrarConta(contaMaria);

        assertThrows(
                ValorInvalidoException.class,
                () -> banco.realizarTransferencia(
                        contaJoao.getNumero(),
                        contaMaria.getNumero(),
                        null
                )
        );

        assertTrue(contaJoao.getTransacoes().isEmpty());
        assertTrue(contaMaria.getTransacoes().isEmpty());
    }
}
